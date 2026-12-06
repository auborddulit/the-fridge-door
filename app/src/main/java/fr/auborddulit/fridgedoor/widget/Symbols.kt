package fr.auborddulit.fridgedoor.widget

import androidx.annotation.DrawableRes
import fr.auborddulit.fridgedoor.R

/** Symboles en trait fin (res/drawable/sym_*.xml), choisis par agenda ou par liste de tâches. */
object Symbols {
    val ALL: List<Pair<String, Int>> = listOf(
        "cake" to R.drawable.sym_cake,
        "gift" to R.drawable.sym_gift,
        "beer" to R.drawable.sym_beer,
        "work" to R.drawable.sym_work,
        "home" to R.drawable.sym_home,
        "heart" to R.drawable.sym_heart,
        "star" to R.drawable.sym_star,
        "people" to R.drawable.sym_people,
        "phone" to R.drawable.sym_phone,
        "calendar" to R.drawable.sym_calendar,
        "bell" to R.drawable.sym_bell,
        "travel" to R.drawable.sym_travel,
        "car" to R.drawable.sym_car,
        "sport" to R.drawable.sym_sport,
        "food" to R.drawable.sym_food,
        "health" to R.drawable.sym_health,
        "book" to R.drawable.sym_book,
        "music" to R.drawable.sym_music,
        "task" to R.drawable.sym_task,
        "check" to R.drawable.sym_check,
        "pin" to R.drawable.sym_pin,
        "leaf" to R.drawable.sym_leaf,
    )

    private val byName = ALL.toMap()

    @DrawableRes
    fun drawable(name: String?): Int? = name?.let { byName[it] }
}
