package com.dailydivine.app.ui.library

import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/** "2026-09-09" -> "2026-09". Anything shorter is returned as it is (it then lands in its own group). */
internal fun monthKey(isoDate: String): String = isoDate.take(7)

/** "2026-09" -> "September 2026" in the phone's language; the raw key if it cannot be parsed. */
internal fun monthLabel(monthKey: String, locale: Locale = Locale.getDefault()): String =
    try {
        YearMonth.parse(monthKey).format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
    } catch (e: Exception) {
        monthKey
    }

/**
 * Groups [items] by calendar month, keeping the incoming order (History arrives newest first, so
 * the months come newest first too, and so do the items inside each month).
 */
internal fun <T> groupByMonth(items: List<T>, dateOf: (T) -> String): List<Pair<String, List<T>>> =
    items.groupBy { monthKey(dateOf(it)) }.toList()
