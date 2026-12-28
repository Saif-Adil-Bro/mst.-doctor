package com.health.knowledge.ui.pregnancy

import androidx.annotation.DrawableRes
import com.health.knowledge.R
import com.health.knowledge.pregnancy.BabySizeCatalog

/**
 * Offline bundled visual assets for the Pregnancy Hero baby-size comparator (weeks 4..40).
 *
 * - Fruit/vegetable/seed photographs: 37 distinct free-licensed Wikimedia Commons photos
 *   (documented in IMAGE_CREDITS.md), resized/compressed locally for offline rendering.
 * - Fetal developmental illustrations: 5 original modest medical-style watercolor stages
 *   paired with gentle week-by-week visual growth scaling.
 */
object BabySizeMediaCatalog {

    @DrawableRes
    fun fruitDrawableForWeek(week: Int): Int = when (week.coerceIn(BabySizeCatalog.MIN_WEEK, BabySizeCatalog.MAX_WEEK)) {
        4 -> R.drawable.fruit_w04_poppy_seed
        5 -> R.drawable.fruit_w05_sesame_seed
        6 -> R.drawable.fruit_w06_red_lentil
        7 -> R.drawable.fruit_w07_blueberry
        8 -> R.drawable.fruit_w08_kidney_bean
        9 -> R.drawable.fruit_w09_grape
        10 -> R.drawable.fruit_w10_orange
        11 -> R.drawable.fruit_w11_strawberry
        12 -> R.drawable.fruit_w12_lime
        13 -> R.drawable.fruit_w13_pea_pod
        14 -> R.drawable.fruit_w14_lemon
        15 -> R.drawable.fruit_w15_apple
        16 -> R.drawable.fruit_w16_avocado
        17 -> R.drawable.fruit_w17_pear
        18 -> R.drawable.fruit_w18_bell_pepper
        19 -> R.drawable.fruit_w19_tomato
        20 -> R.drawable.fruit_w20_banana
        21 -> R.drawable.fruit_w21_carrot
        22 -> R.drawable.fruit_w22_papaya
        23 -> R.drawable.fruit_w23_mango
        24 -> R.drawable.fruit_w24_corn
        25 -> R.drawable.fruit_w25_cauliflower
        26 -> R.drawable.fruit_w26_bottle_gourd
        27 -> R.drawable.fruit_w27_cabbage
        28 -> R.drawable.fruit_w28_eggplant
        29 -> R.drawable.fruit_w29_cucumber
        30 -> R.drawable.fruit_w30_green_coconut
        31 -> R.drawable.fruit_w31_pineapple
        32 -> R.drawable.fruit_w32_watermelon
        33 -> R.drawable.fruit_w33_ripe_papaya
        34 -> R.drawable.fruit_w34_muskmelon
        35 -> R.drawable.fruit_w35_coconut
        36 -> R.drawable.fruit_w36_honeydew
        37 -> R.drawable.fruit_w37_wax_gourd
        38 -> R.drawable.fruit_w38_pumpkin
        39 -> R.drawable.fruit_w39_large_watermelon
        else -> R.drawable.fruit_w40_ripe_watermelon
    }

    /** Returns developmental stage index (1..5) for weeks 4..40. */
    fun fetusStageIndexForWeek(week: Int): Int = when (week.coerceIn(BabySizeCatalog.MIN_WEEK, BabySizeCatalog.MAX_WEEK)) {
        in 4..7 -> 1
        in 8..12 -> 2
        in 13..20 -> 3
        in 21..30 -> 4
        else -> 5
    }

    @DrawableRes
    fun fetusDrawableForWeek(week: Int): Int = when (fetusStageIndexForWeek(week)) {
        1 -> R.drawable.img_fetus_stage_1
        2 -> R.drawable.img_fetus_stage_2
        3 -> R.drawable.img_fetus_stage_3
        4 -> R.drawable.img_fetus_stage_4
        else -> R.drawable.img_fetus_stage_5
    }

    /**
     * Subtle progressive visual scale (0.90f..1.06f) within each developmental stage so
     * week-to-week browsing conveys gradual fetal growth cleanly inside the circular frame.
     */
    fun fetusScaleForWeek(week: Int): Float {
        val w = week.coerceIn(BabySizeCatalog.MIN_WEEK, BabySizeCatalog.MAX_WEEK)
        val (minW, maxW) = when (fetusStageIndexForWeek(w)) {
            1 -> 4 to 7
            2 -> 8 to 12
            3 -> 13 to 20
            4 -> 21 to 30
            else -> 31 to 40
        }
        val span = (maxW - minW).coerceAtLeast(1)
        val progress = (w - minW).toFloat() / span.toFloat()
        return 0.90f + (progress * 0.14f)
    }

    fun stageCaptionBn(week: Int): String = when (fetusStageIndexForWeek(week)) {
        1 -> "প্রাথমিক ভ্রূণ"
        2 -> "১ম ত্রৈমাসিক বৃদ্ধি"
        3 -> "২য় ত্রৈমাসিক বৃদ্ধি"
        4 -> "৩য় ত্রৈমাসিক বৃদ্ধি"
        else -> "পূর্ণ মেয়াদের শিশু"
    }
}
