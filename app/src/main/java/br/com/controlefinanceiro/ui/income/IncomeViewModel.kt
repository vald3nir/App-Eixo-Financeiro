package br.com.controlefinanceiro.ui.income

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.controlefinanceiro.data.FinanceRepository
import br.com.controlefinanceiro.domain.Income
import br.com.controlefinanceiro.ui.SelectedMonth
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class IncomeUiState(
    val month: YearMonth = YearMonth.now(),
    val incomes: List<Income> = emptyList(),
)

@HiltViewModel
class IncomeViewModel @Inject constructor(
    private val repository: FinanceRepository,
    private val selectedMonth: SelectedMonth,
) : ViewModel() {

    val state = combine(selectedMonth.value, repository.incomes) { month, all ->
        IncomeUiState(month, all.filter { YearMonth.from(it.expectedDate) == month })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), IncomeUiState())

    fun previousMonth() = selectedMonth.previous()
    fun nextMonth() = selectedMonth.next()

    fun add(income: Income) {
        viewModelScope.launch { repository.addIncome(income) }
    }

    fun delete(id: Long) {
        viewModelScope.launch { repository.deleteIncome(id) }
    }
}
