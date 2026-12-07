package com.darlan.chinesewithori.datos

/**
 * Puntos de gramática que el lector reconoce en los textos (por las palabras que los marcan) para resaltarlos y explicarlos.
 * Las explicaciones son propias, en español y pensadas para hispanohablantes. Cada marca va en simplificado y tradicional.
 */
data class PuntoGramatica(val id: String, val nombre: String, val marcas: Set<String>, val explicacion: String)

object Gramatica {
    val puntos = listOf(
        PuntoGramatica("shi", "是 · ser", setOf("是"),
            "Une dos sustantivos: 我是学生 «soy estudiante». Ojo: con adjetivos no se usa 是 (no se dice 我是高)."),
        PuntoGramatica("hen", "很 + adjetivo", setOf("很"),
            "Los adjetivos funcionan como verbos y no llevan 是. Se unen con 很, que casi no significa «muy»: 我很好 «estoy bien»."),
        PuntoGramatica("ma", "吗 · preguntas de sí o no", setOf("吗", "嗎"),
            "Al final de una afirmación la convierte en pregunta: 你是老师 se vuelve 你是老师吗? El orden de las palabras no cambia."),
        PuntoGramatica("ne", "呢 · ¿y tú?", setOf("呢"),
            "Devuelve la pregunta sobre otra persona o cosa: 我很好，你呢? «¿y tú?». También suaviza una pregunta."),
        PuntoGramatica("ba", "吧 · sugerencia o suposición", setOf("吧"),
            "Al final de la frase propone algo (我们走吧 «vámonos») o pide confirmación (你是学生吧? «eres estudiante, ¿no?»)."),
        PuntoGramatica("de", "的 · posesión y descripción", setOf("的"),
            "Une lo que describe con lo descrito, como «de» al revés: 我的书 «mi libro», 老师的朋友 «el amigo del profesor»."),
        PuntoGramatica("le", "了 · acción terminada o cambio", setOf("了"),
            "Tras el verbo marca que la acción ya ocurrió (我买了书). Al final de la frase indica un cambio: 下雨了 «ya está lloviendo»."),
        PuntoGramatica("guo", "过 · experiencia", setOf("过", "過"),
            "Tras el verbo cuenta que algo se ha hecho alguna vez: 我去过北京 «he estado en Pekín». Se niega con 没: 没去过."),
        PuntoGramatica("zai", "在 · lugar o acción en curso", setOf("在"),
            "Antes de un lugar significa «estar en» (我在家). Antes de un verbo, «estar haciendo»: 我在看书 «estoy leyendo»."),
        PuntoGramatica("bu", "不 · negación", setOf("不"),
            "Niega el presente, el futuro y los hábitos: 我不去. Delante de cuarto tono se pronuncia bú: 不是 búshì."),
        PuntoGramatica("mei", "没 · no haber hecho, no tener", setOf("没", "沒", "没有", "沒有"),
            "Niega el pasado (我没去 «no fui») y el verbo 有 (我没有钱 «no tengo dinero»). 有 nunca se niega con 不."),
        PuntoGramatica("ye", "也 · también", setOf("也"),
            "Va siempre antes del verbo, nunca al final de la frase: 我也是学生 «yo también soy estudiante»."),
        PuntoGramatica("dou", "都 · todos, ambos", setOf("都"),
            "Va antes del verbo y abarca lo que se dijo antes: 我们都很忙 «todos estamos ocupados». Con 每 es casi obligatorio."),
        PuntoGramatica("you", "有 · tener y haber", setOf("有"),
            "Sirve para «tener» (我有一个哥哥) y para «hay» (房间里有一张床). Se niega solo con 没."),
        PuntoGramatica("xiang", "想 · querer hacer", setOf("想"),
            "Antes de un verbo expresa un deseo: 我想喝茶 «quiero tomar té». Solo, también es «pensar en» o «extrañar»."),
        PuntoGramatica("yao", "要 · querer, ir a, tener que", setOf("要"),
            "Más firme que 想: 我要咖啡 «quiero un café». Antes de un verbo puede ser «voy a» o «tengo que»."),
        PuntoGramatica("hui", "会 · saber hacer", setOf("会", "會"),
            "Saber hacer algo que se aprendió: 我会说汉语 «sé hablar chino». También anuncia algo probable: 明天会下雨."),
        PuntoGramatica("neng", "能 · poder (capacidad o circunstancia)", setOf("能"),
            "Poder porque las condiciones lo permiten: 我今天不能来 «hoy no puedo venir»."),
        PuntoGramatica("keyi", "可以 · poder (permiso)", setOf("可以"),
            "Pedir o dar permiso: 我可以进来吗? «¿puedo pasar?»."),
        PuntoGramatica("he", "和 · y (entre sustantivos)", setOf("和"),
            "Une personas o cosas (我和你), pero no dos frases: para «y luego» se usa otra estructura."),
        PuntoGramatica("hai", "还 · todavía, además, o", setOf("还", "還", "还是", "還是"),
            "还 es «todavía» o «además». 还是 en una pregunta es «o»: 你喝茶还是咖啡? «¿tomas té o café?»."),
        PuntoGramatica("ge", "Clasificadores · 一个人", setOf("个", "個", "本", "张", "張", "件", "辆", "輛", "隻", "杯", "位"),
            "Entre un número (o 这, 那) y el sustantivo va un clasificador: 一个人, 三本书, 这张桌子. 个 es el más general."),
        PuntoGramatica("cong", "从…到… · desde… hasta…", setOf("从", "從"),
            "Marca el punto de partida en el espacio o el tiempo: 从八点到十点 «de ocho a diez»."),
        PuntoGramatica("gei", "给 · dar, para alguien", setOf("给", "給"),
            "Como verbo es «dar» (给我一本书). Antes de una persona y un verbo es «a» o «para»: 给妈妈打电话 «llamar a mamá»."),
        PuntoGramatica("tai", "太…了 · demasiado, ¡qué…!", setOf("太"),
            "太 + adjetivo + 了 exagera: 太好了! «¡qué bien!», 太贵了 «demasiado caro»."),
        PuntoGramatica("yinwei", "因为…所以… · porque… por eso…", setOf("因为", "因為", "所以"),
            "Se usan juntos en la misma frase, cosa rara en español: 因为下雨，所以我不去 «como llueve, no voy»."),
        PuntoGramatica("mei3", "每 · cada", setOf("每"),
            "Suele ir con 都 antes del verbo: 我每天都跑步 «corro todos los días»."),
        PuntoGramatica("gen", "跟 · con", setOf("跟"),
            "Con quién se hace algo, antes del verbo: 我跟朋友去 «voy con un amigo»."),
        PuntoGramatica("zenme", "怎么 · cómo, por qué", setOf("怎么", "怎麼"),
            "Antes de un verbo pregunta la manera: 怎么走? «¿cómo se va?». Con sorpresa es «¿cómo es que…?»."),
        PuntoGramatica("de2", "得 · cómo se hace algo", setOf("得"),
            "Tras el verbo introduce cómo se hace: 他跑得很快 «corre muy rápido»."),
    )

    private val porMarca: Map<String, PuntoGramatica> = puntos.flatMap { p -> p.marcas.map { it to p } }.toMap()

    /** Punto de gramática que marca esta palabra (o null). */
    fun de(token: Token): PuntoGramatica? = if (token.esPalabra) porMarca[token.t] else null

    /** Puntos que aparecen en una lectura, en el orden en que salen por primera vez. */
    fun en(lectura: Lectura): List<PuntoGramatica> =
        lectura.frases.flatMap { f -> f.tokens.mapNotNull { de(it) } }.distinct()

    /** Primera frase de la lectura donde aparece el punto (para mostrarla de ejemplo). */
    fun ejemplo(lectura: Lectura, punto: PuntoGramatica): Frase? =
        lectura.frases.firstOrNull { f -> f.tokens.any { de(it) == punto } }
}
