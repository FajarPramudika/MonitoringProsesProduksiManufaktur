package com.example.monitoringprosesproduksimanufaktur.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatter {
    private val idLocale = Locale("id", "ID")

    private val symbols = DecimalFormatSymbols(idLocale).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    private val integerFormat = DecimalFormat("#,###", symbols)
    private val percentFormat = DecimalFormat("#,##0.0", symbols)
    private val percentTwoDecimals = DecimalFormat("#,##0.00", symbols)

    fun formatNumber(number: Number): String {
        return integerFormat.format(number)
    }

    fun formatPercent(percent: Double): String {
        return "${percentFormat.format(percent)}%"
    }

    fun formatPercentTwoDecimals(percent: Double): String {
        return "${percentTwoDecimals.format(percent)}%"
    }

    fun formatDateIndonesian(dateString: String?): String {
        if (dateString.isNullOrBlank()) return ""
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = inputFormat.parse(dateString) ?: return dateString
            val outputFormat = SimpleDateFormat("EEEE, dd MMM yyyy", idLocale)
            outputFormat.format(date)
        } catch (e: Exception) {
            dateString
        }
    }

    fun formatTimeNow(): String {
        val format = SimpleDateFormat("HH:mm", idLocale)
        return format.format(Date())
    }

    fun formatDateToday(): String {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return format.format(Date())
    }

    fun formatDateHeader(): String {
        val format = SimpleDateFormat("EEEE, dd MMM yyyy", idLocale)
        return format.format(Date())
    }
}
