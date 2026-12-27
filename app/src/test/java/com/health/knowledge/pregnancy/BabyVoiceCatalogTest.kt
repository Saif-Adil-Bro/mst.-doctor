package com.health.knowledge.pregnancy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BabyVoiceCatalogTest {

    @Test
    fun `catalog has at least thirty original baby voice messages`() {
        assertTrue(BabyVoiceCatalog.messages.size >= 30)
    }

    @Test
    fun `every baby voice message has a non empty title and body`() {
        BabyVoiceCatalog.messages.forEach { message ->
            assertTrue(message.id.isNotBlank())
            assertTrue(message.titleBn.isNotBlank())
            assertTrue(message.bodyBn.isNotBlank())
        }
    }

    @Test
    fun `baby voice rotation does not repeat until the whole list cycles`() {
        val pool = PregnancyNotificationLogic.dailyTipPool(currentWeek = 20)
        var shown = emptySet<String>()
        val seen = mutableListOf<String>()
        repeat(pool.size) {
            val selection = requireNotNull(PregnancyNotificationLogic.selectNextDailyTip(pool, shown))
            seen.add(selection.item.id)
            shown = selection.shownIds
        }
        assertEquals(pool.size, seen.distinct().size)
        // Cycle restarts cleanly.
        val restart = requireNotNull(PregnancyNotificationLogic.selectNextDailyTip(pool, shown))
        assertTrue(restart.item.id in pool.map { it.id })
    }
}
