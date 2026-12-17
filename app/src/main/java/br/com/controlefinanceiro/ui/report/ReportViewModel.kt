package br.com.controlefinanceiro.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.controlefinanceiro.data.FinanceRepository
import br.com.controlefinanceiro.domain.MonthlyReport
import br.com.controlefinanceiro.ui.SelectedMonth
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class ReportViewModel @Inject constructor(
    repository: FinanceRepository,
    private val selectedMonth: SelectedMonth,
) : ViewModel() {

    val state = combine(
        selectedMonth.value,
        repository.incomes,
        repository.expenses,
        repository.fixedBills,
    ) { month, incomes, expenses, fixedBills ->
        MonthlyReport.of(month, incomes, expenses, fixedBills)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        MonthlyReport(YearMonth.now(), 0, 0, 0),
    )

    fun previousMonth() = selectedMonth.previous()
    fun nextMonth() = selectedMonth.next()
}
