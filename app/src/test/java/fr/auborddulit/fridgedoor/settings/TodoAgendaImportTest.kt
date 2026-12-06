package fr.auborddulit.fridgedoor.settings

import fr.auborddulit.fridgedoor.data.WidgetConfig
import fr.auborddulit.fridgedoor.format.DatePattern
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** Sauvegarde Todo Agenda réelle, anonymisée (noms d'agendas et comptes remplacés). */
class TodoAgendaImportTest {
    private val backup = File("src/test/resources/todoagenda-backup.json").readText()

    // Sur ce téléphone, les identifiants ont changé : il faut retrouver les agendas par leur nom.
    private val calendars = listOf(
        SourceRef(11, "Anniversaires", "compte@exemple.org"),
        SourceRef(12, "Maison", "compte@exemple.org"),
        SourceRef(3, "Travail", "travail@exemple.org"),
        SourceRef(14, "Jours fériés", null),
    )
    private val taskLists = listOf(SourceRef(1, "Travail", "travail@exemple.org"), SourceRef(2, "Courses", null))

    @Test
    fun importsSourcesByIdThenByName() {
        val r = TodoAgendaImport.import(backup, WidgetConfig(), calendars, taskLists)
        assertEquals(setOf(11L, 12L, 3L), r.config.calendars)
        assertEquals(setOf(1L), r.config.taskLists)
        assertEquals(listOf("Vacances (compte@exemple.org)"), r.missing)
    }

    @Test
    fun importsDisplayOptions() {
        val c = TodoAgendaImport.import(backup, WidgetConfig(language = "fr"), calendars, taskLists).config
        assertEquals(90, c.days)
        assertEquals(10, c.refreshMinutes)
        assertEquals(80, c.textScale)
        assertTrue(c.showHeaders)
        assertEquals(DatePattern.DEFAULT, c.headerPattern)
        assertTrue(c.headerUppercase)
        assertTrue(c.headerLine)
        assertTrue(c.showEndTime)
        assertTrue(c.showLocation)
        assertTrue(c.showTimeUntil)
        assertFalse(c.multilineTitle)
        assertTrue(c.endOfList)
        assertTrue(c.hideEnded)
        assertTrue(c.undatedTasks)
        assertEquals(0, c.backgroundColor)
        assertEquals(-1, c.textColor)
        assertEquals(-3355444, c.headerColor)
        assertEquals(-268435456, c.ongoingColor)
        // Ce que Todo Agenda ne connaît pas reste tel quel.
        assertEquals("fr", c.language)
    }

    @Test
    fun customHeaderPatternIsKept() {
        val json = """{"settings":{"eventRange":7,"dayHeaderDateFormat":"custom-01:EEE d MMM","activeSources":[]}}"""
        val c = TodoAgendaImport.import(json, WidgetConfig(), calendars, taskLists).config
        assertEquals("EEE d MMM", c.headerPattern)
        assertFalse(c.headerUppercase)
        assertEquals(7, c.days)
        assertTrue(c.calendars.isEmpty())
    }

    @Test
    fun rejectsOtherFiles() {
        assertThrows(TodoAgendaImport.NotTodoAgenda::class.java) {
            TodoAgendaImport.import("{}", WidgetConfig(), calendars, taskLists)
        }
        assertThrows(TodoAgendaImport.NotTodoAgenda::class.java) {
            TodoAgendaImport.import("pas du json", WidgetConfig(), calendars, taskLists)
        }
    }
}
