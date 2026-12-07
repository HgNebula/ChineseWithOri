# ChineseWithOri

App Android (Kotlin + Jetpack Compose) para estudiar chino en español: vocabulario, ejercicios variados, repaso espaciado,
lecturas graduadas y, sobre todo, **práctica de escritura de caracteres trazo a trazo** con reconocimiento de cada trazo.

- **Escritura**: mirar el orden de trazos → repasar encima → escribir de memoria. Cada trazo se compara con su línea media
  (recorrido, inicio, final y largo), así que se detectan trazos al revés o en otro orden. Datos de trazos: [Make Me a Hanzi](https://github.com/skishore/makemeahanzi) (Arphic Public License, ver `contenido-ejemplo/TRAZOS-LICENCIA.txt`).
- **Ejercicios generados al momento**: significado, cómo se escribe, qué escuchaste, tonos (opciones con el mismo pinyin en otro tono), armar la palabra, escribir de memoria. Lo fallado vuelve al final de la sesión.
- **Lecturas graduadas** agrupadas en novelas, artículos y cursos, con niveles del 一 al 六: pinyin sobre cada carácter, audio a tres velocidades, traducción por frase, ficha de cada palabra y 30 puntos de gramática detectados y explicados.
- **Repaso espaciado** (cajas Leitner) para significados y para la escritura de cada carácter, racha de días y meta semanal.
- **Chino simplificado y tradicional**, modo oscuro en el lector.
- **Voz**: texto a voz del propio teléfono (gratis y sin internet). La app no pide permiso de internet ni usa cuentas: el progreso nunca sale del teléfono.

## Contenido y ediciones

El contenido de mis libros de clase tiene derechos de autor y **no está en este repositorio**. Por eso la app tiene dos
ediciones, que se pueden instalar juntas en el mismo teléfono:

| Edición | Identificador | Contenido | Uso |
|---|---|---|---|
| `club` | `com.darlan.chinesewithori` | La carpeta indicada en `local.properties` (`contenido.dir=C:/ruta/a/mi/contenido`); sin esa línea, `contenido-ejemplo/` | Personal, nunca se publica |
| `tienda` | `io.github.hgnebula.chinesewithori` | Siempre `contenido-ejemplo/` (ignora `contenido.dir`) | Google Play |

`contenido-ejemplo/` es contenido de muestra escrito para la app (tres lecciones, la novela corta «ORI en Pekín» y
artículos), con el mismo formato (`curso.json`, `lecturas.json`, `trazos.json`). Su fuente editable está en
`herramientas/ejemplo-fuente.json`.

## Versión web (demo del portafolio)

`web/` compila **la misma app** a WebAssembly con Compose Multiplatform (Kotlin/Wasm). Es un build de Gradle aparte, así que el de Android no cambia.

- **Qué compila:** el código de `app/src/main/java`, menos lo exclusivo de Android.
- **Qué cambia entre plataformas:** solo la carpeta `plataforma/`. En el teléfono está en `app/.../plataforma/` y su gemelo web en `web/src/wasmJsMain/kotlin/plataforma/`. Ahí van el guardado (`localStorage`), la voz (Web Speech), los pitidos (Web Audio), las imágenes y los archivos.
- **Qué contenido usa:** siempre `contenido-ejemplo/`.

```
gradlew -p web wasmJsBrowserDistribution     # → web/build/dist/wasmJs/productionExecutable/
gradlew -p web wasmJsBrowserDevelopmentRun   # servidor de prueba
```

**Letra china recortada.** El navegador no le da a Compose las fuentes del sistema, así que la app web lleva su propia letra china, recortada a los caracteres que usa. Si cambia el contenido de ejemplo o los textos de la app, hay que regenerarla:

```
cd web/herramientas && npm i
node fuente-china.mjs <NotoSansSC.ttf> <NotoSansTC.ttf>   # → web/fuentes/chino-sc.ttf
```

Las fuentes de origen están en google/fonts, en `ofl/notosanssc` y `ofl/notosanstc`.

## Compilar

```
gradlew assembleClubRelease       # edición personal optimizada → app/build/outputs/apk/club/release/
gradlew bundleTiendaRelease       # edición Google Play (.aab) → app/build/outputs/bundle/tiendaRelease/
gradlew testClubDebugUnitTest     # pruebas (reconocimiento de trazos, lecturas, sin emojis) y capturas con Robolectric
```

Para compilar la edición club con el contenido de ejemplo aunque `local.properties` apunte a otra carpeta:
`gradlew assembleClubRelease -Pcontenido=C:/ruta/a/ChineseWithOri/contenido-ejemplo` (ruta absoluta).

La edición tienda se firma con la llave de subida a Google Play, descrita en `firma.properties` en la raíz (nunca se sube
al repo):

```
archivo=C:/ruta/fuera/del/repo/subida.jks
alias=subida
clave=...
```

Sin ese archivo se firma con la llave de depuración, que sirve para probar pero Google Play rechaza.
