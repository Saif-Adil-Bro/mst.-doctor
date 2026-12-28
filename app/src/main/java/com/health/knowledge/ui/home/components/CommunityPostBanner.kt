package com.health.knowledge.ui.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.health.knowledge.R
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.PillShape
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.appColors

/**
 * Community / Islamic Knowledge Banner Card
 * Features authentic Islamic book imagery, motivational quotation,
 * and a prominent "+ পোস্ট করুন" action button.
 */
@Composable
fun CommunityPostBanner(
    onPostClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
        shape = CardShape,
        border = appBorder(MaterialTheme.appColors.brandDeep.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.appColors.brandDarker)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 130.dp)
        ) {
            // Background Image: Holy Quran on wooden rehal
            Image(
                painter = painterResource(id = R.drawable.banner_islamic_book),
                contentDescription = "ইসলামি জ্ঞান ও স্বাস্থ্য",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Dark gradient overlay for contrast & readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.55f),
                                Color.Black.copy(alpha = 0.35f),
                                Color.Black.copy(alpha = 0.65f)
                            )
                        )
                    )
            )

            // Content: Motivational quote on top, "+ পোস্ট করুন" button on bottom right
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Spacing.lg),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Motivational Quote with sparkles
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        style = AppText.bodySmallBold,
                        text = "“জ্ঞান-হায়া, জ্ঞান হেফাজত হালাল জ্ঞান\nইসলামি জীবনকে করে আরও সুন্দর”",
                        color = MaterialTheme.appColors.onBrand,
                        textAlign = TextAlign.Center,
                        letterSpacing = 0.2.sp
                    )
                }

                // Bottom Right: Prominent "+ পোস্ট করুন" Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onPostClick,
                        shape = PillShape,
                        color = MaterialTheme.colorScheme.primary,
                        shadowElevation = 2.dp,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                style = AppText.bodySmallBold,
                                text = "পোস্ট করুন",
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
