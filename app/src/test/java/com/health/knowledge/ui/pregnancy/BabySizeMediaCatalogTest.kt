package com.health.knowledge.ui.pregnancy

import com.health.knowledge.pregnancy.BabySizeCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BabySizeMediaCatalogTest {

    @Test
    fun `every week from 4 to 40 maps to a distinct bundled fruit drawable`() {
        val fruitResIds = (BabySizeCatalog.MIN_WEEK..BabySizeCatalog.MAX_WEEK).map { week ->
            BabySizeMediaCatalog.fruitDrawableForWeek(week)
        }
        assertEquals(37, fruitResIds.size)
        assertEquals(
            "Every pregnancy week 4..40 must have its own distinct fruit drawable",
            37,
            fruitResIds.distinct().size
        )
        assertTrue(fruitResIds.all { it != 0 })
    }

    @Test
    fun `fetus illustrations progress monotonically across 5 distinct stages`() {
        val stages = (BabySizeCatalog.MIN_WEEK..BabySizeCatalog.MAX_WEEK).map { week ->
            BabySizeMediaCatalog.fetusStageIndexForWeek(week)
        }
        assertEquals(setOf(1, 2, 3, 4, 5), stages.toSet())
        for (i in 1 until stages.size) {
            assertTrue("Stage decreased at index $i", stages[i] >= stages[i - 1])
        }

        val stageDrawables = (BabySizeCatalog.MIN_WEEK..BabySizeCatalog.MAX_WEEK).map { week ->
            BabySizeMediaCatalog.fetusDrawableForWeek(week)
        }.distinct()
        assertEquals(5, stageDrawables.size)
        assertTrue(stageDrawables.all { it != 0 })
    }

    @Test
    fun `out of range weeks clamp gracefully and captions use accurate Bangla spelling`() {
        assertEquals(
            BabySizeMediaCatalog.fruitDrawableForWeek(4),
            BabySizeMediaCatalog.fruitDrawableForWeek(1)
        )
        assertEquals(
            BabySizeMediaCatalog.fruitDrawableForWeek(40),
            BabySizeMediaCatalog.fruitDrawableForWeek(45)
        )
        assertEquals(
            BabySizeMediaCatalog.fetusDrawableForWeek(4),
            BabySizeMediaCatalog.fetusDrawableForWeek(-2)
        )
        assertEquals(
            BabySizeMediaCatalog.fetusDrawableForWeek(40),
            BabySizeMediaCatalog.fetusDrawableForWeek(99)
        )

        (BabySizeCatalog.MIN_WEEK..BabySizeCatalog.MAX_WEEK).forEach { week ->
            val scale = BabySizeMediaCatalog.fetusScaleForWeek(week)
            assertTrue("Scale out of expected visual range for week $week: $scale", scale in 0.85f..1.10f)
            val caption = BabySizeMediaCatalog.stageCaptionBn(week)
            assertTrue(caption.isNotBlank())
            assertFalse("Wrong spelling ট্রৈমাসিক found", caption.contains("ট্রৈমাসিক"))
        }
    }
}
