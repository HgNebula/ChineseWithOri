// Dibuja el ícono de ChineseWithOri: cabeza de ORI (código del pueblo, yo-dibujo.js) sobre fondo rojo con 学 detrás.
// Uso: node ori-render.mjs <yo-dibujo.js> <carpeta-salida> <hasta> <trazos.json> [cfg-json]
import { spawn } from 'node:child_process'
import { readFileSync, writeFileSync, rmSync } from 'node:fs'
const [, , modulo, salida, hastaArg, trazosRuta, cfgArg] = process.argv
const trazos = JSON.parse(readFileSync(trazosRuta, 'utf8'))['学'].s
const cfg = JSON.parse(cfgArg || '{}')
const perfil = salida + '/edge-ori'
const codigo = readFileSync(modulo, 'utf8').replace(/^export /gm, '')
const html = `<!doctype html><html><body style="margin:0;background:#888"><script type="module">
${codigo}
window.oriRender = (escala, opciones) => {
  const cv = document.createElement('canvas'); cv.width = CW * escala; cv.height = CH * escala
  dibuja(cv.getContext('2d'), opciones); return cv
}
window.oriCabeza = (escala, opciones, hasta) => {
  const cv = oriRender(escala, opciones), g = cv.getContext('2d'), h = Math.round(hasta * escala)
  const d = g.getImageData(0, 0, cv.width, h).data
  let x0 = cv.width, x1 = 0, y0 = h, y1 = 0
  for (let y = 0; y < h; y++) for (let x = 0; x < cv.width; x++) if (d[(y * cv.width + x) * 4 + 3] > 10) { x0 = Math.min(x0, x); x1 = Math.max(x1, x); y0 = Math.min(y0, y); y1 = Math.max(y1, y) }
  const out = document.createElement('canvas'); out.width = x1 - x0 + 1; out.height = y1 - y0 + 1
  out.getContext('2d').drawImage(cv, x0, y0, out.width, out.height, 0, 0, out.width, out.height)
  return out.toDataURL('image/png')
}
window.TRAZOS = ${JSON.stringify(trazos)}
window.oriFrente = (px, opciones, hasta, ancho, cy) => {
  const img = new Image(); return new Promise((r) => { img.onload = () => {
    const cv = document.createElement('canvas'); cv.width = cv.height = px; const g = cv.getContext('2d'), u = px / 108
    const w = ancho * u, h = w * img.height / img.width
    g.imageSmoothingQuality = 'high'; g.drawImage(img, (px - w) / 2, cy * u - h / 2, w, h); r(cv.toDataURL('image/png')) }; img.src = oriCabeza(24, opciones, hasta) })
}
window.oriVista = async (px, fondo, color, alfa, frente, escala, dy) => {
  const cv = document.createElement('canvas'); cv.width = cv.height = px; const g = cv.getContext('2d'), u = px / 108
  g.beginPath(); g.arc(px / 2, px / 2, 36 * u, 0, 7); g.clip()
  g.fillStyle = fondo; g.fillRect(0, 0, px, px)
  const s = escala * u; g.save(); g.globalAlpha = alfa; g.translate(px / 2 - 512 * s, (54 + dy) * u - 512 * s); g.scale(s, -s); g.translate(0, -900); g.fillStyle = color
  for (const d of TRAZOS) g.fill(new Path2D(d)); g.restore()
  const img = new Image(); await new Promise((r) => { img.onload = r; img.src = frente }); g.drawImage(img, 0, 0, px, px)
  return cv.toDataURL('image/png')
}
</script></body></html>`
writeFileSync(salida + '/ori.html', html)
const edge = spawn('C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
  ['--headless=new', '--remote-debugging-port=9339', '--user-data-dir=' + perfil, '--no-first-run', '--allow-file-access-from-files', 'about:blank'])
const espera = (ms) => new Promise((r) => setTimeout(r, ms))
try {
  let lista
  for (let i = 0; i < 40; i++) { try { lista = await (await fetch('http://127.0.0.1:9339/json')).json(); if (lista.find((t) => t.type === 'page')) break } catch {} await espera(250) }
  const ws = new WebSocket(lista.find((t) => t.type === 'page').webSocketDebuggerUrl); await new Promise((r) => (ws.onopen = r))
  let id = 0; const pend = new Map()
  ws.onmessage = (m) => { const d = JSON.parse(m.data); if (d.id && pend.has(d.id)) { pend.get(d.id)(d); pend.delete(d.id) } }
  const cdp = (method, params = {}) => new Promise((r) => { const i = ++id; pend.set(i, r); ws.send(JSON.stringify({ id: i, method, params })) })
  const ev = async (expr) => { const r = await cdp('Runtime.evaluate', { expression: expr, returnByValue: true, awaitPromise: true }); if (r.result?.exceptionDetails) throw new Error(JSON.stringify(r.result.exceptionDetails).slice(0, 400)); return r.result?.result?.value }
  await cdp('Page.navigate', { url: 'file:///' + salida.replace(/\\/g, '/') + '/ori.html' }); await espera(1500)
  const guarda = (nombre, url) => { writeFileSync(`${salida}/${nombre}.png`, Buffer.from(url.split(',')[1], 'base64')); console.log('guardado', nombre) }
  const cara = JSON.stringify({ vista: 'abajo', ojos: 'abiertos', boca: 'sonrisa', sombra: 0 })
  const hasta = Number(hastaArg || 115)
  const c = { ancho: 70, cy: 56, fondo: '#B71C1C', color: '#F2C14E', alfa: 1, escala: 0.09, dy: 0, ...cfg }
  for (const [n, px] of [['mdpi', 108], ['hdpi', 162], ['xhdpi', 216], ['xxhdpi', 324], ['xxxhdpi', 432]]) guarda('frente-' + n, await ev(`oriFrente(${px}, ${cara}, ${hasta}, ${c.ancho}, ${c.cy})`))
  const f = await ev(`oriFrente(432, ${cara}, ${hasta}, ${c.ancho}, ${c.cy})`)
  guarda('vista', await ev(`oriVista(432, '${c.fondo}', '${c.color}', ${c.alfa}, ${JSON.stringify(f)}, ${c.escala}, ${c.dy})`))
  ws.close()
} finally {
  edge.kill(); await espera(1500)
  try { rmSync(perfil, { recursive: true, force: true }) } catch (e) { console.log('perfil no borrado:', e.message) }
}
