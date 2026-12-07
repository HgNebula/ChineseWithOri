// Dibuja las poses de ORI con su traje Tang vino (ori-dibujo.js) como PNG para la app: res/drawable-nodpi/ori_<pose>.png.
// Uso (desde la raíz del proyecto): node herramientas/ori-poses.mjs
// Usa Edge sin ventana (headless) para pintar el canvas, igual que icono-ori.mjs.
import { spawn } from 'node:child_process'
import { readFileSync, writeFileSync, rmSync, mkdirSync, mkdtempSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join, resolve } from 'node:path'

const raiz = resolve(import.meta.dirname, '..')
const salida = join(raiz, 'app/src/main/res/drawable-nodpi')
const tmp = mkdtempSync(join(tmpdir(), 'ori-poses-'))
const ESCALA = 4 // 104 × 130 unidades → 416 × 520 px

const traje = { traje: 'tang', tela: 'vino', sombra: 0 }
const POSES = {
  quieto: { boca: 'sonrisa' },
  habla: { boca: 'abierta' },
  parpadea: { ojos: 'cerrados', boca: 'sonrisa' },
  senala: { brazoD: 2.4, boca: 'sonrisa' }, // brazo derecho arriba: señala hacia arriba y a su izquierda (la derecha de la pantalla)
  senala_habla: { brazoD: 2.4, boca: 'abierta' },
  feliz: { ojos: 'feliz', boca: 'abierta', brazoI: 2.5, brazoD: 2.5 },
  piensa: { ojos: 'abiertos', boca: 'o', mira: [0.6, -0.8], brazoD: 1.2 },
}

const codigo = readFileSync(join(raiz, 'herramientas/ori-dibujo.js'), 'utf8').replace(/^export /gm, '')
writeFileSync(join(tmp, 'poses.html'), `<!doctype html><html><body><script type="module">
${codigo}
// se recorta el espacio vacío del lienzo (ORI va de y ≈ 48 a 172 y de x ≈ 10 a 110): queda en 104 × 130 unidades (proporción 4:5)
const R = { x: 8, y: 44, w: 104, h: 130 }
window.pose = (p, esc) => {
  const cv = document.createElement('canvas'); cv.width = CW * esc; cv.height = CH * esc; dibuja(cv.getContext('2d'), p)
  const out = document.createElement('canvas'); out.width = R.w * esc; out.height = R.h * esc
  out.getContext('2d').drawImage(cv, R.x * esc, R.y * esc, R.w * esc, R.h * esc, 0, 0, R.w * esc, R.h * esc)
  return out.toDataURL('image/png')
}
</script></body></html>`)

const edge = spawn('C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
  ['--headless=new', '--disable-gpu', '--remote-debugging-port=9342', '--user-data-dir=' + join(tmp, 'perfil'), '--no-first-run', '--allow-file-access-from-files', 'about:blank'])
const espera = (ms) => new Promise((r) => setTimeout(r, ms))
try {
  let lista
  for (let i = 0; i < 40; i++) { try { lista = await (await fetch('http://127.0.0.1:9342/json')).json(); if (lista.find((t) => t.type === 'page')) break } catch {} await espera(250) }
  const ws = new WebSocket(lista.find((t) => t.type === 'page').webSocketDebuggerUrl); await new Promise((r) => (ws.onopen = r))
  let id = 0; const pend = new Map()
  ws.onmessage = (m) => { const d = JSON.parse(m.data); if (d.id && pend.has(d.id)) { pend.get(d.id)(d); pend.delete(d.id) } }
  const cdp = (method, params = {}) => new Promise((r) => { const i = ++id; pend.set(i, r); ws.send(JSON.stringify({ id: i, method, params })) })
  await cdp('Page.navigate', { url: 'file:///' + join(tmp, 'poses.html').split(String.fromCharCode(92)).join('/') }); await espera(1500)
  mkdirSync(salida, { recursive: true })
  for (const [nombre, p] of Object.entries(POSES)) {
    const r = await cdp('Runtime.evaluate', { expression: `pose(${JSON.stringify({ ...traje, ...p })}, ${ESCALA})`, returnByValue: true })
    if (r.result?.exceptionDetails) throw new Error(JSON.stringify(r.result.exceptionDetails).slice(0, 600))
    writeFileSync(join(salida, `ori_${nombre}.png`), Buffer.from(r.result.result.value.split(',')[1], 'base64'))
    console.log('ori_' + nombre)
  }
  ws.close()
} finally {
  edge.kill(); await espera(1500)
  try { rmSync(tmp, { recursive: true, force: true }) } catch {}
}
