package com.example.gymtracker.ui

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gymtracker.data.GymRepository
import com.example.gymtracker.ui.calendar.CalendarScreen
import com.example.gymtracker.ui.calendar.CalendarViewModel
import com.example.gymtracker.ui.components.GymBottomBar
import com.example.gymtracker.ui.components.Tab
import com.example.gymtracker.ui.day.DayScreen
import com.example.gymtracker.ui.day.DayViewModel
import com.example.gymtracker.ui.history.HistoryScreen
import com.example.gymtracker.ui.history.HistoryViewModel
import com.example.gymtracker.ui.progress.ProgressScreen
import com.example.gymtracker.ui.progress.ProgressViewModel
import com.example.gymtracker.ui.templates.TemplateEditorScreen
import com.example.gymtracker.ui.templates.TemplateEditorViewModel
import com.example.gymtracker.ui.templates.TemplatesScreen
import com.example.gymtracker.ui.templates.TemplatesViewModel
import com.example.gymtracker.ui.theme.Gym
import java.time.LocalDate

/** Rutas de navegación. -1 significa "hoy" / "ninguna". */
private object Routes {
    const val DAY = "day?date={date}&apply={apply}"
    const val CALENDAR = "calendar?date={date}"
    const val TEMPLATES = "templates"
    const val TEMPLATE = "template/{id}?focus={focus}"
    const val PROGRESS = "progress"
    const val HISTORY = "history?name={name}"

    fun day(date: LocalDate = LocalDate.now(), apply: Long? = null) =
        "day?date=${date.toEpochDay()}" + (apply?.let { "&apply=$it" } ?: "")

    fun calendar(date: LocalDate = LocalDate.now()) = "calendar?date=${date.toEpochDay()}"
    fun template(id: Long, focusName: Boolean = false) = "template/$id?focus=$focusName"
    fun history(exerciseName: String) = "history?name=${Uri.encode(exerciseName)}"
}

/** El calendario es la pantalla de inicio: ir a él limpia el historial y "atrás" sale de la app. */
private fun NavHostController.goToCalendar(date: LocalDate = LocalDate.now()) {
    navigate(Routes.calendar(date)) {
        popUpTo(graph.id) { inclusive = true }
    }
}

/** Hoy, Plantillas y Progreso se abren encima del calendario: "atrás" vuelve a él. */
private fun NavHostController.goToTab(route: String) {
    navigate(route) {
        popUpTo(Routes.CALENDAR)
    }
}

private fun epochArg(value: Long): LocalDate = if (value == -1L) LocalDate.now() else LocalDate.ofEpochDay(value)

@Composable
fun GymApp(repo: GymRepository) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val tab = when {
        route == null || route.startsWith("calendar") -> Tab.CALENDAR
        route.startsWith("day") -> Tab.TODAY
        route == Routes.TEMPLATES -> Tab.TEMPLATES
        route == Routes.PROGRESS -> Tab.PROGRESS
        else -> null // el editor de plantillas y el historial van a pantalla completa
    }
    val openHistory: (String) -> Unit = { nav.navigate(Routes.history(it)) }

    Scaffold(
        containerColor = Gym.Background,
        contentColor = Gym.Text,
        bottomBar = {
            if (tab != null) {
                GymBottomBar(tab) { selected ->
                    when (selected) {
                        Tab.CALENDAR -> nav.goToCalendar()
                        Tab.TODAY -> nav.goToTab(Routes.day())
                        Tab.TEMPLATES -> nav.goToTab(Routes.TEMPLATES)
                        Tab.PROGRESS -> nav.goToTab(Routes.PROGRESS)
                    }
                }
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = Routes.CALENDAR, modifier = Modifier.padding(padding)) {
            composable(
                Routes.CALENDAR,
                arguments = listOf(navArgument("date") { type = NavType.LongType; defaultValue = -1L }),
            ) { backStackEntry ->
                val date = epochArg(backStackEntry.arguments?.getLong("date") ?: -1L)
                val vm = viewModel { CalendarViewModel(repo, date) }
                CalendarScreen(vm, onOpenDay = { nav.goToTab(Routes.day(it)) })
            }
            composable(
                Routes.DAY,
                arguments = listOf(
                    navArgument("date") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("apply") { type = NavType.LongType; defaultValue = -1L },
                ),
            ) { backStackEntry ->
                val args = backStackEntry.arguments
                val date = epochArg(args?.getLong("date") ?: -1L)
                val apply = (args?.getLong("apply") ?: -1L).takeIf { it >= 0 }
                val vm = viewModel { DayViewModel(repo, date, apply) }
                DayScreen(
                    vm,
                    onOpenCalendar = { nav.goToCalendar(it) },
                    onTemplateSaved = { id ->
                        // Lleva a Plantillas con el editor de la nueva abierto encima, para ponerle nombre y color.
                        nav.goToTab(Routes.TEMPLATES)
                        nav.navigate(Routes.template(id, focusName = true))
                    },
                    onOpenHistory = openHistory,
                )
            }
            composable(Routes.TEMPLATES) {
                val vm = viewModel { TemplatesViewModel(repo) }
                TemplatesScreen(
                    vm,
                    onOpen = { nav.navigate(Routes.template(it)) },
                    onUse = { nav.goToTab(Routes.day(apply = it)) },
                )
            }
            composable(
                Routes.TEMPLATE,
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType },
                    navArgument("focus") { type = NavType.BoolType; defaultValue = false },
                ),
            ) { backStackEntry ->
                val args = backStackEntry.arguments
                val id = args?.getLong("id") ?: return@composable
                val focusName = args.getBoolean("focus")
                val vm = viewModel { TemplateEditorViewModel(repo, id) }
                TemplateEditorScreen(vm, focusName = focusName, onBack = { nav.popBackStack() }, onOpenHistory = openHistory)
            }
            composable(Routes.PROGRESS) {
                val vm = viewModel { ProgressViewModel(repo) }
                ProgressScreen(vm, onOpenHistory = openHistory)
            }
            composable(
                Routes.HISTORY,
                arguments = listOf(navArgument("name") { type = NavType.StringType; defaultValue = "" }),
            ) { backStackEntry ->
                val name = backStackEntry.arguments?.getString("name").orEmpty()
                val vm = viewModel { HistoryViewModel(repo, name) }
                HistoryScreen(vm, onBack = { nav.popBackStack() })
            }
        }
    }
}
