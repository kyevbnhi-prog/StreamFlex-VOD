package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.repository.VodRepository
import com.example.localization.LocalAppStrings
import com.example.model.MediaType
import com.example.model.VodItem
import com.example.ui.LuminaAppState
import com.example.ui.components.CategoryFilterRow
import com.example.ui.components.MediaArtwork
import com.example.ui.components.SectionHeader
import com.example.ui.components.VodPosterCard
import com.example.ui.theme.LuminaBgPrimary
import com.example.ui.theme.LuminaBorder
import com.example.ui.theme.LuminaCardBg
import com.example.ui.theme.LuminaGold
import com.example.ui.theme.LuminaPrimaryAccent
import com.example.ui.theme.LuminaSecondaryAccent
import com.example.ui.theme.LuminaTextPrimary
import com.example.ui.theme.LuminaTextSecondary
import com.example.ui.util.DeviceFormFactor
import com.example.ui.util.luminaFocusable

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailsScreen(
    item: VodItem,
    appState: LuminaAppState,
    formFactor: DeviceFormFactor,
    onBack: () -> Unit,
    onPlay: (VodItem, Int?, Int?) -> Unit,
    onToggleWatchlist: (VodItem) -> Unit,
    onOpenSimilar: (VodItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val language = appState.language
    val isInWatchlist = appState.watchlistIds.contains(item.id)
    val title = item.localizedTitle(language)
    val description = item.localizedDescription(language)

    var selectedSeasonNumber by rememberSaveable(item.id) {
        mutableIntStateOf(item.seasons.firstOrNull()?.seasonNumber ?: 1)
    }

    val currentSeason = remember(item.seasons, selectedSeasonNumber) {
        item.seasons.firstOrNull { it.seasonNumber == selectedSeasonNumber }
            ?: item.seasons.firstOrNull()
    }

    val historyByKey = remember(appState.watchHistory) {
        appState.watchHistory.associateBy { it.historyKey }
    }

    val mainHistory = historyByKey[VodRepository.buildHistoryKey(
        mediaId = item.id,
        seasonNumber = item.seasons.firstOrNull()?.episodes?.firstOrNull()?.seasonNumber,
        episodeNumber = item.seasons.firstOrNull()?.episodes?.firstOrNull()?.episodeNumber
    )] ?: appState.watchHistory.firstOrNull { it.mediaId == item.id }

    val similarItems = remember(appState.catalog, item) {
        appState.catalog.filter { candidate ->
            candidate.id != item.id &&
                (candidate.genres.any { item.genres.contains(it) } || candidate.mediaType == item.mediaType)
        }.take(8)
    }

    val backdropHeight = when (formFactor) {
        DeviceFormFactor.PHONE -> 290.dp
        DeviceFormFactor.TABLET -> 360.dp
        DeviceFormFactor.TV -> 400.dp
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(LuminaBgPrimary)
            .testTag("details_screen"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        // Backdrop Header + Poster + Meta
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(backdropHeight)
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
                                        LuminaBgPrimary.copy(alpha = 0.45f),
                                        Color.Transparent,
                                        LuminaBgPrimary
                                    )
                                )
                            )
                    )
                }

                // Back Button
                Surface(
                    color = LuminaBgPrimary.copy(alpha = 0.72f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, LuminaBorder),
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(16.dp)
                        .minimumInteractiveComponentSize()
                        .luminaFocusable(shape = CircleShape)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("details_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backAction,
                            tint = LuminaTextPrimary
                        )
                    }
                }

                // Overlapping Poster + Title Block
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = backdropHeight - 95.dp, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .width(if (formFactor == DeviceFormFactor.PHONE) 114.dp else 146.dp)
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.5.dp, LuminaBorder, RoundedCornerShape(16.dp))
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
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = LuminaPrimaryAccent.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, LuminaPrimaryAccent.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = if (item.mediaType == MediaType.SERIES) strings.seriesLabel else strings.movieLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LuminaPrimaryAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            if (item.isDemoPreview) {
                                Surface(
                                    color = LuminaSecondaryAccent.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, LuminaSecondaryAccent.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = strings.demoPreviewBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LuminaSecondaryAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = LuminaTextPrimary
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = item.releaseYear.toString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = LuminaTextSecondary
                            )
                            Text("•", color = LuminaTextSecondary)
                            Text(
                                text = if (item.mediaType == MediaType.SERIES) {
                                    strings.seasonsCount(item.seasons.size)
                                } else {
                                    strings.minutesShort(item.durationMinutes)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = LuminaTextSecondary
                            )
                            Text("•", color = LuminaTextSecondary)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = LuminaGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = String.format("%.1f", item.rating),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LuminaTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Genres + Description + Action Buttons
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item.genres.forEach { genre ->
                        Surface(
                            color = LuminaCardBg,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, LuminaBorder)
                        ) {
                            Text(
                                text = genre.localizedName(strings),
                                style = MaterialTheme.typography.labelMedium,
                                color = LuminaTextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = LuminaTextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            val targetSeason = mainHistory?.seasonNumber
                                ?: item.seasons.firstOrNull()?.seasonNumber
                            val targetEpisode = mainHistory?.episodeNumber
                                ?: item.seasons.firstOrNull()?.episodes?.firstOrNull()?.episodeNumber
                            onPlay(item, targetSeason, targetEpisode)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuminaPrimaryAccent,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .luminaFocusable(shape = RoundedCornerShape(14.dp))
                            .testTag("details_play_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (mainHistory != null && mainHistory.positionMs > 0L) {
                                strings.resumeAction
                            } else {
                                strings.playNow
                            },
                            style = MaterialTheme.typography.titleSmall
                        )
                    }

                    OutlinedButton(
                        onClick = { onToggleWatchlist(item) },
                        border = BorderStroke(
                            1.dp,
                            if (isInWatchlist) LuminaSecondaryAccent else LuminaBorder
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isInWatchlist) {
                                LuminaSecondaryAccent.copy(alpha = 0.14f)
                            } else {
                                LuminaCardBg
                            },
                            contentColor = if (isInWatchlist) LuminaSecondaryAccent else LuminaTextPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .luminaFocusable(shape = RoundedCornerShape(14.dp))
                            .testTag("details_watchlist_button")
                    ) {
                        Icon(
                            imageVector = if (isInWatchlist) Icons.Filled.Check else Icons.Filled.Add,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isInWatchlist) strings.inWatchlist else strings.addToWatchlist,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Seasons & Episodes (for Series)
        if (item.mediaType == MediaType.SERIES && item.seasons.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = strings.episodesTitle)
                    CategoryFilterRow(
                        items = item.seasons.map { it.seasonNumber },
                        selected = selectedSeasonNumber,
                        labelFor = { strings.seasonNumber(it) },
                        onSelect = { selectedSeasonNumber = it }
                    )
                }
            }

            val episodes = currentSeason?.episodes.orEmpty()
            items(episodes, key = { it.id }) { ep ->
                val epKey = VodRepository.buildHistoryKey(item.id, ep.seasonNumber, ep.episodeNumber)
                val epHistory = historyByKey[epKey]
                val progress = if (epHistory != null && epHistory.durationMs > 0L) {
                    (epHistory.positionMs.toFloat() / epHistory.durationMs.toFloat()).coerceIn(0.05f, 1f)
                } else {
                    0f
                }

                Surface(
                    color = LuminaCardBg,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, LuminaBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .luminaFocusable(shape = RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onPlay(item, ep.seasonNumber, ep.episodeNumber) }
                        .testTag("episode_card_${ep.seasonNumber}_${ep.episodeNumber}")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(LuminaPrimaryAccent.copy(alpha = 0.2f))
                                    .border(1.dp, LuminaPrimaryAccent.copy(alpha = 0.5f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = strings.playNow,
                                    tint = LuminaSecondaryAccent
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "${ep.episodeNumber}. ${ep.localizedTitle(language)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = LuminaTextPrimary
                                )
                                Text(
                                    text = ep.localizedDescription(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LuminaTextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = strings.minutesShort(ep.durationMinutes),
                                style = MaterialTheme.typography.labelMedium,
                                color = LuminaTextSecondary
                            )
                        }

                        if (progress > 0f) {
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                color = LuminaSecondaryAccent,
                                trackColor = LuminaBorder,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }
            }
        }

        // Similar Content Recommendations
        if (similarItems.isNotEmpty()) {
            item {
                Spacer(Modifier.height(12.dp))
                SectionHeader(title = strings.similarContent)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(similarItems, key = { "sim_${it.id}" }) { sim ->
                        VodPosterCard(
                            item = sim,
                            language = language,
                            isInWatchlist = appState.watchlistIds.contains(sim.id),
                            onClick = { onOpenSimilar(sim) }
                        )
                    }
                }
            }
        }
    }
}
