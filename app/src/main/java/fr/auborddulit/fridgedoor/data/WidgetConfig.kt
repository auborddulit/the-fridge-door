package fr.auborddulit.fridgedoor.data

import fr.auborddulit.fridgedoor.agenda.AgendaOptions
import fr.auborddulit.fridgedoor.format.CharSymbols
import fr.auborddulit.fridgedoor.format.DatePattern
import org.json.JSONArray
import org.json.JSONObject

/**
 * Réglages d'un widget. Les valeurs par défaut reprennent ta configuration de Todo Agenda :
 * fond transparent, texte blanc à 80 %, en-têtes « SATURDAY, FEBRUARY 6, 2027 », 90 jours.
 */
data class WidgetConfig(
    // ------------------------------------------------------------------ sources
    val calendars: Set<Long> = emptySet(),
    val taskLists: Set<Long> = emptySet(),
    val days: Int = 90,
    val refreshMinutes: Int = 10,
    // ------------------------------------------------------------------ dates en en-tête
    val showHeaders: Boolean = true,
    val headerPattern: String = DatePattern.DEFAULT,
    val headerUppercase: Boolean = true,
    val headerLine: Boolean = true,
    /** Langue du widget (dates, « Today », « in 2 days »…) : "en", "fr"… ; "" = celle du téléphone. */
    val language: String = "en",
    // ------------------------------------------------------------------ éléments
    val showEndTime: Boolean = true,
    val showLocation: Boolean = true,
    val showTimeUntil: Boolean = true,
    val multilineTitle: Boolean = false,
    val endOfList: Boolean = true,
    val hideEnded: Boolean = true,
    val undatedTasks: Boolean = true,
    // ------------------------------------------------------------------ apparence
    /** Taille du texte, en % de la taille normale. */
    val textScale: Int = 80,
    val textColor: Int = 0xFFFFFFFF.toInt(),
    val headerColor: Int = 0xFFCCCCCC.toInt(),
    val backgroundColor: Int = 0x00000000,
    val ongoingColor: Int = 0xF0000000.toInt(),
    // ------------------------------------------------------------------ couleur de l'agenda, symboles
    /** Marque de la couleur de l'agenda : [MARK_BAR], [MARK_DOT] ou [MARK_SYMBOL]. */
    val colorMark: String = MARK_BAR,
    /** Épaisseur de la barre, en dp. */
    val barWidth: Int = 5,
    /** Symbole par agenda ou liste (clé : Sources.calendar / Sources.taskList) → caractère (★, ♥, ☐…). */
    val symbols: Map<String, String> = emptyMap(),
    /** Symboles dans la couleur de leur agenda ou liste (sinon couleur du texte). Toujours vrai avec [MARK_SYMBOL]. */
    val symbolInSourceColor: Boolean = true,
) {
    /** Symbole d'une source, ou null. */
    fun symbolOf(source: String): String? = symbols[source]?.takeIf { it.isNotEmpty() }

    fun agendaOptions() = AgendaOptions(
        days = days,
        hideEnded = hideEnded,
        undatedTasks = undatedTasks,
        showHeaders = showHeaders,
        endOfList = endOfList,
    )

    fun toJson(): JSONObject = JSONObject()
        .put("version", 1)
        .put("calendars", JSONArray(calendars.sorted()))
        .put("taskLists", JSONArray(taskLists.sorted()))
        .put("days", days)
        .put("refreshMinutes", refreshMinutes)
        .put("showHeaders", showHeaders)
        .put("headerPattern", headerPattern)
        .put("headerUppercase", headerUppercase)
        .put("headerLine", headerLine)
        .put("language", language)
        .put("showEndTime", showEndTime)
        .put("showLocation", showLocation)
        .put("showTimeUntil", showTimeUntil)
        .put("multilineTitle", multilineTitle)
        .put("endOfList", endOfList)
        .put("hideEnded", hideEnded)
        .put("undatedTasks", undatedTasks)
        .put("textScale", textScale)
        .put("textColor", textColor)
        .put("headerColor", headerColor)
        .put("backgroundColor", backgroundColor)
        .put("ongoingColor", ongoingColor)
        .put("colorMark", colorMark)
        .put("barWidth", barWidth)
        .put("symbolInSourceColor", symbolInSourceColor)
        .put("symbols", JSONObject().apply { symbols.toSortedMap().forEach { (k, v) -> put(k, v) } })

    companion object {
        const val MARK_BAR = "bar"
        const val MARK_DOT = "dot"
        const val MARK_SYMBOL = "symbol"
        private val MARKS = setOf(MARK_BAR, MARK_DOT, MARK_SYMBOL)

        /** Lecture tolérante : une valeur absente ou abîmée garde sa valeur par défaut. */
        fun fromJson(o: JSONObject): WidgetConfig {
            val d = WidgetConfig()
            fun ids(key: String, def: Set<Long>): Set<Long> {
                val a = o.optJSONArray(key) ?: return def
                return (0 until a.length()).mapNotNull { a.optLong(it, -1).takeIf { id -> id >= 0 } }.toSet()
            }
            return WidgetConfig(
                calendars = ids("calendars", d.calendars),
                taskLists = ids("taskLists", d.taskLists),
                days = o.optInt("days", d.days).coerceIn(1, 3650),
                refreshMinutes = o.optInt("refreshMinutes", d.refreshMinutes).coerceIn(1, 1440),
                showHeaders = o.optBoolean("showHeaders", d.showHeaders),
                headerPattern = o.optString("headerPattern", d.headerPattern).ifBlank { d.headerPattern },
                headerUppercase = o.optBoolean("headerUppercase", d.headerUppercase),
                headerLine = o.optBoolean("headerLine", d.headerLine),
                language = o.optString("language", d.language),
                showEndTime = o.optBoolean("showEndTime", d.showEndTime),
                showLocation = o.optBoolean("showLocation", d.showLocation),
                showTimeUntil = o.optBoolean("showTimeUntil", d.showTimeUntil),
                multilineTitle = o.optBoolean("multilineTitle", d.multilineTitle),
                endOfList = o.optBoolean("endOfList", d.endOfList),
                hideEnded = o.optBoolean("hideEnded", d.hideEnded),
                undatedTasks = o.optBoolean("undatedTasks", d.undatedTasks),
                textScale = o.optInt("textScale", d.textScale).coerceIn(30, 300),
                textColor = o.optInt("textColor", d.textColor),
                headerColor = o.optInt("headerColor", d.headerColor),
                backgroundColor = o.optInt("backgroundColor", d.backgroundColor),
                ongoingColor = o.optInt("ongoingColor", d.ongoingColor),
                colorMark = o.optString("colorMark", d.colorMark).takeIf { it in MARKS } ?: d.colorMark,
                barWidth = o.optInt("barWidth", d.barWidth).coerceIn(1, 16),
                symbolInSourceColor = o.optBoolean("symbolInSourceColor", d.symbolInSourceColor),
                symbols = o.optJSONObject("symbols")?.let { m ->
                    m.keys().asSequence()
                        .mapNotNull { k -> CharSymbols.migrate(m.optString(k))?.let { k to it } }
                        .toMap()
                } ?: d.symbols,
            )
        }
    }
}
