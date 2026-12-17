package br.com.controlefinanceiro.ui.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.controlefinanceiro.data.FinanceRepository
import br.com.controlefinanceiro.domain.Expense
import br.com.controlefinanceiro.domain.PaymentMethod
import br.com.controlefinanceiro.notification.ReminderScheduler
import br.com.controlefinanceiro.ui.SelectedMonth
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExpensesUiState(
    val month: YearMonth = YearMonth.now(),
    val expenses: List<Expense> = emptyList(),
)

@HiltViewModel
class ExpensesViewModel @Inject constructor(
    private val repository: FinanceRepository,
    private val scheduler: ReminderScheduler,
    private val selectedMonth: SelectedMonth,
) : ViewModel() {

    val state = combine(selectedMonth.value, repository.expenses) { month, all ->
        ExpensesUiState(month, all.filter { YearMonth.from(it.referenceDate) == month })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExpensesUiState())

    fun previousMonth() = selectedMonth.previous()
    fun nextMonth() = selectedMonth.next()

    fun add(expense: Expense) {
        viewModelScope.launch {
            repository.addExpense(expense)
            scheduler.checkNow()
        }
    }

    fun setPaid(id: Long, method: PaymentMethod?) {
        viewModelScope.launch { repository.setExpensePaid(id, method) }
    }

    fun delete(id: Long) {
        viewModelScope.launch { repository.deleteExpense(id) }
    }
}
