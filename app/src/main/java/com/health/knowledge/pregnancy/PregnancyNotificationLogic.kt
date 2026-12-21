package com.health.knowledge.pregnancy

import com.health.knowledge.habit.HabitScheduleCalculator
import java.util.Calendar

/**
 * Pure, unit-testable rules for the pregnancy emotional notifications:
 * medicine reminder wording and follow-up decisions, daily স্মরণিকা tip rotation,
 * weekly growth notification detection and sleep-DND timing.
 */
object PregnancyNotificationLogic {

    const val FOLLOW_UP_DELAY_MINS = 30
    const val FOLLOW_UP_FINALIZE_GRACE_MINS = 30
    const val MED_SNOOZE_MINS = 15
    const val DEFAULT_DAILY_TIP_HOUR = 9
    const val DEFAULT_DAILY_TIP_MINUTE = 0
    const val DEFAULT_WEEK_HOUR = 9
    const val DEFAULT_WEEK_MINUTE = 0

    private const val DAY_MILLIS = 86_400_000L

    /** Pregnancy reminder preset ids that are medicine / supplement habits. */
    private val pregnancyMedicationHabitIds: Set<String> by lazy {
        PregnancyPlannerEngine.reminderPresets
            .filter { it.category == HabitScheduleCalculator.CATEGORY_MEDICATION }
            .map { it.id }
            .toSet()
    }

    /** Food timing that is already part of the preset wording, when known. */
    private val medicationFoodNoteByHabitId: Map<String, String> = mapOf(
        "preg_folic_acid" to "রাতের খাবারের পর"
    )

    fun isPregnancyMedicationHabit(habitId: String, category: String): Boolean {
        return category == HabitScheduleCalculator.CATEGORY_MEDICATION &&
            habitId in pregnancyMedicationHabitIds
    }

    /**
     * Emotional medicine style applies to the main dose reminder (EXACT_EVENT) and its
     * gentle follow-up (MED_FOLLOWUP). Pre-event reminders keep the plain wording.
     */
    fun shouldUseEmotionalMedicineStyle(
        habitId: String,
        category: String,
        phase: String,
        emotionalEnabled: Boolean
    ): Boolean {
        if (!emotionalEnabled) return false
        if (!isPregnancyMedicationHabit(habitId, category)) return false
        return phase == HabitScheduleCalculator.PHASE_EXACT_EVENT ||
            phase == HabitScheduleCalculator.PHASE_MED_FOLLOWUP
    }

    fun foodTimingNoteBn(habitId: String): String? = medicationFoodNoteByHabitId[habitId]

    data class EmotionalMedicineText(
        val titleBn: String,
        val bodyBn: String
    ) {
        /** Spoken TTS text uses the same emotional wording as the notification. */
        val spokenText: String get() = "$titleBn। $bodyBn"
    }

    fun emotionalMedicineText(
        habitTitle: String,
        habitId: String,
        phase: String,
        femaleProfile: Boolean = true
    ): EmotionalMedicineText {
        val foodNote = foodTimingNoteBn(habitId)
        val foodPhrase = if (foodNote != null) "$foodNote নেওয়ার কথা মনে রেখো। " else ""
        return if (phase == HabitScheduleCalculator.PHASE_MED_FOLLOWUP) {
            EmotionalMedicineText(
                titleBn = if (femaleProfile) "মা, একটু মনে করিয়ে দিই" else "একটু মনে করিয়ে দিই",
                bodyBn = "${habitTitle} এখনো খাওয়া হয়নি। ${foodPhrase}খুব বেশি ভাবনার কিছু নেই—যদি খেয়ে থাকো, '✅ খেয়েছি' চেপে দাও। আজকের মতো আর মনে করিয়ে দেব না।"
            )
        } else {
            EmotionalMedicineText(
                titleBn = if (femaleProfile) "আম্মু, এখন ওষুধ খাওয়ার সময় হয়েছে" else "এখন ওষুধ খাওয়ার সময় হয়েছে",
                bodyBn = if (femaleProfile) {
                    "আজকের ওষুধ: ${habitTitle}। ${foodPhrase}একটু পানি নিয়ে ধীরে খেয়ে নাও, তারপর '✅ খেয়েছি' চেপে দাও। তুমি নিজের যত্ন নিচ্ছ, এটাই শিশুর জন্য সবচেয়ে বড় পাওয়া।"
                } else {
                    "আজকের ওষুধ: ${habitTitle}। ${foodPhrase}একটু পানি নিয়ে ধীরে খেয়ে নাও, তারপর '✅ খেয়েছি' চেপে দাও। নিজের যত্ন নেওয়া শিশুর জন্য গুরুত্বপূর্ণ।"
                }
            )
        }
    }

    fun emotionalMedicineText(
        habitTitle: String,
        habitId: String,
        phase: String,
        gender: String
    ): EmotionalMedicineText = emotionalMedicineText(
        habitTitle = habitTitle,
        habitId = habitId,
        phase = phase,
        femaleProfile = gender == "FEMALE" || gender.equals("female", ignoreCase = true)
    )

    /**
     * "❌ খাইনি" from the main dose schedules ONE gentle follow-up after 30 minutes.
     * "❌ খাইনি" on that follow-up stops all reminders for the dose and logs it as missed.
     * Inside the sleep-DND window the follow-up is suppressed and the dose is logged missed.
     */
    fun computeFollowUpTriggerMillis(
        nowMillis: Long,
        sleepDndEnabled: Boolean,
        sleepStartHour: Int,
        sleepStartMinute: Int,
        sleepEndHour: Int,
        sleepEndMinute: Int
    ): Long? {
        val triggerMillis = nowMillis + FOLLOW_UP_DELAY_MINS * 60_000L
        if (sleepDndEnabled && HabitScheduleCalculator.isInsideSleepWindow(
                triggerTimeMillis = triggerMillis,
                sleepStartHour = sleepStartHour,
                sleepStartMinute = sleepStartMinute,
                sleepEndHour = sleepEndHour,
                sleepEndMinute = sleepEndMinute
            )
        ) {
            return null
        }
        return triggerMillis
    }

    enum class NotTakenStep { SCHEDULE_FOLLOW_UP, LOG_MISSED }

    fun notTakenStep(phase: String): NotTakenStep {
        return if (phase == HabitScheduleCalculator.PHASE_MED_FOLLOWUP) {
            NotTakenStep.LOG_MISSED
        } else {
            NotTakenStep.SCHEDULE_FOLLOW_UP
        }
    }

    // ── Daily স্মরণিকা tip rotation ──────────────────────────────────────────

    /**
     * Daily tip pool: danger-sign (সতর্কতা) items are never pushed as notifications.
     * Items relevant to the current week come first, then the rest in week order.
     */
    fun dailyTipPool(currentWeek: Int?): List<BabyVoiceMessage> {
        val safe = BabyVoiceCatalog.messages
        return BabyVoiceCatalog.orderedForWeek(safe, currentWeek)
    }

    data class DailyTipSelection(
        val item: BabyVoiceMessage,
        val shownIds: Set<String>
    )

    /**
     * Picks the first item in [pool] that has not been shown in this cycle.
     * When every item has been shown, the cycle restarts with the first item.
     */
    fun selectNextDailyTip(
        pool: List<BabyVoiceMessage>,
        shownIds: Set<String>
    ): DailyTipSelection? {
        if (pool.isEmpty()) return null
        val next = pool.firstOrNull { it.id !in shownIds }
        return if (next != null) {
            DailyTipSelection(next, shownIds + next.id)
        } else {
            val first = pool.first()
            DailyTipSelection(first, setOf(first.id))
        }
    }

    /** Short notification body: first sentence, capped to a readable length. */
    fun shortTipBody(bodyBn: String, maxChars: Int = 120): String {
        val clean = bodyBn.replace(Regex("\\s+"), " ").trim()
        if (clean.isEmpty()) return clean
        val firstEnd = clean.indexOf('।')
        val sentence = if (firstEnd in 1 until maxChars) clean.substring(0, firstEnd + 1) else clean
        return if (sentence.length > maxChars) sentence.take(maxChars).trimEnd() + "…" else sentence
    }

    /** Spoken TTS text for the daily baby-voice tip: title plus the first sentence only. */
    fun spokenDailyTipText(message: BabyVoiceMessage): String {
        return "${message.titleBn}। ${shortTipBody(message.bodyBn)}"
    }

    // ── New week notification ─────────────────────────────────────────────────

    enum class WeekUpdate { NONE, INITIALIZE, NOTIFY, RESET }

    /**
     * Decides what to do when the weekly check fires.
     * - First check stores a baseline without notifying.
     * - Week increased by one or more (even after days without opening the app):
     *   notify once for the current (latest) week only.
     * - Week moved backwards (date edited): reset the baseline without notifying.
     */
    fun decideWeekUpdate(lastNotifiedWeek: Int, currentWeek: Int): WeekUpdate {
        if (currentWeek <= 0) return WeekUpdate.NONE
        if (lastNotifiedWeek <= 0) return WeekUpdate.INITIALIZE
        return when {
            currentWeek > lastNotifiedWeek -> WeekUpdate.NOTIFY
            currentWeek < lastNotifiedWeek -> WeekUpdate.RESET
            else -> WeekUpdate.NONE
        }
    }

    data class WeekNotificationText(
        val titleBn: String,
        val bodyBn: String
    )

    fun weekNotificationText(week: Int): WeekNotificationText {
        val safeWeek = week.coerceIn(SmoronikaCatalog.MIN_WEEK, SmoronikaCatalog.MAX_WEEK)
        val size = BabySizeCatalog.forWeek(safeWeek)
        val weekBn = HabitScheduleCalculator.toBengaliDigits(safeWeek.toString())
        return WeekNotificationText(
            titleBn = "মা, নতুন একটি সপ্তাহের শুরু!",
            bodyBn = "সপ্তাহ $weekBn চলছে। শিশু এখন একটি ${size.nameBn}-এর সমান। গড় দৈর্ঘ্য ${BabySizeCatalog.formatLengthBn(size.lengthCm)}, গড় ওজন ${BabySizeCatalog.formatWeightBn(size.weightGrams)}।"
        )
    }

    // ── Sleep-DND aware scheduling ────────────────────────────────────────────

    /**
     * If [triggerMillis] falls inside the sleep-DND window, moves it to the next
     * sleep-window end time. Otherwise returns it unchanged.
     */
    fun adjustForSleepDnd(
        triggerMillis: Long,
        dndEnabled: Boolean,
        sleepStartHour: Int,
        sleepStartMinute: Int,
        sleepEndHour: Int,
        sleepEndMinute: Int
    ): Long {
        if (!dndEnabled) return triggerMillis
        if (!HabitScheduleCalculator.isInsideSleepWindow(
                triggerTimeMillis = triggerMillis,
                sleepStartHour = sleepStartHour,
                sleepStartMinute = sleepStartMinute,
                sleepEndHour = sleepEndHour,
                sleepEndMinute = sleepEndMinute
            )
        ) {
            return triggerMillis
        }
        val endCal = Calendar.getInstance().apply {
            timeInMillis = triggerMillis
            set(Calendar.HOUR_OF_DAY, sleepEndHour.coerceIn(0, 23))
            set(Calendar.MINUTE, sleepEndMinute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= triggerMillis) add(Calendar.DAY_OF_YEAR, 1)
        }
        return endCal.timeInMillis
    }

    /** Next trigger for a daily time-of-day notification, shifted out of sleep-DND. */
    fun nextDailyTriggerMillis(
        nowMillis: Long,
        targetHour: Int,
        targetMinute: Int,
        dndEnabled: Boolean,
        sleepStartHour: Int,
        sleepStartMinute: Int,
        sleepEndHour: Int,
        sleepEndMinute: Int
    ): Long {
        val targetCal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, targetHour.coerceIn(0, 23))
            set(Calendar.MINUTE, targetMinute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis) add(Calendar.DAY_OF_YEAR, 1)
        }
        val adjusted = adjustForSleepDnd(
            triggerMillis = targetCal.timeInMillis,
            dndEnabled = dndEnabled,
            sleepStartHour = sleepStartHour,
            sleepStartMinute = sleepStartMinute,
            sleepEndHour = sleepEndHour,
            sleepEndMinute = sleepEndMinute
        )
        return if (adjusted > nowMillis) {
            adjusted
        } else {
            adjustForSleepDnd(
                triggerMillis = targetCal.timeInMillis + DAY_MILLIS,
                dndEnabled = dndEnabled,
                sleepStartHour = sleepStartHour,
                sleepStartMinute = sleepStartMinute,
                sleepEndHour = sleepEndHour,
                sleepEndMinute = sleepEndMinute
            )
        }
    }
}
