package fr.auborddulit.fridgedoor

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import fr.auborddulit.fridgedoor.core.dpi
import fr.auborddulit.fridgedoor.settings.ConfigActivity
import fr.auborddulit.fridgedoor.widget.Updater

/** Écran de l'app : comment ajouter le widget, et les réglages de chaque widget déjà posé. */
class MainActivity : Activity() {

    override fun onResume() {
        super.onResume()
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dpi(20f), dpi(16f), dpi(20f), dpi(32f))
        }
        setContentView(ScrollView(this).apply {
            fitsSystemWindows = true
            addView(col)
        })
        col.addView(TextView(this).apply {
            setText(R.string.app_name)
            textSize = 24f
        })
        col.addView(TextView(this).apply {
            setText(R.string.main_help)
            textSize = 15f
            setPadding(0, dpi(12f), 0, dpi(12f))
        })
        val ids = Updater.allIds(this)
        if (ids.isEmpty()) {
            col.addView(TextView(this).apply {
                setText(R.string.main_no_widget)
                textSize = 14f
                alpha = 0.75f
            })
        }
        ids.forEachIndexed { i, id ->
            col.addView(
                Button(this).apply {
                    text = getString(R.string.main_configure, i + 1)
                    isAllCaps = false
                    setOnClickListener {
                        startActivity(
                            Intent(this@MainActivity, ConfigActivity::class.java)
                                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id),
                        )
                    }
                },
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
            )
        }
    }
}
