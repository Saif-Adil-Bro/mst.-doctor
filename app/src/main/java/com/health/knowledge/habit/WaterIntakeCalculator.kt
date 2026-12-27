package com.health.knowledge.habit

import kotlin.math.roundToInt

/**
 * Shared daily water-intake calculator.
 *
 * Rule (exact): daily litres = (weightKg / 10) - 2.5
 * - 1 glass = 250 ml
 * - Glasses are rounded to the nearest half glass (125 ml)
 * - Results above 4.0 litres show a high-intake warning
 * - Results <= 0 litres are rejected as invalid instead of shown as a target
 */
object WaterIntakeCalculator {

    const val MIN_WEIGHT_KG = 20.0
    const val MAX_WEIGHT_KG = 200.0
    const val WEIGHT_DIVISOR = 10.0
    const val DEDUCTED_LITRES = 2.5
    const val WARNING_THRESHOLD_LITRES = 4.0
    const val ML_PER_GLASS = 250
    const val HALF_GLASS_ML = 125

    const val HIGH_WARNING_BN =
        "⚠️ সতর্কতা: এই হিসাব খুব বেশি পানি দেখাচ্ছে। অতিরিক্ত পানি কিডনি ও ইলেক্ট্রোলাইটের জন্য ক্ষতিকর হতে পারে। এটিকে সাধারণ সুপারিশ হিসেবে ধরবেন না — ডাক্তারের পরামর্শ নিন।"

    const val FOOD_AND_KIDNEY_NOTE_BN =
        "খাবার (সবজি, ডাল, ফল) থেকেও শরীরে পানি যায়; সেজন্য নিয়মে ০.৫ লিটার পানি আগেই বাদ দেওয়া আছে। কিডনি বা হার্টের রোগীদের অবশ্যই ডাক্তারের পরামর্শ নিতে হবে।"

    const val INVALID_EMPTY_BN = "ওজন লিখুন।"
    const val INVALID_NON_NUMERIC_BN = "ওজন শুধু সংখ্যায় লিখুন (যেমন: ৫০)।"
    const val INVALID_RANGE_BN = "ওজন ২০ থেকে ২০০ কেজির মধ্যে হতে হবে।"
    const val INVALID_NON_POSITIVE_BN =
        "এই ওজনে দৈনিক পানির পরিমাণ শূন্য বা তার কম আসে। সঠিক ওজন লিখুন।"
    const val INVALID_NUMBER_BN = "সঠিক ওজন লিখুন (২০ থেকে ২০০ কেজির মধ্যে)।"

    data class Result(
        val weightKg: Double,
        val litres: Double,
        val millilitres: Int,
        val glasses: Double,
        val exceedsWarningThreshold: Boolean
    )

    sealed interface Outcome {
        data class Valid(val result: Result) : Outcome
        data class Invalid(val messageBn: String) : Outcome
    }

    private val numericPattern = Regex("""^\d+(\.\d+)?$""")

    fun calculate(weightKg: Double): Outcome {
        if (!weightKg.isFinite()) {
            return Outcome.Invalid(INVALID_NUMBER_BN)
        }
        if (weightKg < MIN_WEIGHT_KG || weightKg > MAX_WEIGHT_KG) {
            return Outcome.Invalid(INVALID_RANGE_BN)
        }

        val litres = (weightKg / WEIGHT_DIVISOR) - DEDUCTED_LITRES
        if (litres <= 0.0) {
            return Outcome.Invalid(INVALID_NON_POSITIVE_BN)
        }

        val millilitres = (litres * 1000.0).roundToInt()
        val glasses = (millilitres / HALF_GLASS_ML.toDouble()).roundToInt() / 2.0
        return Outcome.Valid(
            Result(
                weightKg = weightKg,
                litres = litres,
                millilitres = millilitres,
                glasses = glasses,
                exceedsWarningThreshold = litres > WARNING_THRESHOLD_LITRES
            )
        )
    }

    fun calculateFromInput(input: String): Outcome {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) {
            return Outcome.Invalid(INVALID_EMPTY_BN)
        }
        val normalized = normalizeDigits(trimmed).replace(',', '.')
        if (!numericPattern.matches(normalized)) {
            return Outcome.Invalid(INVALID_NON_NUMERIC_BN)
        }
        val weight = normalized.toDoubleOrNull()
            ?: return Outcome.Invalid(INVALID_NON_NUMERIC_BN)
        return calculate(weight)
    }

    fun formatLitresBn(litres: Double): String =
        HabitScheduleCalculator.toBengaliDigits(formatDecimal(litres))

    fun formatGlassesBn(glasses: Double): String {
        val halves = (glasses * 2.0).roundToInt()
        val whole = halves / 2
        val fraction = if (halves % 2 == 0) "" else ".৫"
        return HabitScheduleCalculator.toBengaliDigits("$whole$fraction")
    }

    fun formatMillilitresBn(millilitres: Int): String =
        HabitScheduleCalculator.toBengaliDigits(millilitres.toString())

    fun targetSummaryBn(result: Result): String =
        "দৈনিক পানি লক্ষ্য: ${formatLitresBn(result.litres)} লিটার " +
            "(${formatGlassesBn(result.glasses)} গ্লাস / ${formatMillilitresBn(result.millilitres)} মিলি)"

    private fun formatDecimal(value: Double): String {
        val scaled = (value * 100.0).roundToInt()
        val whole = scaled / 100
        val fraction = scaled % 100
        return when {
            fraction == 0 -> whole.toString()
            fraction % 10 == 0 -> "$whole.${fraction / 10}"
            else -> "$whole.${fraction.toString().padStart(2, '0')}"
        }
    }

    private fun normalizeDigits(input: String): String = buildString {
        input.forEach { ch ->
            append(
                when (ch) {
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
                    else -> ch
                }
            )
        }
    }
}
