package fr.auborddulit.fridgedoor.data

import android.content.Context
import android.util.Log
import org.json.JSONObject

/** Réglages de chaque widget, en JSON dans les préférences de l'app (une entrée par widget). */
object ConfigStore {
    private const val FILE = "widgets"

    private fun prefs(context: Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    private fun key(widgetId: Int) = "widget_$widgetId"

    /** null : widget jamais configuré. */
    fun load(context: Context, widgetId: Int): WidgetConfig? {
        val text = prefs(context).getString(key(widgetId), null) ?: return null
        return try {
            WidgetConfig.fromJson(JSONObject(text))
        } catch (e: Exception) {
            Log.w("FridgeDoor", "Réglages illisibles pour le widget $widgetId", e)
            null
        }
    }

    fun save(context: Context, widgetId: Int, config: WidgetConfig) {
        prefs(context).edit().putString(key(widgetId), config.toJson().toString()).apply()
    }

    fun delete(context: Context, widgetIds: IntArray) {
        val e = prefs(context).edit()
        widgetIds.forEach { e.remove(key(it)) }
        e.apply()
    }
}
