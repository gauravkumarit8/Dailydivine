package com.dailydivine.app.data.repository

import com.dailydivine.app.data.content.VerseLocalizer
import com.dailydivine.app.data.local.datastore.UserPreferences
import com.dailydivine.app.data.local.dao.BookmarkDao
import com.dailydivine.app.data.local.dao.VerseDao
import com.dailydivine.app.data.local.entity.Verse
import com.dailydivine.app.domain.model.DailyVerse
import kotlinx.coroutines.flow.first
import com.dailydivine.app.domain.DailyRotation
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

class VerseRepository @Inject constructor(
    private val verseDao: VerseDao,
    private val bookmarkDao: BookmarkDao,
    private val localizer: VerseLocalizer,
    private val userPreferences: UserPreferences
) {
    /**
     * Implements API Contract 1 (PRD Section 19): one verse per day, the same for every user of a religion.
     * - The rotation only offers rows that have a text in the chosen language (see [DailyRotation]).
     * - Today's pick is pinned (day, religion and language -> row id): an update that lengthens the verse
     *   list can never change the verse in the middle of a day, or reshuffle today's wallpaper and notification.
     */
    suspend fun getDailyVerse(religionId: Int, installDate: LocalDate, today: LocalDate): DailyVerse? {
        val rows = verseDao.getDayRefs(religionId)
        if (rows.isEmpty()) return null
        val lang = localizer.currentLanguage()
        val pinKey = "${today.toEpochDay()}|$religionId|$lang"
        val prefs = userPreferences.state.first()
        var verse = if (prefs.dailyPinKey == pinKey) verseDao.getVerseById(prefs.dailyPinVerseId) else null
        if (verse == null) {
            val daysSinceInstall = ChronoUnit.DAYS.between(installDate, today)
            val dayNumber = DailyRotation.pick(DailyRotation.eligibleDayNumbers(rows, lang, localizer.packs()), daysSinceInstall)
            verse = verseDao.getDailyVerse(religionId, dayNumber) ?: return null
            userPreferences.setDailyPin(pinKey, verse.id)
        }
        val shown = localizer.localize(verse, lang)
        val isBookmarked = bookmarkDao.isBookmarked(shown.id).first()
        return DailyVerse(verse = shown, dayNumber = verse.dayNumber, isBookmarked = isBookmarked, hasJournalEntry = false)
    }

    suspend fun getRandomVerse(religionId: Int): Verse? = verseDao.getRandomVerse(religionId)

    fun searchVerses(religionId: Int, query: String) = verseDao.searchVerses(religionId, query)
}
