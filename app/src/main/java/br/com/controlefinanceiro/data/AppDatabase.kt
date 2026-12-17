package br.com.controlefinanceiro.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        ExpenseEntity::class,
        FixedBillEntity::class,
        FixedBillPaymentEntity::class,
        IncomeEntity::class,
        SentNotificationEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun fixedBillDao(): FixedBillDao
    abstract fun incomeDao(): IncomeDao
    abstract fun notificationDao(): NotificationDao
}
