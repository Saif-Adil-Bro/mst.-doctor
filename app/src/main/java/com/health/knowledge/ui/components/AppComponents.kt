package com.health.knowledge.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.health.knowledge.ui.theme.Radius
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.appColors
import com.health.knowledge.ui.theme.badgeShape
import com.health.knowledge.ui.theme.buttonShape
import com.health.knowledge.ui.theme.cardShape
import com.health.knowledge.ui.theme.dialogShape
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Image
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.health.knowledge.ui.theme.AppMotion
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.CompactCardShape
import com.health.knowledge.ui.theme.ControlShape
import com.health.knowledge.ui.theme.PillShape

enum class AppTopBarStyle { Gradient, Surface, Primary }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    style: AppTopBarStyle = AppTopBarStyle.Surface,
    titleContent: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val titleBlock: @Composable () -> Unit = {
        if (titleContent != null) {
            titleContent()
        } else {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
        }
    }
    val navigationIcon: @Composable () -> Unit = {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "পিছনে যান")
            }
        }
    }

    when (style) {
        AppTopBarStyle.Gradient -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(MaterialTheme.appColors.brandDeep, MaterialTheme.appColors.brandDarker)
                        )
                    )
            ) {
                TopAppBar(
                    title = titleBlock,
                    navigationIcon = navigationIcon,
                    actions = actions,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.appColors.onBrand,
                        navigationIconContentColor = MaterialTheme.appColors.onBrand,
                        actionIconContentColor = MaterialTheme.appColors.onBrand
                    )
                )
            }
        }
        AppTopBarStyle.Primary -> {
            TopAppBar(
                modifier = modifier,
                title = titleBlock,
                navigationIcon = navigationIcon,
                actions = actions,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
        AppTopBarStyle.Surface -> {
            TopAppBar(
                modifier = modifier,
                title = titleBlock,
                navigationIcon = navigationIcon,
                actions = actions,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    }
}

@Composable
fun SectionCard(
    title: String? = null,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    border: BorderStroke? = appBorder(),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = cardShape(),
        border = border,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.card),
            verticalArrangement = Arrangement.spacedBy(Spacing.sectionGapCompact)
        ) {
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            content()
        }
    }
}

@Composable
fun MetricTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    emoji: String? = null
) {
    Surface(
        modifier = modifier,
        shape = cardShape(),
        color = containerColor,
        contentColor = contentColor,
        border = appBorder()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            if (emoji != null) Text(text = emoji, style = MaterialTheme.typography.titleMedium)
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                textAlign = TextAlign.Center
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer
) {
    Surface(
        modifier = modifier,
        shape = badgeShape(),
        color = containerColor
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 2
        )
    }
}

@Composable
fun EmptyState(
    emoji: String,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier.padding(Spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Text(text = emoji, style = MaterialTheme.typography.headlineMedium)
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (action != null) {
            Spacer(Modifier.height(Spacing.xs))
            action()
        }
    }
}

@Composable
fun ErrorState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    emoji: String = "⚠️",
    onRetry: (() -> Unit)? = null,
    retryLabel: String = "আবার চেষ্টা করুন"
) {
    EmptyState(
        emoji = emoji,
        title = title,
        message = message,
        modifier = modifier,
        action = if (onRetry != null) {
            { PrimaryButton(onClick = onRetry) { Text(retryLabel) } }
        } else null
    )
}

/** Standard dialog: 24dp radius, token border, scrollable content. */
@Composable
fun AppDialog(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    confirmButton: (@Composable () -> Unit)? = null,
    dismissButton: (@Composable () -> Unit)? = null,
    scrollable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg),
            shape = dialogShape(),
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            tonalElevation = 6.dp,
            border = appBorder()
        ) {
            Column(
                modifier = Modifier
                    .heightIn(max = 760.dp)
                    .then(
                        if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier
                    )
                    .padding(Spacing.xl),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                if (icon != null) icon()
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                content()
                if (confirmButton != null || dismissButton != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (dismissButton != null) dismissButton()
                        if (dismissButton != null && confirmButton != null) Spacer(Modifier.width(Spacing.sm))
                        if (confirmButton != null) confirmButton()
                    }
                }
            }
        }
    }
}

@Composable
fun PrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.sm),
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = buttonShape(),
        contentPadding = contentPadding,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        content = content
    )
}

@Composable
fun SecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.sm),
    content: @Composable RowScope.() -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = buttonShape(),
        border = appBorder(),
        contentPadding = contentPadding,
        content = content
    )
}

@Composable
fun DestructiveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.sm),
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = buttonShape(),
        contentPadding = contentPadding,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.appColors.danger,
            contentColor = MaterialTheme.appColors.onDanger
        ),
        content = content
    )
}

/** Remote image with fixed-slot themed placeholder, loading and error states. */
@Composable
fun RemoteImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    shape: Shape = RectangleShape
) {
    val context = LocalContext.current
    val request = remember(url) {
        ImageRequest.Builder(context)
            .data(url)
            .crossfade(true)
            .build()
    }
    SubcomposeAsyncImage(
        model = request,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier.clip(shape),
        loading = { RemoteImagePlaceholder(isLoading = true) },
        error = { RemoteImagePlaceholder(isLoading = false) }
    )
}

@Composable
private fun RemoteImagePlaceholder(isLoading: Boolean) {
    if (isLoading) {
        SkeletonBox(
            modifier = Modifier.fillMaxSize(),
            shape = RectangleShape
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Image,
                contentDescription = "ইমেজ লোড হয়নি",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

/**
 * Lightweight themed shimmer brush reserved exclusively for loading skeletons.
 */
@Composable
fun rememberAppShimmerBrush(): Brush {
    val base = MaterialTheme.colorScheme.surfaceVariant
    val highlight = MaterialTheme.colorScheme.surfaceContainerLowest
    val transition = rememberInfiniteTransition(label = "app_shimmer")
    val translate by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = AppMotion.SHIMMER_MS,
                easing = AppMotion.ShimmerEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "app_shimmer_offset"
    )
    return Brush.linearGradient(
        colors = listOf(base, highlight.copy(alpha = 0.7f), base),
        start = Offset(translate, 0f),
        end = Offset(translate + 280f, 180f)
    )
}

@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    shape: Shape = ControlShape,
    brush: Brush = rememberAppShimmerBrush()
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

@Composable
fun ArticleCardSkeleton(
    modifier: Modifier = Modifier,
    brush: Brush = rememberAppShimmerBrush()
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = appBorder(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            SkeletonBox(
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .height(20.dp),
                brush = brush
            )
            SkeletonBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp),
                brush = brush
            )
            SkeletonBox(
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .height(14.dp),
                brush = brush
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                SkeletonBox(modifier = Modifier.width(72.dp).height(24.dp), shape = PillShape, brush = brush)
                SkeletonBox(modifier = Modifier.width(86.dp).height(24.dp), shape = PillShape, brush = brush)
            }
        }
    }
}

/**
 * Home feed skeleton matching fixed widget order:
 * Daily Tip -> Quick Access -> Tibbe banner -> Water calculator -> Chips -> Articles.
 */
@Composable
fun HomeFeedSkeleton(modifier: Modifier = Modifier) {
    val brush = rememberAppShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        // 1. Daily Tip Card placeholder
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg)
                .height(126.dp),
            shape = CardShape,
            brush = brush
        )
        // 2. Quick Access 2-column cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            SkeletonBox(
                modifier = Modifier.weight(1f).height(98.dp),
                shape = CardShape,
                brush = brush
            )
            SkeletonBox(
                modifier = Modifier.weight(1f).height(98.dp),
                shape = CardShape,
                brush = brush
            )
        }
        // 3. Tibbe Nabawi banner
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg)
                .height(74.dp),
            shape = CardShape,
            brush = brush
        )
        // 4. Water Intake Calculator banner
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg)
                .height(74.dp),
            shape = CardShape,
            brush = brush
        )
        // 5. Category chips row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            repeat(4) {
                SkeletonBox(
                    modifier = Modifier.width(76.dp).height(34.dp),
                    shape = PillShape,
                    brush = brush
                )
            }
        }
        // 6. Article cards
        repeat(3) {
            ArticleCardSkeleton(brush = brush)
        }
    }
}

/**
 * Reader skeleton matching DetailScreen and TibbeNabawiDetailScreen layout.
 */
@Composable
fun ArticleDetailSkeleton(modifier: Modifier = Modifier) {
    val brush = rememberAppShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        // Font/theme control bar placeholder
        SkeletonBox(
            modifier = Modifier.fillMaxWidth().height(72.dp),
            shape = CompactCardShape,
            brush = brush
        )
        // Hero card / image placeholder
        SkeletonBox(
            modifier = Modifier.fillMaxWidth().height(160.dp),
            shape = CardShape,
            brush = brush
        )
        // Title lines
        SkeletonBox(
            modifier = Modifier.fillMaxWidth(0.88f).height(26.dp),
            brush = brush
        )
        SkeletonBox(
            modifier = Modifier.fillMaxWidth(0.55f).height(20.dp),
            brush = brush
        )
        // Meta chips
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            SkeletonBox(modifier = Modifier.width(88.dp).height(28.dp), shape = PillShape, brush = brush)
            SkeletonBox(modifier = Modifier.width(96.dp).height(28.dp), shape = PillShape, brush = brush)
        }
        // Body paragraphs
        repeat(5) { idx ->
            SkeletonBox(
                modifier = Modifier
                    .fillMaxWidth(if (idx % 2 == 0) 1f else 0.78f)
                    .height(16.dp),
                brush = brush
            )
        }
    }
}

/**
 * Compact list skeleton matching TibbeNabawiCompactCard rows.
 */
@Composable
fun TibbeNabawiListSkeleton(modifier: Modifier = Modifier) {
    val brush = rememberAppShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        repeat(6) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = CompactCardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = appBorder(),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    SkeletonBox(modifier = Modifier.size(42.dp), shape = ControlShape, brush = brush)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        SkeletonBox(modifier = Modifier.fillMaxWidth(0.45f).height(12.dp), brush = brush)
                        SkeletonBox(modifier = Modifier.fillMaxWidth(0.85f).height(16.dp), brush = brush)
                        SkeletonBox(modifier = Modifier.fillMaxWidth(0.65f).height(12.dp), brush = brush)
                    }
                    SkeletonBox(modifier = Modifier.size(28.dp), shape = CircleShape, brush = brush)
                }
            }
        }
    }
}
