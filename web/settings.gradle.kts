// Versión web de la app (demo en vivo del portafolio): build aparte del de Android, para no tocarlo.
// Compila los MISMOS archivos Kotlin de app/src/main/java (menos los exclusivos de Android, que aquí tienen su versión web)
// con Compose Multiplatform a WebAssembly (Kotlin/Wasm).
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "chinesewithori-web"
