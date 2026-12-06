package fr.auborddulit.fridgedoor.widget

import android.app.Activity
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.CalendarContract
import android.widget.Toast
import fr.auborddulit.fridgedoor.R

/**
 * Relais invisible : le widget ne peut pas ouvrir directement l'agenda ou Tasks.org
 * (Android 14+ refuse les liens modifiables sans destinataire). Il ouvre cette activité,
 * qui ouvre à son tour l'événement, la tâche ou le jour touché, puis se ferme.
 */
class OpenActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val data = intent.data
        if (data != null) {
            val view = Intent(Intent.ACTION_VIEW, data).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            for (key in listOf(CalendarContract.EXTRA_EVENT_BEGIN_TIME, CalendarContract.EXTRA_EVENT_END_TIME)) {
                if (intent.hasExtra(key)) view.putExtra(key, intent.getLongExtra(key, 0L))
            }
            if (intent.hasExtra(CalendarContract.EXTRA_EVENT_ALL_DAY)) {
                view.putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, intent.getBooleanExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, false))
            }
            try {
                startActivity(view)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, R.string.no_app_to_open, Toast.LENGTH_SHORT).show()
            } catch (e: SecurityException) {
                Toast.makeText(this, R.string.no_app_to_open, Toast.LENGTH_SHORT).show()
            }
        }
        finish()
    }

    companion object {
        /** Modèle commun à toutes les lignes ; chaque ligne y ajoute son adresse ([fillIn]). */
        fun template(context: Context, widgetId: Int): PendingIntent = PendingIntent.getActivity(
            context,
            widgetId,
            Intent(context, OpenActivity::class.java),
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        fun fillIn(uri: Uri): Intent = Intent().setData(uri)
    }
}
