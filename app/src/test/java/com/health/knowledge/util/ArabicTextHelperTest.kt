package com.health.knowledge.util

import androidx.compose.ui.text.font.FontFamily
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArabicTextHelperTest {

    @Test
    fun pureBengaliTextHasNoArabicSpans() {
        val bengali = "মধু ও কালোজিরা প্রাকৃতিক পুষ্টিগুণ সমৃদ্ধ খাবার।"
        assertFalse(ArabicTextHelper.containsArabic(bengali))
        assertFalse(ArabicTextHelper.isStandaloneArabic(bengali))

        val annotated = ArabicTextHelper.buildMultilingualAnnotatedString(
            text = bengali,
            arabicFontFamily = FontFamily.Cursive
        )
        assertEquals(bengali, annotated.text)
        assertTrue(annotated.spanStyles.isEmpty())
    }

    @Test
    fun standaloneArabicDetectedWithoutBengali() {
        val arabic = "عَلَيْكُمْ بِهَذِهِ الْحَبَّةِ السَّوْدَاءِ"
        assertTrue(ArabicTextHelper.containsArabic(arabic))
        assertTrue(ArabicTextHelper.isStandaloneArabic(arabic))
    }

    @Test
    fun mixedBengaliAndArabicStylesOnlyArabicRun() {
        val mixed = "গ্রন্থ: আত-তিব্বুন নববী (إكرام الطب النبوي) — ইমাম ইবনুল কাইয়্যিম"
        assertTrue(ArabicTextHelper.containsArabic(mixed))
        assertFalse(ArabicTextHelper.isStandaloneArabic(mixed))

        val markerFont = FontFamily.Cursive
        val annotated = ArabicTextHelper.buildMultilingualAnnotatedString(
            text = mixed,
            arabicFontFamily = markerFont
        )

        assertEquals(1, annotated.spanStyles.size)
        val span = annotated.spanStyles.first()
        assertEquals(markerFont, span.item.fontFamily)
        assertEquals("إكرام الطب النبوي", annotated.text.substring(span.start, span.end))
    }
}
