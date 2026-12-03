package com.dailydivine.app.domain

import com.dailydivine.app.data.content.TranslationPack
import com.dailydivine.app.data.local.entity.DayRef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyRotationTest {
    private fun pack(lang: String, vararg keys: String, status: String = "published") =
        TranslationPack(id = "p-$lang", language = lang, status = status, priority = 1, verses = keys.associateWith { "text $it" })

    private val rows = listOf(
        DayRef(1, "The Song Celestial, Ch. II (Arnold, 1885) \u00B7 Gita 2.20"),
        DayRef(2, "The Song Celestial, Ch. II (Arnold, 1885) \u00B7 Gita 2.47-48"),
        DayRef(3, "The Song Celestial, Ch. II (Arnold, 1885) \u00B7 Gita 2.62-63"),
        DayRef(4, "Bhagavad Gita 2.20"),
        DayRef(5, "Bhagavad Gita 2.47"),
        DayRef(6, "Bhagavad Gita 9.29"),
    )

    @Test fun `english offers every row`() =
        assertEquals(listOf(1, 2, 3, 4, 5, 6), DailyRotation.eligibleDayNumbers(rows, "en", emptyList()))

    @Test fun `another language offers only rows whose verses all have that language`() {
        // 2.47 and 9.29 and 2.20 are covered; 2.48, 2.62 and 2.63 are not, so the 2.47-48 and 2.62-63 passages are out
        val hi = pack("hi", "2.20", "2.47", "9.29")
        assertEquals(listOf(1, 5, 6), DailyRotation.eligibleDayNumbers(rows, "hi", listOf(hi)))
    }

    @Test fun `a passage is eligible only when every verse of it is covered`() {
        val hi = pack("hi", "2.47", "2.48")
        assertEquals(listOf(2, 5), DailyRotation.eligibleDayNumbers(rows, "hi", listOf(hi)))
    }

    @Test fun `rows that show the same verses are listed once, the earlier day wins`() {
        val hi = pack("hi", "2.20")
        assertEquals(listOf(1), DailyRotation.eligibleDayNumbers(rows, "hi", listOf(hi)))
    }

    @Test fun `an unpublished pack does not count`() {
        val draft = pack("hi", "2.20", "2.47", status = "draft")
        // no usable Hindi at all: fall back to every row rather than to nothing
        assertEquals(listOf(1, 2, 3, 4, 5, 6), DailyRotation.eligibleDayNumbers(rows, "hi", listOf(draft)))
    }

    @Test fun `a language with no pack falls back to every row`() =
        assertEquals(listOf(1, 2, 3, 4, 5, 6), DailyRotation.eligibleDayNumbers(rows, "ta", emptyList()))

    @Test fun `the pick walks the list and wraps`() {
        val eligible = listOf(10, 20, 30)
        assertEquals(listOf(10, 20, 30, 10, 20), (0L..4L).map { DailyRotation.pick(eligible, it) })
    }

    @Test fun `a clock set before the install date still lands inside the list`() {
        val eligible = listOf(10, 20, 30)
        assertTrue(DailyRotation.pick(eligible, -1) in eligible)
        assertEquals(30, DailyRotation.pick(eligible, -1))
    }

    @Test fun `in english the pick is exactly the old day-mod-total sequence, so nothing shifts for English readers`() {
        val all = (1..95).toList()
        for (d in listOf(0L, 1L, 50L, 94L, 95L, 200L, -3L)) {
            assertEquals(DailyVerseSelector.dayNumber(d, 95), DailyRotation.pick(all, d))
        }
    }
}
