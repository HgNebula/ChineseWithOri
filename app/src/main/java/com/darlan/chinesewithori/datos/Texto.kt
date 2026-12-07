package com.darlan.chinesewithori.datos

// Utilidades de texto sin java.text ni clases de Unicode en las expresiones regulares (\p{IsHan}, \p{Mn}),
// para que el mismo código funcione en el teléfono y en la versión web.

/** ¿El punto de código es un carácter chino (bloques CJK unificados, extensión A, compatibilidad y extensiones B en adelante)? */
fun esHan(cp: Int): Boolean = cp in 0x4E00..0x9FFF || cp in 0x3400..0x4DBF || cp in 0xF900..0xFAFF || cp in 0x20000..0x323AF

/** Los caracteres chinos de un texto, en orden (los de fuera del plano básico ocupan dos Char). */
fun hanDe(texto: String): List<String> {
    val out = ArrayList<String>()
    var i = 0
    while (i < texto.length) {
        val c = texto[i]
        val par = c.isHighSurrogate() && i + 1 < texto.length && texto[i + 1].isLowSurrogate()
        val cp = if (par) ((c.code - 0xD800) shl 10) + (texto[i + 1].code - 0xDC00) + 0x10000 else c.code
        val largo = if (par) 2 else 1
        if (esHan(cp)) out += texto.substring(i, i + largo)
        i += largo
    }
    return out
}

private val SIN_TILDE = mapOf(
    'á' to 'a', 'à' to 'a', 'ä' to 'a', 'â' to 'a', 'ã' to 'a', 'é' to 'e', 'è' to 'e', 'ë' to 'e', 'ê' to 'e',
    'í' to 'i', 'ì' to 'i', 'ï' to 'i', 'î' to 'i', 'ó' to 'o', 'ò' to 'o', 'ö' to 'o', 'ô' to 'o', 'õ' to 'o',
    'ú' to 'u', 'ù' to 'u', 'ü' to 'u', 'û' to 'u', 'ñ' to 'n', 'ç' to 'c',
)

/** En minúsculas y sin tildes (la ñ queda como n), como al normalizar en NFD y quitar las marcas. */
fun sinTildes(texto: String): String = buildString(texto.length) { for (c in texto.lowercase()) append(SIN_TILDE[c] ?: c) }
