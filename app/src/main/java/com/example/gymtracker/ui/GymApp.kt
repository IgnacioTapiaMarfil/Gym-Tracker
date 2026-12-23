package com.example.gymtracker.ui

import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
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
import com.example.gymtracker.update.UpdateBar
import com.example.gymtracker.update.UpdateDialog
import com.example.gymtracker.update.rememberUpdateState
import com.example.gymtracker.ui.components.Tab
import com.example.gymtracker.ui.day.DayScreen
import com.example.gymtracker.ui.day.DayViewModel
import com.example.gymtracker.ui.history.HistoryScreen
import com.example.gymtracker.ui.history.HistoryViewModel
import com.example.gymtracker.ui.exercises.ExercisesScreen
import com.example.gymtracker.ui.exercises.ExercisesViewModel
import com.example.gymtracker.ui.progress.ProgressScreen
import com.example.gymtracker.ui.progress.ProgressViewModel
import com.example.gymtracker.ui.templates.TemplateEditorScreen
import com.example.gymtracker.ui.templates.TemplateEditorViewModel
import com.example.gymtracker.ui.templates.TemplatesScreen
import com.example.gymtracker.ui.templates.TemplatesViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import com.example.gymtracker.ui.theme.Gym
import java.time.LocalDate

/** Rutas de navegación. -1 significa "hoy" / "ninguna". */
private object Routes {
    /** open = el día se ha abierto desde el calendario (entra desde abajo, no de lado). */
    const val DAY = "day?date={date}&apply={apply}&open={open}"
    const val CALENDAR = "calendar?date={date}"
    const val TEMPLATES = "templates"
    const val TEMPLATE = "template/{id}?focus={focus}"
    const val EXERCISES = "exercises"
    const val PROGRESS = "progress"
    const val HISTORY = "history?name={name}&gear={gear}"

    fun day(date: LocalDate = LocalDate.now(), apply: Long? = null, open: Boolean = false) =
        "day?date=${date.toEpochDay()}" + (apply?.let { "&apply=$it" } ?: "") + (if (open) "&open=true" else "")

    fun calendar(date: LocalDate = LocalDate.now()) = "calendar?date=${date.toEpochDay()}"
    fun template(id: Long, focusName: Boolean = false) = "template/$id?focus=$focusName"
    fun history(exerciseName: String, gear: String) = "history?name=${Uri.encode(exerciseName)}&gear=${Uri.encode(gear)}"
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

private fun NavBackStackEntry.route(): String = destination.route.orEmpty()

private fun NavBackStackEntry.isOpenedDay(): Boolean =
    route().startsWith("day") && arguments?.getBoolean("open") == true

/** Posición de la pestaña en la barra de abajo, para saber hacia qué lado deslizar. Null: pantalla que va encima. */
private fun NavBackStackEntry.tabIndex(): Int? = when {
    route().startsWith("calendar") -> 0
    route().startsWith("day") -> 1
    route() == Routes.TEMPLATES -> 2
    route() == Routes.EXERCISES -> 3
    route() == Routes.PROGRESS -> 4
    else -> null
}

/** Cuánto "encima" está una pantalla: lo que se abre encima entra por abajo y al salir baja. */
private fun NavBackStackEntry.depth(): Int = when {
    route() == Routes.HISTORY -> 3
    route() == Routes.TEMPLATE -> 2
    isOpenedDay() -> 1
    else -> 0
}

private sealed interface Slide {
    /** Entre pestañas; forward = hacia una pestaña más a la derecha. */
    data class Horizontal(val forward: Boolean) : Slide
    /** Al abrir o cerrar algo encima; deeper = se abre. */
    data class Vertical(val deeper: Boolean) : Slide
}

private fun slideBetween(from: NavBackStackEntry, to: NavBackStackEntry): Slide? {
    val a = from.tabIndex()
    val b = to.tabIndex()
    val calendarAndOpenedDay = (a == 0 && to.isOpenedDay()) || (b == 0 && from.isOpenedDay())
    return when {
        a != null && b != null && !calendarAndOpenedDay -> if (a == b) null else Slide.Horizontal(forward = b > a)
        from.depth() != to.depth() -> Slide.Vertical(deeper = to.depth() > from.depth())
        else -> null
    }
}

private val slideSpec = tween<IntOffset>(durationMillis = 320, easing = FastOutSlowInEasing)

// Se desliza la altura (o anchura) de la zona de pantallas, no la del contenido: una pantalla que aún
// está cargando mide 0 y entraría de golpe, sin deslizar.
private fun AnimatedContentTransitionScope<NavBackStackEntry>.enterSlide(area: IntSize): EnterTransition =
    when (val s = slideBetween(initialState, targetState)) {
        is Slide.Horizontal -> slideInHorizontally(slideSpec) { if (s.forward) area.width else -area.width }
        is Slide.Vertical -> slideInVertically(slideSpec) { if (s.deeper) area.height else -area.height }
        null -> EnterTransition.None
    }

private fun AnimatedContentTransitionScope<NavBackStackEntry>.exitSlide(area: IntSize): ExitTransition =
    when (val s = slideBetween(initialState, targetState)) {
        is Slide.Horizontal -> slideOutHorizontally(slideSpec) { if (s.forward) -area.width else area.width }
        is Slide.Vertical -> slideOutVertically(slideSpec) { if (s.deeper) -area.height else area.height }
        null -> ExitTransition.None
    }

@Composable
fun GymApp(repo: GymRepository) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val tab = when {
        route == null || route.startsWith("calendar") -> Tab.CALENDAR
        route.startsWith("day") -> Tab.TODAY
        route == Routes.TEMPLATES || route == Routes.TEMPLATE -> Tab.TEMPLATES
        route == Routes.EXERCISES -> Tab.EXERCISES
        route == Routes.PROGRESS -> Tab.PROGRESS
        else -> null // el historial va a pantalla completa
    }
    val openHistory: (String, String) -> Unit = { name, gear -> nav.navigate(Routes.history(name, gear)) }

    val update = rememberUpdateState()
    var area by remember { mutableStateOf(IntSize.Zero) }
    // Pulsar la pestaña en la que ya estás no rehace la pantalla (se veía un parpadeo mientras cargaba):
    // la misma pantalla vuelve a hoy, si no estaba ya en hoy.
    val backToToday = remember { MutableSharedFlow<Tab>(extraBufferCapacity = 1) }
    UpdateDialog(update)

    Scaffold(
        containerColor = Gym.Background,
        contentColor = Gym.Text,
        topBar = { UpdateBar(update) },
        bottomBar = {
            if (tab != null) Column {
                GymBottomBar(tab) { selected ->
                    when (selected) {
                        Tab.CALENDAR -> if (tab == Tab.CALENDAR) backToToday.tryEmit(Tab.CALENDAR) else nav.goToCalendar()
                        Tab.TODAY -> if (tab == Tab.TODAY) backToToday.tryEmit(Tab.TODAY) else nav.goToTab(Routes.day())
                        // Desde dentro de una rutina sí vuelve a la lista.
                        Tab.TEMPLATES -> if (route != Routes.TEMPLATES) nav.goToTab(Routes.TEMPLATES)
                        Tab.EXERCISES -> if (tab != Tab.EXERCISES) nav.goToTab(Routes.EXERCISES)
                        Tab.PROGRESS -> if (tab != Tab.PROGRESS) nav.goToTab(Routes.PROGRESS)
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            nav,
            startDestination = Routes.CALENDAR,
            // Que lo que entra o sale deslizando no se dibuje sobre la barra de estado ni la de pestañas.
            modifier = Modifier.padding(padding).clipToBounds().onSizeChanged { area = it },
            enterTransition = { enterSlide(area) },
            exitTransition = { exitSlide(area) },
            popEnterTransition = { enterSlide(area) },
            popExitTransition = { exitSlide(area) },
        ) {
            composable(
                Routes.CALENDAR,
                arguments = listOf(navArgument("date") { type = NavType.LongType; defaultValue = -1L }),
            ) { backStackEntry ->
                val date = epochArg(backStackEntry.arguments?.getLong("date") ?: -1L)
                val vm = viewModel { CalendarViewModel(repo, date) }
                LaunchedEffect(vm) { backToToday.collect { if (it == Tab.CALENDAR) vm.showToday() } }
                CalendarScreen(vm, onOpenDay = { nav.goToTab(Routes.day(it, open = true)) })
            }
            composable(
                Routes.DAY,
                arguments = listOf(
                    navArgument("date") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("apply") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("open") { type = NavType.BoolType; defaultValue = false },
                ),
            ) { backStackEntry ->
                val args = backStackEntry.arguments
                val date = epochArg(args?.getLong("date") ?: -1L)
                val apply = (args?.getLong("apply") ?: -1L).takeIf { it >= 0 }
                val vm = viewModel { DayViewModel(repo, date, apply) }
                LaunchedEffect(vm) { backToToday.collect { if (it == Tab.TODAY) vm.showToday() } }
                DayScreen(
                    vm,
                    onOpenCalendar = { nav.goToCalendar(it) },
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
            composable(Routes.EXERCISES) {
                val vm = viewModel { ExercisesViewModel(repo) }
                ExercisesScreen(vm, onOpenHistory = openHistory)
            }
            composable(Routes.PROGRESS) {
                val vm = viewModel { ProgressViewModel(repo) }
                ProgressScreen(vm, onOpenHistory = openHistory)
            }
            composable(
                Routes.HISTORY,
                arguments = listOf(
                    navArgument("name") { type = NavType.StringType; defaultValue = "" },
                    navArgument("gear") { type = NavType.StringType; defaultValue = "" },
                ),
            ) { backStackEntry ->
                val name = backStackEntry.arguments?.getString("name").orEmpty()
                val gear = backStackEntry.arguments?.getString("gear").orEmpty()
                val vm = viewModel { HistoryViewModel(repo, name, gear) }
                HistoryScreen(vm, onBack = { nav.popBackStack() })
            }
        }
    }
}
