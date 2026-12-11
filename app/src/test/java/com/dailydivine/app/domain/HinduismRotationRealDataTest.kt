package com.dailydivine.app.domain

import com.dailydivine.app.data.content.TranslationIndex
import com.dailydivine.app.data.content.TranslationPack
import com.dailydivine.app.data.local.entity.DayRef
import com.google.gson.Gson
import com.google.gson.JsonParser
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The rotation rules run against the real Hinduism rows and the real packs, so a data change cannot silently break them. */
class HinduismRotationRealDataTest {
    private val gson = Gson()
    private val rows: List<DayRef> = JsonParser.parseString(File("src/main/assets/content/hinduism_en.json").readText(Charsets.UTF_8))
        .asJsonObject.getAsJsonArray("verses").map {
            val v = it.asJsonObject
            DayRef(v.get("dayNumber").asInt, v.get("sourceReference").asString)
        }
    private val packDir = File("src/main/assets/gita/tr")
    private val packs: List<TranslationPack> =
        gson.fromJson(File(packDir, "index.json").readText(Charsets.UTF_8), TranslationIndex::class.java).packs
            .map { gson.fromJson(File(packDir, "$it.json").readText(Charsets.UTF_8), TranslationPack::class.java) }

    @Test fun `every Hinduism row has a Gita key, so every row can be looked up in the packs`() {
        for (r in rows) assertTrue("no Gita key in: ${r.sourceReference}", GitaRefs.keysOf(r.sourceReference).isNotEmpty())
    }

    @Test fun `english offers all rows`() {
        assertEquals(rows.size, DailyRotation.eligibleDayNumbers(rows, "en", packs).size)
    }

    @Test fun `Hindi offers only rows that really have a Hindi text, each verse set once`() {
        val eligible = DailyRotation.eligibleDayNumbers(rows, "hi", packs)
        assertTrue("Hindi must have at least the 95 Gita verses with a Hindi meaning", eligible.size >= 95)
        assertTrue(eligible.size < rows.size)
        val byDay = rows.associateBy { it.dayNumber }
        val keySets = eligible.map { GitaRefs.keysOf(byDay.getValue(it).sourceReference) }
        assertEquals("a verse set must appear once", keySets.size, keySets.toSet().size)
        for (k in keySets) assertNotNull("no Hindi text for $k", TranslationResolver.textFor(k, "hi", packs))
    }

    @Test fun `the pick is always an existing day number`() {
        for (lang in listOf("en", "hi", "ta")) {
            val eligible = DailyRotation.eligibleDayNumbers(rows, lang, packs)
            val days = rows.map { it.dayNumber }.toSet()
            for (d in -5L..300L) assertTrue(DailyRotation.pick(eligible, d) in days)
        }
    }
}
