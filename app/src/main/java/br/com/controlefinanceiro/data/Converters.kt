package br.com.controlefinanceiro.data

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.YearMonth

class Converters {
    @TypeConverter fun dateToLong(date: LocalDate?): Long? = date?.toEpochDay()
    @TypeConverter fun longToDate(value: Long?): LocalDate? = value?.let(LocalDate::ofEpochDay)
    @TypeConverter fun monthToString(month: YearMonth?): String? = month?.toString()
    @TypeConverter fun stringToMonth(value: String?): YearMonth? = value?.let(YearMonth::parse)
}
