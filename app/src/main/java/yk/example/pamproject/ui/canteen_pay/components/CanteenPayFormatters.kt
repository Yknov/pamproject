package yk.example.pamproject.ui.canteen_pay.components

import java.text.NumberFormat
import java.util.Locale

private val rupiahFormatter: NumberFormat =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))

fun formatRupiah(amount: Long): String = "Rp${rupiahFormatter.format(amount)}"

fun formatSignedRupiah(amount: Long): String {
    val sign = if (amount >= 0) "+" else "-"
    return "$sign" + "Rp${rupiahFormatter.format(kotlin.math.abs(amount))}"
}
