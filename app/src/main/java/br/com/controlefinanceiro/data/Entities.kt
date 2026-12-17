package br.com.controlefinanceiro.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import br.com.controlefinanceiro.domain.Expense
import br.com.controlefinanceiro.domain.FixedBill
import br.com.controlefinanceiro.domain.FixedBillPayment
import br.com.controlefinanceiro.domain.Income
import br.com.controlefinanceiro.domain.PaymentMethod
import java.time.LocalDate
import java.time.YearMonth

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val description: String,
    val amountCents: Long,
    val date: LocalDate,
    val paymentMethod: PaymentMethod?,
    val dueDate: LocalDate?,
    val paid: Boolean,
) {
    fun toDomain() = Expense(id, description, amountCents, date, paymentMethod, dueDate, paid)
}

fun Expense.toEntity() =
    ExpenseEntity(id, description, amountCents, date, paymentMethod, dueDate, paid)

@Entity(tableName = "fixed_bills")
data class FixedBillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val name: String,
    val amountCents: Long,
    val firstDueDate: LocalDate,
    val endMonth: YearMonth?,
) {
    fun toDomain() = FixedBill(id, name, amountCents, firstDueDate, endMonth)
}

fun FixedBill.toEntity() = FixedBillEntity(id, name, amountCents, firstDueDate, endMonth)

@Entity(
    tableName = "fixed_bill_payments",
    primaryKeys = ["billId", "month"],
    foreignKeys = [
        ForeignKey(
            entity = FixedBillEntity::class,
            parentColumns = ["id"],
            childColumns = ["billId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class FixedBillPaymentEntity(val billId: Long, val month: YearMonth) {
    fun toDomain() = FixedBillPayment(billId, month)
}

@Entity(tableName = "incomes")
data class IncomeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val source: String,
    val amountCents: Long,
    val expectedDate: LocalDate,
) {
    fun toDomain() = Income(id, source, amountCents, expectedDate)
}

fun Income.toEntity() = IncomeEntity(id, source, amountCents, expectedDate)

@Entity(tableName = "sent_notifications")
data class SentNotificationEntity(@PrimaryKey val key: String)
