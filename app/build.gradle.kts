import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

// El contenido de las lecciones (sacado de los libros, con derechos de autor) NO está en el repo.
// Se toma de la carpeta que diga local.properties → contenido.dir=C:/ruta/a/libros-chino/app-contenido
// Sin esa línea se usa contenido-ejemplo/ (una lección corta escrita para el repo, sin material de los libros).
val local = Properties().apply { rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) } }
// -Pcontenido=ruta usa otra carpeta solo para esa compilación (p. ej. las capturas públicas con contenido-ejemplo)
val contenido: String = (findProperty("contenido") as String?) ?: local.getProperty("contenido.dir") ?: rootProject.file("contenido-ejemplo").absolutePath

android {
    namespace = "com.darlan.chinesewithori"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.darlan.chinesewithori"
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "0.1"
    }

    buildFeatures { compose = true }

    // versión optimizada para el teléfono (mucho más fluida que la de depuración). Se firma con la clave de depuración
    // para instalarla encima de la que ya está sin perder el progreso; es solo para uso personal, no para publicar.
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

androidComponents {
    onVariants { variant -> variant.sources.assets?.addStaticSourceDirectory(contenido) }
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
