package br.com.controlefinanceiro.domain

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

object Money {
    private val locale = Locale("pt", "BR")

    fun format(cents: Long): String =
        NumberFormat.getCurrencyInstance(locale).format(BigDecimal.valueOf(cents, 2))

    /** Aceita "1234,5", "1.234,56" ou "12.50". Retorna null se inválido ou não positivo. */
    fun parse(text: String): Long? {
        val clean = text.trim().removePrefix("R$").trim()
        val normalized = when {
            Regex("""\d{1,3}(\.\d{3})+(,\d{1,2})?""").matches(clean) ->
                clean.replace(".", "").replace(',', '.')
            Regex("""\d+([.,]\d{1,2})?""").matches(clean) -> clean.replace(',', '.')
            else -> return null
        }
        // Limite de 13 dígitos evita estouro nas somas.
        if (normalized.substringBefore('.').length > 13) return null
        return BigDecimal(normalized).movePointRight(2).longValueExact().takeIf { it > 0 }
    }
}
