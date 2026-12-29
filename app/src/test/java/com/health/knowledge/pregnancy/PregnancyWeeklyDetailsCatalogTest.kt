package com.health.knowledge.pregnancy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PregnancyWeeklyDetailsCatalogTest {

    @Test
    fun allWeeks4To40_presentWithCompleteOriginalSections() {
        assertEquals(37, PregnancyWeeklyDetailsCatalog.entries.size)

        val expectedWeeks = (BabySizeCatalog.MIN_WEEK..BabySizeCatalog.MAX_WEEK).toList()
        assertEquals(expectedWeeks, PregnancyWeeklyDetailsCatalog.entries.map { it.week })

        PregnancyWeeklyDetailsCatalog.entries.forEach { detail ->
            assertTrue(
                "Week ${detail.week} should have >= 3 babyChangesBn bullets",
                detail.babyChangesBn.size >= 3 && detail.babyChangesBn.all { it.isNotBlank() }
            )
            assertTrue(
                "Week ${detail.week} should have >= 3 motherChangesBn bullets",
                detail.motherChangesBn.size >= 3 && detail.motherChangesBn.all { it.isNotBlank() }
            )
            assertTrue(
                "Week ${detail.week} should have >= 3 commonSymptomsBn bullets",
                detail.commonSymptomsBn.size >= 3 && detail.commonSymptomsBn.all { it.isNotBlank() }
            )
            assertTrue(
                "Week ${detail.week} should have >= 3 guidanceBn bullets",
                detail.guidanceBn.size >= 3 && detail.guidanceBn.all { it.isNotBlank() }
            )
            assertTrue(
                "Week ${detail.week} should have >= 3 warningSignsBn bullets",
                detail.warningSignsBn.size >= 3 && detail.warningSignsBn.all { it.isNotBlank() }
            )
        }
    }

    @Test
    fun forWeek_clampsOutOfRangeSafely() {
        assertEquals(4, PregnancyWeeklyDetailsCatalog.forWeek(1).week)
        assertEquals(4, PregnancyWeeklyDetailsCatalog.forWeek(0).week)
        assertEquals(4, PregnancyWeeklyDetailsCatalog.forWeek(-5).week)
        assertEquals(40, PregnancyWeeklyDetailsCatalog.forWeek(41).week)
        assertEquals(40, PregnancyWeeklyDetailsCatalog.forWeek(99).week)
    }

    @Test
    fun buildFullNarrationBn_includesAllSectionsAndStaysWithinAndroidTtsLimit() {
        for (week in BabySizeCatalog.MIN_WEEK..BabySizeCatalog.MAX_WEEK) {
            val narration = PregnancyWeeklyDetailsCatalog.buildFullNarrationBn(week)
            val babySize = BabySizeCatalog.forWeek(week)

            assertTrue("Week $week narration missing page title", narration.contains(PregnancyWeeklyDetailsCatalog.PAGE_TITLE_BN))
            assertTrue("Week $week narration missing fruit comparison", narration.contains(babySize.nameBn))
            assertTrue("Week $week narration missing শিশুর পরিবর্তন", narration.contains("শিশুর পরিবর্তন"))
            assertTrue("Week $week narration missing মায়ের পরিবর্তন", narration.contains("মায়ের পরিবর্তন"))
            assertTrue("Week $week narration missing সাধারণ লক্ষণ", narration.contains("সাধারণ লক্ষণ"))
            assertTrue("Week $week narration missing নির্দেশনা", narration.contains("নির্দেশনা"))
            assertTrue("Week $week narration missing doctor warning section", narration.contains("সতর্কতা লক্ষণ"))
            assertTrue("Week $week narration missing disclaimer", narration.contains(PregnancyWeeklyDetailsCatalog.MEDICAL_DISCLAIMER_BN))
            assertTrue(
                "Week $week narration length (${narration.length}) exceeds Android TTS 4000-char limit",
                narration.length < 4000
            )
        }
    }

    @Test
    fun catalogText_hasZeroBengaliTrimesterMisspellings() {
        val allText = buildString {
            append(PregnancyWeeklyDetailsCatalog.PAGE_TITLE_BN)
            append(PregnancyWeeklyDetailsCatalog.MEDICAL_DISCLAIMER_BN)
            PregnancyWeeklyDetailsCatalog.entries.forEach { d ->
                append(d.babyChangesBn.joinToString(" "))
                append(d.motherChangesBn.joinToString(" "))
                append(d.commonSymptomsBn.joinToString(" "))
                append(d.guidanceBn.joinToString(" "))
                append(d.warningSignsBn.joinToString(" "))
            }
        }
        assertFalse("Misspelling ট্রৈমাসিক found in weekly details catalog", allText.contains("ট্রৈমাসিক"))
    }
}
