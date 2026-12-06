package fr.auborddulit.fridgedoor.settings

import android.app.AlertDialog
import android.content.Context
import android.widget.GridLayout
import android.widget.ImageView
import fr.auborddulit.fridgedoor.R
import fr.auborddulit.fridgedoor.core.dpi
import fr.auborddulit.fridgedoor.widget.Symbols

/** Choix d'un symbole en trait fin (ou aucun) ; [tint] : couleur du texte de l'écran. */
object SymbolPickerDialog {

    fun show(context: Context, title: String, tint: Int, onPicked: (String?) -> Unit) {
        val size = context.dpi(48f)
        val pad = context.dpi(10f)
        val grid = GridLayout(context).apply {
            columnCount = 6
            setPadding(context.dpi(16f), context.dpi(8f), context.dpi(16f), 0)
        }
        var dialog: AlertDialog? = null
        val choices = listOf<Pair<String?, Int>>(null to R.drawable.sym_none) + Symbols.ALL
        for ((name, res) in choices) {
            grid.addView(
                ImageView(context).apply {
                    setImageResource(res)
                    setColorFilter(tint)
                    setPadding(pad, pad, pad, pad)
                    contentDescription = name ?: context.getString(R.string.symbol_none)
                    isClickable = true
                    val attrs = context.obtainStyledAttributes(intArrayOf(android.R.attr.selectableItemBackgroundBorderless))
                    background = attrs.getDrawable(0)
                    attrs.recycle()
                    setOnClickListener {
                        onPicked(name)
                        dialog?.dismiss()
                    }
                },
                GridLayout.LayoutParams().apply {
                    width = size
                    height = size
                },
            )
        }
        dialog = AlertDialog.Builder(context)
            .setTitle(title)
            .setView(grid)
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }
}
