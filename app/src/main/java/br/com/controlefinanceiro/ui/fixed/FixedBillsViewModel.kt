package br.com.controlefinanceiro.ui.fixed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.controlefinanceiro.data.FinanceRepository
import br.com.controlefinanceiro.domain.FixedBill
import br.com.controlefinanceiro.domain.FixedBillPayment
import br.com.controlefinanceiro.notification.ReminderScheduler
import br.com.controlefinanceiro.ui.SelectedMonth
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FixedBillItem(val bill: FixedBill, val dueDate: LocalDate, val paid: Boolean)

data class FixedBillsUiState(
    val month: YearMonth = YearMonth.now(),
    val items: List<FixedBillItem> = emptyList(),
)

@HiltViewModel
class FixedBillsViewModel @Inject constructor(
    private val repository: FinanceRepository,
    private val scheduler: ReminderScheduler,
    private val selectedMonth: SelectedMonth,
) : ViewModel() {

    val state = combine(
        selectedMonth.value,
        repository.fixedBills,
        repository.payments,
    ) { month, bills, payments ->
        val items = bills.mapNotNull { bill ->
            val due = bill.dueDateIn(month) ?: return@mapNotNull null
            FixedBillItem(bill, due, FixedBillPayment(bill.id, month) in payments)
        }
        FixedBillsUiState(month, items.sortedBy { it.dueDate })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FixedBillsUiState())

    fun previousMonth() = selectedMonth.previous()
    fun nextMonth() = selectedMonth.next()

    fun add(bill: FixedBill) {
        viewModelScope.launch {
            repository.addFixedBill(bill)
            scheduler.checkNow()
        }
    }

    fun setPaid(billId: Long, paid: Boolean) {
        val month = state.value.month
        viewModelScope.launch { repository.setFixedBillPaid(billId, month, paid) }
    }

    /** Remove a conta do mês exibido em diante, preservando o histórico. */
    fun remove(bill: FixedBill) {
        val lastMonth = state.value.month.minusMonths(1)
        viewModelScope.launch {
            if (lastMonth < YearMonth.from(bill.firstDueDate)) {
                repository.deleteFixedBill(bill.id)
            } else {
                repository.endFixedBill(bill.id, lastMonth)
            }
        }
    }
}
