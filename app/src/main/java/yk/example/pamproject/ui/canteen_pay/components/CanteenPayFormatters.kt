package yk.example.pamproject.ui.canteen_pay.components

import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val rupiahFormatter: NumberFormat =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))

private val transactionDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd MMM yyyy, HH.mm", Locale.forLanguageTag("id-ID"))

fun formatRupiah(amount: Long): String = "Rp${rupiahFormatter.format(amount)}"

fun formatSignedRupiah(amount: Long): String {
    val sign = if (amount >= 0) "+" else "-"
    return "$sign" + "Rp${rupiahFormatter.format(kotlin.math.abs(amount))}"
}

fun formatTransactionDate(raw: String): String {
    if (raw.isBlank()) return "-"
    return runCatching {
        OffsetDateTime.parse(raw)
            .atZoneSameInstant(ZoneId.systemDefault())
            .format(transactionDateFormatter)
    }.recoverCatching {
        LocalDateTime.parse(raw).format(transactionDateFormatter)
    }.getOrElse { raw }
}
