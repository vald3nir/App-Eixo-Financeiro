package br.com.controlefinanceiro.data

import br.com.controlefinanceiro.domain.Expense
import br.com.controlefinanceiro.domain.FixedBill
import br.com.controlefinanceiro.domain.Income
import br.com.controlefinanceiro.domain.PaymentMethod
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.map

class RoomFinanceRepository @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val fixedBillDao: FixedBillDao,
    private val incomeDao: IncomeDao,
) : FinanceRepository {

    override val expenses = expenseDao.observeAll().map { list -> list.map { it.toDomain() } }
    override val fixedBills = fixedBillDao.observeAll().map { list -> list.map { it.toDomain() } }
    override val payments = fixedBillDao.observePayments().map { list -> list.map { it.toDomain() } }
    override val incomes = incomeDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun addExpense(expense: Expense) = expenseDao.insert(expense.toEntity())

    /** [method] null reabre a conta; caso contrário, marca como paga. */
    override suspend fun setExpensePaid(id: Long, method: PaymentMethod?) =
        expenseDao.setPaid(id, paid = method != null, method = method?.name)

    override suspend fun deleteExpense(id: Long) = expenseDao.delete(id)

    override suspend fun addFixedBill(bill: FixedBill) = fixedBillDao.insert(bill.toEntity())

    override suspend fun setFixedBillPaid(billId: Long, month: YearMonth, paid: Boolean) {
        val payment = FixedBillPaymentEntity(billId, month)
        if (paid) fixedBillDao.addPayment(payment) else fixedBillDao.removePayment(payment)
    }

    override suspend fun endFixedBill(id: Long, lastMonth: YearMonth) =
        fixedBillDao.setEndMonth(id, lastMonth.toString())

    override suspend fun deleteFixedBill(id: Long) = fixedBillDao.delete(id)

    override suspend fun addIncome(income: Income) = incomeDao.insert(income.toEntity())

    override suspend fun deleteIncome(id: Long) = incomeDao.delete(id)
}
