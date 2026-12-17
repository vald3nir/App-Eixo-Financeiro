package br.com.controlefinanceiro.data

import br.com.controlefinanceiro.domain.Expense
import br.com.controlefinanceiro.domain.FixedBill
import br.com.controlefinanceiro.domain.FixedBillPayment
import br.com.controlefinanceiro.domain.Income
import br.com.controlefinanceiro.domain.PaymentMethod
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow

interface FinanceRepository {
    val expenses: Flow<List<Expense>>
    val fixedBills: Flow<List<FixedBill>>
    val payments: Flow<List<FixedBillPayment>>
    val incomes: Flow<List<Income>>

    suspend fun addExpense(expense: Expense)
    suspend fun setExpensePaid(id: Long, method: PaymentMethod?)
    suspend fun deleteExpense(id: Long)

    suspend fun addFixedBill(bill: FixedBill)
    suspend fun setFixedBillPaid(billId: Long, month: YearMonth, paid: Boolean)
    suspend fun endFixedBill(id: Long, lastMonth: YearMonth)
    suspend fun deleteFixedBill(id: Long)

    suspend fun addIncome(income: Income)
    suspend fun deleteIncome(id: Long)
}
