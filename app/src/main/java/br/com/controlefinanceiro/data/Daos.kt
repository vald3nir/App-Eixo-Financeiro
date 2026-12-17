package br.com.controlefinanceiro.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY COALESCE(dueDate, date) DESC, id DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Insert suspend fun insert(expense: ExpenseEntity)

    @Query("UPDATE expenses SET paid = :paid, paymentMethod = :method WHERE id = :id")
    suspend fun setPaid(id: Long, paid: Boolean, method: String?)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface FixedBillDao {
    @Query("SELECT * FROM fixed_bills ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<FixedBillEntity>>

    @Query("SELECT * FROM fixed_bill_payments")
    fun observePayments(): Flow<List<FixedBillPaymentEntity>>

    @Insert suspend fun insert(bill: FixedBillEntity)

    @Query("UPDATE fixed_bills SET endMonth = :endMonth WHERE id = :id")
    suspend fun setEndMonth(id: Long, endMonth: String)

    @Query("DELETE FROM fixed_bills WHERE id = :id")
    suspend fun delete(id: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addPayment(payment: FixedBillPaymentEntity)

    @Delete suspend fun removePayment(payment: FixedBillPaymentEntity)
}

@Dao
interface IncomeDao {
    @Query("SELECT * FROM incomes ORDER BY expectedDate DESC, id DESC")
    fun observeAll(): Flow<List<IncomeEntity>>

    @Insert suspend fun insert(income: IncomeEntity)

    @Query("DELETE FROM incomes WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface NotificationDao {
    @Query("SELECT EXISTS(SELECT 1 FROM sent_notifications WHERE `key` = :key)")
    suspend fun wasSent(key: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun markSent(entity: SentNotificationEntity)
}
