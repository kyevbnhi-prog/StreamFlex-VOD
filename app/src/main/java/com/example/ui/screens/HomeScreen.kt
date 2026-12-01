package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.localization.LocalAppStrings
import com.example.model.Genre
import com.example.model.MediaType
import com.example.model.VodItem
import com.example.ui.LuminaAppState
import com.example.ui.components.CategoryFilterRow
import com.example.ui.components.ContinueWatchingCard
import com.example.ui.components.FeaturedHeroBanner
import com.example.ui.components.LuminaLogoMark
import com.example.ui.components.SectionHeader
import com.example.ui.components.VodPosterCard
import com.example.ui.theme.LuminaBgPrimary
import com.example.ui.theme.LuminaTextPrimary
import com.example.ui.theme.LuminaTextSecondary
import com.example.ui.util.DeviceFormFactor

@Composable
fun HomeScreen(
    appState: LuminaAppState,
    formFactor: DeviceFormFactor,
    onOpenDetails: (VodItem) -> Unit,
    onPlayItem: (VodItem, Int?, Int?) -> Unit,
    onToggleWatchlist: (VodItem) -> Unit,
    onViewAllMovies: () -> Unit = {},
    onViewAllSeries: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var selectedGenre by rememberSaveable { mutableStateOf(Genre.ALL) }

    val filteredCatalog = remember(appState.catalog, selectedGenre) {
        if (selectedGenre == Genre.ALL) appState.catalog
        else appState.catalog.filter { it.genres.contains(selectedGenre) }
    }

    val featuredItem = remember(filteredCatalog, appState.catalog) {
        filteredCatalog.firstOrNull { it.isFeatured }
            ?: filteredCatalog.firstOrNull()
            ?: appState.catalog.firstOrNull()
    }

    val trendingMovies = remember(filteredCatalog) {
        filteredCatalog.filter { it.mediaType == MediaType.MOVIE && it.isTrending }
            .ifEmpty { filteredCatalog.filter { it.mediaType == MediaType.MOVIE } }
    }

    val popularSeries = remember(filteredCatalog) {
        filteredCatalog.filter { it.mediaType == MediaType.SERIES && it.isPopular }
            .ifEmpty { filteredCatalog.filter { it.mediaType == MediaType.SERIES } }
    }

    val recentlyAdded = remember(filteredCatalog) {
        filteredCatalog.filter { it.isRecentlyAdded }.ifEmpty { filteredCatalog }
    }

    val recommended = remember(filteredCatalog) {
        filteredCatalog.filter { it.isRecommended }.ifEmpty { filteredCatalog }
    }

    val cardWidth = when (formFactor) {
        DeviceFormFactor.PHONE -> 142.dp
        DeviceFormFactor.TABLET -> 168.dp
        DeviceFormFactor.TV -> 188.dp
    }
    val bannerHeight = when (formFactor) {
        DeviceFormFactor.PHONE -> 290.dp
        DeviceFormFactor.TABLET -> 350.dp
        DeviceFormFactor.TV -> 390.dp
    }

    val catalogMap = remember(appState.catalog) {
        appState.catalog.associateBy { it.id }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(LuminaBgPrimary)
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header with Personalized Greeting
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.greetingEvening(appState.userName.ifBlank { strings.appName }),
                        style = MaterialTheme.typography.headlineMedium,
                        color = LuminaTextPrimary,
                        modifier = Modifier.testTag("home_greeting")
                    )
                    Text(
                        text = strings.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = LuminaTextSecondary
                    )
                }
                LuminaLogoMark(size = 34.dp)
            }
        }

        // Featured Banner
        if (featuredItem != null) {
            item {
                FeaturedHeroBanner(
                    item = featuredItem,
                    language = appState.language,
                    isInWatchlist = appState.watchlistIds.contains(featuredItem.id),
                    bannerHeight = bannerHeight,
                    onPlayClick = {
                        val firstEp = featuredItem.seasons.firstOrNull()?.episodes?.firstOrNull()
                        onPlayItem(featuredItem, firstEp?.seasonNumber, firstEp?.episodeNumber)
                    },
                    onDetailsClick = { onOpenDetails(featuredItem) },
                    onWatchlistToggle = { onToggleWatchlist(featuredItem) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Genre Categories
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = strings.genreCategories)
                CategoryFilterRow(
                    items = Genre.entries,
                    selected = selectedGenre,
                    labelFor = { it.localizedName(strings) },
                    onSelect = { selectedGenre = it }
                )
            }
        }

        // Continue Watching (ONLY when watchHistory is non-empty!)
        val continueItems = appState.watchHistory.mapNotNull { entry ->
            catalogMap[entry.mediaId]?.let { item -> entry to item }
        }
        if (continueItems.isNotEmpty()) {
            item {
                Column {
                    SectionHeader(title = strings.continueWatching)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(continueItems, key = { it.first.historyKey }) { (history, vod) ->
                            ContinueWatchingCard(
                                item = vod,
                                history = history,
                                language = appState.language,
                                onClick = {
                                    onPlayItem(vod, history.seasonNumber, history.episodeNumber)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Trending Movies
        if (trendingMovies.isNotEmpty()) {
            item {
                VodCarouselSection(
                    title = strings.trendingMovies,
                    items = trendingMovies,
                    appState = appState,
                    cardWidth = cardWidth,
                    onOpenDetails = onOpenDetails,
                    onViewAll = onViewAllMovies
                )
            }
        }

        // Popular Series
        if (popularSeries.isNotEmpty()) {
            item {
                VodCarouselSection(
                    title = strings.popularSeries,
                    items = popularSeries,
                    appState = appState,
                    cardWidth = cardWidth,
                    onOpenDetails = onOpenDetails,
                    onViewAll = onViewAllSeries
                )
            }
        }

        // Recently Added
        if (recentlyAdded.isNotEmpty()) {
            item {
                VodCarouselSection(
                    title = strings.recentlyAdded,
                    items = recentlyAdded,
                    appState = appState,
                    cardWidth = cardWidth,
                    onOpenDetails = onOpenDetails
                )
            }
        }

        // Recommended for You
        if (recommended.isNotEmpty()) {
            item {
                VodCarouselSection(
                    title = strings.recommendedForYou,
                    items = recommended,
                    appState = appState,
                    cardWidth = cardWidth,
                    onOpenDetails = onOpenDetails
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun VodCarouselSection(
    title: String,
    items: List<VodItem>,
    appState: LuminaAppState,
    cardWidth: androidx.compose.ui.unit.Dp,
    onOpenDetails: (VodItem) -> Unit,
    onViewAll: (() -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    Column {
        SectionHeader(
            title = title,
            trailing = if (onViewAll != null) {
                {
                    androidx.compose.material3.TextButton(onClick = onViewAll) {
                        Text(
                            text = strings.viewAllAction,
                            color = com.example.ui.theme.LuminaSecondaryAccent,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            } else null
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { "${title}_${it.id}" }) { item ->
                VodPosterCard(
                    item = item,
                    language = appState.language,
                    isInWatchlist = appState.watchlistIds.contains(item.id),
                    onClick = { onOpenDetails(item) },
                    cardWidth = cardWidth
                )
            }
        }
    }
}
