package com.health.knowledge.util

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.health.knowledge.ui.theme.AmiriFontFamily
import com.health.knowledge.ui.theme.SolaimanLipi
import com.health.knowledge.ui.theme.appBorder

/**
 * Intelligent detector and formatter for Arabic and Bengali multilingual typography.
 * Enforces:
 * 1. Standalone Arabic components/paragraphs: centered alignment & RTL text direction.
 * 2. Mixed Arabic + Bengali or standard Bengali: start alignment (LTR) in accordance with Bengali formatting.
 */
object ArabicTextHelper {
    // Unicode ranges for Arabic scripts (0600-06FF, 0750-077F, 08A0-08FF, FB50-FDFF, FE70-FEFF)
    private const val ARABIC_CHAR_CLASS = "[\\u0600-\\u06FF\\u0750-\\u077F\\u08A0-\\u08FF\\uFB50-\\uFDFF\\uFE70-\\uFEFF]"
    private val ARABIC_REGEX = Regex(ARABIC_CHAR_CLASS)
    private val ARABIC_RUN_REGEX = Regex("$ARABIC_CHAR_CLASS+(?:[\\s\\u060C\\u061B\\u061F]+$ARABIC_CHAR_CLASS+)*")
    private val BENGALI_REGEX = Regex("[\\u0980-\\u09FF]")
    private val DOUBLE_NEWLINE_REGEX = Regex("\n{2,}")

    /**
     * Checks if a paragraph or component contains Arabic characters and DOES NOT contain Bengali characters.
     */
    fun isStandaloneArabic(text: String): Boolean {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return false
        val hasArabic = ARABIC_REGEX.containsMatchIn(trimmed)
        val hasBengali = BENGALI_REGEX.containsMatchIn(trimmed)
        return hasArabic && !hasBengali
    }

    /**
     * Checks if text contains any Arabic characters.
     */
    fun containsArabic(text: String): Boolean {
        return ARABIC_REGEX.containsMatchIn(text)
    }

    /**
     * Builds an [AnnotatedString] that applies [arabicFontFamily] strictly to Arabic-script runs,
     * leaving Bengali and other scripts untouched so they inherit SolaimanLipi.
     */
    fun buildMultilingualAnnotatedString(
        text: String,
        arabicFontFamily: FontFamily = AmiriFontFamily
    ): AnnotatedString {
        if (!containsArabic(text)) return AnnotatedString(text)
        return buildAnnotatedString {
            append(text)
            ARABIC_RUN_REGEX.findAll(text).forEach { match ->
                addStyle(
                    style = SpanStyle(fontFamily = arabicFontFamily),
                    start = match.range.first,
                    end = match.range.last + 1
                )
            }
        }
    }

    /**
     * Splits multi-line body content into individual paragraphs for smart per-paragraph directional styling.
     */
    fun splitIntoParagraphs(content: String): List<String> {
        val normalized = content.replace("\r\n", "\n").replace("\r", "\n")
        return normalized.split(DOUBLE_NEWLINE_REGEX)
            .flatMap { block ->
                val lines = block.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
                if (lines.any { isStandaloneArabic(it) }) {
                    lines
                } else {
                    listOf(block.trim())
                }
            }
            .filter { it.isNotBlank() }
    }
}

/**
 * Standalone Arabic Component Renderer with Center Alignment, RTL layout, and Islamic styling.
 */
@Composable
fun ArabicStandaloneBlock(
    arabicText: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 20.sp,
    textColor: Color = MaterialTheme.colorScheme.primary,
    backgroundColor: Color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = com.health.knowledge.ui.theme.cardShape(),
        color = backgroundColor,
        border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = arabicText.trim(),
                modifier = Modifier.fillMaxWidth(),
                fontSize = fontSize,
                lineHeight = (fontSize.value * 1.75f).sp,
                fontWeight = MaterialTheme.typography.titleMedium.fontWeight,
                fontFamily = AmiriFontFamily,
                color = textColor,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = AmiriFontFamily,
                    textDirection = TextDirection.Rtl
                )
            )
        }
    }
}

/**
 * Smart paragraph-by-paragraph renderer for article bodies.
 * Automatically identifies standalone Arabic paragraphs and renders them centered with RTL,
 * while maintaining Bengali LTR start alignment for standard Bengali and mixed bilingual text.
 */
@Composable
fun SmartMultilingualBody(
    content: String,
    fontSizeSp: Float,
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val formattedParagraphs = remember(content) {
        ArabicTextHelper.splitIntoParagraphs(content).map { paragraph ->
            val isArabic = ArabicTextHelper.isStandaloneArabic(paragraph)
            val text = if (isArabic) paragraph else ArticleTextFormatter.formatBengaliParagraphs(paragraph)
            isArabic to text
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        formattedParagraphs.forEach { (isArabic, text) ->
            if (isArabic) {
                ArabicStandaloneBlock(
                    arabicText = text,
                    fontSize = (fontSizeSp + 3f).sp
                )
            } else {
                val styledText = remember(text) {
                    ArabicTextHelper.buildMultilingualAnnotatedString(text)
                }
                Text(
                    text = styledText,
                    modifier = Modifier.fillMaxWidth(),
                    fontFamily = SolaimanLipi,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.50f).sp,
                    color = textColor,
                    textAlign = TextAlign.Start,
                    style = TextStyle(
                        fontFamily = SolaimanLipi,
                        textDirection = TextDirection.Ltr
                    )
                )
            }
        }
    }
}
