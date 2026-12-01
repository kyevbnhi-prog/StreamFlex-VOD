package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.localization.LocalAppStrings
import com.example.model.LiveChannel
import com.example.model.MediaType
import com.example.model.VodItem
import com.example.ui.LuminaAppState
import com.example.ui.components.CategoryFilterRow
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.LiveChannelCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.VodPosterCard
import com.example.ui.theme.LuminaBgPrimary
import com.example.ui.theme.LuminaBorder
import com.example.ui.theme.LuminaCardBg
import com.example.ui.theme.LuminaPrimaryAccent
import com.example.ui.theme.LuminaSecondaryAccent
import com.example.ui.theme.LuminaTextPrimary
import com.example.ui.theme.LuminaTextSecondary
import com.example.ui.util.DeviceFormFactor
import com.example.ui.util.luminaFocusable

enum class SearchFilterType {
    ALL, MOVIES, SERIES, LIVE_TV
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    appState: LuminaAppState,
    formFactor: DeviceFormFactor,
    onOpenDetails: (VodItem) -> Unit,
    onPlayLiveChannel: (LiveChannel) -> Unit,
    onToggleFavoriteChannel: (String) -> Unit,
    onRecordSearch: (String) -> Unit,
    onRemoveSearchQuery: (String) -> Unit,
    onClearSearchHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var query by rememberSaveable { mutableStateOf("") }
    var filterType by rememberSaveable { mutableStateOf(SearchFilterType.ALL) }

    val matchingVod = remember(appState.catalog, query, filterType, appState.language) {
        if (filterType == SearchFilterType.LIVE_TV) emptyList()
        else {
            val q = query.trim().lowercase()
            appState.catalog.filter { item ->
                val matchesType = when (filterType) {
                    SearchFilterType.ALL -> true
                    SearchFilterType.MOVIES -> item.mediaType == MediaType.MOVIE
                    SearchFilterType.SERIES -> item.mediaType == MediaType.SERIES
                    SearchFilterType.LIVE_TV -> false
                }
                val matchesQuery = q.isEmpty() ||
                    item.localizedTitle(appState.language).lowercase().contains(q) ||
                    item.titleEn.lowercase().contains(q) ||
                    item.genres.any { it.localizedName(strings).lowercase().contains(q) }
                matchesType && matchesQuery
            }
        }
    }

    val matchingChannels = remember(appState.liveChannels, query, filterType, appState.language) {
        if (filterType == SearchFilterType.MOVIES || filterType == SearchFilterType.SERIES) emptyList()
        else {
            val q = query.trim().lowercase()
            appState.liveChannels.filter { ch ->
                q.isEmpty() ||
                    ch.localizedName(appState.language).lowercase().contains(q) ||
                    ch.nameEn.lowercase().contains(q) ||
                    ch.callsign.lowercase().contains(q) ||
                    ch.category.localizedName(strings).lowercase().contains(q)
            }
        }
    }

    val gridColumns = when (formFactor) {
        DeviceFormFactor.PHONE -> 2
        DeviceFormFactor.TABLET -> 4
        DeviceFormFactor.TV -> 5
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LuminaBgPrimary)
            .testTag("search_screen")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.navSearch,
                style = MaterialTheme.typography.headlineMedium,
                color = LuminaTextPrimary
            )

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchPlaceholder, color = LuminaTextSecondary) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = LuminaSecondaryAccent
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { query = "" },
                            modifier = Modifier.testTag("search_clear_input")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = strings.clearSearchHistory,
                                tint = LuminaTextSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        if (query.isNotBlank()) onRecordSearch(query)
                    }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LuminaPrimaryAccent,
                    unfocusedBorderColor = LuminaBorder,
                    focusedTextColor = LuminaTextPrimary,
                    unfocusedTextColor = LuminaTextPrimary,
                    cursorColor = LuminaSecondaryAccent,
                    focusedContainerColor = LuminaCardBg,
                    unfocusedContainerColor = LuminaCardBg
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input_field")
            )
        }

        CategoryFilterRow(
            items = SearchFilterType.entries,
            selected = filterType,
            labelFor = {
                when (it) {
                    SearchFilterType.ALL -> strings.searchFilterAll
                    SearchFilterType.MOVIES -> strings.navMovies
                    SearchFilterType.SERIES -> strings.navSeries
                    SearchFilterType.LIVE_TV -> strings.navLiveTv
                }
            },
            onSelect = { filterType = it }
        )

        Spacer(modifier = Modifier.height(10.dp))

        val totalCount = matchingVod.size + matchingChannels.size

        LazyVerticalGrid(
            columns = GridCells.Fixed(gridColumns),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Search History section when query is empty and history exists
            if (query.isBlank() && appState.searchHistory.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.searchHistoryTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = LuminaTextPrimary
                            )
                            TextButton(
                                onClick = onClearSearchHistory,
                                modifier = Modifier.testTag("clear_search_history_button")
                            ) {
                                Text(
                                    text = strings.clearSearchHistory,
                                    color = LuminaSecondaryAccent
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            appState.searchHistory.forEach { term ->
                                Surface(
                                    color = LuminaCardBg,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, LuminaBorder),
                                    modifier = Modifier
                                        .luminaFocusable(shape = RoundedCornerShape(50))
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            query = term
                                            onRecordSearch(term)
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            start = 12.dp,
                                            end = 6.dp,
                                            top = 6.dp,
                                            bottom = 6.dp
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.History,
                                            contentDescription = null,
                                            tint = LuminaTextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = term,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = LuminaTextPrimary
                                        )
                                        IconButton(
                                            onClick = { onRemoveSearchQuery(term) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = strings.removeItem,
                                                tint = LuminaTextSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (query.isNotBlank() && totalCount == 0) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyStatePanel(
                        icon = Icons.Filled.SearchOff,
                        title = strings.emptySearchTitle,
                        subtitle = strings.emptySearchSubtitle,
                        modifier = Modifier
                            .padding(top = 24.dp)
                            .testTag("empty_search_state")
                    )
                }
            } else {
                if (query.isNotBlank()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = strings.resultsCount(totalCount),
                            style = MaterialTheme.typography.labelLarge,
                            color = LuminaTextSecondary
                        )
                    }
                }

                if (matchingVod.isNotEmpty()) {
                    items(matchingVod, key = { "vod_${it.id}" }) { item ->
                        VodPosterCard(
                            item = item,
                            language = appState.language,
                            isInWatchlist = appState.watchlistIds.contains(item.id),
                            onClick = {
                                if (query.isNotBlank()) onRecordSearch(query)
                                onOpenDetails(item)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (matchingChannels.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        SectionHeader(
                            title = strings.liveTvTitle,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    items(
                        items = matchingChannels,
                        key = { "ch_${it.id}" },
                        span = { GridItemSpan(if (formFactor == DeviceFormFactor.PHONE) maxLineSpan else 2) }
                    ) { channel ->
                        LiveChannelCard(
                            channel = channel,
                            language = appState.language,
                            isFavorite = appState.favoriteChannelIds.contains(channel.id),
                            onPlayClick = {
                                if (query.isNotBlank()) onRecordSearch(query)
                                onPlayLiveChannel(channel)
                            },
                            onToggleFavorite = { onToggleFavoriteChannel(channel.id) }
                        )
                    }
                }
            }
        }
    }
}
