package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.WatchHistoryEntity
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.model.LiveChannel
import com.example.model.MediaType
import com.example.model.VodItem
import com.example.ui.theme.LuminaBgPrimary
import com.example.ui.theme.LuminaBgSecondary
import com.example.ui.theme.LuminaBorder
import com.example.ui.theme.LuminaCardBg
import com.example.ui.theme.LuminaGold
import com.example.ui.theme.LuminaLiveRed
import com.example.ui.theme.LuminaPrimaryAccent
import com.example.ui.theme.LuminaSecondaryAccent
import com.example.ui.theme.LuminaTextPrimary
import com.example.ui.theme.LuminaTextSecondary
import com.example.ui.util.luminaFocusable

@Composable
fun LuminaLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val prismBrush = Brush.linearGradient(
            colors = listOf(LuminaPrimaryAccent, LuminaSecondaryAccent),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
        val outerTriangle = Path().apply {
            moveTo(w * 0.22f, h * 0.14f)
            lineTo(w * 0.88f, h * 0.50f)
            lineTo(w * 0.22f, h * 0.86f)
            close()
        }
        drawPath(
            path = outerTriangle,
            brush = prismBrush
        )
        val innerFacet = Path().apply {
            moveTo(w * 0.22f, h * 0.14f)
            lineTo(w * 0.58f, h * 0.50f)
            lineTo(w * 0.22f, h * 0.50f)
            close()
        }
        drawPath(
            path = innerFacet,
            color = Color.White.copy(alpha = 0.22f)
        )
        drawPath(
            path = outerTriangle,
            color = Color.White.copy(alpha = 0.3f),
            style = Stroke(width = w * 0.03f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun MediaArtwork(
    @DrawableRes drawableRes: Int?,
    imageUrl: String?,
    gradientStart: Long,
    gradientEnd: Long,
    title: String,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        when {
            !imageUrl.isNullOrBlank() -> {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            drawableRes != null -> {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                val startColor = Color(gradientStart)
                val endColor = Color(gradientEnd)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(startColor, endColor, LuminaBgSecondary)
                            )
                        )
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = LuminaSecondaryAccent.copy(alpha = 0.14f),
                            radius = size.minDimension * 0.48f,
                            center = Offset(size.width * 0.85f, size.height * 0.18f)
                        )
                        drawCircle(
                            color = LuminaPrimaryAccent.copy(alpha = 0.16f),
                            radius = size.minDimension * 0.35f,
                            center = Offset(size.width * 0.15f, size.height * 0.82f)
                        )
                    }
                    Text(
                        text = title.take(1).uppercase(),
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White.copy(alpha = 0.22f),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(LuminaPrimaryAccent, LuminaSecondaryAccent)
                        )
                    )
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = LuminaTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        trailing?.invoke()
    }
}

@Composable
fun VodPosterCard(
    item: VodItem,
    language: AppLanguage,
    isInWatchlist: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardWidth: Dp = 142.dp
) {
    val strings = LocalAppStrings.current
    val title = item.localizedTitle(language)
    Column(
        modifier = modifier
            .width(cardWidth)
            .clip(RoundedCornerShape(16.dp))
            .luminaFocusable(
                shape = RoundedCornerShape(16.dp),
                defaultBorderColor = LuminaBorder.copy(alpha = 0.7f)
            )
            .clickable(onClick = onClick)
            .background(LuminaCardBg)
            .testTag("vod_card_${item.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
        ) {
            MediaArtwork(
                drawableRes = item.posterRes,
                imageUrl = item.posterUrl,
                gradientStart = item.cardGradientStart,
                gradientEnd = item.cardGradientEnd,
                title = title,
                contentDescription = title,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, LuminaBgPrimary.copy(alpha = 0.72f)),
                            startY = 180f
                        )
                    )
            )
            // Rating badge
            Surface(
                color = LuminaBgPrimary.copy(alpha = 0.8f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, LuminaBorder),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = LuminaGold,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = String.format("%.1f", item.rating),
                        style = MaterialTheme.typography.labelSmall,
                        color = LuminaTextPrimary
                    )
                }
            }
            if (isInWatchlist) {
                Surface(
                    color = LuminaPrimaryAccent,
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(22.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = strings.inWatchlist,
                        tint = Color.White,
                        modifier = Modifier.padding(4.dp)
                    )
                }
            }
            if (item.isDemoPreview) {
                Surface(
                    color = LuminaSecondaryAccent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(0.8.dp, LuminaSecondaryAccent.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = strings.demoPreviewBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = LuminaSecondaryAccent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        maxLines = 1
                    )
                }
            }
        }
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = LuminaTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val meta = buildString {
                append(item.releaseYear)
                append(" • ")
                append(
                    if (item.mediaType == MediaType.SERIES) strings.seasonsCount(item.seasons.size)
                    else strings.minutesShort(item.durationMinutes)
                )
            }
            Text(
                text = meta,
                style = MaterialTheme.typography.bodySmall,
                color = LuminaTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ContinueWatchingCard(
    item: VodItem,
    history: WatchHistoryEntity,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val title = item.localizedTitle(language)
    val progressFraction = if (history.durationMs > 0L) {
        (history.positionMs.toFloat() / history.durationMs.toFloat()).coerceIn(0.05f, 1f)
    } else {
        0.15f
    }

    Column(
        modifier = modifier
            .width(236.dp)
            .clip(RoundedCornerShape(16.dp))
            .luminaFocusable(
                shape = RoundedCornerShape(16.dp),
                defaultBorderColor = LuminaBorder
            )
            .clickable(onClick = onClick)
            .background(LuminaCardBg)
            .testTag("continue_card_${history.historyKey}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            MediaArtwork(
                drawableRes = item.backdropRes ?: item.posterRes,
                imageUrl = item.backdropUrl ?: item.posterUrl,
                gradientStart = item.cardGradientStart,
                gradientEnd = item.cardGradientEnd,
                title = title,
                contentDescription = title,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LuminaBgPrimary.copy(alpha = 0.35f))
            )
            Surface(
                color = LuminaPrimaryAccent.copy(alpha = 0.9f),
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = strings.resumeAction,
                    tint = Color.White,
                    modifier = Modifier.padding(10.dp)
                )
            }
            LinearProgressIndicator(
                progress = { progressFraction },
                color = LuminaSecondaryAccent,
                trackColor = LuminaBorder,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(4.dp)
            )
        }
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = LuminaTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val subtitleText = if (history.seasonNumber != null && history.episodeNumber != null) {
                "S${history.seasonNumber} • E${history.episodeNumber}"
            } else {
                strings.progressPercent((progressFraction * 100).toInt())
            }
            Text(
                text = subtitleText,
                style = MaterialTheme.typography.bodySmall,
                color = LuminaTextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun FeaturedHeroBanner(
    item: VodItem,
    language: AppLanguage,
    isInWatchlist: Boolean,
    bannerHeight: Dp,
    onPlayClick: () -> Unit,
    onDetailsClick: () -> Unit,
    onWatchlistToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val title = item.localizedTitle(language)
    val description = item.localizedDescription(language)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(bannerHeight)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, LuminaBorder, RoundedCornerShape(24.dp))
    ) {
        MediaArtwork(
            drawableRes = item.backdropRes ?: item.posterRes,
            imageUrl = item.backdropUrl ?: item.posterUrl,
            gradientStart = item.cardGradientStart,
            gradientEnd = item.cardGradientEnd,
            title = title,
            contentDescription = title,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            LuminaBgPrimary.copy(alpha = 0.55f),
                            LuminaBgPrimary.copy(alpha = 0.96f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = LuminaPrimaryAccent,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = strings.featuredBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (item.isDemoPreview) {
                    Surface(
                        color = LuminaCardBg.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, LuminaSecondaryAccent.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = strings.demoPreviewBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = LuminaSecondaryAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = LuminaGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = String.format("%.1f", item.rating),
                        style = MaterialTheme.typography.labelMedium,
                        color = LuminaTextPrimary
                    )
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.displayMedium,
                color = LuminaTextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = LuminaTextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPlayClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LuminaPrimaryAccent,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .luminaFocusable(shape = RoundedCornerShape(14.dp))
                        .testTag("hero_play_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(strings.playNow, style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onDetailsClick,
                    border = BorderStroke(1.dp, LuminaBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = LuminaCardBg.copy(alpha = 0.75f),
                        contentColor = LuminaTextPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .luminaFocusable(shape = RoundedCornerShape(14.dp), defaultBorderColor = LuminaBorder)
                        .testTag("hero_details_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(strings.moreInfo, style = MaterialTheme.typography.labelLarge)
                }

                Surface(
                    color = LuminaCardBg.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (isInWatchlist) LuminaSecondaryAccent else LuminaBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .luminaFocusable(shape = RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onWatchlistToggle)
                        .testTag("hero_watchlist_button")
                ) {
                    Icon(
                        imageVector = if (isInWatchlist) Icons.Filled.Check else Icons.Filled.Add,
                        contentDescription = if (isInWatchlist) strings.inWatchlist else strings.addToWatchlist,
                        tint = if (isInWatchlist) LuminaSecondaryAccent else LuminaTextPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun <T> CategoryFilterRow(
    items: List<T>,
    selected: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items) { entry ->
            val isSelected = entry == selected
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) LuminaPrimaryAccent else LuminaCardBg,
                label = "chip_bg"
            )
            Surface(
                color = bgColor,
                shape = RoundedCornerShape(50),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) LuminaPrimaryAccent else LuminaBorder
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .luminaFocusable(shape = RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .clickable { onSelect(entry) }
            ) {
                Text(
                    text = labelFor(entry),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) Color.White else LuminaTextSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
fun LiveChannelCard(
    channel: LiveChannel,
    language: AppLanguage,
    isFavorite: Boolean,
    onPlayClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Surface(
        color = LuminaCardBg,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, LuminaBorder),
        modifier = modifier
            .fillMaxWidth()
            .luminaFocusable(shape = RoundedCornerShape(18.dp), defaultBorderColor = LuminaBorder)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onPlayClick)
            .testTag("live_channel_${channel.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Channel Logo Badge
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(channel.primaryColorHex),
                                Color(channel.secondaryColorHex)
                            )
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = channel.callsign,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "CH ${channel.channelNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = LuminaLiveRed.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, LuminaLiveRed.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(LuminaLiveRed.copy(alpha = pulseAlpha))
                            )
                            Text(
                                text = strings.liveBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = LuminaLiveRed
                            )
                        }
                    }
                    Text(
                        text = channel.category.localizedName(strings),
                        style = MaterialTheme.typography.labelMedium,
                        color = LuminaSecondaryAccent
                    )
                    Surface(
                        color = LuminaBgSecondary,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, LuminaBorder)
                    ) {
                        Text(
                            text = channel.resolutionLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = LuminaTextSecondary,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = channel.localizedName(language),
                    style = MaterialTheme.typography.titleMedium,
                    color = LuminaTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${strings.nowPlaying}: ${channel.localizedCurrentProgram(language)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = LuminaTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .luminaFocusable(shape = CircleShape)
                    .testTag("fav_channel_${channel.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (isFavorite) strings.removeFromFavorites else strings.addToFavorites,
                    tint = if (isFavorite) LuminaLiveRed else LuminaTextSecondary
                )
            }
        }
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = LuminaBgSecondary,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, LuminaBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                LuminaPrimaryAccent.copy(alpha = 0.22f),
                                LuminaSecondaryAccent.copy(alpha = 0.22f)
                            )
                        )
                    )
                    .border(1.dp, LuminaPrimaryAccent.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = LuminaSecondaryAccent,
                    modifier = Modifier.size(32.dp)
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = LuminaTextPrimary,
                textAlign = TextAlign.Center
            )

            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LuminaTextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            if (!actionLabel.isNullOrBlank() && onAction != null) {
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LuminaPrimaryAccent,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .luminaFocusable(shape = RoundedCornerShape(14.dp))
                ) {
                    Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
