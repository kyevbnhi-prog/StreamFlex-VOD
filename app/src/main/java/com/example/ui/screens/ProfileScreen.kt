package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.model.VodItem
import com.example.ui.LuminaAppState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MediaArtwork
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LuminaBgPrimary
import com.example.ui.theme.LuminaBgSecondary
import com.example.ui.theme.LuminaBorder
import com.example.ui.theme.LuminaCardBg
import com.example.ui.theme.LuminaError
import com.example.ui.theme.LuminaPrimaryAccent
import com.example.ui.theme.LuminaSecondaryAccent
import com.example.ui.theme.LuminaSuccess
import com.example.ui.theme.LuminaTextPrimary
import com.example.ui.theme.LuminaTextSecondary
import com.example.ui.util.luminaFocusable

@Composable
fun ProfileScreen(
    appState: LuminaAppState,
    onUpdateName: (String) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenDetails: (VodItem) -> Unit,
    onPlayFromHistory: (VodItem, Int?, Int?) -> Unit,
    onRemoveWatchlist: (String) -> Unit,
    onRemoveHistoryItem: (String) -> Unit,
    onClearWatchHistory: () -> Unit,
    onExploreContent: () -> Unit,
    onConnectCatalogUrl: (String) -> Unit,
    onResetCatalogToPreview: () -> Unit,
    onClearAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val catalogMap = remember(appState.catalog) { appState.catalog.associateBy { it.id } }
    val watchlistItems = remember(appState.watchlistIds, catalogMap) {
        appState.watchlistIds.mapNotNull { catalogMap[it] }
    }

    var showEditNameDialog by rememberSaveable { mutableStateOf(false) }
    var showClearHistoryDialog by rememberSaveable { mutableStateOf(false) }
    var showClearAllDialog by rememberSaveable { mutableStateOf(false) }
    var catalogUrlInput by rememberSaveable(appState.customCatalogUrl) {
        mutableStateOf(appState.customCatalogUrl)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(LuminaBgPrimary)
            .testTag("profile_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Screen Header
        item {
            Text(
                text = strings.profileTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = LuminaTextPrimary
            )
        }

        // User Avatar & Name Card
        item {
            Surface(
                color = LuminaCardBg,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, LuminaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(LuminaPrimaryAccent, LuminaSecondaryAccent)
                                )
                            )
                            .border(2.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = appState.userName.trim().take(1).uppercase().ifEmpty { "L" },
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = appState.userName.ifBlank { strings.appName },
                            style = MaterialTheme.typography.titleLarge,
                            color = LuminaTextPrimary,
                            modifier = Modifier.testTag("profile_user_name")
                        )
                        Text(
                            text = strings.noAccountRequiredNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = LuminaTextSecondary
                        )
                    }

                    OutlinedButton(
                        onClick = { showEditNameDialog = true },
                        border = BorderStroke(1.dp, LuminaBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .luminaFocusable(shape = RoundedCornerShape(12.dp))
                            .testTag("edit_name_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            tint = LuminaSecondaryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.editName,
                            color = LuminaTextPrimary,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        // Language Selection (EN / FR / AR with RTL)
        item {
            Surface(
                color = LuminaBgSecondary,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, LuminaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = null,
                            tint = LuminaSecondaryAccent
                        )
                        Text(
                            text = strings.languageTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = LuminaTextPrimary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            val isSelected = lang == appState.language
                            Surface(
                                color = if (isSelected) LuminaPrimaryAccent else LuminaCardBg,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) LuminaPrimaryAccent else LuminaBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .luminaFocusable(shape = RoundedCornerShape(14.dp))
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectLanguage(lang) }
                                    .testTag("profile_lang_${lang.code}")
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = lang.nativeLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) Color.White else LuminaTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Watchlist Section (Empty by default!)
        item {
            SectionHeader(
                title = "${strings.watchlistTitle} (${watchlistItems.size})",
                modifier = Modifier.padding(horizontal = 0.dp)
            )
        }

        if (watchlistItems.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Filled.BookmarkBorder,
                    title = strings.emptyWatchlistMessage,
                    actionLabel = strings.exploreContentButton,
                    onAction = onExploreContent,
                    modifier = Modifier.testTag("empty_watchlist_state")
                )
            }
        } else {
            items(watchlistItems, key = { "wl_${it.id}" }) { vod ->
                val title = vod.localizedTitle(appState.language)
                Surface(
                    color = LuminaCardBg,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, LuminaBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .luminaFocusable(shape = RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenDetails(vod) }
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(54.dp)
                                .aspectRatio(2f / 3f)
                                .clip(RoundedCornerShape(10.dp))
                        ) {
                            MediaArtwork(
                                drawableRes = vod.posterRes,
                                imageUrl = vod.posterUrl,
                                gradientStart = vod.cardGradientStart,
                                gradientEnd = vod.cardGradientEnd,
                                title = title,
                                contentDescription = title,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                color = LuminaTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${vod.releaseYear} • ${vod.genres.firstOrNull()?.localizedName(strings).orEmpty()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = LuminaTextSecondary
                            )
                        }
                        IconButton(
                            onClick = { onRemoveWatchlist(vod.id) },
                            modifier = Modifier.testTag("remove_watchlist_${vod.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = strings.removeItem,
                                tint = LuminaTextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Watch History Section (Empty by default!)
        item {
            SectionHeader(
                title = "${strings.watchHistoryTitle} (${appState.watchHistory.size})",
                modifier = Modifier.padding(horizontal = 0.dp),
                trailing = if (appState.watchHistory.isNotEmpty()) {
                    {
                        TextButton(
                            onClick = { showClearHistoryDialog = true },
                            modifier = Modifier.testTag("clear_watch_history_button")
                        ) {
                            Text(
                                text = strings.clearWatchHistory,
                                color = LuminaSecondaryAccent
                            )
                        }
                    }
                } else null
            )
        }

        if (appState.watchHistory.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Filled.History,
                    title = strings.emptyHistoryMessage,
                    actionLabel = strings.exploreContentButton,
                    onAction = onExploreContent,
                    modifier = Modifier.testTag("empty_history_state")
                )
            }
        } else {
            items(appState.watchHistory, key = { "hist_${it.historyKey}" }) { entry ->
                val vod = catalogMap[entry.mediaId]
                if (vod != null) {
                    val title = vod.localizedTitle(appState.language)
                    val progress = if (entry.durationMs > 0L) {
                        (entry.positionMs.toFloat() / entry.durationMs.toFloat()).coerceIn(0.05f, 1f)
                    } else {
                        0.1f
                    }
                    Surface(
                        color = LuminaCardBg,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, LuminaBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .luminaFocusable(shape = RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onPlayFromHistory(vod, entry.seasonNumber, entry.episodeNumber)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(54.dp)
                                    .aspectRatio(2f / 3f)
                                    .clip(RoundedCornerShape(10.dp))
                            ) {
                                MediaArtwork(
                                    drawableRes = vod.posterRes,
                                    imageUrl = vod.posterUrl,
                                    gradientStart = vod.cardGradientStart,
                                    gradientEnd = vod.cardGradientEnd,
                                    title = title,
                                    contentDescription = title,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = strings.resumeAction,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .background(LuminaBgPrimary.copy(alpha = 0.65f), CircleShape)
                                        .padding(4.dp)
                                        .size(18.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = LuminaTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val sub = if (entry.seasonNumber != null && entry.episodeNumber != null) {
                                    "S${entry.seasonNumber} • E${entry.episodeNumber}"
                                } else {
                                    strings.progressPercent((progress * 100).toInt())
                                }
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LuminaTextSecondary
                                )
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
                            IconButton(
                                onClick = { onRemoveHistoryItem(entry.historyKey) },
                                modifier = Modifier.testTag("remove_history_${entry.historyKey}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = strings.removeItem,
                                    tint = LuminaTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // VOD Provider Integration Card
        item {
            Surface(
                color = LuminaBgSecondary,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, LuminaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Link,
                            contentDescription = null,
                            tint = LuminaSecondaryAccent
                        )
                        Text(
                            text = strings.vodSourceTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = LuminaTextPrimary
                        )
                    }
                    Text(
                        text = strings.vodSourceDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = LuminaTextSecondary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = if (appState.isCustomCatalogActive) LuminaSuccess else LuminaSecondaryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (appState.isCustomCatalogActive) strings.vodSourceConnected else strings.vodSourceDemoActive,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (appState.isCustomCatalogActive) LuminaSuccess else LuminaSecondaryAccent
                        )
                    }
                    OutlinedTextField(
                        value = catalogUrlInput,
                        onValueChange = { catalogUrlInput = it },
                        label = { Text(strings.vodFeedUrlLabel) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuminaPrimaryAccent,
                            unfocusedBorderColor = LuminaBorder,
                            focusedTextColor = LuminaTextPrimary,
                            unfocusedTextColor = LuminaTextPrimary,
                            focusedContainerColor = LuminaCardBg,
                            unfocusedContainerColor = LuminaCardBg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (appState.catalogError != null) {
                        Text(
                            text = appState.catalogError,
                            style = MaterialTheme.typography.bodySmall,
                            color = LuminaError
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onConnectCatalogUrl(catalogUrlInput) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LuminaPrimaryAccent,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.luminaFocusable(shape = RoundedCornerShape(12.dp))
                        ) {
                            Text(strings.save)
                        }
                        if (appState.isCustomCatalogActive) {
                            OutlinedButton(
                                onClick = {
                                    catalogUrlInput = ""
                                    onResetCatalogToPreview()
                                },
                                border = BorderStroke(1.dp, LuminaBorder),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(strings.vodSourceReset, color = LuminaTextPrimary)
                            }
                        }
                    }
                }
            }
        }

        // App Information Card
        item {
            Surface(
                color = LuminaBgSecondary,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, LuminaBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = LuminaPrimaryAccent
                        )
                        Text(
                            text = strings.appInfoTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = LuminaTextPrimary
                        )
                    }
                    InfoRow(label = strings.appVersionLabel, value = "1.0.0")
                    InfoRow(label = strings.supportedDevicesLabel, value = strings.supportedDevicesValue)
                    InfoRow(label = strings.localStorageLabel, value = strings.localStorageValue)
                }
            }
        }

        // Clear Local App Data Button
        item {
            OutlinedButton(
                onClick = { showClearAllDialog = true },
                border = BorderStroke(1.dp, LuminaError.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = LuminaError.copy(alpha = 0.1f),
                    contentColor = LuminaError
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .luminaFocusable(shape = RoundedCornerShape(16.dp))
                    .testTag("clear_all_data_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.WarningAmber,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.clearAllData,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }

    // Edit Name Dialog
    if (showEditNameDialog) {
        var updatedName by rememberSaveable { mutableStateOf(appState.userName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = LuminaBgSecondary,
            title = { Text(strings.editNameTitle, color = LuminaTextPrimary) },
            text = {
                OutlinedTextField(
                    value = updatedName,
                    onValueChange = { updatedName = it },
                    label = { Text(strings.enterNameLabel) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LuminaPrimaryAccent,
                        unfocusedBorderColor = LuminaBorder,
                        focusedTextColor = LuminaTextPrimary,
                        unfocusedTextColor = LuminaTextPrimary,
                        focusedContainerColor = LuminaCardBg,
                        unfocusedContainerColor = LuminaCardBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (updatedName.isNotBlank()) {
                            onUpdateName(updatedName.trim())
                            showEditNameDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LuminaPrimaryAccent)
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text(strings.cancel, color = LuminaTextSecondary)
                }
            }
        )
    }

    // Clear Watch History Confirmation Dialog
    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            containerColor = LuminaBgSecondary,
            title = { Text(strings.clearWatchHistory, color = LuminaTextPrimary) },
            text = { Text(strings.clearWatchHistoryConfirm, color = LuminaTextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        onClearWatchHistory()
                        showClearHistoryDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LuminaError)
                ) {
                    Text(strings.confirmClear)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text(strings.cancel, color = LuminaTextSecondary)
                }
            }
        )
    }

    // Clear All Data Confirmation Dialog
    if (showClearAllDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllDialog = false },
            containerColor = LuminaBgSecondary,
            title = { Text(strings.clearAllDataConfirmTitle, color = LuminaTextPrimary) },
            text = { Text(strings.clearAllDataConfirmMessage, color = LuminaTextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showClearAllDialog = false
                        onClearAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LuminaError)
                ) {
                    Text(strings.confirmClear)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllDialog = false }) {
                    Text(strings.cancel, color = LuminaTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = LuminaTextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = LuminaTextPrimary
        )
    }
}
