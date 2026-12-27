package com.health.knowledge.pregnancy

import androidx.compose.runtime.Immutable
import com.health.knowledge.habit.HabitScheduleCalculator
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Approximate average fetal size for a pregnancy week.
 * Length is in centimetres and weight is in grams.
 */
@Immutable
data class BabySizeInfo(
    val week: Int,
    val nameBn: String,
    val emoji: String,
    val lengthCm: Double,
    val weightGrams: Double
)

/**
 * Average baby size table for weeks 4 to 40.
 * Values are standard approximate averages; every baby grows differently.
 */
object BabySizeCatalog {

    const val MIN_WEEK = 4
    const val MAX_WEEK = 40

    val entries: List<BabySizeInfo> = listOf(
        BabySizeInfo(4, "পোস্ত দানা", "🌱", 0.1, 0.4),
        BabySizeInfo(5, "তিল", "🌾", 0.3, 0.5),
        BabySizeInfo(6, "মসুর ডাল", "🫘", 0.6, 0.8),
        BabySizeInfo(7, "ব্লুবেরি", "🫐", 1.1, 1.0),
        BabySizeInfo(8, "রাজমা", "🫘", 1.6, 2.0),
        BabySizeInfo(9, "আঙুর", "🍇", 2.3, 3.0),
        BabySizeInfo(10, "কমলা", "🍊", 3.1, 4.0),
        BabySizeInfo(11, "স্ট্রবেরি", "🍓", 4.1, 7.0),
        BabySizeInfo(12, "কাগজি লেবু", "🍋", 5.4, 14.0),
        BabySizeInfo(13, "মটরশুঁটি", "🫛", 7.4, 23.0),
        BabySizeInfo(14, "লেবু", "🍋", 8.7, 43.0),
        BabySizeInfo(15, "আপেল", "🍎", 10.1, 70.0),
        BabySizeInfo(16, "অ্যাভোকাডো", "🥑", 11.6, 100.0),
        BabySizeInfo(17, "নাশপাতি", "🍐", 13.0, 140.0),
        BabySizeInfo(18, "মিষ্টি মরিচ", "🫑", 14.2, 190.0),
        BabySizeInfo(19, "টমেটো", "🍅", 15.3, 240.0),
        BabySizeInfo(20, "কলা", "🍌", 25.6, 300.0),
        BabySizeInfo(21, "গাজর", "🥕", 26.7, 360.0),
        BabySizeInfo(22, "পেঁপে", "🍈", 27.8, 430.0),
        BabySizeInfo(23, "আম", "🥭", 28.9, 501.0),
        BabySizeInfo(24, "ভুট্টা", "🌽", 30.0, 600.0),
        BabySizeInfo(25, "ফুলকপি", "🥦", 31.2, 660.0),
        BabySizeInfo(26, "লাউ", "🥬", 32.4, 760.0),
        BabySizeInfo(27, "বাঁধাকপি", "🥬", 33.6, 875.0),
        BabySizeInfo(28, "বেগুন", "🍆", 34.8, 1005.0),
        BabySizeInfo(29, "শশা", "🥒", 36.0, 1153.0),
        BabySizeInfo(30, "ডাব", "🥥", 37.2, 1319.0),
        BabySizeInfo(31, "আনারস", "🍍", 38.4, 1502.0),
        BabySizeInfo(32, "তরমুজ", "🍉", 39.6, 1702.0),
        BabySizeInfo(33, "পাকা পেঁপে", "🍈", 40.8, 1918.0),
        BabySizeInfo(34, "মিষ্টি তরমুজ", "🍈", 42.0, 2146.0),
        BabySizeInfo(35, "নারকেল", "🥥", 43.2, 2383.0),
        BabySizeInfo(36, "ফুটি", "🍈", 44.4, 2622.0),
        BabySizeInfo(37, "চালকুমড়া", "🥒", 45.6, 2859.0),
        BabySizeInfo(38, "বড় কুমড়া", "🎃", 46.8, 3083.0),
        BabySizeInfo(39, "বড় তরমুজ", "🍉", 48.0, 3288.0),
        BabySizeInfo(40, "পাকা তরমুজ", "🍉", 49.0, 3462.0)
    )

    /** Returns the week entry. Weeks below 4 show week 4; weeks above 40 show week 40. */
    fun forWeek(week: Int): BabySizeInfo {
        val clamped = week.coerceIn(MIN_WEEK, MAX_WEEK)
        return entries.first { it.week == clamped }
    }

    fun formatLengthBn(lengthCm: Double): String {
        return "${PregnancyDashboardFormat.decimalBn(lengthCm, 1)} সেমি"
    }

    fun formatWeightBn(weightGrams: Double): String {
        return if (weightGrams >= 1000.0) {
            "${PregnancyDashboardFormat.decimalBn(weightGrams / 1000.0, 1)} কেজি"
        } else {
            val decimals = if (weightGrams < 10.0) 1 else 0
            "${PregnancyDashboardFormat.decimalBn(weightGrams, decimals)} গ্রাম"
        }
    }

    /** Progress toward the 40-week mark (0..100). */
    fun progressToward40WeeksPercent(elapsedDays: Int): Int {
        val fraction = elapsedDays.coerceAtLeast(0) / 280f
        return (fraction.coerceIn(0f, 1f) * 100f).roundToInt()
    }
}

object PregnancyDashboardFormat {

    fun decimalBn(value: Double, decimals: Int): String {
        val fixed = String.format(Locale.US, "%.${decimals.coerceIn(0, 2)}f", value)
        val trimmed = if (fixed.contains('.')) {
            fixed.trimEnd('0').trimEnd('.')
        } else {
            fixed
        }
        return HabitScheduleCalculator.toBengaliDigits(trimmed.ifEmpty { "0" })
    }

    /** Converts elapsed pregnancy days to month/day equivalent using 30-day months. */
    fun monthDayEquivalentBn(elapsedDays: Int): String {
        val safeDays = elapsedDays.coerceAtLeast(0)
        val months = safeDays / 30
        val days = safeDays % 30
        val monthsBn = HabitScheduleCalculator.toBengaliDigits(months.toString())
        val daysBn = HabitScheduleCalculator.toBengaliDigits(days.toString())
        return "$monthsBn মাস $daysBn দিন"
    }

    fun sessionDurationBn(durationSeconds: Int): String {
        val safe = durationSeconds.coerceAtLeast(0)
        val minutes = safe / 60
        val seconds = safe % 60
        return if (minutes > 0) {
            "${HabitScheduleCalculator.toBengaliDigits(minutes.toString())} মিনিট ${HabitScheduleCalculator.toBengaliDigits(seconds.toString())} সেকেন্ড"
        } else {
            "${HabitScheduleCalculator.toBengaliDigits(seconds.toString())} সেকেন্ড"
        }
    }

    fun timerClockBn(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val minutes = safe / 60
        val seconds = safe % 60
        return HabitScheduleCalculator.toBengaliDigits(
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        )
    }

    /** Parses English or Bengali digits. Returns null for invalid or out-of-range input. */
    fun parseWeightKg(input: String): Float? {
        val converted = buildString {
            input.trim().forEach { ch ->
                val mapped = when (ch) {
                    '০' -> '0'
                    '১' -> '1'
                    '২' -> '2'
                    '৩' -> '3'
                    '৪' -> '4'
                    '৫' -> '5'
                    '৬' -> '6'
                    '৭' -> '7'
                    '৮' -> '8'
                    '৯' -> '9'
                    '٫' -> '.'
                    else -> ch
                }
                append(mapped)
            }
        }
        val parsed = converted.toFloatOrNull() ?: return null
        if (parsed.isNaN() || parsed.isInfinite()) return null
        if (parsed < 20f || parsed > 250f) return null
        return parsed
    }
}

@Immutable
data class DailyPregnancyAdvice(
    val id: Int,
    val trimester: Int, // 0 = all trimesters, 1, 2, 3
    val textBn: String
)

/**
 * Daily advice for the dashboard. Picks one item per calendar day, deterministically,
 * preferring advice that fits the current trimester.
 */
object DailyAdviceCatalog {

    val items: List<DailyPregnancyAdvice> = listOf(
        DailyPregnancyAdvice(1, 0, "প্রতিদিন পর্যাপ্ত পানি পান করুন। প্রস্রাবের রং হালকা হলুদ থাকলে বুঝবেন শরীরে পানি ঠিক আছে।"),
        DailyPregnancyAdvice(2, 0, "রাতের খাবার ঘুমানোর অন্তত দুই ঘণ্টা আগে শেষ করুন, যাতে বুক জ্বালা ও অস্বস্তি না হয়।"),
        DailyPregnancyAdvice(3, 0, "প্রতিদিন কিছুক্ষণ হাঁটুন। হালকা হাঁটা রক্ত সঞ্চালন ভালো রাখে এবং ঘুমের মান বাড়ায়।"),
        DailyPregnancyAdvice(4, 0, "চেকআপের তারিখ ক্যালেন্ডারে দাগিয়ে রাখুন এবং প্রতিটি ভিজিটের নোট সঙ্গে রাখুন।"),
        DailyPregnancyAdvice(5, 0, "মনে কোনো দুশ্চিন্তা এলে পরিবারের কাছের মানুষকে খুলে বলুন। মানসিক প্রশান্তি মা ও শিশুর জন্য ভালো।"),
        DailyPregnancyAdvice(6, 0, "বিছানায় ওঠানামার সময় ধীরে চলুন। প্রথমে একপাশে কাত হয়ে উঠুন, তারপর বসুন।"),
        DailyPregnancyAdvice(7, 1, "সকালের বমিভাব কমাতে ঘুম থেকে উঠেই অল্প শুকনো খাবার যেমন বিস্কুট বা মুড়ি খান।"),
        DailyPregnancyAdvice(8, 1, "একবারে বেশি না খেয়ে দিনে কয়েকবার অল্প অল্প করে খান। এতে বমিভাব ও গ্যাস কমে।"),
        DailyPregnancyAdvice(9, 1, "প্রচুর বিশ্রাম নিন। ক্লান্তি লাগলে শরীরের কথা শুনে বসে বা শুয়ে একটু জিরিয়ে নিন।"),
        DailyPregnancyAdvice(10, 1, "ডিম, ডাল, দুধ ও সবুজ শাকসবজি প্রতিদিনের খাবারে রাখুন। শিশুর প্রথম ধাপের বিকাশে এগুলো দরকার।"),
        DailyPregnancyAdvice(11, 1, "ধূমপান, তামাক ও অল্প বয়সের কেউ ঘরে ধোঁয়া ছড়ালে সেই পরিবেশ এড়িয়ে চলুন।"),
        DailyPregnancyAdvice(12, 2, "ক্যালসিয়াম ও আয়রনসমৃদ্ধ খাবার খান। চিকিৎসকের দেওয়া ভিটামিন সময়মতো নিন।"),
        DailyPregnancyAdvice(13, 2, "ঘুমানোর সময় পাশে কাত হন এবং দুই হাঁটুর মাঝে নরম বালিশ রাখুন। কোমরের চাপ কমবে।"),
        DailyPregnancyAdvice(14, 2, "শিশুর নড়াচড়া খেয়াল করুন। নিয়মিত সচল থাকলে সাধারণত তা সুস্থতার লক্ষণ।"),
        DailyPregnancyAdvice(15, 2, "দীর্ঘক্ষণ একই ভঙ্গিতে বসে থাকবেন না। প্রতি ঘণ্টায় উঠে একটু হাঁটাহাঁটি করুন।"),
        DailyPregnancyAdvice(16, 2, "ভারী জিনিস তোলা বা সিঁড়ি ভাঙায় বেশি পরিশ্রম এড়িয়ে চলুন এবং পরিবারের সাহায্য নিন।"),
        DailyPregnancyAdvice(17, 3, "প্রতিদিনের খাবারে প্রোটিন ও আয়রন রাখুন। শিশুর ওজন ও রক্তের চাহিদা এখন বেশি।"),
        DailyPregnancyAdvice(18, 3, "হাসপাতালের জন্য প্রয়োজনীয় কাগজপত্র ও ব্যাগ আগেভাগে গুছিয়ে রাখুন।"),
        DailyPregnancyAdvice(19, 3, "বিশ্রামের সময় বাম কাত হয়ে শোয়ার অভ্যাস করুন। এতে শিশুর রক্ত সঞ্চালন ভালো হয়।"),
        DailyPregnancyAdvice(20, 3, "হঠাৎ পেট ব্যথা, রক্তপাত, পানি ভাঙা বা শিশুর নড়াচড়া কমে গেলে দেরি না করে হাসপাতালে যান।"),
        DailyPregnancyAdvice(21, 3, "প্রসবের লক্ষণগুলো আগে থেকে জেনে রাখুন এবং কাছের হাসপাতালের পথ ও ফোন নম্বর হাতের কাছে রাখুন।")
    )

    fun forDay(year: Int, dayOfYear: Int, trimester: Int): DailyPregnancyAdvice {
        val preferred = items.filter { it.trimester == 0 || it.trimester == trimester }
        val pool = preferred.ifEmpty { items }
        val seed = (year.toLong() * 367L + dayOfYear.toLong()).coerceAtLeast(0L)
        val index = (seed % pool.size).toInt()
        return pool[index]
    }

    fun forToday(trimester: Int, calendar: Calendar = Calendar.getInstance()): DailyPregnancyAdvice {
        return forDay(
            year = calendar.get(Calendar.YEAR),
            dayOfYear = calendar.get(Calendar.DAY_OF_YEAR),
            trimester = trimester
        )
    }
}

@Immutable
data class HospitalBagItem(
    val id: String,
    val categoryBn: String,
    val emoji: String,
    val labelBn: String
)

/** Original hospital bag checklist for the third trimester and delivery day. */
val HospitalBagCatalog: List<HospitalBagItem> = listOf(
    HospitalBagItem("bag_mother_clothes", "মায়ের জন্য", "👗", "ঢিলেঢালা আরামদায়ক পোশাক ২ সেট"),
    HospitalBagItem("bag_mother_sanitary", "মায়ের জন্য", "🩷", "স্যানিটারি প্যাড ও গ্যাসের কাপড়"),
    HospitalBagItem("bag_mother_towel", "মায়ের জন্য", "🧻", "নরম তোয়ালে ও টিস্যু পেপার"),
    HospitalBagItem("bag_mother_slippers", "মায়ের জন্য", "🩴", "পিছলানো রোধ করে এমন স্যান্ডেল"),
    HospitalBagItem("bag_mother_water", "মায়ের জন্য", "🥤", "পানি পান করার বোতল ও হালকা নাস্তা"),
    HospitalBagItem("bag_mother_meds", "মায়ের জন্য", "💊", "চিকিৎসকের তালিকার প্রয়োজনীয় ওষুধ"),
    HospitalBagItem("bag_baby_clothes", "শিশুর জন্য", "👶", "নরম সুতি কাপড় ৩–৪ সেট"),
    HospitalBagItem("bag_baby_wrap", "শিশুর জন্য", "🧣", "শিশু মুড়ানোর পাতলা ও মোটা চাদর"),
    HospitalBagItem("bag_baby_diaper", "শিশুর জন্য", "🧷", "নবজাতকের ডায়াপার ও নরম গামছা"),
    HospitalBagItem("bag_baby_cap", "শিশুর জন্য", "🧢", "ছোট টুপি ও মোজা"),
    HospitalBagItem("bag_baby_oil", "শিশুর জন্য", "🧴", "শিশুর ত্বকের জন্য মৃদু তেল বা লোশন"),
    HospitalBagItem("bag_baby_blanket", "শিশুর জন্য", "🛏️", "পরিষ্কার হালকা কম্বল"),
    HospitalBagItem("bag_docs_nid", "কাগজপত্র", "🪪", "মা ও স্বামীর জাতীয় পরিচয়পত্রের কপি"),
    HospitalBagItem("bag_docs_anc", "কাগজপত্র", "📋", "প্রসবপূর্ব চেকআপ ও আল্ট্রাসাউন্ডের রিপোর্ট"),
    HospitalBagItem("bag_docs_insurance", "কাগজপত্র", "💳", "হাসপাতালের কার্ড বা বীমার কাগজ"),
    HospitalBagItem("bag_docs_phone", "কাগজপত্র", "🔋", "মোবাইল চার্জার ও পাওয়ার ব্যাংক"),
    HospitalBagItem("bag_docs_money", "কাগজপত্র", "💵", "প্রয়োজনীয় টাকা ও ছোট নোট"),
    HospitalBagItem("bag_docs_plan", "কাগজপত্র", "📝", "হাসপাতালে যাওয়ার পরিকল্পনা ও যোগাযোগের নম্বর")
)

@Immutable
data class BabyNameOption(
    val id: String,
    val nameBn: String,
    val gender: String, // "BOY" or "GIRL"
    val meaningBn: String
)

/** Original short list of Bengali/Muslim names with own meaning descriptions. */
val BabyNameCatalog: List<BabyNameOption> = listOf(
    BabyNameOption("name_abdullah", "আব্দুল্লাহ", "BOY", "আল্লাহর বান্দা"),
    BabyNameOption("name_muhammad", "মুহাম্মদ", "BOY", "বিশেষভাবে প্রশংসিত"),
    BabyNameOption("name_ahmad", "আহমাদ", "BOY", "যে বেশি প্রশংসা করে"),
    BabyNameOption("name_yusuf", "ইউসুফ", "BOY", "আল্লাহর নবী হজরত ইউসুফ (আ.)-এর নাম"),
    BabyNameOption("name_ibrahim", "ইব্রাহিম", "BOY", "আনুগত্যের প্রতীক নবীর নাম"),
    BabyNameOption("name_ismail", "ইসমাইল", "BOY", "আল্লাহর শ্রবণযোগ্য বান্দা"),
    BabyNameOption("name_hasan", "হাসান", "BOY", "সুন্দর ও উত্তম"),
    BabyNameOption("name_husain", "হুসাইন", "BOY", "মহান ও কল্যাণময়"),
    BabyNameOption("name_zakaria", "যাকারিয়া", "BOY", "আল্লাহর স্মরণে সমৃদ্ধ"),
    BabyNameOption("name_ayyub", "আইয়ুব", "BOY", "ধৈর্যশীলতার প্রতীক"),
    BabyNameOption("name_sulaiman", "সুলাইমান", "BOY", "শান্তিপ্রিয় ও প্রজ্ঞাবান"),
    BabyNameOption("name_umar", "উমর", "BOY", "সমৃদ্ধ ও দীর্ঘজীবী"),
    BabyNameOption("name_ali", "আলী", "BOY", "উন্নত ও মহান"),
    BabyNameOption("name_talha", "তালহা", "BOY", "শুভ ও কল্যাণকর"),
    BabyNameOption("name_hamza", "হামযা", "BOY", "সাহসী ও দৃঢ়"),
    BabyNameOption("name_rayhan", "রায়হান", "BOY", "সুগন্ধি ও স্নিগ্ধ"),
    BabyNameOption("name_fahim", "ফাহিম", "BOY", "বুদ্ধিমান ও বোধশক্তিসম্পন্ন"),
    BabyNameOption("name_sadiq", "সাদিক", "BOY", "সত্যবাদী ও বিশ্বস্ত"),
    BabyNameOption("name_fatima", "ফাতিমা", "GIRL", "উজ্জ্বল ও আলোকিত"),
    BabyNameOption("name_ayesha", "আয়েশা", "GIRL", "জীবন্ত ও কর্মচঞ্চল"),
    BabyNameOption("name_khadija", "খাদিজা", "GIRL", "অগ্রগামী ও বিশ্বাসী"),
    BabyNameOption("name_mariam", "মরিয়ম", "GIRL", "স্নেহশীলা ও পবিত্র"),
    BabyNameOption("name_hafsa", "হাফসা", "GIRL", "বুদ্ধিমতী ও রক্ষাকারী"),
    BabyNameOption("name_rukaiya", "রুকাইয়া", "GIRL", "উন্নত মর্যাদার অধিকারিণী"),
    BabyNameOption("name_zainab", "জয়নাব", "GIRL", "সুগন্ধি গাছের নাম"),
    BabyNameOption("name_sumaiya", "সুমাইয়া", "GIRL", "উচ্চ মর্যাদা ও মাহাত্ম্য"),
    BabyNameOption("name_anisa", "আনিসা", "GIRL", "আন্তরিক বন্ধু"),
    BabyNameOption("name_afia", "আফিয়া", "GIRL", "নিরাপদ ও সুস্থ"),
    BabyNameOption("name_sadia", "সাদিয়া", "GIRL", "সৌভাগ্যবান ও আনন্দময়ী"),
    BabyNameOption("name_amina", "আমিনা", "GIRL", "বিশ্বাসী ও নিরাপদ"),
    BabyNameOption("name_halima", "হালিমা", "GIRL", "ধৈর্যশীলা ও দয়ালু"),
    BabyNameOption("name_salma", "সালমা", "GIRL", "শান্ত ও নিরাপদ"),
    BabyNameOption("name_jamila", "জামিলা", "GIRL", "সুন্দর চরিত্রের অধিকারিণী"),
    BabyNameOption("name_nusrat", "নুসরাত", "GIRL", "সাহায্য ও সহযোগিতা"),
    BabyNameOption("name_tasnim", "তাসনিম", "GIRL", "উচ্চস্থান ও মর্যাদা"),
    BabyNameOption("name_jannat", "জান্নাত", "GIRL", "প্রশান্তির বাগান"),
    BabyNameOption("name_raisah", "রাইসা", "GIRL", "নেতৃত্বের যোগ্য ও পরিচ্ছন্ন"),
    BabyNameOption("name_saba", "সাবা", "GIRL", "প্রভাতের স্নিগ্ধ বাতাস")
)

@Immutable
data class KickSession(
    val id: String,
    val startedAtMillis: Long,
    val durationSeconds: Int,
    val kickCount: Int
)

@Immutable
data class PregnancyNote(
    val id: String,
    val text: String,
    val createdAtMillis: Long
)

@Immutable
data class PregnancyWeightEntry(
    val id: String,
    val weightKg: Float,
    val recordedAtMillis: Long
)
