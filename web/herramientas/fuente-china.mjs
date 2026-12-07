// Recorta Noto Sans SC/TC (SIL OFL) a los caracteres que usa la app, para la versión web.
// En el navegador, Compose no puede usar las fuentes del sistema: sin esto los caracteres chinos saldrían como cuadritos.
// Uso: node herramientas/fuente-china.mjs <NotoSansSC.ttf> <NotoSansTC.ttf>
//   (se bajan de https://github.com/google/fonts/tree/main/ofl/notosanssc y .../notosanstc)
// Sale: fuentes/chino-sc.ttf (y chino-tc.ttf solo si algún carácter no está en la SC). El build las copia a los recursos.
import { readFileSync, writeFileSync, readdirSync, statSync, mkdirSync } from 'node:fs'
import { join, resolve } from 'node:path'
import subsetFont from 'subset-font'
import * as fontkit from 'fontkit'

const [sc, tc] = process.argv.slice(2)
if (!sc || !tc) { console.error('Uso: node herramientas/fuente-china.mjs <NotoSansSC.ttf> <NotoSansTC.ttf>'); process.exit(1) }
const web = resolve(import.meta.dirname, '..'), raiz = resolve(web, '..')

// todos los textos de donde sale lo que se muestra: el contenido de ejemplo y el código (botones, ORI, ejercicios)
const archivos = []
const recorre = (d) => { for (const n of readdirSync(d)) { const p = join(d, n); if (statSync(p).isDirectory()) recorre(p); else if (/\.(json|kt)$/.test(n)) archivos.push(p) } }
recorre(join(raiz, 'contenido-ejemplo')); recorre(join(raiz, 'app/src/main/java')); recorre(join(web, 'src'))

const usados = new Set()
for (const a of archivos) {
  let t = readFileSync(a, 'utf8')
  if (a.endsWith('.json')) t = JSON.stringify(JSON.parse(t)) // así los \uXXXX del archivo cuentan como su carácter
  t = t.replace(/\\u([0-9a-fA-F]{4})/g, (_, h) => String.fromCharCode(parseInt(h, 16))) // y los del código Kotlin
  for (const c of t) if (c.codePointAt(0) > 0x7e) usados.add(c)
}
// ASCII completo y signos de puntuación chinos comunes, por si el contenido cambia un poco
for (let i = 0x20; i <= 0x7e; i++) usados.add(String.fromCodePoint(i))
for (const c of '，。、；：？！「」『』《》（）…—·“”‘’') usados.add(c)

const fSC = fontkit.openSync(sc), fTC = fontkit.openSync(tc)
const enSC = [...usados].filter((c) => fSC.hasGlyphForCodePoint(c.codePointAt(0)))
const soloTC = [...usados].filter((c) => !fSC.hasGlyphForCodePoint(c.codePointAt(0)) && fTC.hasGlyphForCodePoint(c.codePointAt(0)))
const ninguna = [...usados].filter((c) => !fSC.hasGlyphForCodePoint(c.codePointAt(0)) && !fTC.hasGlyphForCodePoint(c.codePointAt(0)))

const salida = join(web, 'fuentes'); mkdirSync(salida, { recursive: true })
// fuente estática de peso normal: Compose web pinta la negrita con su propio engrosado
const recorta = (ruta, texto) => subsetFont(readFileSync(ruta), texto, { targetFormat: 'truetype', variationAxes: { wght: 400 } })
writeFileSync(join(salida, 'chino-sc.ttf'), await recorta(sc, enSC.join('')))
if (soloTC.length) writeFileSync(join(salida, 'chino-tc.ttf'), await recorta(tc, soloTC.join('')))
console.log(`caracteres: ${usados.size} · en SC: ${enSC.length} · solo en TC: ${soloTC.length} · sin fuente: ${ninguna.length}`, ninguna.slice(0, 40).join(' '))
