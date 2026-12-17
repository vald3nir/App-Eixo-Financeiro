package br.com.controlefinanceiro.di

import android.content.Context
import androidx.room.Room
import br.com.controlefinanceiro.data.AppDatabase
import br.com.controlefinanceiro.data.ExpenseDao
import br.com.controlefinanceiro.data.FixedBillDao
import br.com.controlefinanceiro.data.IncomeDao
import br.com.controlefinanceiro.data.NotificationDao
import br.com.controlefinanceiro.data.FinanceRepository
import br.com.controlefinanceiro.data.RoomFinanceRepository
import br.com.controlefinanceiro.notification.AndroidReminderScheduler
import br.com.controlefinanceiro.notification.ReminderScheduler
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun database(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "controle_financeiro.db").build()

    @Provides fun expenseDao(db: AppDatabase): ExpenseDao = db.expenseDao()
    @Provides fun fixedBillDao(db: AppDatabase): FixedBillDao = db.fixedBillDao()
    @Provides fun incomeDao(db: AppDatabase): IncomeDao = db.incomeDao()
    @Provides fun notificationDao(db: AppDatabase): NotificationDao = db.notificationDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton
    abstract fun repository(impl: RoomFinanceRepository): FinanceRepository

    @Binds
    abstract fun scheduler(impl: AndroidReminderScheduler): ReminderScheduler
}
