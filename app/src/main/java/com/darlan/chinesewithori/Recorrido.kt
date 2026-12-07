package com.darlan.chinesewithori

import com.darlan.chinesewithori.ori.Paso
import com.darlan.chinesewithori.ori.Pose

/**
 * El recorrido guiado de ORI por la app (como en las demos en vivo del portafolio). Cada paso lleva a la pantalla que necesita,
 * así funciona igual hacia adelante y hacia atrás. Los objetivos son los que marcan las pantallas con Modifier.objetivo.
 */
fun recorrido(ir: (Pantalla) -> Unit): List<Paso> {
    val inicio = { ir(Pantalla.Inicio) }
    val curso = { ir(Pantalla.Curso) }
    return listOf(
        Paso("¡Hola, {nombre}! Te muestro la app en un minuto. Puedes tocar **Saltar** cuando quieras.", pose = Pose.Feliz, antes = inicio),
        Paso("Esta llama es tu **racha**: los días seguidos que estudias. Con un ejercicio al día ya cuenta.", "racha", antes = inicio),
        Paso("Este interruptor cambia **toda la app** entre chino simplificado (简体) y tradicional (繁體).", "escritura", antes = inicio),
        Paso("**Tu semana**: arriba tu meta de hoy y, por cada día que estudias, un farol encendido en tu tramo de muralla.", "semana", antes = inicio),
        Paso("Este es tu **curso**. Tócalo para entrar.", "curso", antes = inicio, alTocar = curso),
        Paso("El **repaso del día**: lo que aciertas vuelve más tarde y lo que fallas, hoy mismo. Así repasas justo antes de olvidar.", "resumen", antes = curso),
        Paso("Cada **lección** tiene sus palabras con audio, ejercicios, gramática, escritura trazo a trazo y una lectura.", "leccion", antes = curso),
        Paso("En **Lecturas** hay novelas cortas y artículos. Al leer, toca cualquier palabra para ver su significado y escucharla.", "lecturas", antes = inicio),
        Paso("En **Ajustes** cambias tu perfil, el pinyin, la voz y el recordatorio, y guardas una copia de tu progreso.", "ajustes", antes = inicio),
        Paso("Y si tienes dudas, **tócame** y pregúntame lo que quieras. ¡加油! (jiāyóu: ¡ánimo!)", "ori", pose = Pose.Feliz, antes = inicio),
    )
}
