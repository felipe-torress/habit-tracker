package com.example.habittracker.ui.language

import android.content.Context
import android.content.res.Configuration
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

// C-30: every text of the app equals the App texts tables of the spec, in both languages.
// The tables below are copied from the spec. Suggestions are compared by position.
class AppTextsTest {
    private data class ExpectedText(val key: String, val english: String, val portuguese: String)

    private data class ExpectedArray(val key: String, val english: List<String>, val portuguese: List<String>)

    @Test
    fun englishTextsEqualTheSpec() {
        val context = contextIn(Locale.ENGLISH)
        TEXTS.forEach { expected ->
            assertEquals(expected.key, expected.english, context.textOf(expected.key))
        }
    }

    @Test
    fun portugueseTextsEqualTheSpec() {
        val context = contextIn(Locale("pt", "BR"))
        TEXTS.forEach { expected ->
            assertEquals(expected.key, expected.portuguese, context.textOf(expected.key))
        }
    }

    @Test
    fun englishSuggestionsEqualTheSpecByPosition() {
        val context = contextIn(Locale.ENGLISH)
        ARRAYS.forEach { expected ->
            assertEquals(expected.key, expected.english, context.arrayOf(expected.key))
        }
    }

    @Test
    fun portugueseSuggestionsEqualTheSpecByPosition() {
        val context = contextIn(Locale("pt", "BR"))
        ARRAYS.forEach { expected ->
            assertEquals(expected.key, expected.portuguese, context.arrayOf(expected.key))
        }
    }

    @Test
    fun habitCardTasksPluralsEqualTheSpec() {
        val english = contextIn(Locale.ENGLISH)
        assertEquals("1 task", english.resources.getQuantityString(pluralId(english, "habit_card_tasks"), 1, 1))
        assertEquals("2 tasks", english.resources.getQuantityString(pluralId(english, "habit_card_tasks"), 2, 2))
        val portuguese = contextIn(Locale("pt", "BR"))
        assertEquals("1 tarefa", portuguese.resources.getQuantityString(pluralId(portuguese, "habit_card_tasks"), 1, 1))
        assertEquals("2 tarefas", portuguese.resources.getQuantityString(pluralId(portuguese, "habit_card_tasks"), 2, 2))
    }

    private fun contextIn(locale: Locale): Context {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
        val configuration = Configuration(base.resources.configuration)
        configuration.setLocale(locale)
        return base.createConfigurationContext(configuration)
    }

    private fun Context.idOf(
        key: String,
        type: String,
    ): Int {
        val id = resources.getIdentifier(key, type, packageName)
        assertTrue("$key is missing", id != 0)
        return id
    }

    private fun Context.textOf(key: String): String = getString(idOf(key, "string"))

    private fun Context.arrayOf(key: String): List<String> = resources.getStringArray(idOf(key, "array")).toList()

    private fun pluralId(
        context: Context,
        name: String,
    ): Int = context.idOf(name, "plurals")

    private companion object {
        val TEXTS = listOf(
            ExpectedText("habits_add", "Add habit", "Adicionar hábito"),
            ExpectedText("habits_empty_title", "Start with one small habit", "Comece com um hábito pequeno"),
            ExpectedText(
                "habits_empty_description",
                "One simple action, such as a short walk. You can make it easier along the way.",
                "Uma ação simples, como uma caminhada curta. Você pode deixar mais fácil ao longo do caminho.",
            ),
            ExpectedText("habit_card_prep_label", "Night before", "Na véspera"),
            ExpectedText("habit_card_trigger_label", "After", "Depois de"),
            ExpectedText("days_every_day", "Every day", "Todos os dias"),
            ExpectedText("days_weekdays", "Weekdays", "Dias de semana"),
            ExpectedText("days_weekends", "Weekends", "Fins de semana"),
            ExpectedText("habit_form_title_new", "New habit", "Novo hábito"),
            ExpectedText("habit_form_title_edit", "Edit habit", "Editar hábito"),
            ExpectedText("habit_form_name_label", "Name", "Nome"),
            ExpectedText("habit_form_name_placeholder", "What do you want to do?", "O que você quer fazer?"),
            ExpectedText("habit_form_name_too_long", "Use up to %d characters.", "Use até %d caracteres."),
            ExpectedText("habit_form_goal_label", "Daily goal", "Meta do dia"),
            ExpectedText(
                "habit_form_goal_placeholder",
                "Optional, like 20 min in the park",
                "Opcional, como 20 min no parque",
            ),
            ExpectedText("habit_form_color_title", "Color", "Cor"),
            ExpectedText("habit_form_days_title", "Days", "Dias"),
            ExpectedText("habit_form_time_title", "Time", "Horário"),
            ExpectedText("habit_form_time_placeholder", "Choose a time", "Escolha um horário"),
            ExpectedText(
                "habit_form_missing",
                "Fill in the name and the time to continue.",
                "Preencha o nome e o horário para continuar.",
            ),
            ExpectedText("habit_form_continue", "Continue", "Continuar"),
            ExpectedText("habit_form_discard_title", "Discard changes?", "Descartar alterações?"),
            ExpectedText(
                "habit_form_discard_description",
                "What you changed here will not be saved.",
                "O que você mudou aqui não será salvo.",
            ),
            ExpectedText("habit_form_discard_confirm", "Discard", "Descartar"),
            ExpectedText("habit_form_discard_dismiss", "Keep editing", "Continuar editando"),
            ExpectedText("habit_easier_title", "Make it easier", "Deixe mais fácil"),
            ExpectedText(
                "habit_easier_prep_question",
                "What can you set up the night before?",
                "O que deixar pronto na véspera?",
            ),
            ExpectedText("habit_easier_trigger_question", "After which moment?", "Depois de qual momento?"),
            ExpectedText("habit_easier_hard_days_question", "What about hard days?", "E nos dias difíceis?"),
            ExpectedText(
                "habit_easier_hard_days_hint",
                "A 2-minute version keeps the habit alive.",
                "Uma versão de 2 minutos mantém o hábito vivo.",
            ),
            ExpectedText("habit_easier_write_own", "Write your own", "Escrever outro"),
            ExpectedText("habit_easier_tasks_title", "Tasks", "Tarefas"),
            ExpectedText(
                "habit_easier_tasks_hint",
                "Optional. Small steps, each with its own time.",
                "Opcional. Pequenos passos, cada um com seu horário.",
            ),
            ExpectedText("habit_easier_plan_title", "Your plan", "Seu plano"),
            ExpectedText("habit_easier_plan_prep", "Night before: %s", "Na véspera: %s"),
            ExpectedText("habit_easier_plan_trigger", "After: %s", "Depois de: %s"),
            ExpectedText("habit_easier_plan_time", "At: %s", "Horário: %s"),
            ExpectedText("habit_easier_plan_hard_days", "On hard days: %s", "Nos dias difíceis: %s"),
            ExpectedText("habit_easier_save", "Save habit", "Salvar hábito"),
            ExpectedText("habit_form_save_failed", "The habit was not saved.", "O hábito não foi salvo."),
            ExpectedText("habit_details_two_minute", "2-minute version", "Versão de 2 minutos"),
            ExpectedText("task_entry_screen_toolbar_title_add", "Add task", "Adicionar tarefa"),
            ExpectedText("task_entry_screen_toolbar_title_edit", "Edit task", "Editar tarefa"),
            ExpectedText(
                "task_form_same_days",
                "It happens on the same days as the habit.",
                "Acontece nos mesmos dias do hábito.",
            ),
            ExpectedText(
                "task_form_missing",
                "Fill in the name and the time to add it.",
                "Preencha o nome e o horário para adicionar.",
            ),
            ExpectedText("task_entry_screen_confirm_add_task_button_title_add", "Add task", "Adicionar tarefa"),
            ExpectedText("task_entry_screen_confirm_add_task_button_title_edit", "Save task", "Salvar tarefa"),
            ExpectedText("task_entry_screen_delete_task_button_title", "Delete task", "Excluir tarefa"),
            ExpectedText("task_delete_title", "Delete task?", "Excluir tarefa?"),
            ExpectedText(
                "task_entry_screen_delete_task_dialog_description",
                "This cannot be undone.",
                "Esta ação não pode ser desfeita.",
            ),
            ExpectedText(
                "habit_details_tasks_empty",
                "No tasks yet. If small steps help, add the first one.",
                "Nenhuma tarefa ainda. Se pequenos passos ajudarem, adicione a primeira.",
            ),
            ExpectedText("habit_details_screen_delete_button_title", "Delete habit", "Excluir hábito"),
            ExpectedText("habit_details_screen_delete_habit_dialog_title", "Delete habit?", "Excluir hábito?"),
            ExpectedText(
                "habit_details_screen_delete_habit_dialog_description",
                "Its tasks are deleted too. This cannot be undone.",
                "As tarefas dele também serão excluídas. Esta ação não pode ser desfeita.",
            ),
            ExpectedText(
                "habit_details_screen_load_habit_failed_dialog_title",
                "This habit could not be opened",
                "Não foi possível abrir o hábito",
            ),
            ExpectedText(
                "habit_details_screen_load_habit_failed_dialog_description",
                "Try again in a moment.",
                "Tente de novo daqui a pouco.",
            ),
            ExpectedText("app_name", "Todia", "Todia"),
            ExpectedText("home_tab_title", "Home", "Início"),
            ExpectedText("habits_tab_title", "Habits", "Hábitos"),
            ExpectedText("progress_tab_title", "Progress", "Progresso"),
            ExpectedText("profile_tab_title", "Profile", "Perfil"),
            ExpectedText("home_screen_toolbar_title", "Hello, %s", "Olá, %s"),
            ExpectedText("progress_screen_toolbar_title", "Your progress", "Seu progresso"),
            ExpectedText("progress_indicator_text", "%1\$s/%2\$s", "%1\$s/%2\$s"),
            ExpectedText("time_picker_dialog_title", "Choose a time", "Escolha um horário"),
            ExpectedText("dialog_generic_title", "Something went wrong", "Algo deu errado"),
            ExpectedText(
                "dialog_generic_description",
                "It was not possible to do this now.",
                "Não foi possível fazer isso agora.",
            ),
            ExpectedText(
                "dialog_generic_try_again_description",
                "It was not possible to do this now. Try again in a moment.",
                "Não foi possível fazer isso agora. Tente de novo daqui a pouco.",
            ),
            ExpectedText("dialog_delete_generic_title", "Delete?", "Excluir?"),
            ExpectedText("dialog_delete_generic_description", "This cannot be undone.", "Esta ação não pode ser desfeita."),
            ExpectedText("dialog_text_cancel", "Cancel", "Cancelar"),
            ExpectedText("dialog_text_ok", "OK", "OK"),
            ExpectedText("dialog_text_save", "Save", "Salvar"),
            ExpectedText("dialog_text_try_again", "Try again", "Tentar de novo"),
            ExpectedText("dialog_text_delete", "Delete", "Excluir"),
            ExpectedText("a11y_back", "Back", "Voltar"),
            ExpectedText("a11y_close", "Close", "Fechar"),
            ExpectedText("a11y_color_blue", "Blue", "Azul"),
            ExpectedText("a11y_color_green", "Green", "Verde"),
            ExpectedText("a11y_color_purple", "Purple", "Roxo"),
            ExpectedText("a11y_use_answer", "Use this answer", "Usar esta resposta"),
            ExpectedText("a11y_edit_item", "Edit %s", "Editar %s"),
            ExpectedText("a11y_counter", "%1\$d of %2\$d characters", "%1\$d de %2\$d caracteres"),
            ExpectedText("a11y_time_typing", "Type the time", "Digitar o horário"),
            ExpectedText("a11y_time_clock", "Choose on the clock", "Escolher no relógio"),
        )

        val ARRAYS = listOf(
            ExpectedArray(
                "suggestions_walking_night_before",
                listOf("Shoes and clothes by the door", "Charge headphones"),
                listOf("Tênis e roupa perto da porta", "Carregar o fone"),
            ),
            ExpectedArray(
                "suggestions_walking_two_minute",
                listOf("Walk to the corner", "Just put on shoes"),
                listOf("Caminhar até a esquina", "Só calçar o tênis"),
            ),
            ExpectedArray(
                "suggestions_meditating_night_before",
                listOf("Leave the cushion out", "Choose the audio"),
                listOf("Deixar a almofada à vista", "Escolher o áudio"),
            ),
            ExpectedArray(
                "suggestions_meditating_two_minute",
                listOf("Take three deep breaths", "Sit for one minute"),
                listOf("Respirar fundo três vezes", "Sentar por um minuto"),
            ),
            ExpectedArray(
                "suggestions_water_night_before",
                listOf("Fill the bottle", "Leave a glass on the table"),
                listOf("Encher a garrafa", "Deixar um copo na mesa"),
            ),
            ExpectedArray(
                "suggestions_water_two_minute",
                listOf("Drink one glass", "Take one sip"),
                listOf("Beber um copo", "Tomar um gole"),
            ),
            ExpectedArray(
                "suggestions_reading_night_before",
                listOf("Book on the pillow", "Charge the e-reader"),
                listOf("Livro no travesseiro", "Carregar o leitor digital"),
            ),
            ExpectedArray(
                "suggestions_reading_two_minute",
                listOf("Read one page", "Open the book"),
                listOf("Ler uma página", "Abrir o livro"),
            ),
            ExpectedArray(
                "suggestions_anything_else_night_before",
                listOf("Leave what you need in sight", "Choose the place"),
                listOf("Deixar à vista o que vai usar", "Escolher o lugar"),
            ),
            ExpectedArray(
                "suggestions_anything_else_two_minute",
                listOf("Do it for two minutes", "Do only the first step"),
                listOf("Fazer por dois minutos", "Fazer só o primeiro passo"),
            ),
            ExpectedArray(
                "suggestions_trigger",
                listOf("Brush my teeth", "Have coffee", "Wake up"),
                listOf("Escovar os dentes", "Tomar café", "Acordar"),
            ),
        )
    }
}
