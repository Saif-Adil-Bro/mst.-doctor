package com.health.knowledge.pregnancy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmoronikaCatalogTest {

    @Test
    fun `catalog has at least 36 items with non-empty fields and valid week ranges`() {
        val items = SmoronikaCatalog.items
        assertTrue("Expected at least 36 items but got ${items.size}", items.size >= 36)
        assertEquals("Item ids must be unique", items.map { it.id }.distinct().size, items.size)
        assertEquals("Titles must be unique", items.map { it.titleBn }.distinct().size, items.size)

        items.forEach { item ->
            assertTrue("Blank id", item.id.isNotBlank())
            assertTrue("Blank title for ${item.id}", item.titleBn.isNotBlank())
            assertTrue("Blank body for ${item.id}", item.bodyBn.isNotBlank())
            assertTrue("Blank category for ${item.id}", item.categoryBn.isNotBlank())
            assertTrue("Blank emoji for ${item.id}", item.emoji.isNotBlank())
            assertTrue("Category not in list for ${item.id}: ${item.categoryBn}", item.categoryBn in SmoronikaCatalog.categories)
            assertTrue("Week start out of range for ${item.id}: ${item.weekStart}", item.weekStart >= SmoronikaCatalog.MIN_WEEK)
            assertTrue("Week end out of range for ${item.id}: ${item.weekEnd}", item.weekEnd <= SmoronikaCatalog.MAX_WEEK)
            assertTrue("Week range reversed for ${item.id}", item.weekStart <= item.weekEnd)
        }
    }

    @Test
    fun `catalog covers all categories and the whole journey`() {
        val items = SmoronikaCatalog.items
        SmoronikaCatalog.categories.forEach { category ->
            assertTrue("No items for category $category", items.any { it.categoryBn == category })
        }
        // Trimester 1, 2, 3, delivery preparation and newborn days are all represented.
        assertTrue(items.any { it.weekEnd <= 13 })
        assertTrue(items.any { it.weekStart in 14..27 })
        assertTrue(items.any { it.weekStart in 28..40 && it.weekEnd <= 40 })
        assertTrue(items.any { it.categoryBn == SmoronikaCatalog.CAT_DELIVERY_PREP })
        assertTrue(items.any { it.categoryBn == SmoronikaCatalog.CAT_NEWBORN })
    }

    @Test
    fun `each body has 3 to 6 sentences`() {
        SmoronikaCatalog.items.forEach { item ->
            val sentenceCount = item.bodyBn.count { it == '।' || it == '?' || it == '!' }
            assertTrue(
                "Body sentence count for ${item.id} should be 3..6 but was $sentenceCount",
                sentenceCount in 3..6
            )
        }
    }

    @Test
    fun `caution items tell the mother to contact a doctor or hospital`() {
        val cautionItems = SmoronikaCatalog.items.filter { it.categoryBn == SmoronikaCatalog.CAT_CAUTION }
        assertTrue(cautionItems.isNotEmpty())
        cautionItems.forEach { item ->
            assertTrue(
                "Caution item ${item.id} must mention doctor or hospital",
                item.bodyBn.contains("চিকিৎসক") || item.bodyBn.contains("হাসপাতাল")
            )
        }
    }

    @Test
    fun `week range label uses Bengali digits`() {
        val multiWeek = SmoronikaItem(
            id = "test",
            titleBn = "শিরোনাম",
            bodyBn = "লেখা।",
            weekStart = 5,
            weekEnd = 8,
            categoryBn = SmoronikaCatalog.CAT_FOOD,
            emoji = "🥣"
        )
        assertEquals("সপ্তাহ ৫–৮", SmoronikaCatalog.weekRangeLabelBn(multiWeek))
        val singleWeek = multiWeek.copy(weekStart = 6, weekEnd = 6)
        assertEquals("সপ্তাহ ৬", SmoronikaCatalog.weekRangeLabelBn(singleWeek))
    }

    @Test
    fun `ordering puts current week items first then the rest in week order`() {
        val items = SmoronikaCatalog.items
        val currentWeek = 24
        val ordered = SmoronikaCatalog.orderedForWeek(items, currentWeek)

        val relevant = ordered.filter { SmoronikaCatalog.isRelevantToWeek(it, currentWeek) }
        val rest = ordered.filterNot { SmoronikaCatalog.isRelevantToWeek(it, currentWeek) }
        assertTrue(relevant.isNotEmpty())
        assertTrue(rest.isNotEmpty())
        assertEquals(relevant + rest, ordered)
        assertEquals(relevant.size, ordered.indexOfFirst { it in rest })

        // Each group is sorted by week range.
        val weekComparator = compareBy<SmoronikaItem>({ it.weekStart }, { it.weekEnd }, { it.id })
        assertEquals(relevant.sortedWith(weekComparator), relevant)
        assertEquals(rest.sortedWith(weekComparator), rest)
    }

    @Test
    fun `ordering without a profile week keeps all items in week order`() {
        val ordered = SmoronikaCatalog.orderedForWeek(SmoronikaCatalog.items, null)
        assertEquals(
            SmoronikaCatalog.items.sortedWith(compareBy({ it.weekStart }, { it.weekEnd }, { it.id })),
            ordered
        )
        assertFalse(ordered.any { SmoronikaCatalog.isRelevantToWeek(it, null) })
    }

    @Test
    fun `search matches title and body and handles blank query`() {
        val sample = SmoronikaCatalog.items.first()
        assertTrue(SmoronikaCatalog.matchesQuery(sample, ""))
        assertTrue(SmoronikaCatalog.matchesQuery(sample, "   "))
        assertTrue(SmoronikaCatalog.matchesQuery(sample, sample.titleBn.take(6)))
        assertTrue(SmoronikaCatalog.matchesQuery(sample, sample.bodyBn.take(6)))
        assertFalse(SmoronikaCatalog.matchesQuery(sample, "অসম্ভববিশেষকিছুনেই"))
    }

    @Test
    fun `pagination page size is 10 and disclaimer is present`() {
        assertEquals(10, SmoronikaCatalog.PAGE_SIZE)
        assertTrue(SmoronikaCatalog.items.size > SmoronikaCatalog.PAGE_SIZE)
        assertTrue(SmoronikaCatalog.DISCLAIMER_BN.contains("চিকিৎসকের পরামর্শ"))
    }
}
