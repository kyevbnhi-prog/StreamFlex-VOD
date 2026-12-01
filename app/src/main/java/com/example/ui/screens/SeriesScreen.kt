package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.localization.LocalAppStrings
import com.example.model.MediaType
import com.example.model.VodItem
import com.example.ui.LuminaAppState
import com.example.ui.util.DeviceFormFactor

@Composable
fun SeriesScreen(
    appState: LuminaAppState,
    formFactor: DeviceFormFactor,
    onOpenDetails: (VodItem) -> Unit,
    onPlayItem: (VodItem, Int?, Int?) -> Unit,
    onToggleWatchlist: (VodItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    BrowseMediaCatalogScreen(
        mediaType = MediaType.SERIES,
        screenTitle = strings.seriesTitle,
        testTag = "series_screen",
        appState = appState,
        formFactor = formFactor,
        onOpenDetails = onOpenDetails,
        onPlayItem = { item ->
            val firstEp = item.seasons.firstOrNull()?.episodes?.firstOrNull()
            onPlayItem(item, firstEp?.seasonNumber, firstEp?.episodeNumber)
        },
        onToggleWatchlist = onToggleWatchlist,
        modifier = modifier
    )
}
