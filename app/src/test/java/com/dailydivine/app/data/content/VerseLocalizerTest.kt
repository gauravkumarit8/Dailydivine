package com.dailydivine.app.data.content

import com.dailydivine.app.data.local.entity.Verse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class VerseLocalizerTest {
    private val arnold = Verse(
        id = 1101, religionId = 1, categoryId = 111, dayNumber = 1,
        originalText = "sanskrit", translatedText = "Never the spirit was born",
        sourceReference = "The Song Celestial, Ch. II (Arnold, 1885) \u00B7 Gita 2.20", languageCode = "en"
    )

    @Test fun `a translation replaces the text and the language and keeps the verse identity`() {
        val out = VerseLocalizer.apply(arnold, "hi", "\u0939\u093F\u0928\u094D\u0926\u0940 \u092A\u093E\u0920")
        assertEquals("\u0939\u093F\u0928\u094D\u0926\u0940 \u092A\u093E\u0920", out.translatedText)
        assertEquals("hi", out.languageCode)
        // What streaks, favourites and the journal point at, and the Sanskrit, are untouched.
        assertEquals(1101, out.id)
        assertEquals("sanskrit", out.originalText)
    }

    @Test fun `with a reference the credit line names the right author`() {
        val out = VerseLocalizer.apply(arnold, "hi", "text", "Bhagavad Gita 2.20")
        assertEquals("Bhagavad Gita 2.20", out.sourceReference)
    }

    @Test fun `without a reference the reference line is kept`() {
        assertEquals(arnold.sourceReference, VerseLocalizer.apply(arnold, "hi", "text").sourceReference)
    }

    @Test fun `no text or blank text leaves the verse exactly as it was`() {
        assertSame(arnold, VerseLocalizer.apply(arnold, "hi", null, "Bhagavad Gita 2.20"))
        assertSame(arnold, VerseLocalizer.apply(arnold, "hi", "   ", "Bhagavad Gita 2.20"))
    }
}
