package com.example.ui.screens.magic

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.LocalAppStrings
import com.example.ui.theme.LuminaBorder
import com.example.ui.theme.LuminaCardBg
import com.example.ui.theme.LuminaElectricBlue
import com.example.ui.theme.LuminaNeonCyan
import com.example.ui.theme.LuminaNeonDarkBg
import com.example.ui.theme.LuminaNeonPurple
import com.example.ui.theme.LuminaSuccess
import com.example.ui.theme.LuminaTextPrimary
import com.example.ui.theme.LuminaTextSecondary
import com.example.ui.util.luminaFocusable
import kotlin.math.abs

@Composable
fun MagicPuzzleScreen(onBack: () -> Unit) {
    val strings = LocalAppStrings.current
    var tiles by remember { mutableStateOf(generateSolvablePuzzle()) }
    var moves by remember { mutableIntStateOf(0) }
    var bestMoves by remember { mutableIntStateOf(0) }
    val solved = remember(tiles) { tiles == listOf(1, 2, 3, 4, 5, 6, 7, 8, 0) }

    fun resetPuzzle() {
        tiles = generateSolvablePuzzle()
        moves = 0
    }

    fun tapTile(index: Int) {
        if (solved) return
        val emptyIdx = tiles.indexOf(0)
        val r1 = index / 3
        val c1 = index % 3
        val r2 = emptyIdx / 3
        val c2 = emptyIdx % 3
        if (abs(r1 - r2) + abs(c1 - c2) == 1) {
            val next = tiles.toMutableList()
            next[emptyIdx] = next[index]
            next[index] = 0
            tiles = next
            moves++
            if (next == listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)) {
                if (bestMoves == 0 || moves < bestMoves) bestMoves = moves
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LuminaNeonDarkBg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("magic_puzzle_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                Text(strings.catPuzzleTitle, style = MaterialTheme.typography.headlineSmall, color = LuminaTextPrimary)
                Text(strings.puzzleSubtitle, style = MaterialTheme.typography.bodySmall, color = LuminaNeonCyan)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = LuminaCardBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, LuminaNeonCyan.copy(alpha = 0.45f)),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = strings.puzzleMoves(moves),
                    style = MaterialTheme.typography.titleSmall,
                    color = LuminaNeonCyan,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Surface(
                color = LuminaCardBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, LuminaNeonPurple.copy(alpha = 0.45f)),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = strings.puzzleBest(bestMoves),
                    style = MaterialTheme.typography.titleSmall,
                    color = LuminaTextPrimary,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (solved) {
            Surface(
                color = LuminaSuccess.copy(alpha = 0.16f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, LuminaSuccess)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = LuminaSuccess)
                    Text(strings.puzzleSolvedTitle, style = MaterialTheme.typography.titleMedium, color = LuminaSuccess)
                }
            }
        }

        // 3x3 Puzzle Board
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 340.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (row in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (col in 0 until 3) {
                        val idx = row * 3 + col
                        val value = tiles[idx]
                        if (value == 0) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color(0xFF0E1020))
                            )
                        } else {
                            val inCorrectSpot = value == idx + 1
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(
                                    1.5.dp,
                                    if (inCorrectSpot) LuminaNeonCyan else LuminaNeonPurple.copy(alpha = 0.7f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { tapTile(idx) }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.linearGradient(
                                                colors = if (inCorrectSpot) {
                                                    listOf(LuminaElectricBlue.copy(alpha = 0.6f), LuminaNeonCyan.copy(alpha = 0.35f))
                                                } else {
                                                    listOf(LuminaNeonPurple.copy(alpha = 0.45f), Color(0xFF1A1E36))
                                                }
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = value.toString(),
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = { resetPuzzle() },
            colors = ButtonDefaults.buttonColors(containerColor = LuminaNeonPurple),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 340.dp)
                .height(50.dp)
        ) {
            Icon(Icons.Filled.Shuffle, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text(strings.puzzleShuffle)
        }
    }
}

private fun generateSolvablePuzzle(): List<Int> {
    val goal = listOf(1, 2, 3, 4, 5, 6, 7, 8, 0).toMutableList()
    var emptyIdx = 8
    var lastIdx = -1
    repeat(60) {
        val r = emptyIdx / 3
        val c = emptyIdx % 3
        val neighbors = buildList {
            if (r > 0) add((r - 1) * 3 + c)
            if (r < 2) add((r + 1) * 3 + c)
            if (c > 0) add(r * 3 + (c - 1))
            if (c < 2) add(r * 3 + (c + 1))
        }.filter { it != lastIdx }
        val next = neighbors.random()
        goal[emptyIdx] = goal[next]
        goal[next] = 0
        lastIdx = emptyIdx
        emptyIdx = next
    }
    return goal
}
