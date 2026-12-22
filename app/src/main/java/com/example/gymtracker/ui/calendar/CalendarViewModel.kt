package com.example.gymtracker.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymtracker.data.GymRepository
import com.example.gymtracker.data.Sheet
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

data class CalendarUi(
    val month: YearMonth,
    val selected: LocalDate,
    val today: LocalDate,
    /** Solo los días con algún ejercicio apuntado. */
    val days: Map<LocalDate, Sheet>,
)

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(repo: GymRepository, initialDate: LocalDate) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.from(initialDate))
    private val selected = MutableStateFlow(initialDate)

    private val days = month.flatMapLatest { m -> repo.observeRange(m.atDay(1), m.atEndOfMonth()) }

    val ui: StateFlow<CalendarUi> = combine(month, selected, days) { m, s, d ->
        CalendarUi(m, s, LocalDate.now(), d.filterValues { it.exercises.isNotEmpty() })
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        CalendarUi(YearMonth.from(initialDate), initialDate, LocalDate.now(), emptyMap()),
    )

    fun select(date: LocalDate) {
        selected.value = date
    }

    /** Mes actual con hoy seleccionado. */
    fun showToday() {
        month.value = YearMonth.now()
        selected.value = LocalDate.now()
    }

    fun previousMonth() = showMonth(month.value.minusMonths(1))
    fun nextMonth() = showMonth(month.value.plusMonths(1))

    private fun showMonth(m: YearMonth) {
        month.value = m
        val today = LocalDate.now()
        selected.value = if (YearMonth.from(today) == m) today else m.atDay(1)
    }
}
