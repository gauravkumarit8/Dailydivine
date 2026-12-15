package com.dailydivine.app.ui.library

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class HistoryGroupingTest {

    @Test
    fun groupsByMonthKeepingNewestFirstOrder() {
        val dates = listOf("2026-12-14", "2026-12-02", "2026-11-30", "2026-11-01", "2025-12-31")
        val groups = groupByMonth(dates) { it }
        assertEquals(listOf("2026-12", "2026-11", "2025-12"), groups.map { it.first })
        assertEquals(listOf("2026-12-14", "2026-12-02"), groups[0].second)
        assertEquals(listOf("2026-11-30", "2026-11-01"), groups[1].second)
        assertEquals(listOf("2025-12-31"), groups[2].second)
    }

    @Test
    fun sameMonthInDifferentYearsStaysSeparate() {
        val groups = groupByMonth(listOf("2026-03-05", "2025-03-05")) { it }
        assertEquals(2, groups.size)
    }

    @Test
    fun emptyListGivesNoGroups() {
        assertEquals(0, groupByMonth(emptyList<String>()) { it }.size)
    }

    @Test
    fun monthLabelIsReadableAndFallsBackToTheKey() {
        assertEquals("September 2026", monthLabel("2026-09", Locale.ENGLISH))
        assertEquals("bad", monthLabel("bad", Locale.ENGLISH))
    }
}
