import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

// Dos ediciones de la misma app, que se pueden instalar juntas en el teléfono:
//  - club:   la personal. Lee el contenido de los libros (con derechos de autor, NO está en el repo) de la carpeta que diga
//            local.properties → contenido.dir=C:/ruta/a/libros-chino/app-contenido. Sin esa línea usa contenido-ejemplo/.
//            Conserva el identificador de siempre para instalarse encima sin perder el progreso. Nunca se publica.
//  - tienda: la de Google Play. SIEMPRE usa contenido-ejemplo/ (ignora contenido.dir), así es imposible que salga con los libros.
val local = Properties().apply { rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) } }
val ejemplo: String = rootProject.file("contenido-ejemplo").absolutePath
// -Pcontenido=ruta usa otra carpeta solo para esa compilación de club (p. ej. las capturas públicas con contenido-ejemplo)
val contenidoClub: String = (findProperty("contenido") as String?) ?: local.getProperty("contenido.dir") ?: ejemplo

// Llave de subida a Google Play: datos en firma.properties (fuera del repo, ver README). Sin ese archivo la edición
// tienda se firma con la llave de depuración y solo sirve para probar (Play la rechaza).
val firma = Properties().apply { rootProject.file("firma.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) } }

android {
    namespace = "com.darlan.chinesewithori"
    compileSdk = 37

    defaultConfig {
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "0.1"
    }

    buildFeatures { compose = true }

    signingConfigs {
        if (firma.getProperty("archivo") != null) create("subida") {
            storeFile = rootProject.file(firma.getProperty("archivo"))
            storePassword = firma.getProperty("clave")
            keyAlias = firma.getProperty("alias")
            keyPassword = firma.getProperty("claveAlias") ?: firma.getProperty("clave")
        }
    }

    flavorDimensions += "edicion"
    productFlavors {
        create("club") {
            dimension = "edicion"
            applicationId = "com.darlan.chinesewithori"
            manifestPlaceholders["nombreApp"] = "ORI Club"
            // la llave de depuración, para instalar encima de la que ya está sin perder el progreso
            signingConfig = signingConfigs.getByName("debug")
        }
        create("tienda") {
            dimension = "edicion"
            // el identificador de Google Play: no se puede cambiar después de publicar
            applicationId = "io.github.hgnebula.chinesewithori"
            manifestPlaceholders["nombreApp"] = "ChineseWithOri"
            signingConfig = signingConfigs.findByName("subida") ?: signingConfigs.getByName("debug")
        }
    }

    // versión optimizada (mucho más fluida que la de depuración)
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
}

androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addStaticSourceDirectory(if (variant.flavorName == "tienda") ejemplo else contenidoClub)
    }
}

dependencies {
    val bom = platform("androidx.compose:compose-bom:2025.08.00")
    implementation(bom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    // íconos de Material Design (Apache 2.0): en la app no se usan emojis
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}

// Capturas de pantalla sin emulador: Robolectric dibuja la interfaz en la JVM (gradlew testDebugUnitTest --tests '*Capturas*')
android { testOptions { unitTests.isIncludeAndroidResources = true } }
dependencies {
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation(platform("androidx.compose:compose-bom:2025.08.00"))
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
