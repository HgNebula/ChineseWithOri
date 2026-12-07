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

## Contenido

El contenido de mis libros de clase tiene derechos de autor y **no está en este repositorio**. La app lo lee de la carpeta
indicada en `local.properties`:

```
contenido.dir=C:/ruta/a/mi/contenido
```

Sin esa línea se usa `contenido-ejemplo/`: contenido de muestra escrito para la app (tres lecciones, la novela corta
«ORI en Pekín» y artículos), con el mismo formato (`curso.json`, `lecturas.json`, `trazos.json`). Su fuente editable está en
`herramientas/ejemplo-fuente.json`.

## Compilar

```
gradlew assembleRelease      # APK optimizada con R8 en app/build/outputs/apk/release/
gradlew testDebugUnitTest    # pruebas (reconocimiento de trazos, lecturas, sin emojis) y capturas con Robolectric
```

Para compilar con el contenido de ejemplo aunque `local.properties` apunte a otra carpeta: `gradlew assembleRelease -Pcontenido=C:/ruta/a/ChineseWithOri/contenido-ejemplo` (ruta absoluta).
