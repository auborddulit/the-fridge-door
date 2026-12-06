package fr.auborddulit.fridgedoor.settings

import fr.auborddulit.fridgedoor.data.WidgetConfig
import fr.auborddulit.fridgedoor.format.DatePattern
import org.json.JSONException
import org.json.JSONObject

/** Un agenda ou une liste de tâches présent sur le téléphone. */
data class SourceRef(val id: Long, val title: String, val account: String?)

/**
 * Import d'une sauvegarde de réglages de Todo Agenda (fichier .json de « Sauvegarder les réglages »).
 * Seuls les réglages qui existent dans The Fridge Door sont repris ; les agendas et les listes
 * sont retrouvés sur le téléphone par leur identifiant, sinon par leur nom et leur compte.
 */
object TodoAgendaImport {
    private const val CALENDAR = 1
    private const val TASKS_ORG = 4

    class Result(val config: WidgetConfig, val missing: List<String>)

    class NotTodoAgenda : IllegalArgumentException("not a Todo Agenda backup")

    fun import(json: String, base: WidgetConfig, calendars: List<SourceRef>, taskLists: List<SourceRef>): Result {
        val s = try {
            JSONObject(json).getJSONObject("settings")
        } catch (e: JSONException) {
            throw NotTodoAgenda()
        }
        if (!s.has("activeSources") && !s.has("eventRange")) throw NotTodoAgenda()

        val missing = ArrayList<String>()
        val cal = LinkedHashSet<Long>()
        val lists = LinkedHashSet<Long>()
        val sources = s.optJSONArray("activeSources")
        if (sources != null) {
            for (i in 0 until sources.length()) {
                val src = sources.optJSONObject(i) ?: continue
                val wanted = SourceRef(src.optLong("id", -1), src.optString("title"), src.optString("summary").ifEmpty { null })
                when (src.optInt("providerType")) {
                    CALENDAR -> match(wanted, calendars)?.let { cal += it } ?: missing.add(label(wanted))
                    TASKS_ORG -> match(wanted, taskLists)?.let { lists += it } ?: missing.add(label(wanted))
                    else -> missing.add(label(wanted))
                }
            }
        }

        val headerFormat = s.optString("dayHeaderDateFormat", "defaultWeekday:")
        val showHeaders = s.optBoolean("showDayHeaders", true) && !headerFormat.startsWith("hidden:")
        val custom = headerFormat.substringAfter("custom-01:", "").takeIf { headerFormat.startsWith("custom-01:") && it.isNotBlank() }

        val config = base.copy(
            calendars = if (sources != null) cal else base.calendars,
            taskLists = if (sources != null) lists else base.taskLists,
            days = s.optInt("eventRange", base.days).let { if (it <= 0) 1 else it }.coerceAtMost(3650),
            refreshMinutes = s.optInt("refreshPeriodMinutes", base.refreshMinutes).coerceIn(1, 1440),
            showHeaders = showHeaders,
            headerPattern = custom ?: DatePattern.DEFAULT,
            headerUppercase = custom == null,
            headerLine = s.optBoolean("horizontalLineBelowDayHeader", base.headerLine),
            showEndTime = s.optBoolean("showEndTime", base.showEndTime),
            showLocation = s.optBoolean("showLocation", base.showLocation),
            showTimeUntil = s.optBoolean("showTimeUntilTag", base.showTimeUntil),
            multilineTitle = s.optBoolean("multiline_title", base.multilineTitle),
            endOfList = s.optString("lastEntryAppearance", "with_message") == "with_message",
            hideEnded = s.optString("eventsEnded", "NONE") == "NONE",
            undatedTasks = s.optString("taskWithoutDates", "end_of_today") != "hidden",
            textScale = ((s.optString("textSizeScale", "").toDoubleOrNull() ?: (base.textScale / 100.0)) * 100).toInt().coerceIn(30, 300),
            textColor = s.optInt("eventTextColorFuture", base.textColor),
            headerColor = s.optInt("dayHeaderTextColorFuture", base.headerColor),
            backgroundColor = s.optInt("backgroundColor", base.backgroundColor),
            ongoingColor = s.optInt("ongoingEventsBackgroundColor", base.ongoingColor),
        )
        return Result(config, missing)
    }

    /** Même identifiant et même nom ; sinon même nom et même compte ; sinon même nom s'il est unique. */
    private fun match(wanted: SourceRef, available: List<SourceRef>): Long? {
        available.firstOrNull { it.id == wanted.id && it.title == wanted.title }?.let { return it.id }
        available.firstOrNull { it.title == wanted.title && it.account == wanted.account }?.let { return it.id }
        return available.filter { it.title == wanted.title }.singleOrNull()?.id
    }

    private fun label(s: SourceRef) = if (s.account.isNullOrEmpty()) s.title else "${s.title} (${s.account})"
}
