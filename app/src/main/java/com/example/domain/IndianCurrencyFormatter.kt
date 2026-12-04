package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

object IndianCurrencyFormatter {

    fun parseDecimal(raw: String): BigDecimal? {
        val cleaned = raw.replace(",", "").replace("₹", "").trim()
        if (cleaned.isEmpty()) return null
        return cleaned.toBigDecimalOrNull()
    }

    fun formatInr(amount: Double, includeDecimalsIfNeeded: Boolean = false): String {
        val bd = BigDecimal.valueOf(amount)
        return formatInr(bd, includeDecimalsIfNeeded)
    }

    fun formatInr(amount: Long): String {
        return formatInr(BigDecimal.valueOf(amount), includeDecimalsIfNeeded = false)
    }

    fun formatInr(amount: BigDecimal, includeDecimalsIfNeeded: Boolean = false): String {
        val isNegative = amount.signum() < 0
        val absVal = amount.abs()
        val rounded = if (includeDecimalsIfNeeded) {
            val scaled = absVal.setScale(2, RoundingMode.HALF_UP)
            if (scaled.stripTrailingZeros().scale() <= 0) {
                scaled.setScale(0, RoundingMode.HALF_UP)
            } else {
                scaled
            }
        } else {
            absVal.setScale(0, RoundingMode.HALF_UP)
        }

        val plain = rounded.toPlainString()
        val parts = plain.split(".")
        val intPart = parts[0]
        val decPart = if (parts.size > 1) ".${parts[1]}" else ""

        val formattedInt = formatIndianDigits(intPart)
        return (if (isNegative) "-₹" else "₹") + formattedInt + decPart
    }

    fun formatIndianDigits(digits: String): String {
        val clean = digits.trimStart('0').ifEmpty { "0" }
        if (clean.length <= 3) return clean
        val lastThree = clean.takeLast(3)
        val remaining = clean.dropLast(3)
        val groupedRemaining = remaining.reversed().chunked(2).joinToString(",").reversed()
        return "$groupedRemaining,$lastThree"
    }

    fun formatPercentage(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "0.00%"
        val clamped = if (abs(value) < 0.0001) 0.0 else value
        val bd = BigDecimal.valueOf(clamped).setScale(2, RoundingMode.HALF_UP)
        return "${bd.toPlainString()}%"
    }

    fun formatNumber(value: Double): String {
        val bd = BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros()
        return bd.toPlainString()
    }
}
