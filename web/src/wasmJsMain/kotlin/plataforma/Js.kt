package com.darlan.chinesewithori.plataforma

// Puente con el navegador (JavaScript). Kotlin/Wasm deja escribir el cuerpo de una función en JS con js("…"):
// aquí van todas, para que el resto del código web sea Kotlin normal.

// ---------- localStorage (todo lo de la demo lleva el prefijo «cwo.») ----------
fun lsLee(clave: String): String? = js("localStorage.getItem(clave)")
fun lsGuarda(clave: String, valor: String): Unit = js("localStorage.setItem(clave, valor)")
fun lsBorra(clave: String): Unit = js("localStorage.removeItem(clave)")
/** Claves que empiezan con el prefijo, separadas por \u0001. */
fun lsClaves(prefijo: String): String = js("Object.keys(localStorage).filter(k => k.startsWith(prefijo)).join('\\u0001')")

// ---------- fecha local ----------
fun hoyEpochJs(): Int = js("(() => { const d = new Date(); return Math.floor(Date.UTC(d.getFullYear(), d.getMonth(), d.getDate()) / 86400000) })()")

// ---------- accesibilidad ----------
fun pideMenosMovimiento(): Boolean = js("matchMedia('(prefers-reduced-motion: reduce)').matches")

// ---------- avisos (como el Toast de Android): un cartelito en la página, fuera del lienzo de la app ----------
fun avisoJs(texto: String, ms: Int): Unit = js("""{
  const d = document.getElementById('aviso'); if (!d) return
  d.textContent = texto; d.hidden = false
  clearTimeout(window.__avisoT); window.__avisoT = setTimeout(() => { d.hidden = true }, ms)
}""")

// ---------- archivos: descargar un texto y abrir uno ----------
fun descargaJs(nombre: String, texto: String): Unit = js("""{
  const a = document.createElement('a')
  a.href = URL.createObjectURL(new Blob([texto], { type: 'application/json' })); a.download = nombre
  document.body.append(a); a.click(); a.remove(); setTimeout(() => URL.revokeObjectURL(a.href), 2000)
}""")
fun abreArchivoJs(alLeer: (String) -> Unit, alFallar: () -> Unit): Unit = js("""{
  const i = document.createElement('input'); i.type = 'file'; i.accept = '.json,application/json,text/plain'
  i.onchange = () => { const f = i.files[0]; if (!f) return; f.text().then(t => alLeer(t), () => alFallar()) }
  i.click()
}""")
fun recargaJs(): Unit = js("location.reload()")

// ---------- voz en chino (Web Speech API) ----------
/** Avisa si el navegador tiene alguna voz china (las voces se cargan solas un momento después de abrir). */
fun buscaVozChinaJs(listo: (Boolean) -> Unit): Unit = js("""{
  if (!('speechSynthesis' in window)) { listo(false); return }
  let dicho = false
  const mira = () => { const vs = speechSynthesis.getVoices(); if (!vs.length || dicho) return; dicho = true; listo(vs.some(v => /^zh/i.test(v.lang))) }
  mira(); speechSynthesis.addEventListener('voiceschanged', mira)
  setTimeout(() => { if (!dicho) { dicho = true; listo(false) } }, 4000)
}""")
fun hablaJs(texto: String, rapidez: Double, alTerminar: () -> Unit): Unit = js("""{
  speechSynthesis.cancel()
  const u = new SpeechSynthesisUtterance(texto); u.lang = 'zh-CN'; u.rate = rapidez
  const vs = speechSynthesis.getVoices()
  const v = vs.find(v => /^zh[-_]CN/i.test(v.lang)) || vs.find(v => /^zh/i.test(v.lang)); if (v) u.voice = v
  u.onend = () => alTerminar(); u.onerror = () => alTerminar()
  speechSynthesis.speak(u)
}""")
fun callaJs(): Unit = js("{ if ('speechSynthesis' in window) speechSynthesis.cancel() }")

// ---------- pitidos de ORI (Web Audio): onda cuadrada corta que se apaga sola ----------
fun pitaJs(tono: Double): Unit = js("""{
  const c = window.__oriAudio || (window.__oriAudio = new AudioContext()); if (c.state === 'suspended') c.resume()
  const o = c.createOscillator(), g = c.createGain(), t = c.currentTime
  o.type = 'square'; o.frequency.value = 520 * tono
  g.gain.setValueAtTime(0.045, t); g.gain.exponentialRampToValueAtTime(0.0001, t + 0.045)
  o.connect(g).connect(c.destination); o.start(t); o.stop(t + 0.05)
}""")
