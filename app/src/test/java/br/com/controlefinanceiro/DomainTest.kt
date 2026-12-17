package br.com.controlefinanceiro

import br.com.controlefinanceiro.domain.Expense
import br.com.controlefinanceiro.domain.FixedBill
import br.com.controlefinanceiro.domain.FixedBillPayment
import br.com.controlefinanceiro.domain.Income
import br.com.controlefinanceiro.domain.Money
import br.com.controlefinanceiro.domain.MonthlyReport
import br.com.controlefinanceiro.domain.PaymentMethod
import br.com.controlefinanceiro.domain.billsToNotify
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DomainTest {
    private val rent = FixedBill(1, "Aluguel", 150_000, LocalDate.of(2026, 1, 31))

    @Test
    fun `conta fixa no dia 31 vence no fim de meses curtos`() {
        assertEquals(LocalDate.of(2026, 2, 28), rent.dueDateIn(YearMonth.of(2026, 2)))
        assertEquals(LocalDate.of(2028, 2, 29), rent.dueDateIn(YearMonth.of(2028, 2)))
        assertEquals(LocalDate.of(2026, 3, 31), rent.dueDateIn(YearMonth.of(2026, 3)))
    }

    @Test
    fun `conta fixa respeita inicio e encerramento`() {
        assertNull(rent.dueDateIn(YearMonth.of(2025, 12)))
        val ended = rent.copy(endMonth = YearMonth.of(2026, 3))
        assertNull(ended.dueDateIn(YearMonth.of(2026, 4)))
    }

    @Test
    fun `relatorio soma receitas e todos os gastos do mes`() {
        val day = LocalDate.of(2026, 12, 10)
        val report = MonthlyReport.of(
            month = YearMonth.of(2026, 12),
            incomes = listOf(
                Income(1, "Salário", 500_000, day),
                Income(2, "Outro mês", 999, day.plusMonths(1)),
            ),
            expenses = listOf(
                Expense(1, "Mercado", 20_000, day, PaymentMethod.PIX),
                // Lançada em dezembro, vence em janeiro: conta em janeiro.
                Expense(2, "IPVA", 90_000, day, null, dueDate = LocalDate.of(2027, 1, 5)),
            ),
            fixedBills = listOf(rent),
        )
        assertEquals(500_000, report.incomeCents)
        assertEquals(170_000, report.expenseCents)
        assertEquals(330_000, report.balanceCents)
    }

    @Test
    fun `avisa contas em aberto na vespera, inclusive na virada do mes`() {
        val today = LocalDate.of(2026, 12, 31)
        val bill = FixedBill(2, "Internet", 10_000, LocalDate.of(2026, 1, 1))
        val open = Expense(1, "IPTU", 5_000, today, null, dueDate = today.plusDays(1))
        val paid = open.copy(id = 2, paid = true)
        val later = open.copy(id = 3, dueDate = today.plusDays(2))

        val due = billsToNotify(today, listOf(open, paid, later), listOf(bill), emptyList())
        assertEquals(listOf("IPTU", "Internet"), due.map { it.name })

        val payments = listOf(FixedBillPayment(2, YearMonth.of(2027, 1)))
        assertEquals(1, billsToNotify(today, listOf(open), listOf(bill), payments).size)
    }

    @Test
    fun `interpreta valores digitados`() {
        assertEquals(123_456L, Money.parse("1.234,56"))
        assertEquals(1_250L, Money.parse("12.50"))
        assertEquals(1_250L, Money.parse("12,5"))
        assertEquals(100_000L, Money.parse("1.000"))
        assertNull(Money.parse("0"))
        assertNull(Money.parse("-5"))
        assertNull(Money.parse("abc"))
        assertNull(Money.parse("1,234"))
    }
}
