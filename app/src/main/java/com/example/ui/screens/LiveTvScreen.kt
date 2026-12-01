package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.localization.LocalAppStrings
import com.example.model.LiveCategory
import com.example.model.LiveChannel
import com.example.ui.LuminaAppState
import com.example.ui.components.CategoryFilterRow
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.LiveChannelCard
import com.example.ui.theme.LuminaBgPrimary
import com.example.ui.theme.LuminaTextPrimary
import com.example.ui.theme.LuminaTextSecondary
import com.example.ui.util.DeviceFormFactor

@Composable
fun LiveTvScreen(
    appState: LuminaAppState,
    formFactor: DeviceFormFactor,
    onSelectChannel: (LiveChannel) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var selectedCategory by rememberSaveable { mutableStateOf(LiveCategory.ALL) }

    val filteredChannels = remember(
        appState.liveChannels,
        appState.favoriteChannelIds,
        selectedCategory
    ) {
        when (selectedCategory) {
            LiveCategory.ALL -> appState.liveChannels
            LiveCategory.FAVORITES -> appState.liveChannels.filter {
                appState.favoriteChannelIds.contains(it.id)
            }
            else -> appState.liveChannels.filter { it.category == selectedCategory }
        }
    }

    val columns = when (formFactor) {
        DeviceFormFactor.PHONE -> 1
        DeviceFormFactor.TABLET -> 2
        DeviceFormFactor.TV -> 2
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LuminaBgPrimary)
            .testTag("live_tv_screen")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = strings.liveTvTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = LuminaTextPrimary
            )
            Text(
                text = strings.liveTvSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = LuminaTextSecondary
            )
        }

        CategoryFilterRow(
            items = LiveCategory.entries,
            selected = selectedCategory,
            labelFor = { it.localizedName(strings) },
            onSelect = { selectedCategory = it }
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (filteredChannels.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyStatePanel(
                        icon = Icons.Filled.LiveTv,
                        title = strings.catFavorites,
                        subtitle = strings.emptyFavoritesChannels,
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }
            } else {
                items(filteredChannels, key = { it.id }) { channel ->
                    LiveChannelCard(
                        channel = channel,
                        language = appState.language,
                        isFavorite = appState.favoriteChannelIds.contains(channel.id),
                        onPlayClick = { onSelectChannel(channel) },
                        onToggleFavorite = { onToggleFavorite(channel.id) }
                    )
                }
            }
        }
    }
}
