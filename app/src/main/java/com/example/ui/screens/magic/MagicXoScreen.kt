package com.example.ui.screens.magic

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.LocalAppStrings
import com.example.ui.theme.LuminaBorder
import com.example.ui.theme.LuminaCardBg
import com.example.ui.theme.LuminaNeonCyan
import com.example.ui.theme.LuminaNeonDarkBg
import com.example.ui.theme.LuminaNeonPink
import com.example.ui.theme.LuminaNeonPurple
import com.example.ui.theme.LuminaTextPrimary
import com.example.ui.theme.LuminaTextSecondary
import com.example.ui.util.luminaFocusable
import kotlinx.coroutines.delay

@Composable
fun MagicXoScreen(onBack: () -> Unit) {
    val strings = LocalAppStrings.current
    var isSinglePlayer by remember { mutableStateOf(true) }
    var board by remember { mutableStateOf(List(9) { "" }) }
    var currentTurn by remember { mutableStateOf("X") }
    var winningLine by remember { mutableStateOf<List<Int>?>(null) }
    var winner by remember { mutableStateOf<String?>(null) }
    var isDraw by remember { mutableStateOf(false) }
    var xScore by remember { mutableIntStateOf(0) }
    var oScore by remember { mutableIntStateOf(0) }
    var draws by remember { mutableIntStateOf(0) }

    fun resetBoard() {
        board = List(9) { "" }
        currentTurn = "X"
        winningLine = null
        winner = null
        isDraw = false
    }

    fun applyMove(index: Int) {
        if (board[index].isNotEmpty() || winner != null || isDraw) return
        val nextBoard = board.toMutableList()
        nextBoard[index] = currentTurn
        board = nextBoard

        val winResult = findWinningLine(nextBoard)
        if (winResult != null) {
            winningLine = winResult
            winner = currentTurn
            if (currentTurn == "X") xScore++ else oScore++
        } else if (nextBoard.none { it.isEmpty() }) {
            isDraw = true
            draws++
        } else {
            currentTurn = if (currentTurn == "X") "O" else "X"
        }
    }

    // AI move when single-player and O's turn
    LaunchedEffect(board, currentTurn, isSinglePlayer, winner, isDraw) {
        if (isSinglePlayer && currentTurn == "O" && winner == null && !isDraw) {
            delay(360)
            val aiIdx = pickBestAiMove(board)
            if (aiIdx >= 0) applyMove(aiIdx)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LuminaNeonDarkBg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("magic_xo_screen"),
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
            Text(strings.catXoTitle, style = MaterialTheme.typography.headlineSmall, color = LuminaTextPrimary)
        }

        // Mode Switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(true to strings.xoSinglePlayer, false to strings.xoTwoPlayers).forEach { (single, label) ->
                val selected = isSinglePlayer == single
                Surface(
                    color = if (selected) LuminaNeonPurple else LuminaCardBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (selected) LuminaNeonCyan else LuminaBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            isSinglePlayer = single
                            resetBoard()
                        }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                        Text(label, style = MaterialTheme.typography.labelLarge, color = LuminaTextPrimary)
                    }
                }
            }
        }

        // Scoreboard
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ScoreBox(strings.xoPlayerScore, xScore, LuminaNeonCyan, Modifier.weight(1f))
            ScoreBox(strings.xoDrawsScore, draws, LuminaTextSecondary, Modifier.weight(1f))
            ScoreBox(strings.xoOpponentScore, oScore, LuminaNeonPink, Modifier.weight(1f))
        }

        // Status text
        val statusText = when {
            winner != null -> strings.xoWinner(winner!!)
            isDraw -> strings.xoDraw
            else -> strings.xoTurn(currentTurn)
        }
        Text(
            text = statusText,
            style = MaterialTheme.typography.titleLarge,
            color = when (winner) {
                "X" -> LuminaNeonCyan
                "O" -> LuminaNeonPink
                else -> LuminaTextPrimary
            }
        )

        // 3x3 Neon Board
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (row in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (col in 0 until 3) {
                        val idx = row * 3 + col
                        val mark = board[idx]
                        val isWinCell = winningLine?.contains(idx) == true
                        Surface(
                            color = if (isWinCell) LuminaNeonPurple.copy(alpha = 0.25f) else Color(0xFF14172C),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(
                                width = if (isWinCell) 2.dp else 1.2.dp,
                                color = when {
                                    isWinCell -> LuminaNeonCyan
                                    mark == "X" -> LuminaNeonCyan.copy(alpha = 0.45f)
                                    mark == "O" -> LuminaNeonPink.copy(alpha = 0.45f)
                                    else -> LuminaBorder
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(enabled = mark.isEmpty() && winner == null && !isDraw) {
                                    if (!isSinglePlayer || currentTurn == "X") {
                                        applyMove(idx)
                                    }
                                }
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                                if (mark == "X") {
                                    drawLine(LuminaNeonCyan, Offset(0f, 0f), Offset(size.width, size.height), strokeWidth = 10.dp.toPx(), cap = StrokeCap.Round)
                                    drawLine(LuminaNeonCyan, Offset(size.width, 0f), Offset(0f, size.height), strokeWidth = 10.dp.toPx(), cap = StrokeCap.Round)
                                } else if (mark == "O") {
                                    drawCircle(
                                        color = LuminaNeonPink,
                                        radius = size.minDimension / 2f,
                                        style = Stroke(width = 10.dp.toPx())
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = { resetBoard() },
            colors = ButtonDefaults.buttonColors(containerColor = LuminaNeonPurple),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .height(50.dp)
        ) {
            Icon(Icons.Filled.Refresh, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text(strings.xoNewGame)
        }
    }
}

@Composable
private fun ScoreBox(label: String, value: Int, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = LuminaCardBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = color)
            Text(value.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = LuminaTextPrimary)
        }
    }
}

private val winPatterns = listOf(
    listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
    listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
    listOf(0, 4, 8), listOf(2, 4, 6)
)

private fun findWinningLine(board: List<String>): List<Int>? {
    return winPatterns.firstOrNull { (a, b, c) ->
        board[a].isNotEmpty() && board[a] == board[b] && board[b] == board[c]
    }
}

private fun pickBestAiMove(board: List<String>): Int {
    // 1. Win if possible
    for (i in board.indices) {
        if (board[i].isEmpty()) {
            val test = board.toMutableList().apply { this[i] = "O" }
            if (findWinningLine(test) != null) return i
        }
    }
    // 2. Block X from winning
    for (i in board.indices) {
        if (board[i].isEmpty()) {
            val test = board.toMutableList().apply { this[i] = "X" }
            if (findWinningLine(test) != null) return i
        }
    }
    // 3. Center, then corners, then edges
    val priority = listOf(4, 0, 2, 6, 8, 1, 3, 5, 7)
    return priority.firstOrNull { board[it].isEmpty() } ?: -1
}
