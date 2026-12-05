package io.github.tarekbohdima.cinescope.feature.detail

import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private const val MILLION = 1_000_000L
private const val BILLION = 1_000_000_000L

/**
 * A US-dollar amount (TMDb reports budgets and box office in USD), shortened: "$160M",
 * "$1.2B", or "$950,000" below a million.
 */
internal fun formatUsd(amount: Long): String {
    val symbols = DecimalFormatSymbols.getInstance(Locale.US)
    fun format(value: Double, pattern: String) =
        DecimalFormat(pattern, symbols).apply { roundingMode = RoundingMode.HALF_UP }.format(value)
    return when {
        amount >= BILLION -> "$" + format(amount.toDouble() / BILLION, "0.#") + "B"
        amount >= MILLION -> "$" + format(amount.toDouble() / MILLION, "0.#") + "M"
        else -> "$" + format(amount.toDouble(), "#,##0")
    }
}

/** Hours and minutes of a runtime; [hours] is 0 under an hour. */
internal data class Runtime(val hours: Int, val minutes: Int)

private const val MINUTES_PER_HOUR = 60

internal fun runtimeOf(totalMinutes: Int) =
    Runtime(totalMinutes / MINUTES_PER_HOUR, totalMinutes % MINUTES_PER_HOUR)
