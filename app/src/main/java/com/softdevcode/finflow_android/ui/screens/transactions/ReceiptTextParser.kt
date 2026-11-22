package com.softdevcode.finflow_android.ui.screens.transactions

import java.math.BigDecimal
import java.text.Normalizer
import java.util.Locale

/**
 * Receipts are processed on-device. The extracted values only prefill the
 * existing form. No transaction is created until the user confirms Save.
 */
object ReceiptTextParser {
    data class Draft(val title: String, val amount: String?)

    private val payableLabel = Regex(
        """^(?:(?:(?:valor|importe|saldo)\s+)?(?:total\s+)?a\s+pagar|total\s+(?:de\s+la\s+)?factura)\b(.*)$"""
    )
    private val totalLabel = Regex("""^(?:(?:gran|importe|valor)\s+)?total\b(.*)$""")
    private val money = Regex("""\s*[:=]?\s*(?:cop\s*)?\$?\s*([0-9]+(?:[.,][0-9]+)*)(?:\s+cop)?\s*""")
    private val plainAmount = Regex("""[0-9]+(?:[.,][0-9]{1,2})?""")
    private val colombianAmount = Regex("""[0-9]{1,3}(?:\.[0-9]{3})+(?:,[0-9]{1,2})?""")
    private val englishAmount = Regex("""[0-9]{1,3}(?:,[0-9]{3})+(?:\.[0-9]{1,2})?""")

    fun parse(text: String): Draft? {
        val lines = text.lineSequence().map { it.trim() }.filter { it.isNotBlank() }.toList()
        if (lines.isEmpty()) return null

        val merchant = lines.take(8).firstOrNull { item ->
            val normalized = normalize(item)
            item.any(Char::isLetter) &&
                listOf("factura", "nit", "fecha", "telefono", "documento",
                    "cliente", "subtotal", "total", "cajero").none { normalized.contains(it) }
        }?.take(80) ?: "Compra de factura"

        val normalized = lines.map(::normalize)
        val totals = normalized.mapNotNull { payableLabel.matchEntire(it)?.groupValues?.get(1) }
            .ifEmpty { normalized.mapNotNull { totalLabel.matchEntire(it)?.groupValues?.get(1) } }
        // Leave the amount blank when several plausible totals disagree.
        val amount = totals.mapNotNull { money.matchEntire(it)?.groupValues?.get(1)?.let(::amount) }
            .distinct().singleOrNull()
        return Draft(merchant, amount)
    }

    private fun amount(token: String): String? {
        val number = when {
            plainAmount.matches(token) -> token.replace(',', '.')
            colombianAmount.matches(token) -> token.replace(".", "").replace(',', '.')
            englishAmount.matches(token) -> token.replace(",", "")
            else -> return null
        }
        return runCatching { BigDecimal(number) }.getOrNull()
            ?.takeIf { it.signum() > 0 && it <= BigDecimal("1000000000000") }
            ?.stripTrailingZeros()?.toPlainString()
    }

    private fun normalize(input: String): String = Normalizer.normalize(
        input.lowercase(Locale.ROOT), Normalizer.Form.NFD
    ).replace(Regex("\\p{M}+"), "")
}
