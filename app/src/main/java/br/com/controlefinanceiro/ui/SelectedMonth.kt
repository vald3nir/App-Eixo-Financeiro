package br.com.controlefinanceiro.ui

import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Mês exibido, compartilhado entre as telas. */
@Singleton
class SelectedMonth @Inject constructor() {
    private val _value = MutableStateFlow(YearMonth.now())
    val value = _value.asStateFlow()

    fun previous() = _value.update { it.minusMonths(1) }
    fun next() = _value.update { it.plusMonths(1) }
}
