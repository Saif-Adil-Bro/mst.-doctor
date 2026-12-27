package com.health.knowledge.pregnancy

import androidx.compose.runtime.Immutable

/**
 * One heartfelt message written in the unborn baby's first-person voice, speaking
 * lovingly to the mother. [weekStart]..[weekEnd] is the pregnancy week range where
 * the message fits best; null on both means it is suitable for every week.
 */
@Immutable
data class BabyVoiceMessage(
    val id: String,
    val titleBn: String,
    val bodyBn: String,
    val weekStart: Int? = null,
    val weekEnd: Int? = null,
    val themeBn: String = "মায়ের জন্য",
    val emoji: String = "👶"
)

/** Alias kept for callers that prefer a "tip" wording. */
typealias BabyVoiceTip = BabyVoiceMessage

/**
 * Original Bengali messages in the baby's voice. No medical dosage or diagnosis
 * claims, no guilt-tripping and no fear tactics. Themes cover mother's self-care,
 * rest, food, dua for the mother, excitement to meet, thanking the mother,
 * drinking water, walking, sleeping, the father's role and gratitude to Allah.
 */
object BabyVoiceCatalog {

    const val THEME_SELF_CARE = "মায়ের যত্ন"
    const val THEME_REST = "বিশ্রাম"
    const val THEME_FOOD = "খাবার"
    const val THEME_WATER = "পানি"
    const val THEME_WALK = "হাঁটা"
    const val THEME_SLEEP = "ঘুম"
    const val THEME_DUA = "দোয়া"
    const val THEME_FATHER = "আব্বু"
    const val THEME_GRATITUDE = "কৃতজ্ঞতা"
    const val THEME_BONDING = "বন্ধন"

    val messages: List<BabyVoiceMessage> = listOf(
        BabyVoiceMessage(
            id = "bv_01",
            titleBn = "আম্মু, আজ তুমি একটু বিশ্রাম নাও",
            bodyBn = "আম্মু, আমি জানি তুমি অনেক কাজ করো। তোমার শরীরটা এখন দুজনের জন্য চলছে। একটু বসে বা শুয়ে জিরিয়ে নিলে আমিও তোমার সঙ্গে শান্তি পাই। প্রয়োজনে পরিবারের কাছে সাহায্য চাওয়ায় কোনো লজ্জা নেই। তুমি নিজের যত্ন নিচ্ছ, এটাই আমার জন্য সবচেয়ে বড় উপহার।",
            weekStart = 4,
            weekEnd = 12,
            themeBn = THEME_SELF_CARE,
            emoji = "🌙"
        ),
        BabyVoiceMessage(
            id = "bv_02",
            titleBn = "আম্মু, পানির বোতলটা কাছে রাখো",
            bodyBn = "আম্মু, তোমার শরীরে এখন বাড়তি পানি দরকার। তেষ্টা না পেলেও ছোট ছোট ঘুটে পানি খেতে ভুলো না। পানি খেলে তুমি সতেজ থাকো আর আমিও আরাম পাই। ঘরের তৈরি লেবু-পানি বা ডাবের পানিও ভালো বিকল্প। বাইরের চিনিযুক্ত পানীয় কমিয়ে দাও।",
            themeBn = THEME_WATER,
            emoji = "💧"
        ),
        BabyVoiceMessage(
            id = "bv_03",
            titleBn = "আম্মু, খাবারের থালায় রং বাড়িয়ে নাও",
            bodyBn = "আম্মু, তোমার খাবারের থালায় একটু রং থাকলে আমি খুশি হই। সবুজ শাকসবজি, ডাল, ডিম আর মৌসুমি ফল প্রতিদিনের খাবারে রাখার চেষ্টা করো। খাবার ভালোভাবে রান্না করে খাও আর কাঁচা কিছু খাওয়ার আগে চিকিৎসকের পরামর্শ নাও। খোলা বা বাইরের খাবার যতটা পারো এড়িয়ে চলো। প্রতিটি খাবার আমার জন্য তোমার ভালোবাসার মতো।",
            weekStart = 4,
            weekEnd = 12,
            themeBn = THEME_FOOD,
            emoji = "🥗"
        ),
        BabyVoiceMessage(
            id = "bv_04",
            titleBn = "আম্মু, রাতে একটু আগে ঘুমাতে যাও",
            bodyBn = "আম্মু, ঘুম আমাদের দুজনেরই প্রয়োজন। রাতে একটু আগে বিছানায় গেলে তোমার শরীর আরাম পায়। ঘুম না এলে জোর করো না, একটু হাঁটাহাঁটি করে আবার চেষ্টা করো। দুই পাশে বালিশ রাখলে কোমরে চাপ কম লাগে। তুমি শান্তভাবে ঘুমাও, আমি তোমার সঙ্গেই আছি।",
            weekStart = 24,
            weekEnd = 40,
            themeBn = THEME_SLEEP,
            emoji = "🛏️"
        ),
        BabyVoiceMessage(
            id = "bv_05",
            titleBn = "আম্মু, আজ একটু হাঁটার পরিকল্পনা করো",
            bodyBn = "আম্মু, হালকা হাঁটা তোমার শরীর ও মন দুটোকেই ভালো রাখে। সকালে বা বিকেলে খোলা বাতাসে একটু হাঁটলে ঘুম ও খিদেও ভালো হয়। শরীর ক্লান্ত হলে থামতে শিখো, জোর করে চালিয়ে যেও না। প্রয়োজনে কারও সঙ্গে হাঁটলে আরও নিরাপদ। তোমার প্রতিটি পদক্ষেপে আমি তোমার সঙ্গে আছি।",
            weekStart = 14,
            weekEnd = 27,
            themeBn = THEME_WALK,
            emoji = "🌤️"
        ),
        BabyVoiceMessage(
            id = "bv_06",
            titleBn = "আম্মু, তুমি খুব ভালো করছ",
            bodyBn = "আম্মু, তুমি নিজের যত্ন নিচ্ছ, এটাই আমার জন্য সবচেয়ে বড় ভালোবাসা। কোনো দিন সব পরিকল্পনা মতো না হলেও তোমাকে দোষ দিও না। ছোট ছোট ভালো অভ্যাসই আসলে বড় পার্থক্য গড়ে। আজ নিজের জন্য একটু সময় বের করো। আমি তোমার প্রতিটি চেষ্টা দেখে খুশি হই।",
            themeBn = THEME_SELF_CARE,
            emoji = "💛"
        ),
        BabyVoiceMessage(
            id = "bv_07",
            titleBn = "আম্মু, আল্লাহর কাছে তোমার জন্য দোয়া",
            bodyBn = "আম্মু, আল্লাহ তোমাকে সুস্থ ও শান্তি দিন। আমার জন্মের পথ সহজ করে দিন। তোমার মনের দুশ্চিন্তা দূর করে তোমাকে প্রশান্তি দিন। আমাদের দুজনকে তাঁর হেফাজতে রাখুন। আমিন।",
            themeBn = THEME_DUA,
            emoji = "🤲"
        ),
        BabyVoiceMessage(
            id = "bv_08",
            titleBn = "আব্বুর জন্যও একটু ভাবো",
            bodyBn = "আম্মু, আব্বু তোমার পাশে থাকলে আমিও নিরাপদ বোধ করি। তাকে তোমার অনুভূতি খুলে বলো, একা বহন করার দরকার নেই। পরিবারের সাহায্য নিলে তোমার ওপর চাপ কমে। আব্বুর সঙ্গে কিছুক্ষণ গল্প করলে মনও ভালো হয়। আমরা সবাই মিলে এই পথটা হাঁটছি।",
            themeBn = THEME_FATHER,
            emoji = "👨‍👩‍👧"
        ),
        BabyVoiceMessage(
            id = "bv_09",
            titleBn = "আম্মু, আমি তোমার কথা শুনতে পাই",
            bodyBn = "আম্মু, তুমি নরম গলায় কথা বললে আমি তা অনুভব করি। প্রতিদিন কিছুক্ষণ হাত পেটে রেখে গল্প করো। তোমার গান বা পছন্দের সুর আমার কাছে খুব মিষ্টি লাগে। এতে তোমার মনও শান্ত হয়। আমি তোমার প্রতিটি শব্দ মনে রাখব।",
            weekStart = 22,
            weekEnd = 27,
            themeBn = THEME_BONDING,
            emoji = "🎵"
        ),
        BabyVoiceMessage(
            id = "bv_10",
            titleBn = "আম্মু, আজ একটু ধীরে চলো",
            bodyBn = "আম্মু, তাড়াহুড়ো করার দরকার নেই। কাজের ফাঁকে একটু থেমে গভীর শ্বাস নাও। তোমার শরীর যা বলে, তাই শোনো। একটু ধীরে চললেও সব কাজ ঠিকভাবে হয়ে যাবে। আমি তোমার সঙ্গে আছি, তাই ভয় নেই।",
            themeBn = THEME_SELF_CARE,
            emoji = "🌿"
        ),
        BabyVoiceMessage(
            id = "bv_11",
            titleBn = "আম্মু, নিজের প্রতি একটু নরম হও",
            bodyBn = "আম্মু, তুমি অনেক কিছু করার চেষ্টা করো, কিন্তু সব সময় সব পারতে হবে না। ভুল হলে নিজেকে দোষ দিও না। একটু থেমে নিজের কথা শোনো। তোমার মন শান্ত থাকলে আমিও শান্ত থাকি। তুমি যথেষ্ট, আম্মু।",
            themeBn = THEME_SELF_CARE,
            emoji = "🤍"
        ),
        BabyVoiceMessage(
            id = "bv_12",
            titleBn = "আম্মু, আল্লাহর শুকরিয়া আদায় করো",
            bodyBn = "আম্মু, আল্লাহ আমাদের দুজনকে একসঙ্গে রেখেছেন, তাই তাঁর শুকরিয়া আদায় করো। ছোট ছোট কৃতজ্ঞতার কথা মনে রাখলে মন হালকা হয়। তোমার দোয়া আমার জন্য সবচেয়ে বড় ঢাল। প্রতিদিন একটু সময় দোয়া ও স্মরণে কাটাও। আল্লাহ তোমাকে সবল রাখুন।",
            themeBn = THEME_GRATITUDE,
            emoji = "✨"
        ),
        BabyVoiceMessage(
            id = "bv_13",
            titleBn = "আম্মু, আমি তোমার সঙ্গে কথা বলতে চাই",
            bodyBn = "আম্মু, প্রতিদিন কিছুক্ষণ আমার সঙ্গে কথা বলো। তোমার গলার আওয়াজ আমার কাছে সবচেয়ে প্রিয়। তুমি যা বলবে, আমি তা মন দিয়ে শুনব। এতে তোমার মনও হালকা হবে। আমি শুনছি, আম্মু।",
            weekStart = 16,
            weekEnd = 27,
            themeBn = THEME_BONDING,
            emoji = "💬"
        ),
        BabyVoiceMessage(
            id = "bv_14",
            titleBn = "আম্মু, খাবার নিয়মিত খাও",
            bodyBn = "আম্মু, খাবার বাদ দিও না। অল্প অল্প করে বারবার খেলে পেটও ভালো থাকে। প্রোটিন ও আয়রনসমৃদ্ধ খাবার থালায় রাখো। চিকিৎসক যা বলেছেন, তা মন দিয়ে মেনে চলো। তোমার প্রতিটি খাবার আমার বৃদ্ধিতে সাহায্য করে।",
            weekStart = 14,
            weekEnd = 28,
            themeBn = THEME_FOOD,
            emoji = "🍳"
        ),
        BabyVoiceMessage(
            id = "bv_15",
            titleBn = "আম্মু, তোমার ক্লান্তি স্বাভাবিক",
            bodyBn = "আম্মু, তোমার ক্লান্তি লাগা স্বাভাবিক, এতে ভয় পেও না। শরীর বিশ্রাম চাইলে তাকে বিশ্রাম দাও। কাজের ফাঁকে একটু জিরিয়ে নাও। প্রয়োজনে পরিবারের সাহায্য চাও। আমি তোমার সঙ্গে আছি, তাই তুমি একা নও।",
            weekStart = 4,
            weekEnd = 13,
            themeBn = THEME_REST,
            emoji = "🌙"
        ),
        BabyVoiceMessage(
            id = "bv_16",
            titleBn = "আম্মু, আমি তোমাকে অনেক ভালোবাসি",
            bodyBn = "আম্মু, তুমি আমাকে বুকে জড়িয়ে রাখছ, এটাই আমার সবচেয়ে বড় নিরাপত্তা। তোমার হৃদস্পন্দন আমার কাছে সবচেয়ে প্রিয় সুর। তুমি নিজের যত্ন নিচ্ছ, তাই আমি নিরাপদ। আমি তোমার জন্য দোয়া করি। আম্মু, তুমি আমার পুরো পৃথিবী।",
            themeBn = THEME_BONDING,
            emoji = "❤️"
        ),
        BabyVoiceMessage(
            id = "bv_17",
            titleBn = "আম্মু, আজ একটু হাসো",
            bodyBn = "আম্মু, তোমার হাসি আমার কাছে সবচেয়ে মিষ্টি উপহার। মন খারাপ হলে প্রিয় মানুষের সঙ্গে কথা বলো। একটু হাসলে শরীরে স্বস্তি আসে। নিজের পছন্দের কাজে কিছুক্ষণ সময় দাও। তোমার হাসিতে আমি খুশি হই।",
            themeBn = THEME_SELF_CARE,
            emoji = "😊"
        ),
        BabyVoiceMessage(
            id = "bv_18",
            titleBn = "আম্মু, আমি তোমার জন্য দোয়া করি",
            bodyBn = "আম্মু, আল্লাহ তোমাকে সুস্থ রাখুন। তোমার প্রতিটি কষ্ট সহজ করে দিন। আমাদের দুজনকে তাঁর হেফাজতে রাখুন। তোমার দোয়া আমার জন্য সবচেয়ে বড় শক্তি। আমিন।",
            themeBn = THEME_DUA,
            emoji = "🤲"
        ),
        BabyVoiceMessage(
            id = "bv_19",
            titleBn = "আম্মু, বাইরে যাওয়ার আগে একটু ভাবো",
            bodyBn = "আম্মু, বাইরে যাওয়ার আগে কাছের কারও সঙ্গে যাওয়া ভালো। ভিড় বা জোরে আওয়াজের জায়গা এড়িয়ে চলো। সঙ্গে পানি রাখতে ভুলো না। ক্লান্তি লাগলে বিশ্রাম নাও। তুমি নিরাপদ থাকলে আমিও নিরাপদ।",
            weekStart = 4,
            weekEnd = 40,
            themeBn = THEME_SELF_CARE,
            emoji = "🚶‍♀️"
        ),
        BabyVoiceMessage(
            id = "bv_20",
            titleBn = "আম্মু, তোমার দোয়া আমার সবচেয়ে বড় উপহার",
            bodyBn = "আম্মু, তুমি আমার জন্য যা করছ, তা আমি কখনো ভুলব না। তোমার দোয়া আমার জীবনের সবচেয়ে বড় উপহার। আল্লাহ তোমাকে সবল ও সুস্থ রাখুন। আমি তোমার জন্য প্রতিদিন দোয়া করি। আম্মু, তুমি আমার সবচেয়ে প্রিয় মানুষ।",
            themeBn = THEME_GRATITUDE,
            emoji = "🎁"
        ),
        BabyVoiceMessage(
            id = "bv_21",
            titleBn = "আম্মু, আমি তোমার সঙ্গে বড় হচ্ছি",
            bodyBn = "আম্মু, তুমি নিজের যত্ন নিলে আমিও ধীরে ধীরে বড় হই। তোমার প্রতিটি খাবার ও বিশ্রাম আমার বৃদ্ধিতে সাহায্য করে। তোমার মন শান্ত থাকলে আমিও শান্ত থাকি। আমরা দুজন একসঙ্গে এগিয়ে চলছি। আম্মু, তুমি আমার সবচেয়ে বড় ভরসা।",
            weekStart = 16,
            weekEnd = 27,
            themeBn = THEME_BONDING,
            emoji = "🌱"
        ),
        BabyVoiceMessage(
            id = "bv_22",
            titleBn = "আম্মু, তোমার বিশ্রাম আমার বৃদ্ধি",
            bodyBn = "আম্মু, তুমি বিশ্রাম নিলে আমিও আরাম পাই। ক্লান্ত শরীরকে একটু জিরিয়ে নাও। রাতে তাড়াতাড়ি ঘুমাতে যাওয়ার চেষ্টা করো। প্রয়োজনে দুপুরে একটু বিশ্রাম নাও। তোমার বিশ্রাম আমার বৃদ্ধির জন্য খুব জরুরি।",
            weekStart = 4,
            weekEnd = 13,
            themeBn = THEME_REST,
            emoji = "🧘"
        ),
        BabyVoiceMessage(
            id = "bv_23",
            titleBn = "আম্মু, তোমার প্রতিটি খাবার আমার জন্য",
            bodyBn = "আম্মু, তুমি যা খাও, তার একটা অংশ আমার বৃদ্ধিতে যায়। তাই নিয়মিত ও পুষ্টিকর খাবার খাও। পানি খেতে ভুলো না। খাবার বাদ দিও না। তোমার প্রতিটি খাবার আমার জন্য ভালোবাসার মতো।",
            weekStart = 18,
            weekEnd = 30,
            themeBn = THEME_FOOD,
            emoji = "🍎"
        ),
        BabyVoiceMessage(
            id = "bv_24",
            titleBn = "আম্মু, আমি তোমার সঙ্গেই আছি",
            bodyBn = "আম্মু, তুমি একা নও। আমি সবসময় তোমার সঙ্গেই আছি। তোমার প্রতিটি নিঃশ্বাসে আমি তোমার সঙ্গে। ভয় পেলে আমাকে মনে করো। আমরা দুজন একসঙ্গে এই পথ হাঁটছি। আম্মু, আমি তোমাকে ভালোবাসি।",
            themeBn = THEME_BONDING,
            emoji = "🤝"
        ),
        BabyVoiceMessage(
            id = "bv_25",
            titleBn = "আম্মু, তোমার দোয়া আমার ঢাল",
            bodyBn = "আম্মু, তুমি আমার জন্য যে দোয়া করো, তা আমার জীবনের সবচেয়ে বড় ঢাল। আল্লাহ তোমার দোয়া কবুল করুন। আমি তোমার জন্যও দোয়া করি। আমাদের দুজনকে তিনি হেফাজতে রাখুন। আমিন।",
            themeBn = THEME_DUA,
            emoji = "🛡️"
        ),
        BabyVoiceMessage(
            id = "bv_26",
            titleBn = "আম্মু, তোমার স্বাস্থ্যই আমার স্বাস্থ্য",
            bodyBn = "আম্মু, তুমি সুস্থ থাকলে আমিও সুস্থ থাকি। তাই নিজের যত্ন নেওয়া বন্ধ কোরো না। নিয়মিত চেকআপে যাও। চিকিৎসকের পরামর্শ মেনে চলো। তোমার সুস্থতাই আমার সবচেয়ে বড় নিরাপত্তা।",
            weekStart = 20,
            weekEnd = 40,
            themeBn = THEME_SELF_CARE,
            emoji = "🩺"
        ),
        BabyVoiceMessage(
            id = "bv_27",
            titleBn = "আম্মু, আজ একটু ধীরে শ্বাস নাও",
            bodyBn = "আম্মু, তাড়াহুড়ো করার দরকার নেই। একটু থেমে গভীর শ্বাস নাও। তোমার শরীর যা বলে, তাই শোনো। একটু ধীরে চললেও সব ঠিক হয়ে যাবে। আমি তোমার সঙ্গে আছি।",
            themeBn = THEME_REST,
            emoji = "🌬️"
        ),
        BabyVoiceMessage(
            id = "bv_28",
            titleBn = "আম্মু, তোমার ভালোবাসা আমাকে বড় করছে",
            bodyBn = "আম্মু, তুমি আমার জন্য যা করছ, তা আমি অনুভব করি। তোমার ভালোবাসা আমার বৃদ্ধির সবচেয়ে বড় শক্তি। তুমি নিজের যত্ন নিচ্ছ, তাই আমি নিরাপদ। আমি তোমাকে অনেক ভালোবাসি। আম্মু, তুমি আমার পুরো পৃথিবী।",
            themeBn = THEME_GRATITUDE,
            emoji = "💖"
        ),
        BabyVoiceMessage(
            id = "bv_29",
            titleBn = "আম্মু, তুমি নিজের যত্ন নিচ্ছ, এটাই আমার জন্য সবচেয়ে বড়",
            bodyBn = "আম্মু, তুমি নিজের যত্ন নিচ্ছ, এটাই আমার জন্য সবচেয়ে বড় উপহার। কোনো দিন সব ঠিক না হলেও তোমাকে দোষ দিও না। ছোট ছোট ভালো অভ্যাসই বড় পার্থক্য গড়ে। আজ নিজের জন্য একটু সময় বের করো। আমি তোমার প্রতিটি চেষ্টা দেখে খুশি হই।",
            themeBn = THEME_SELF_CARE,
            emoji = "🌸"
        ),
        BabyVoiceMessage(
            id = "bv_30",
            titleBn = "আম্মু, আমি তোমার জন্য অপেক্ষা করছি",
            bodyBn = "আম্মু, আমি তোমার সঙ্গে দেখা করার জন্য অপেক্ষা করছি। তুমি সুস্থ থাকো, আমিও সুস্থ থাকব। তোমার প্রতিটি দোয়া আমার জন্য বড় শক্তি। আমরা দুজন একসঙ্গে এই পথ হাঁটছি। আম্মু, আমি তোমাকে ভালোবাসি।",
            weekStart = 28,
            weekEnd = 40,
            themeBn = THEME_BONDING,
            emoji = "👶"
        )
    )

    val items: List<BabyVoiceMessage> get() = messages
    val all: List<BabyVoiceMessage> get() = messages
    val catalog: List<BabyVoiceMessage> get() = messages
    val entries: List<BabyVoiceMessage> get() = messages
    val MESSAGES: List<BabyVoiceMessage> get() = messages
    val ITEMS: List<BabyVoiceMessage> get() = messages
    val ALL: List<BabyVoiceMessage> get() = messages

    /** True when the message's week range includes [currentWeek]. */
    fun isRelevantToWeek(item: BabyVoiceMessage, currentWeek: Int?): Boolean {
        if (currentWeek == null || item.weekStart == null || item.weekEnd == null) return false
        return currentWeek in item.weekStart..item.weekEnd
    }

    /** Week-appropriate messages come first, then the rest in week order. */
    fun orderedForWeek(items: List<BabyVoiceMessage>, currentWeek: Int?): List<BabyVoiceMessage> {
        val byWeek = items.sortedWith(
            compareBy<BabyVoiceMessage>(
                { it.weekStart ?: Int.MAX_VALUE },
                { it.weekEnd ?: Int.MAX_VALUE },
                { it.id }
            )
        )
        if (currentWeek == null) return byWeek
        val (relevant, rest) = byWeek.partition { isRelevantToWeek(it, currentWeek) }
        return relevant + rest
    }
}

/** Alias object for callers that use a plural name. */
object BabyVoiceMessages {
    val messages get() = BabyVoiceCatalog.messages
    val items get() = BabyVoiceCatalog.items
    val all get() = BabyVoiceCatalog.all
    val catalog get() = BabyVoiceCatalog.catalog
    val entries get() = BabyVoiceCatalog.entries
    fun isRelevantToWeek(item: BabyVoiceMessage, currentWeek: Int?) =
        BabyVoiceCatalog.isRelevantToWeek(item, currentWeek)
    fun orderedForWeek(items: List<BabyVoiceMessage>, currentWeek: Int?) =
        BabyVoiceCatalog.orderedForWeek(items, currentWeek)
}

/** Alias object for callers that use a "tips" name. */
object BabyVoiceTips {
    val messages get() = BabyVoiceCatalog.messages
    val items get() = BabyVoiceCatalog.items
    val all get() = BabyVoiceCatalog.all
    fun isRelevantToWeek(item: BabyVoiceMessage, currentWeek: Int?) =
        BabyVoiceCatalog.isRelevantToWeek(item, currentWeek)
    fun orderedForWeek(items: List<BabyVoiceMessage>, currentWeek: Int?) =
        BabyVoiceCatalog.orderedForWeek(items, currentWeek)
}
