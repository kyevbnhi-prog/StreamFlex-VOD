package com.example.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.model.LiveChannel
import com.example.ui.theme.LuminaBgPrimary
import com.example.ui.theme.LuminaBgSecondary
import com.example.ui.theme.LuminaBorder
import com.example.ui.theme.LuminaCardBg
import com.example.ui.theme.LuminaError
import com.example.ui.theme.LuminaLiveRed
import com.example.ui.theme.LuminaPrimaryAccent
import com.example.ui.theme.LuminaSecondaryAccent
import com.example.ui.theme.LuminaTextPrimary
import com.example.ui.theme.LuminaTextSecondary
import com.example.ui.util.luminaFocusable
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun LivePlayerScreen(
    initialChannel: LiveChannel,
    allChannels: List<LiveChannel>,
    language: AppLanguage,
    resolveStreamUrl: (LiveChannel) -> String?,
    onAttachStreamUrl: (channelId: String, url: String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val activity = context as? Activity

    var currentChannel by remember(initialChannel.id) { mutableStateOf(initialChannel) }
    var activeStreamUrl by remember(currentChannel.id) {
        mutableStateOf(resolveStreamUrl(currentChannel))
    }
    var isFullscreenLandscape by rememberSaveable { mutableStateOf(true) }
    var controlsVisible by remember { mutableStateOf(true) }
    var channelOverlayOpen by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(false) }
    var streamError by remember { mutableStateOf<String?>(null) }
    var showAttachUrlDialog by remember { mutableStateOf(false) }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build()
    }

    fun switchToChannel(channel: LiveChannel) {
        currentChannel = channel
        activeStreamUrl = resolveStreamUrl(channel)
        streamError = null
        controlsVisible = true
    }

    fun switchRelative(delta: Int) {
        if (allChannels.isEmpty()) return
        val currentIdx = allChannels.indexOfFirst { it.id == currentChannel.id }.coerceAtLeast(0)
        val nextIdx = (currentIdx + delta + allChannels.size) % allChannels.size
        switchToChannel(allChannels[nextIdx])
    }

    DisposableEffect(isFullscreenLandscape) {
        activity?.let { act ->
            act.requestedOrientation = if (isFullscreenLandscape) {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
            val controller = WindowCompat.getInsetsController(act.window, act.window.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (isFullscreenLandscape) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose { }
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
            activity?.let { act ->
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                val controller = WindowCompat.getInsetsController(act.window, act.window.decorView)
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    LaunchedEffect(activeStreamUrl) {
        val url = activeStreamUrl
        if (url.isNullOrBlank()) {
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
            isPlaying = false
            isBuffering = false
            return@LaunchedEffect
        }
        streamError = null
        isBuffering = true
        exoPlayer.setMediaItem(MediaItem.fromUri(url))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                isPlaying = false
                streamError = error.localizedMessage ?: strings.streamErrorMessage
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    LaunchedEffect(controlsVisible, isPlaying, channelOverlayOpen) {
        if (controlsVisible && isPlaying && !channelOverlayOpen) {
            delay(4_000)
            controlsVisible = false
        }
    }

    BackHandler {
        if (channelOverlayOpen) {
            channelOverlayOpen = false
        } else {
            onBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { controlsVisible = !controlsVisible }
            .testTag("live_player_screen")
    ) {
        if (!activeStreamUrl.isNullOrBlank()) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        keepScreenOn = true
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        player = exoPlayer
                    }
                },
                update = { it.player = exoPlayer },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(currentChannel.primaryColorHex).copy(alpha = 0.25f),
                                Color(currentChannel.secondaryColorHex).copy(alpha = 0.55f),
                                LuminaBgPrimary
                            )
                        )
                    )
            )
        }

        if (isBuffering) {
            CircularProgressIndicator(
                color = LuminaSecondaryAccent,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Unconfigured or Error card
        if ((activeStreamUrl.isNullOrBlank() || streamError != null) && !channelOverlayOpen) {
            Surface(
                color = LuminaBgSecondary.copy(alpha = 0.94f),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, LuminaBorder),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
                    .widthIn(max = 460.dp)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (streamError != null) Icons.Filled.ErrorOutline else Icons.Filled.Link,
                        contentDescription = null,
                        tint = if (streamError != null) LuminaError else LuminaSecondaryAccent,
                        modifier = Modifier.size(38.dp)
                    )
                    Text(
                        text = if (streamError != null) strings.streamErrorTitle else strings.previewSourceTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = LuminaTextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = streamError ?: strings.previewSourceMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = LuminaTextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (streamError != null) {
                            OutlinedButton(
                                onClick = {
                                    streamError = null
                                    exoPlayer.prepare()
                                    exoPlayer.playWhenReady = true
                                },
                                border = BorderStroke(1.dp, LuminaBorder),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.retry, color = LuminaTextPrimary)
                            }
                        }
                        Button(
                            onClick = { showAttachUrlDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = LuminaPrimaryAccent),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.attachStreamUrlButton)
                        }
                    }
                }
            }
        }

        // Live Controls Overlay
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                LuminaBgPrimary.copy(alpha = 0.85f),
                                Color.Transparent,
                                LuminaBgPrimary.copy(alpha = 0.9f)
                            )
                        )
                    )
                    .safeDrawingPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                // Top Channel Info Header
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .background(LuminaCardBg.copy(alpha = 0.7f), CircleShape)
                                .luminaFocusable(shape = CircleShape)
                                .testTag("live_player_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.backAction,
                                tint = LuminaTextPrimary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(currentChannel.primaryColorHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentChannel.callsign,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${currentChannel.channelNumber} • ${currentChannel.localizedName(language)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = LuminaTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    color = LuminaLiveRed,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = strings.liveBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${strings.nowPlaying}: ${currentChannel.localizedCurrentProgram(language)}  •  ${strings.upNext}: ${currentChannel.localizedNextProgram(language)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = LuminaTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = { channelOverlayOpen = !channelOverlayOpen },
                            modifier = Modifier
                                .background(LuminaCardBg.copy(alpha = 0.75f), CircleShape)
                                .luminaFocusable(shape = CircleShape)
                                .testTag("live_channels_overlay_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.List,
                                contentDescription = strings.channelsList,
                                tint = LuminaSecondaryAccent
                            )
                        }

                        IconButton(
                            onClick = { isFullscreenLandscape = !isFullscreenLandscape },
                            modifier = Modifier.luminaFocusable(shape = CircleShape)
                        ) {
                            Icon(
                                imageVector = if (isFullscreenLandscape) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                contentDescription = if (isFullscreenLandscape) strings.exitFullscreen else strings.fullscreenToggle,
                                tint = LuminaTextPrimary
                            )
                        }
                    }
                }

                // Bottom Live Controls: Previous Channel, Play/Pause, Next Channel, Channels List
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { switchRelative(-1) },
                            border = BorderStroke(1.dp, LuminaBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = LuminaCardBg.copy(alpha = 0.8f),
                                contentColor = LuminaTextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .luminaFocusable(shape = RoundedCornerShape(12.dp))
                                .testTag("live_prev_channel_button")
                        ) {
                            Icon(Icons.Filled.SkipPrevious, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(strings.previousChannel, style = MaterialTheme.typography.labelMedium)
                        }

                        IconButton(
                            onClick = {
                                if (!activeStreamUrl.isNullOrBlank()) {
                                    if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                }
                            },
                            modifier = Modifier
                                .size(52.dp)
                                .background(LuminaPrimaryAccent, CircleShape)
                                .luminaFocusable(shape = CircleShape)
                                .testTag("live_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = strings.playPause,
                                tint = Color.White
                            )
                        }

                        OutlinedButton(
                            onClick = { switchRelative(1) },
                            border = BorderStroke(1.dp, LuminaBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = LuminaCardBg.copy(alpha = 0.8f),
                                contentColor = LuminaTextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .luminaFocusable(shape = RoundedCornerShape(12.dp))
                                .testTag("live_next_channel_button")
                        ) {
                            Text(strings.nextChannel, style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Filled.SkipNext, contentDescription = null)
                        }
                    }

                    if (!activeStreamUrl.isNullOrBlank()) {
                        Surface(
                            color = LuminaLiveRed.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, LuminaLiveRed),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { exoPlayer.seekToDefaultPosition() }
                        ) {
                            Text(
                                text = strings.jumpToLive,
                                style = MaterialTheme.typography.labelMedium,
                                color = LuminaTextPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Slide-in Channel List Overlay
        AnimatedVisibility(
            visible = channelOverlayOpen,
            enter = slideInHorizontally(initialOffsetX = { it }),
            exit = slideOutHorizontally(targetOffsetX = { it }),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .widthIn(min = 270.dp, max = 340.dp)
        ) {
            Surface(
                color = LuminaBgSecondary.copy(alpha = 0.97f),
                border = BorderStroke(1.dp, LuminaBorder),
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.channelsList,
                            style = MaterialTheme.typography.titleMedium,
                            color = LuminaTextPrimary
                        )
                        IconButton(onClick = { channelOverlayOpen = false }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = strings.cancel,
                                tint = LuminaTextSecondary
                            )
                        }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(allChannels, key = { it.id }) { ch ->
                            val isCurrent = ch.id == currentChannel.id
                            Surface(
                                color = if (isCurrent) LuminaPrimaryAccent.copy(alpha = 0.22f) else LuminaCardBg,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isCurrent) LuminaPrimaryAccent else LuminaBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .luminaFocusable(shape = RoundedCornerShape(14.dp))
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        switchToChannel(ch)
                                        channelOverlayOpen = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(ch.primaryColorHex)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = ch.callsign,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ch.localizedName(language),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = LuminaTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = ch.localizedCurrentProgram(language),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = LuminaTextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAttachUrlDialog) {
        var urlDraft by remember { mutableStateOf(activeStreamUrl.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showAttachUrlDialog = false },
            containerColor = LuminaBgSecondary,
            title = { Text(strings.attachStreamUrlButton, color = LuminaTextPrimary) },
            text = {
                OutlinedTextField(
                    value = urlDraft,
                    onValueChange = { urlDraft = it },
                    label = { Text(strings.streamUrlInputLabel) },
                    placeholder = { Text(strings.streamUrlInputPlaceholder) },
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
                        val cleaned = urlDraft.trim()
                        if (cleaned.isNotEmpty()) {
                            onAttachStreamUrl(currentChannel.id, cleaned)
                            activeStreamUrl = cleaned
                            showAttachUrlDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LuminaPrimaryAccent)
                ) {
                    Text(strings.applyAndPlay)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAttachUrlDialog = false }) {
                    Text(strings.cancel, color = LuminaTextSecondary)
                }
            }
        )
    }
}
