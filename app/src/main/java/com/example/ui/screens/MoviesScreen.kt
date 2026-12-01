package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.model.SortOption
import com.example.model.VodItem
import com.example.ui.LuminaAppState
import com.example.ui.components.CategoryFilterRow
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FeaturedHeroBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.VodPosterCard
import com.example.ui.theme.LuminaBgPrimary
import com.example.ui.theme.LuminaBgSecondary
import com.example.ui.theme.LuminaBorder
import com.example.ui.theme.LuminaCardBg
import com.example.ui.theme.LuminaPrimaryAccent
import com.example.ui.theme.LuminaSecondaryAccent
import com.example.ui.theme.LuminaTextPrimary
import com.example.ui.theme.LuminaTextSecondary
import com.example.ui.util.DeviceFormFactor
import com.example.ui.util.luminaFocusable

@Composable
fun MoviesScreen(
    appState: LuminaAppState,
    formFactor: DeviceFormFactor,
    onOpenDetails: (VodItem) -> Unit,
    onPlayItem: (VodItem) -> Unit,
    onToggleWatchlist: (VodItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    BrowseMediaCatalogScreen(
        mediaType = MediaType.MOVIE,
        screenTitle = strings.moviesTitle,
        testTag = "movies_screen",
        appState = appState,
        formFactor = formFactor,
        onOpenDetails = onOpenDetails,
        onPlayItem = { item -> onPlayItem(item) },
        onToggleWatchlist = onToggleWatchlist,
        modifier = modifier
    )
}

@Composable
fun BrowseMediaCatalogScreen(
    mediaType: MediaType,
    screenTitle: String,
    testTag: String,
    appState: LuminaAppState,
    formFactor: DeviceFormFactor,
    onOpenDetails: (VodItem) -> Unit,
    onPlayItem: (VodItem) -> Unit,
    onToggleWatchlist: (VodItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var selectedGenre by rememberSaveable { mutableStateOf(Genre.ALL) }
    var sortOption by rememberSaveable { mutableStateOf(SortOption.TRENDING) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val baseItems = remember(appState.catalog, mediaType) {
        appState.catalog.filter { it.mediaType == mediaType }
    }

    val featured = remember(baseItems) {
        baseItems.firstOrNull { it.isFeatured } ?: baseItems.firstOrNull()
    }

    val popularItems = remember(baseItems) {
        baseItems.filter { it.isPopular || it.isTrending }
    }

    val recentItems = remember(baseItems) {
        baseItems.filter { it.isRecentlyAdded }
    }

    val filteredAndSorted = remember(baseItems, selectedGenre, sortOption, searchQuery, appState.language) {
        val q = searchQuery.trim().lowercase()
        val filtered = baseItems.filter { item ->
            val genreMatch = selectedGenre == Genre.ALL || item.genres.contains(selectedGenre)
            val queryMatch = q.isEmpty() ||
                item.localizedTitle(appState.language).lowercase().contains(q) ||
                item.titleEn.lowercase().contains(q)
            genreMatch && queryMatch
        }
        when (sortOption) {
            SortOption.TRENDING -> filtered.sortedByDescending { it.isTrending || it.isFeatured }
            SortOption.TOP_RATED -> filtered.sortedByDescending { it.rating }
            SortOption.NEWEST -> filtered.sortedByDescending { it.releaseYear }
            SortOption.ALPHABETICAL -> filtered.sortedBy { it.localizedTitle(appState.language).lowercase() }
        }
    }

    val gridColumns = when (formFactor) {
        DeviceFormFactor.PHONE -> 2
        DeviceFormFactor.TABLET -> 4
        DeviceFormFactor.TV -> 5
    }
    val bannerHeight = when (formFactor) {
        DeviceFormFactor.PHONE -> 250.dp
        DeviceFormFactor.TABLET -> 310.dp
        DeviceFormFactor.TV -> 350.dp
    }
    val cardWidth = when (formFactor) {
        DeviceFormFactor.PHONE -> 142.dp
        DeviceFormFactor.TABLET -> 168.dp
        DeviceFormFactor.TV -> 184.dp
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(gridColumns),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .background(LuminaBgPrimary)
            .testTag(testTag)
    ) {
        // Title + Sort row
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = screenTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = LuminaTextPrimary
                )

                Box {
                    OutlinedButton(
                        onClick = { sortMenuExpanded = true },
                        border = BorderStroke(1.dp, LuminaBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .luminaFocusable(shape = RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Sort,
                            contentDescription = null,
                            tint = LuminaSecondaryAccent
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${strings.sortLabel}: ${sortOption.localizedName(strings)}",
                            color = LuminaTextPrimary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false },
                        containerColor = LuminaBgSecondary
                    ) {
                        SortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option.localizedName(strings),
                                        color = if (option == sortOption) LuminaSecondaryAccent else LuminaTextPrimary
                                    )
                                },
                                onClick = {
                                    sortOption = option
                                    sortMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Inline search bar
        item(span = { GridItemSpan(maxLineSpan) }) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.filterByTitle, color = LuminaTextSecondary) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = LuminaSecondaryAccent
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = strings.cancel,
                                tint = LuminaTextSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LuminaPrimaryAccent,
                    unfocusedBorderColor = LuminaBorder,
                    focusedTextColor = LuminaTextPrimary,
                    unfocusedTextColor = LuminaTextPrimary,
                    focusedContainerColor = LuminaCardBg,
                    unfocusedContainerColor = LuminaCardBg
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Featured banner when not actively searching
        if (featured != null && searchQuery.isBlank() && selectedGenre == Genre.ALL) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                FeaturedHeroBanner(
                    item = featured,
                    language = appState.language,
                    isInWatchlist = appState.watchlistIds.contains(featured.id),
                    bannerHeight = bannerHeight,
                    onPlayClick = { onPlayItem(featured) },
                    onDetailsClick = { onOpenDetails(featured) },
                    onWatchlistToggle = { onToggleWatchlist(featured) }
                )
            }
        }

        // Genre filter chips
        item(span = { GridItemSpan(maxLineSpan) }) {
            CategoryFilterRow(
                items = Genre.entries,
                selected = selectedGenre,
                labelFor = { it.localizedName(strings) },
                onSelect = { selectedGenre = it },
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }

        // Carousels when browsing unfiltered
        if (searchQuery.isBlank() && selectedGenre == Genre.ALL && sortOption == SortOption.TRENDING) {
            if (popularItems.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        SectionHeader(
                            title = if (mediaType == MediaType.MOVIE) strings.trendingSection else strings.popularSection
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(popularItems, key = { "pop_${it.id}" }) { item ->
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
            }

            if (recentItems.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        SectionHeader(title = strings.recentlyAdded)
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(recentItems, key = { "rec_${it.id}" }) { item ->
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
            }
        }

        // All / Filtered Grid Header
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionHeader(
                title = if (mediaType == MediaType.MOVIE) strings.allMovies else strings.allSeries
            )
        }

        if (filteredAndSorted.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyStatePanel(
                    icon = Icons.Filled.Movie,
                    title = strings.noMatchingContent
                )
            }
        } else {
            items(filteredAndSorted, key = { "grid_${it.id}" }) { item ->
                VodPosterCard(
                    item = item,
                    language = appState.language,
                    isInWatchlist = appState.watchlistIds.contains(item.id),
                    onClick = { onOpenDetails(item) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
