package com.darlan.chinesewithori.ui

/**
 * Lo que las pantallas de ajustes le piden al sistema. Cada plataforma lo arma en rememberSistema()
 * (plataforma/SistemaAndroid.kt en el teléfono; su gemelo en la versión web).
 */
class Sistema(
    /** Mensaje breve (largo = se queda más tiempo). */
    val aviso: (texto: String, largo: Boolean) -> Unit,
    /** Guarda un archivo de texto donde la persona elija (en la web, lo descarga). */
    val exporta: (nombre: String, texto: () -> String) -> Unit,
    /** Pide un archivo y entrega su texto. */
    val importa: (alLeer: (String) -> Unit) -> Unit,
    /** Vuelve a abrir la app (para leer los ajustes restaurados o borrados). */
    val reinicia: () -> Unit,
    /** ¿Hay recordatorio con notificación? (en la web no). */
    val conRecordatorio: Boolean,
    /** Activa el recordatorio (pide permiso si hace falta); responde si quedó activo. */
    val activaRecordatorio: (hora: Int, listo: (Boolean) -> Unit) -> Unit,
    val programaRecordatorio: (hora: Int) -> Unit,
    val cancelaRecordatorio: () -> Unit,
    /** Abre los ajustes de texto a voz del sistema (null si no hay). */
    val abreAjustesVoz: (() -> Unit)?,
    /** Versión de la app. */
    val version: String,
    /** Texto de un archivo incluido en la app (las licencias). */
    val archivo: (nombre: String) -> String?,
    /** Es la demo web (cambian algunos textos: «este navegador» en vez de «este teléfono»). */
    val esWeb: Boolean = false,
)
