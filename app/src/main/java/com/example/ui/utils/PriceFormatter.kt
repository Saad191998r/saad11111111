package com.example.ui.utils

import java.text.NumberFormat
import java.util.Locale

object PriceFormatter {
    fun format(price: Double): String {
        return NumberFormat.getNumberInstance(Locale.US).format(price.toInt())
    }

    fun parse(input: String): Double {
        var clean = input.replace(",", "").trim()
        val arabicIndicDigits = "٠١٢٣٤٥٦٧٨٩"
        for (i in 0..9) {
            clean = clean.replace(arabicIndicDigits[i].toString(), ('0' + i).toString())
        }
        return clean.toDoubleOrNull() ?: 0.0
    }
}
