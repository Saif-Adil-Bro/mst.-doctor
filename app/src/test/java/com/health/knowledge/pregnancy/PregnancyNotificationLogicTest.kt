package com.health.knowledge.pregnancy

import com.health.knowledge.habit.HabitScheduleCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class PregnancyNotificationLogicTest {

    private fun millisAt(year: Int, monthZeroBased: Int, day: Int, hour: Int, minute: Int): Long {
        return Calendar.getInstance().apply {
            set(year, monthZeroBased, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun `daily tip pool excludes caution items and is not empty`() {
        val pool = PregnancyNotificationLogic.dailyTipPool(currentWeek = 20)
        assertTrue(pool.isNotEmpty())
        assertTrue(pool.none { it.categoryBn == SmoronikaCatalog.CAT_CAUTION })
        // Every non-caution item is present exactly once.
        val expectedCount = SmoronikaCatalog.items.count { it.categoryBn != SmoronikaCatalog.CAT_CAUTION }
        assertEquals(expectedCount, pool.size)
        assertEquals(pool.size, pool.map { it.id }.distinct().size)
    }

    @Test
    fun `daily tip pool puts current week relevant items first`() {
        val week = 20
        val pool = PregnancyNotificationLogic.dailyTipPool(week)
        val firstRelevantIndex = pool.indexOfFirst { SmoronikaCatalog.isRelevantToWeek(it, week) }
        val lastRelevantIndex = pool.indexOfLast { SmoronikaCatalog.isRelevantToWeek(it, week) }
        assertTrue(firstRelevantIndex == 0)
        assertTrue(lastRelevantIndex >= firstRelevantIndex)
        // No relevant item appears after a non-relevant one.
        for (i in firstRelevantIndex..lastRelevantIndex) {
            assertTrue(SmoronikaCatalog.isRelevantToWeek(pool[i], week))
        }
    }

    @Test
    fun `daily tip rotation does not repeat until the whole list cycles`() {
        val pool = PregnancyNotificationLogic.dailyTipPool(currentWeek = 20)
        var shown = emptySet<String>()
        val seen = mutableListOf<String>()
        repeat(pool.size) {
            val selection = PregnancyNotificationLogic.selectNextDailyTip(pool, shown)
            assertNotNull(selection)
            seen.add(selection!!.item.id)
            shown = selection.shownIds
        }
        assertEquals("No item should repeat inside one cycle", pool.size, seen.distinct().size)
        assertEquals(pool.map { it.id }, seen)

        // Cycle restarts at the first item with a fresh shown set.
        val restart = PregnancyNotificationLogic.selectNextDailyTip(pool, shown)
        assertNotNull(restart)
        assertEquals(pool.first().id, restart!!.item.id)
        assertEquals(setOf(pool.first().id), restart.shownIds)
    }

    @Test
    fun `daily tip selection handles empty pool and skips already shown items`() {
        assertNull(PregnancyNotificationLogic.selectNextDailyTip(emptyList(), emptySet()))
        val pool = PregnancyNotificationLogic.dailyTipPool(currentWeek = null).take(3)
        val selection = PregnancyNotificationLogic.selectNextDailyTip(pool, setOf(pool[0].id))
        assertNotNull(selection)
        assertEquals(pool[1].id, selection!!.item.id)
        assertTrue(pool[1].id in selection.shownIds)
    }

    @Test
    fun `week update notifies once on increment and jumps to the latest week`() {
        assertEquals(
            PregnancyNotificationLogic.WeekUpdate.INITIALIZE,
            PregnancyNotificationLogic.decideWeekUpdate(lastNotifiedWeek = 0, currentWeek = 12)
        )
        assertEquals(
            PregnancyNotificationLogic.WeekUpdate.NOTIFY,
            PregnancyNotificationLogic.decideWeekUpdate(lastNotifiedWeek = 12, currentWeek = 13)
        )
        assertEquals(
            PregnancyNotificationLogic.WeekUpdate.NOTIFY,
            PregnancyNotificationLogic.decideWeekUpdate(lastNotifiedWeek = 12, currentWeek = 18)
        )
        assertEquals(
            PregnancyNotificationLogic.WeekUpdate.NONE,
            PregnancyNotificationLogic.decideWeekUpdate(lastNotifiedWeek = 13, currentWeek = 13)
        )
        assertEquals(
            PregnancyNotificationLogic.WeekUpdate.RESET,
            PregnancyNotificationLogic.decideWeekUpdate(lastNotifiedWeek = 20, currentWeek = 15)
        )
        assertEquals(
            PregnancyNotificationLogic.WeekUpdate.NONE,
            PregnancyNotificationLogic.decideWeekUpdate(lastNotifiedWeek = 12, currentWeek = 0)
        )
    }

    @Test
    fun `week notification text uses baby size catalog and Bengali digits`() {
        val text = PregnancyNotificationLogic.weekNotificationText(20)
        val size = BabySizeCatalog.forWeek(20)
        assertTrue(text.titleBn.isNotBlank())
        assertTrue(text.bodyBn.contains("শিশু এখন একটি ${size.nameBn}-এর সমান"))
        assertTrue(text.bodyBn.contains(BabySizeCatalog.formatLengthBn(size.lengthCm)))
        assertTrue(text.bodyBn.contains(BabySizeCatalog.formatWeightBn(size.weightGrams)))
        assertTrue(text.bodyBn.contains("২০"))
        // No Latin digits in the notification text.
        assertFalse(text.bodyBn.any { it in '0'..'9' })
        assertFalse(text.titleBn.any { it in '0'..'9' })
    }

    @Test
    fun `emotional medicine style only applies to pregnancy medication dose and follow-up`() {
        assertTrue(
            PregnancyNotificationLogic.shouldUseEmotionalMedicineStyle(
                habitId = "preg_folic_acid",
                category = HabitScheduleCalculator.CATEGORY_MEDICATION,
                phase = HabitScheduleCalculator.PHASE_EXACT_EVENT,
                emotionalEnabled = true
            )
        )
        assertTrue(
            PregnancyNotificationLogic.shouldUseEmotionalMedicineStyle(
                habitId = "preg_iron_calcium",
                category = HabitScheduleCalculator.CATEGORY_MEDICATION,
                phase = HabitScheduleCalculator.PHASE_MED_FOLLOWUP,
                emotionalEnabled = true
            )
        )
        // Toggle off returns to the previous plain wording.
        assertFalse(
            PregnancyNotificationLogic.shouldUseEmotionalMedicineStyle(
                habitId = "preg_folic_acid",
                category = HabitScheduleCalculator.CATEGORY_MEDICATION,
                phase = HabitScheduleCalculator.PHASE_EXACT_EVENT,
                emotionalEnabled = false
            )
        )
        // Non-pregnancy or non-medication habits are never changed.
        assertFalse(
            PregnancyNotificationLogic.shouldUseEmotionalMedicineStyle(
                habitId = "habit_default_morning_med",
                category = HabitScheduleCalculator.CATEGORY_MEDICATION,
                phase = HabitScheduleCalculator.PHASE_EXACT_EVENT,
                emotionalEnabled = true
            )
        )
        assertFalse(
            PregnancyNotificationLogic.shouldUseEmotionalMedicineStyle(
                habitId = "preg_water_hydration",
                category = HabitScheduleCalculator.CATEGORY_HYDRATION,
                phase = HabitScheduleCalculator.PHASE_EXACT_EVENT,
                emotionalEnabled = true
            )
        )
        // Pre-event reminders keep the plain wording.
        assertFalse(
            PregnancyNotificationLogic.shouldUseEmotionalMedicineStyle(
                habitId = "preg_folic_acid",
                category = HabitScheduleCalculator.CATEGORY_MEDICATION,
                phase = HabitScheduleCalculator.PHASE_PRE_EVENT,
                emotionalEnabled = true
            )
        )
    }

    @Test
    fun `emotional medicine text names the medicine and adds food note only when known`() {
        val folic = PregnancyNotificationLogic.emotionalMedicineText(
            habitTitle = "ফলিক অ্যাসিড ও ভিটামিন",
            habitId = "preg_folic_acid",
            phase = HabitScheduleCalculator.PHASE_EXACT_EVENT
        )
        assertEquals("আম্মু, এখন ওষুধ খাওয়ার সময় হয়েছে", folic.titleBn)
        assertTrue(folic.bodyBn.contains("ফলিক অ্যাসিড ও ভিটামিন"))
        assertTrue(folic.bodyBn.contains("রাতের খাবারের পর"))
        assertTrue(folic.spokenText.startsWith(folic.titleBn))
        assertTrue(folic.spokenText.contains(folic.bodyBn))

        val iron = PregnancyNotificationLogic.emotionalMedicineText(
            habitTitle = "আয়রন ও ক্যালসিয়াম",
            habitId = "preg_iron_calcium",
            phase = HabitScheduleCalculator.PHASE_EXACT_EVENT
        )
        assertTrue(iron.bodyBn.contains("আয়রন ও ক্যালসিয়াম"))
        assertNull(PregnancyNotificationLogic.foodTimingNoteBn("preg_iron_calcium"))
        assertFalse(iron.bodyBn.contains("খাবারের পর"))

        val followUp = PregnancyNotificationLogic.emotionalMedicineText(
            habitTitle = "ফলিক অ্যাসিড ও ভিটামিন",
            habitId = "preg_folic_acid",
            phase = HabitScheduleCalculator.PHASE_MED_FOLLOWUP
        )
        assertEquals("মা, একটু মনে করিয়ে দিই", followUp.titleBn)
        assertTrue(followUp.bodyBn.contains("খুব বেশি ভাবনার কিছু নেই"))
        assertTrue(followUp.bodyBn.contains("আর মনে করিয়ে দেব না"))
        // No Latin digits / dosage numbers in any medicine notification text.
        assertFalse(folic.bodyBn.any { it in '0'..'9' })
        assertFalse(iron.bodyBn.any { it in '0'..'9' })
        assertFalse(followUp.bodyBn.any { it in '0'..'9' })
    }

    @Test
    fun `not taken schedules one follow-up from main dose and stops after follow-up`() {
        val now = millisAt(2026, Calendar.JUNE, 15, 14, 0)
        val followUp = PregnancyNotificationLogic.computeFollowUpTriggerMillis(
            nowMillis = now,
            sleepDndEnabled = true,
            sleepStartHour = 23,
            sleepStartMinute = 0,
            sleepEndHour = 6,
            sleepEndMinute = 30
        )
        assertEquals(now + 30 * 60_000L, followUp)
        assertEquals(
            PregnancyNotificationLogic.NotTakenStep.SCHEDULE_FOLLOW_UP,
            PregnancyNotificationLogic.notTakenStep(HabitScheduleCalculator.PHASE_EXACT_EVENT)
        )
        assertEquals(
            PregnancyNotificationLogic.NotTakenStep.LOG_MISSED,
            PregnancyNotificationLogic.notTakenStep(HabitScheduleCalculator.PHASE_MED_FOLLOWUP)
        )
    }

    @Test
    fun `follow-up is suppressed inside sleep DND window`() {
        // 23:10 + 30 min = 23:40, inside the default 23:00-06:30 sleep window.
        val lateTap = millisAt(2026, Calendar.JUNE, 15, 23, 10)
        val suppressed = PregnancyNotificationLogic.computeFollowUpTriggerMillis(
            nowMillis = lateTap,
            sleepDndEnabled = true,
            sleepStartHour = 23,
            sleepStartMinute = 0,
            sleepEndHour = 6,
            sleepEndMinute = 30
        )
        assertNull(suppressed)

        // With sleep DND disabled the follow-up is scheduled.
        val allowed = PregnancyNotificationLogic.computeFollowUpTriggerMillis(
            nowMillis = lateTap,
            sleepDndEnabled = false,
            sleepStartHour = 23,
            sleepStartMinute = 0,
            sleepEndHour = 6,
            sleepEndMinute = 30
        )
        assertEquals(lateTap + 30 * 60_000L, allowed)
    }

    @Test
    fun `next daily trigger picks today or tomorrow and delays out of sleep window`() {
        val morning = millisAt(2026, Calendar.JUNE, 15, 8, 0)
        val todayNine = PregnancyNotificationLogic.nextDailyTriggerMillis(
            nowMillis = morning,
            targetHour = 9,
            targetMinute = 0,
            dndEnabled = true,
            sleepStartHour = 23,
            sleepStartMinute = 0,
            sleepEndHour = 6,
            sleepEndMinute = 30
        )
        val cal = Calendar.getInstance().apply { timeInMillis = todayNine }
        assertEquals(15, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(9, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal.get(Calendar.MINUTE))

        val evening = millisAt(2026, Calendar.JUNE, 15, 22, 0)
        val tomorrowNine = PregnancyNotificationLogic.nextDailyTriggerMillis(
            nowMillis = evening,
            targetHour = 9,
            targetMinute = 0,
            dndEnabled = true,
            sleepStartHour = 23,
            sleepStartMinute = 0,
            sleepEndHour = 6,
            sleepEndMinute = 30
        )
        val calTomorrow = Calendar.getInstance().apply { timeInMillis = tomorrowNine }
        assertEquals(16, calTomorrow.get(Calendar.DAY_OF_MONTH))
        assertEquals(9, calTomorrow.get(Calendar.HOUR_OF_DAY))

        // A target inside the sleep window is delayed to the sleep end time next morning.
        val lateTarget = PregnancyNotificationLogic.nextDailyTriggerMillis(
            nowMillis = evening,
            targetHour = 23,
            targetMinute = 30,
            dndEnabled = true,
            sleepStartHour = 23,
            sleepStartMinute = 0,
            sleepEndHour = 6,
            sleepEndMinute = 30
        )
        val calLate = Calendar.getInstance().apply { timeInMillis = lateTarget }
        assertEquals(16, calLate.get(Calendar.DAY_OF_MONTH))
        assertEquals(6, calLate.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, calLate.get(Calendar.MINUTE))
    }

    @Test
    fun `short tip body keeps the first sentence and caps long text`() {
        val short = PregnancyNotificationLogic.shortTipBody("প্রথম বাক্য। দ্বিতীয় বাক্য।")
        assertEquals("প্রথম বাক্য।", short)
        val long = PregnancyNotificationLogic.shortTipBody("ক".repeat(200) + "।", maxChars = 50)
        assertTrue(long.length <= 51)
        assertTrue(long.endsWith("…"))
    }
}
