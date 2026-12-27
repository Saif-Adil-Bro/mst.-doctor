package com.health.knowledge.pregnancy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BabySizeCatalogTest {

    @Test
    fun `every week from 4 to 40 is present exactly once with valid values`() {
        val weeks = BabySizeCatalog.entries.map { it.week }
        assertEquals((4..40).toList(), weeks)
        BabySizeCatalog.entries.forEach { info ->
            assertTrue("Name must not be blank for week ${info.week}", info.nameBn.isNotBlank())
            assertTrue("Emoji must not be blank for week ${info.week}", info.emoji.isNotBlank())
            assertTrue("Length must be positive for week ${info.week}", info.lengthCm > 0.0)
            assertTrue("Weight must be positive for week ${info.week}", info.weightGrams > 0.0)
        }
    }

    @Test
    fun `length and weight are non-decreasing from week 4 to 40`() {
        val ordered = BabySizeCatalog.entries.sortedBy { it.week }
        for (i in 1 until ordered.size) {
            val prev = ordered[i - 1]
            val curr = ordered[i]
            assertTrue(
                "Length decreased at week ${curr.week}: ${prev.lengthCm} -> ${curr.lengthCm}",
                curr.lengthCm >= prev.lengthCm
            )
            assertTrue(
                "Weight decreased at week ${curr.week}: ${prev.weightGrams} -> ${curr.weightGrams}",
                curr.weightGrams >= prev.weightGrams
            )
        }
    }

    @Test
    fun `weeks below 4 and above 40 clamp to the nearest table entry`() {
        val week4 = BabySizeCatalog.forWeek(4)
        assertEquals(week4, BabySizeCatalog.forWeek(1))
        assertEquals(week4, BabySizeCatalog.forWeek(-3))
        assertEquals(week4, BabySizeCatalog.forWeek(0))

        val week40 = BabySizeCatalog.forWeek(40)
        assertEquals(week40, BabySizeCatalog.forWeek(41))
        assertEquals(week40, BabySizeCatalog.forWeek(45))
        assertEquals(week40, BabySizeCatalog.forWeek(99))
    }

    @Test
    fun `formatting uses Bengali digits and kg or gram units`() {
        assertEquals("২৫.৬ সেমি", BabySizeCatalog.formatLengthBn(25.6))
        assertEquals("০.১ সেমি", BabySizeCatalog.formatLengthBn(0.1))
        assertEquals("১০ সেমি", BabySizeCatalog.formatLengthBn(10.0))
        assertEquals("৬৬০ গ্রাম", BabySizeCatalog.formatWeightBn(660.0))
        assertEquals("১.৫ কেজি", BabySizeCatalog.formatWeightBn(1502.0))
        assertEquals("৩.৫ কেজি", BabySizeCatalog.formatWeightBn(3462.0))
    }

    @Test
    fun `month day equivalent and progress helpers use Bengali digits`() {
        assertEquals("০ মাস ১ দিন", PregnancyDashboardFormat.monthDayEquivalentBn(1))
        assertEquals("৬ মাস ১০ দিন", PregnancyDashboardFormat.monthDayEquivalentBn(190))
        assertEquals("৯ মাস ৯ দিন", PregnancyDashboardFormat.monthDayEquivalentBn(279))
        assertEquals(0, BabySizeCatalog.progressToward40WeeksPercent(0))
        assertEquals(50, BabySizeCatalog.progressToward40WeeksPercent(140))
        assertEquals(100, BabySizeCatalog.progressToward40WeeksPercent(280))
        assertEquals(100, BabySizeCatalog.progressToward40WeeksPercent(300))
    }

    @Test
    fun `daily advice catalog has at least 14 original items and is deterministic by date`() {
        assertTrue(DailyAdviceCatalog.items.size >= 14)
        assertTrue(DailyAdviceCatalog.items.all { it.textBn.isNotBlank() })
        assertEquals(
            DailyAdviceCatalog.items.map { it.id }.distinct().size,
            DailyAdviceCatalog.items.size
        )

        val first = DailyAdviceCatalog.forDay(2026, 200, 2)
        val second = DailyAdviceCatalog.forDay(2026, 200, 2)
        assertEquals(first, second)

        val firstTrim = DailyAdviceCatalog.forDay(2026, 50, 1)
        assertTrue(firstTrim.trimester == 0 || firstTrim.trimester == 1)
        val thirdTrim = DailyAdviceCatalog.forDay(2026, 50, 3)
        assertTrue(thirdTrim.trimester == 0 || thirdTrim.trimester == 3)

        // Different days should rotate through the pool rather than always repeating one item
        val picks = (1..14).map { DailyAdviceCatalog.forDay(2026, it, 0).id }.toSet()
        assertTrue(picks.size > 1)
    }

    @Test
    fun `weight input parses English and Bengali digits and rejects invalid values`() {
        val english = PregnancyDashboardFormat.parseWeightKg("62.5")
        val bengali = PregnancyDashboardFormat.parseWeightKg("৬২.৫")
        assertTrue(english != null && kotlin.math.abs(english - 62.5f) < 0.001f)
        assertTrue(bengali != null && kotlin.math.abs(bengali - 62.5f) < 0.001f)
        assertNull(PregnancyDashboardFormat.parseWeightKg(""))
        assertNull(PregnancyDashboardFormat.parseWeightKg("abc"))
        assertNull(PregnancyDashboardFormat.parseWeightKg("10"))
        assertNull(PregnancyDashboardFormat.parseWeightKg("300"))
        assertTrue(PregnancyDashboardFormat.parseWeightKg("55") != null)
    }

    @Test
    fun `hospital bag and baby name catalogs are populated with unique ids`() {
        assertTrue(HospitalBagCatalog.size >= 12)
        assertEquals(HospitalBagCatalog.map { it.id }.distinct().size, HospitalBagCatalog.size)
        assertTrue(HospitalBagCatalog.all { it.labelBn.isNotBlank() && it.categoryBn.isNotBlank() })

        assertTrue(BabyNameCatalog.size >= 20)
        assertEquals(BabyNameCatalog.map { it.id }.distinct().size, BabyNameCatalog.size)
        assertTrue(BabyNameCatalog.any { it.gender == "BOY" })
        assertTrue(BabyNameCatalog.any { it.gender == "GIRL" })
        assertTrue(BabyNameCatalog.all { it.nameBn.isNotBlank() && it.meaningBn.isNotBlank() })
    }
}
