import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

// Versión web de ChineseWithOri: la MISMA app (Compose) compilada a WebAssembly para la demo en vivo del portafolio.
//   ../gradlew -p web wasmJsBrowserDistribution     → build/dist/wasmJs/productionExecutable/ (sitio estático)
//   ../gradlew -p web wasmJsBrowserDevelopmentRun   → servidor de prueba
// Siempre usa contenido-ejemplo/: el contenido de los libros (con derechos de autor) nunca entra aquí.
plugins {
    kotlin("multiplatform") version "2.4.21"
    kotlin("plugin.compose") version "2.4.21"
    kotlin("plugin.serialization") version "2.4.21"
    id("org.jetbrains.compose") version "1.13.0"
}

val app = rootDir.resolve("../app/src/main")
val ejemplo = rootDir.resolve("../contenido-ejemplo")

// Recursos de Compose: las imágenes y letras de la app, la letra china recortada (herramientas/fuente-china.mjs)
// y el contenido de ejemplo con sus licencias.
val juntaRecursos by tasks.registering(Sync::class) {
    into(layout.buildDirectory.dir("recursos"))
    from(app.resolve("res/drawable-nodpi")) { include("ori_*.png"); into("drawable") }
    from(app.resolve("res/drawable-xxxhdpi")) { include("icono_ori.png"); into("drawable") }
    from(app.resolve("res/font")) { include("*.ttf"); into("files") }
    from("fuentes") { include("*.ttf", "*.txt"); into("files") }
    from(ejemplo) { include("*.json", "*.txt"); into("files") }
    from(app.resolve("assets")) { include("*.txt"); into("files") }
}

compose.resources {
    customDirectory("wasmJsMain", layout.dir(juntaRecursos.map { it.destinationDir }))
    packageOfResClass = "web.recursos"
    publicResClass = false
    generateResClass = always
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        outputModuleName = "chinesewithori"
        browser { commonWebpackConfig { outputFileName = "app.js" } }
        binaries.executable()
    }
    compilerOptions { optIn.add("kotlin.js.ExperimentalWasmJsInterop") }
    sourceSets {
        val wasmJsMain by getting {
            // el código de la app, menos lo que solo existe en Android (su versión web está en src/wasmJsMain/kotlin/plataforma/)
            kotlin.srcDir(app.resolve("java"))
            kotlin.exclude(
                "com/darlan/chinesewithori/plataforma/**",
                "com/darlan/chinesewithori/MainActivity.kt",
                "com/darlan/chinesewithori/aviso/**",
                "com/darlan/chinesewithori/voz/Voz.kt",
            )
            dependencies {
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.ui)
                implementation(compose.material3)
                implementation(compose.components.resources)
                implementation("org.jetbrains.compose.material:material-icons-extended:1.7.3")
                implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
            }
        }
    }
}
