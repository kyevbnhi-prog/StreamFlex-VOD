package com.example.ui.screens.magic

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.localization.LocalAppStrings
import com.example.model.Genre
import com.example.model.VodItem
import com.example.ui.LuminaAppState
import com.example.ui.components.CategoryFilterRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.VodPosterCard
import com.example.ui.theme.LuminaCardBg
import com.example.ui.theme.LuminaElectricBlue
import com.example.ui.theme.LuminaNeonCyan
import com.example.ui.theme.LuminaNeonDarkBg
import com.example.ui.theme.LuminaNeonPurple
import com.example.ui.theme.LuminaTextPrimary
import com.example.ui.util.DeviceFormFactor
import com.example.ui.util.luminaFocusable

private enum class CinemaMood {
    ALL, EPIC, MYSTERY
}

@Composable
fun MagicCinemaScreen(
    appState: LuminaAppState,
    formFactor: DeviceFormFactor,
    onBack: () -> Unit,
    onOpenMovies: () -> Unit,
    onOpenSeries: () -> Unit,
    onOpenDetails: (VodItem) -> Unit
) {
    val strings = LocalAppStrings.current
    var mood by remember { mutableStateOf(CinemaMood.ALL) }

    val picks = remember(appState.catalog, mood) {
        when (mood) {
            CinemaMood.ALL -> appState.catalog
            CinemaMood.EPIC -> appState.catalog.filter {
                it.genres.contains(Genre.SCI_FI) || it.genres.contains(Genre.FANTASY) || it.genres.contains(Genre.ACTION)
            }
            CinemaMood.MYSTERY -> appState.catalog.filter {
                it.genres.contains(Genre.THRILLER) || it.genres.contains(Genre.CRIME) || it.genres.contains(Genre.DRAMA)
            }
        }
    }

    val columns = when (formFactor) {
        DeviceFormFactor.PHONE -> 2
        DeviceFormFactor.TABLET -> 4
        DeviceFormFactor.TV -> 5
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LuminaNeonDarkBg)
            .statusBarsPadding()
            .testTag("magic_cinema_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .background(LuminaCardBg, CircleShape)
                    .luminaFocusable(shape = CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backAction, tint = LuminaTextPrimary)
            }
            Text(strings.catCinemaTitle, style = MaterialTheme.typography.headlineSmall, color = LuminaTextPrimary)
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Quick portals to Movies & Series catalogs
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = LuminaElectricBlue.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, LuminaElectricBlue),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenMovies)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Movie, contentDescription = null, tint = LuminaNeonCyan, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(strings.cinemaExploreMovies, style = MaterialTheme.typography.titleSmall, color = LuminaTextPrimary)
                        }
                    }

                    Surface(
                        color = LuminaNeonPurple.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, LuminaNeonPurple),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenSeries)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Tv, contentDescription = null, tint = LuminaNeonPurple, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(strings.cinemaExploreSeries, style = MaterialTheme.typography.titleSmall, color = LuminaTextPrimary)
                        }
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = strings.cinemaPicksTitle, modifier = Modifier.padding(horizontal = 0.dp))
                    CategoryFilterRow(
                        items = CinemaMood.entries,
                        selected = mood,
                        labelFor = {
                            when (it) {
                                CinemaMood.ALL -> strings.cinemaMoodAll
                                CinemaMood.EPIC -> strings.cinemaMoodEpic
                                CinemaMood.MYSTERY -> strings.cinemaMoodMystery
                            }
                        },
                        onSelect = { mood = it }
                    )
                }
            }

            items(picks, key = { it.id }) { item ->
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
