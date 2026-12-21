package com.example.gymtracker.ui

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
    const val TEMPLATE = "template/{id}"

    fun day(date: LocalDate = LocalDate.now(), apply: Long? = null) =
        "day?date=${date.toEpochDay()}" + (apply?.let { "&apply=$it" } ?: "")

    fun calendar(date: LocalDate = LocalDate.now()) = "calendar?date=${date.toEpochDay()}"
    fun template(id: Long) = "template/$id"
}

/** Cambiar de pestaña limpia el historial: "atrás" desde una pestaña sale de la app. */
private fun NavHostController.goToTab(route: String) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

private fun epochArg(value: Long): LocalDate = if (value == -1L) LocalDate.now() else LocalDate.ofEpochDay(value)

@Composable
fun GymApp(repo: GymRepository) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val tab = when {
        route == null || route.startsWith("day") -> Tab.TODAY
        route.startsWith("calendar") -> Tab.CALENDAR
        route == Routes.TEMPLATES -> Tab.TEMPLATES
        else -> null // el editor de plantillas va a pantalla completa
    }

    Scaffold(
        containerColor = Gym.Background,
        contentColor = Gym.Text,
        bottomBar = {
            if (tab != null) {
                GymBottomBar(tab) { selected ->
                    nav.goToTab(
                        when (selected) {
                            Tab.TODAY -> Routes.day()
                            Tab.CALENDAR -> Routes.calendar()
                            Tab.TEMPLATES -> Routes.TEMPLATES
                        },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = Routes.DAY, modifier = Modifier.padding(padding)) {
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
                DayScreen(vm, onOpenCalendar = { nav.goToTab(Routes.calendar(it)) })
            }
            composable(
                Routes.CALENDAR,
                arguments = listOf(navArgument("date") { type = NavType.LongType; defaultValue = -1L }),
            ) { backStackEntry ->
                val date = epochArg(backStackEntry.arguments?.getLong("date") ?: -1L)
                val vm = viewModel { CalendarViewModel(repo, date) }
                CalendarScreen(vm, onOpenDay = { nav.goToTab(Routes.day(it)) })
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
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getLong("id") ?: return@composable
                val vm = viewModel { TemplateEditorViewModel(repo, id) }
                TemplateEditorScreen(vm, onBack = { nav.popBackStack() })
            }
        }
    }
}
