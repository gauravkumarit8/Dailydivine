package com.dailydivine.app.domain

import com.dailydivine.app.data.content.TranslationPack
import com.dailydivine.app.data.local.entity.DayRef

/**
 * Which rows can be the daily verse, and which one is on a given day. Pure and Android-free (unit-tested).
 *
 * In English every row is eligible. In another language only the rows whose verses ALL have a text in that
 * language are eligible, so a Hindi reader sees Hindi every day; rows that show the same verses are listed once
 * (an Arnold passage and a Gita row for verse 2.20 read the same in Hindi, so Hindi does not show it twice).
 * If a language has no usable rows at all the rotation falls back to every row rather than to nothing.
 */
object DailyRotation {
    fun eligibleDayNumbers(rows: List<DayRef>, language: String, packs: List<TranslationPack>): List<Int> {
        val all = rows.map { it.dayNumber }.sorted()
        if (language == TranslationResolver.FALLBACK_LANGUAGE) return all
        val seen = HashSet<List<String>>()
        val eligible = rows.sortedBy { it.dayNumber }.filter { row ->
            val keys = GitaRefs.keysOf(row.sourceReference)
            keys.isNotEmpty() && TranslationResolver.textFor(keys, language, packs) != null && seen.add(keys)
        }.map { it.dayNumber }
        return eligible.ifEmpty { all }
    }

    /** [eligible] must not be empty. A clock set before the install date still lands inside the list. */
    fun pick(eligible: List<Int>, daysSinceInstall: Long): Int =
        eligible[Math.floorMod(daysSinceInstall, eligible.size.toLong()).toInt()]
}
