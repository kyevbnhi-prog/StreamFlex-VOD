package com.example.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.model.MediaType
import com.example.model.VodItem
import com.example.ui.components.MediaArtwork
import com.example.ui.theme.LuminaBgPrimary
import com.example.ui.theme.LuminaBgSecondary
import com.example.ui.theme.LuminaBorder
import com.example.ui.theme.LuminaCardBg
import com.example.ui.theme.LuminaError
import com.example.ui.theme.LuminaPrimaryAccent
import com.example.ui.theme.LuminaSecondaryAccent
import com.example.ui.theme.LuminaTextPrimary
import com.example.ui.theme.LuminaTextSecondary
import com.example.ui.util.luminaFocusable
import kotlinx.coroutines.delay

private enum class TrackSheetType {
    NONE, SUBTITLES, AUDIO, QUALITY
}

private data class TrackChoice(
    val id: String,
    val label: String,
    val groupIndex: Int? = null,
    val trackIndex: Int? = null,
    val heightPx: Int? = null
)

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
    item: VodItem,
    language: AppLanguage,
    seasonNumber: Int?,
    episodeNumber: Int?,
    initialStreamUrl: String?,
    onLoadSavedPosition: suspend () -> Long,
    onSaveProgress: (positionMs: Long, durationMs: Long) -> Unit,
    onAttachStreamUrl: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val activity = context as? Activity

    val episode = remember(item, seasonNumber, episodeNumber) {
        if (seasonNumber != null && episodeNumber != null) {
            item.seasons.firstOrNull { it.seasonNumber == seasonNumber }
                ?.episodes?.firstOrNull { it.episodeNumber == episodeNumber }
        } else null
    }

    val title = item.localizedTitle(language)
    val subtitleHeader = episode?.let {
        "S${it.seasonNumber} • E${it.episodeNumber} — ${it.localizedTitle(language)}"
    }

    var activeStreamUrl by remember(initialStreamUrl) { mutableStateOf(initialStreamUrl) }
    var isFullscreenLandscape by rememberSaveable { mutableStateOf(true) }
    var controlsVisible by remember { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(false) }
    var playerError by remember { mutableStateOf<String?>(null) }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var activeTrackSheet by remember { mutableStateOf(TrackSheetType.NONE) }
    var showAttachUrlDialog by remember { mutableStateOf(false) }

    var selectedSubtitleId by remember { mutableStateOf("off") }
    var selectedAudioId by remember { mutableStateOf("default") }
    var selectedQualityId by remember { mutableStateOf("auto") }

    var discoveredSubtitles by remember { mutableStateOf<List<TrackChoice>>(emptyList()) }
    var discoveredAudio by remember { mutableStateOf<List<TrackChoice>>(emptyList()) }
    var discoveredQualities by remember { mutableStateOf<List<TrackChoice>>(emptyList()) }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build()
    }

    // Handle fullscreen landscape & system bar immersion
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

    // Restore orientation and release ExoPlayer on exit
    DisposableEffect(Unit) {
        onDispose {
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration.coerceAtLeast(0L)
            if (activeStreamUrl != null && dur > 0L) {
                onSaveProgress(pos, dur)
            }
            exoPlayer.release()
            activity?.let { act ->
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                val controller = WindowCompat.getInsetsController(act.window, act.window.decorView)
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // Prepare media item when stream URL changes
    LaunchedEffect(activeStreamUrl) {
        val url = activeStreamUrl
        if (url.isNullOrBlank()) {
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
            isPlaying = false
            isBuffering = false
            return@LaunchedEffect
        }
        playerError = null
        isBuffering = true
        val savedPos = onLoadSavedPosition()
        exoPlayer.setMediaItem(MediaItem.fromUri(url))
        exoPlayer.prepare()
        if (savedPos > 0L) {
            exoPlayer.seekTo(savedPos)
        }
        exoPlayer.playWhenReady = true
    }

    // Listen to ExoPlayer events and tracks
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) {
                    val dur = exoPlayer.duration.coerceAtLeast(0L)
                    onSaveProgress(exoPlayer.currentPosition.coerceAtLeast(0L), dur)
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                    onSaveProgress(exoPlayer.currentPosition.coerceAtLeast(0L), durationMs)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                isPlaying = false
                playerError = error.localizedMessage ?: strings.streamErrorMessage
            }

            override fun onTracksChanged(tracks: Tracks) {
                val subs = mutableListOf<TrackChoice>()
                val audios = mutableListOf<TrackChoice>()
                val qualities = mutableListOf<TrackChoice>()

                tracks.groups.forEachIndexed { gIdx, group ->
                    for (tIdx in 0 until group.length) {
                        val format = group.getTrackFormat(tIdx)
                        when (group.type) {
                            C.TRACK_TYPE_TEXT -> {
                                val label = format.label ?: format.language ?: "Track ${subs.size + 1}"
                                subs.add(TrackChoice("sub_${gIdx}_$tIdx", label, gIdx, tIdx))
                            }
                            C.TRACK_TYPE_AUDIO -> {
                                val label = format.label ?: format.language ?: "Audio ${audios.size + 1}"
                                audios.add(TrackChoice("aud_${gIdx}_$tIdx", label, gIdx, tIdx))
                            }
                            C.TRACK_TYPE_VIDEO -> {
                                if (format.height > 0) {
                                    val label = "${format.height}p"
                                    if (qualities.none { it.heightPx == format.height }) {
                                        qualities.add(
                                            TrackChoice("vid_${format.height}", label, gIdx, tIdx, format.height)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                discoveredSubtitles = subs
                discoveredAudio = audios
                discoveredQualities = qualities.sortedByDescending { it.heightPx ?: 0 }
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    // Periodic progress polling and saving
    LaunchedEffect(exoPlayer, activeStreamUrl) {
        var tick = 0
        while (true) {
            if (!activeStreamUrl.isNullOrBlank()) {
                currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                val dur = exoPlayer.duration
                if (dur > 0L) durationMs = dur
                tick++
                if (tick % 5 == 0 && exoPlayer.isPlaying && durationMs > 0L) {
                    onSaveProgress(currentPositionMs, durationMs)
                }
            }
            delay(1_000)
        }
    }

    // Auto-hide controls after 4 seconds while playing
    LaunchedEffect(controlsVisible, isPlaying, activeTrackSheet) {
        if (controlsVisible && isPlaying && activeTrackSheet == TrackSheetType.NONE) {
            delay(4_000)
            controlsVisible = false
        }
    }

    BackHandler {
        if (activeTrackSheet != TrackSheetType.NONE) {
            activeTrackSheet = TrackSheetType.NONE
        } else {
            onBack()
        }
    }

    val subtitleChoices = remember(discoveredSubtitles, item, episode, strings) {
        if (discoveredSubtitles.isNotEmpty()) {
            listOf(TrackChoice("off", strings.subtitlesOff)) + discoveredSubtitles
        } else {
            val metaSubs = (episode?.subtitleTracks ?: item.subtitleTracks).map {
                TrackChoice(it.id, it.label)
            }
            listOf(TrackChoice("off", strings.subtitlesOff)) + metaSubs
        }
    }

    val audioChoices = remember(discoveredAudio, item, episode, strings) {
        if (discoveredAudio.isNotEmpty()) discoveredAudio
        else {
            val metaAudio = (episode?.audioTracks ?: item.audioTracks).map {
                TrackChoice(it.id, it.label)
            }
            metaAudio.ifEmpty { listOf(TrackChoice("default", strings.defaultAudio)) }
        }
    }

    val qualityChoices = remember(discoveredQualities, strings) {
        val base = listOf(TrackChoice("auto", strings.qualityAuto))
        if (discoveredQualities.isNotEmpty()) base + discoveredQualities
        else base + listOf(
            TrackChoice("q_1080", "1080p", heightPx = 1080),
            TrackChoice("q_720", "720p", heightPx = 720),
            TrackChoice("q_480", "480p", heightPx = 480)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { controlsVisible = !controlsVisible }
            .testTag("video_player_screen")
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
            // Visual preview backdrop when no external stream URL is configured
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
                    .background(LuminaBgPrimary.copy(alpha = 0.72f))
            )
        }

        if (isBuffering) {
            CircularProgressIndicator(
                color = LuminaSecondaryAccent,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Unconfigured Preview Source or Playback Error overlay
        if (activeStreamUrl.isNullOrBlank() || playerError != null) {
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
                        imageVector = if (playerError != null) Icons.Filled.ErrorOutline else Icons.Filled.Link,
                        contentDescription = null,
                        tint = if (playerError != null) LuminaError else LuminaSecondaryAccent,
                        modifier = Modifier.size(38.dp)
                    )
                    Text(
                        text = if (playerError != null) strings.streamErrorTitle else strings.previewSourceTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = LuminaTextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = playerError ?: strings.previewSourceMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = LuminaTextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (playerError != null) {
                            OutlinedButton(
                                onClick = {
                                    playerError = null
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
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LuminaPrimaryAccent,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("attach_stream_url_button")
                        ) {
                            Text(strings.attachStreamUrlButton)
                        }
                    }
                }
            }
        }

        // Player Controls Overlay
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
                                LuminaBgPrimary.copy(alpha = 0.8f),
                                Color.Transparent,
                                LuminaBgPrimary.copy(alpha = 0.88f)
                            )
                        )
                    )
                    .safeDrawingPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                // Top Bar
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
                                .testTag("player_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.backAction,
                                tint = LuminaTextPrimary
                            )
                        }
                        Column {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                color = LuminaTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (subtitleHeader != null) {
                                Text(
                                    text = subtitleHeader,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LuminaTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = { showAttachUrlDialog = true },
                            modifier = Modifier.luminaFocusable(shape = CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Link,
                                contentDescription = strings.attachStreamUrlButton,
                                tint = LuminaTextPrimary
                            )
                        }
                        IconButton(
                            onClick = { isFullscreenLandscape = !isFullscreenLandscape },
                            modifier = Modifier
                                .luminaFocusable(shape = CircleShape)
                                .testTag("player_fullscreen_toggle")
                        ) {
                            Icon(
                                imageVector = if (isFullscreenLandscape) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                contentDescription = if (isFullscreenLandscape) strings.exitFullscreen else strings.fullscreenToggle,
                                tint = LuminaTextPrimary
                            )
                        }
                    }
                }

                // Center Transport Controls (shown when stream is configured)
                if (!activeStreamUrl.isNullOrBlank() && playerError == null) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(28.dp)
                    ) {
                        IconButton(
                            onClick = {
                                val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                                exoPlayer.seekTo(target)
                            },
                            modifier = Modifier
                                .size(54.dp)
                                .background(LuminaCardBg.copy(alpha = 0.72f), CircleShape)
                                .luminaFocusable(shape = CircleShape)
                                .testTag("player_rewind_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Replay10,
                                contentDescription = strings.seekBackward,
                                tint = LuminaTextPrimary,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            },
                            modifier = Modifier
                                .size(72.dp)
                                .background(LuminaPrimaryAccent, CircleShape)
                                .luminaFocusable(shape = CircleShape)
                                .testTag("player_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = strings.playPause,
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                val maxDur = if (durationMs > 0L) durationMs else Long.MAX_VALUE
                                val target = (exoPlayer.currentPosition + 10_000L).coerceAtMost(maxDur)
                                exoPlayer.seekTo(target)
                            },
                            modifier = Modifier
                                .size(54.dp)
                                .background(LuminaCardBg.copy(alpha = 0.72f), CircleShape)
                                .luminaFocusable(shape = CircleShape)
                                .testTag("player_forward_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Forward10,
                                contentDescription = strings.seekForward,
                                tint = LuminaTextPrimary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }

                // Bottom Progress Bar + Track Selection Controls
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val safeDuration = durationMs.coerceAtLeast(1L)
                    Slider(
                        value = (currentPositionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f),
                        onValueChange = { fraction ->
                            if (!activeStreamUrl.isNullOrBlank() && durationMs > 0L) {
                                val seekTarget = (fraction * durationMs).toLong()
                                currentPositionMs = seekTarget
                                exoPlayer.seekTo(seekTarget)
                            }
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = LuminaSecondaryAccent,
                            activeTrackColor = LuminaPrimaryAccent,
                            inactiveTrackColor = LuminaBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("player_progress_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${formatDuration(currentPositionMs)} / ${formatDuration(durationMs)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = LuminaTextPrimary
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PlayerOptionChip(
                                icon = Icons.Filled.ClosedCaption,
                                label = strings.subtitlesLabel,
                                onClick = { activeTrackSheet = TrackSheetType.SUBTITLES }
                            )
                            PlayerOptionChip(
                                icon = Icons.Filled.Audiotrack,
                                label = strings.audioTrackLabel,
                                onClick = { activeTrackSheet = TrackSheetType.AUDIO }
                            )
                            PlayerOptionChip(
                                icon = Icons.Filled.HighQuality,
                                label = strings.videoQualityLabel,
                                onClick = { activeTrackSheet = TrackSheetType.QUALITY }
                            )
                        }
                    }
                }
            }
        }

        // Track Selection Modal Overlay
        if (activeTrackSheet != TrackSheetType.NONE) {
            val (sheetTitle, choices, selectedId) = when (activeTrackSheet) {
                TrackSheetType.SUBTITLES -> Triple(strings.subtitlesLabel, subtitleChoices, selectedSubtitleId)
                TrackSheetType.AUDIO -> Triple(strings.audioTrackLabel, audioChoices, selectedAudioId)
                TrackSheetType.QUALITY -> Triple(strings.videoQualityLabel, qualityChoices, selectedQualityId)
                TrackSheetType.NONE -> Triple("", emptyList(), "")
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable { activeTrackSheet = TrackSheetType.NONE },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = LuminaBgSecondary,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, LuminaBorder),
                    modifier = Modifier
                        .padding(24.dp)
                        .widthIn(max = 380.dp)
                        .clickable(enabled = false) {}
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = sheetTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = LuminaTextPrimary
                        )
                        choices.forEach { choice ->
                            val isSelected = choice.id == selectedId
                            Surface(
                                color = if (isSelected) LuminaPrimaryAccent.copy(alpha = 0.22f) else LuminaCardBg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) LuminaPrimaryAccent else LuminaBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        when (activeTrackSheet) {
                                            TrackSheetType.SUBTITLES -> {
                                                selectedSubtitleId = choice.id
                                                applySubtitleChoice(exoPlayer, choice)
                                            }
                                            TrackSheetType.AUDIO -> {
                                                selectedAudioId = choice.id
                                                applyAudioChoice(exoPlayer, choice)
                                            }
                                            TrackSheetType.QUALITY -> {
                                                selectedQualityId = choice.id
                                                applyQualityChoice(exoPlayer, choice)
                                            }
                                            TrackSheetType.NONE -> Unit
                                        }
                                        activeTrackSheet = TrackSheetType.NONE
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = choice.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = LuminaTextPrimary
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = LuminaSecondaryAccent,
                                            modifier = Modifier.size(18.dp)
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
                            onAttachStreamUrl(cleaned)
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

@Composable
private fun PlayerOptionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        color = LuminaCardBg.copy(alpha = 0.82f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, LuminaBorder),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .luminaFocusable(shape = RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = LuminaSecondaryAccent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = LuminaTextPrimary
            )
        }
    }
}

private fun applySubtitleChoice(player: ExoPlayer, choice: TrackChoice) {
    val builder = player.trackSelectionParameters.buildUpon()
    if (choice.id == "off") {
        builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
    } else {
        builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
        val gIdx = choice.groupIndex
        val tIdx = choice.trackIndex
        if (gIdx != null && tIdx != null && gIdx < player.currentTracks.groups.size) {
            val group = player.currentTracks.groups[gIdx].mediaTrackGroup
            builder.setOverrideForType(TrackSelectionOverride(group, listOf(tIdx)))
        }
    }
    player.trackSelectionParameters = builder.build()
}

private fun applyAudioChoice(player: ExoPlayer, choice: TrackChoice) {
    val gIdx = choice.groupIndex ?: return
    val tIdx = choice.trackIndex ?: return
    if (gIdx < player.currentTracks.groups.size) {
        val group = player.currentTracks.groups[gIdx].mediaTrackGroup
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
            .setOverrideForType(TrackSelectionOverride(group, listOf(tIdx)))
            .build()
    }
}

private fun applyQualityChoice(player: ExoPlayer, choice: TrackChoice) {
    val builder = player.trackSelectionParameters.buildUpon()
    val height = choice.heightPx
    if (height == null) {
        builder.clearVideoSizeConstraints()
    } else {
        builder.setMaxVideoSize(Int.MAX_VALUE, height)
    }
    player.trackSelectionParameters = builder.build()
}

private fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSeconds = ms / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format("%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}
