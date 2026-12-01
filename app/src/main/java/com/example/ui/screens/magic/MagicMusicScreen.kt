package com.example.ui.screens.magic

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.ui.theme.LuminaBorder
import com.example.ui.theme.LuminaCardBg
import com.example.ui.theme.LuminaElectricBlue
import com.example.ui.theme.LuminaNeonCyan
import com.example.ui.theme.LuminaNeonDarkBg
import com.example.ui.theme.LuminaNeonPink
import com.example.ui.theme.LuminaNeonPurple
import com.example.ui.theme.LuminaTextPrimary
import com.example.ui.theme.LuminaTextSecondary
import com.example.ui.util.luminaFocusable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

private data class SynthTrack(
    val id: String,
    val titleEn: String,
    val titleFr: String,
    val titleAr: String,
    val mood: String,
    val baseFreqs: List<Double>,
    val accent: Color
) {
    fun title(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> titleEn
        AppLanguage.FR -> titleFr
        AppLanguage.AR -> titleAr
    }
}

private data class SoundEffectPad(
    val id: String,
    val labelEn: String,
    val labelFr: String,
    val labelAr: String,
    val freqStart: Double,
    val freqEnd: Double,
    val color: Color
) {
    fun label(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> labelEn
        AppLanguage.FR -> labelFr
        AppLanguage.AR -> labelAr
    }
}

private val synthPlaylist = listOf(
    SynthTrack("tr1", "Nebula Drift", "Dérive Nébuleuse", "انجراف السديم", "Ambient • 72 BPM", listOf(220.0, 277.18, 329.63, 440.0), LuminaNeonCyan),
    SynthTrack("tr2", "Cyber Rain", "Pluie Cyber", "مطر السايبر", "Synthwave • 96 BPM", listOf(196.0, 246.94, 293.66, 392.0), LuminaNeonPurple),
    SynthTrack("tr3", "Astral Pulse", "Pulsation Astrale", "نبض نجمي", "Chill • 84 BPM", listOf(261.63, 329.63, 392.0, 523.25), LuminaNeonPink),
    SynthTrack("tr4", "Deep Horizon", "Horizon Profond", "الأفق العميق", "Cinema Pad • 64 BPM", listOf(174.61, 220.0, 261.63, 349.23), LuminaElectricBlue)
)

private val soundPads = listOf(
    SoundEffectPad("fx1", "Pulse", "Impulsion", "نبضة", 440.0, 880.0, LuminaNeonCyan),
    SoundEffectPad("fx2", "Warp", "Distorsion", "انتقال", 260.0, 620.0, LuminaNeonPurple),
    SoundEffectPad("fx3", "Chime", "Carillon", "رنين", 784.0, 1046.5, LuminaNeonPink),
    SoundEffectPad("fx4", "Drop", "Basse", "هبوط", 220.0, 82.0, LuminaElectricBlue),
    SoundEffectPad("fx5", "Spark", "Étincelle", "شرارة", 660.0, 1320.0, Color(0xFF22D39B)),
    SoundEffectPad("fx6", "Echo", "Écho", "صدى", 523.25, 392.0, Color(0xFFFFC857))
)

@Composable
fun MagicMusicScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    var currentIndex by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    val currentTrack = synthPlaylist[currentIndex]

    // Real synthesized ambient chord playback when isPlaying is true
    LaunchedEffect(isPlaying, currentIndex) {
        if (!isPlaying) return@LaunchedEffect
        val track = synthPlaylist[currentIndex]
        val job = launch(Dispatchers.Default) {
            var noteIdx = 0
            while (isActive && isPlaying) {
                val freq = track.baseFreqs[noteIdx % track.baseFreqs.size]
                playSynthTone(freqStart = freq, freqEnd = freq * 1.01, durationMs = 520, volume = 0.22)
                noteIdx++
                delay(80)
            }
        }
        job.join()
    }

    DisposableEffect(Unit) {
        onDispose { isPlaying = false }
    }

    val eqTransition = rememberInfiniteTransition(label = "eq")
    val eqPhase by eqTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq_phase"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LuminaNeonDarkBg)
            .statusBarsPadding()
            .testTag("magic_music_screen")
    ) {
        // Top Bar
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
            Column {
                Text(strings.catMusicTitle, style = MaterialTheme.typography.headlineSmall, color = LuminaTextPrimary)
                Text(strings.musicAmbientMode, style = MaterialTheme.typography.bodySmall, color = LuminaNeonCyan)
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Now Playing Player Card
            item {
                Surface(
                    color = Color(0xFF131629),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(
                        1.2.dp,
                        Brush.horizontalGradient(listOf(currentTrack.accent, LuminaNeonPurple))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            Brush.linearGradient(listOf(currentTrack.accent, LuminaNeonPurple))
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.GraphicEq else Icons.Filled.MusicNote,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = strings.musicNowPlaying,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LuminaNeonCyan
                                    )
                                    Text(
                                        text = currentTrack.title(language),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = LuminaTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = currentTrack.mood,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LuminaTextSecondary
                                    )
                                }
                            }
                        }

                        // Neon Equalizer Bars
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            for (i in 0 until 16) {
                                val factor = if (isPlaying) {
                                    0.25f + 0.75f * kotlin.math.abs(sin((eqPhase * PI + i * 0.45))).toFloat()
                                } else {
                                    0.2f
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height((32 * factor).dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(LuminaNeonCyan, LuminaNeonPurple)
                                            )
                                        )
                                )
                            }
                        }

                        // Transport Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    currentIndex = (currentIndex - 1 + synthPlaylist.size) % synthPlaylist.size
                                }
                            ) {
                                Icon(Icons.Filled.SkipPrevious, contentDescription = null, tint = LuminaTextPrimary, modifier = Modifier.size(30.dp))
                            }
                            Spacer(Modifier.width(18.dp))
                            IconButton(
                                onClick = { isPlaying = !isPlaying },
                                modifier = Modifier
                                    .size(58.dp)
                                    .background(
                                        Brush.linearGradient(listOf(LuminaNeonPurple, LuminaNeonCyan)),
                                        CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = strings.playPause,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(Modifier.width(18.dp))
                            IconButton(
                                onClick = {
                                    currentIndex = (currentIndex + 1) % synthPlaylist.size
                                }
                            ) {
                                Icon(Icons.Filled.SkipNext, contentDescription = null, tint = LuminaTextPrimary, modifier = Modifier.size(30.dp))
                            }
                        }
                    }
                }
            }

            // Sound Effects Pad
            item {
                Text(
                    text = strings.musicSoundEffects,
                    style = MaterialTheme.typography.titleMedium,
                    color = LuminaTextPrimary
                )
            }

            item {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                ) {
                    items(soundPads, key = { it.id }) { pad ->
                        Surface(
                            color = LuminaCardBg,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, pad.color.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .height(80.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    scope.launch(Dispatchers.Default) {
                                        playSynthTone(pad.freqStart, pad.freqEnd, durationMs = 240, volume = 0.32)
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = pad.label(language),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = pad.color
                                )
                            }
                        }
                    }
                }
            }

            // Playlist Items
            item {
                Text(
                    text = strings.musicPlaylists,
                    style = MaterialTheme.typography.titleMedium,
                    color = LuminaTextPrimary
                )
            }

            itemsIndexed(synthPlaylist) { index, track ->
                val selected = index == currentIndex
                Surface(
                    color = if (selected) LuminaNeonPurple.copy(alpha = 0.2f) else LuminaCardBg,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (selected) track.accent else LuminaBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            currentIndex = index
                            isPlaying = true
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.title(language), style = MaterialTheme.typography.titleSmall, color = LuminaTextPrimary)
                            Text(track.mood, style = MaterialTheme.typography.bodySmall, color = LuminaTextSecondary)
                        }
                        Icon(
                            imageVector = if (selected && isPlaying) Icons.Filled.GraphicEq else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = track.accent
                        )
                    }
                }
            }
        }
    }
}

private fun playSynthTone(
    freqStart: Double,
    freqEnd: Double,
    durationMs: Int,
    volume: Double
) {
    val sampleRate = 22050
    val numSamples = (durationMs * sampleRate) / 1000
    val samples = ShortArray(numSamples)
    var phase = 0.0

    for (i in 0 until numSamples) {
        val progress = i.toDouble() / numSamples
        val freq = freqStart + (freqEnd - freqStart) * progress
        phase += 2.0 * PI * freq / sampleRate
        val envelope = when {
            progress < 0.08 -> progress / 0.08
            progress > 0.75 -> (1.0 - progress) / 0.25
            else -> 1.0
        }.coerceIn(0.0, 1.0)
        samples[i] = (sin(phase) * Short.MAX_VALUE * volume * envelope).toInt().toShort()
    }

    try {
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(samples.size * 2)
            .build()

        track.write(samples, 0, samples.size)
        track.play()
        Thread.sleep(durationMs.toLong())
        track.stop()
        track.release()
    } catch (_: Exception) {
    }
}
