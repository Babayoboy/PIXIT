package com.pixit.pixit

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

// ----------------- Games Screen (Arcade) -----------------
@Composable
fun GamesScreen(
    snakeBest: Int,
    reflexBest: Int,
    onOpenGame: (String) -> Unit
) {
    val fg = MaterialTheme.colorScheme.onBackground
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = "PIXEL ARCADE",
            color = fg,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp
        )

        Spacer(Modifier.height(10.dp))

        GameOptionRow(
            title = "SNAKE",
            trailing = "best $snakeBest",
            enabled = true,
            textColor = fg,
            onClick = { onOpenGame("snake") }
        )
        GameOptionRow(
            title = "REFLEX",
            trailing = "best $reflexBest",
            enabled = true,
            textColor = fg,
            onClick = { onOpenGame("reflex") }
        )
        GameOptionRow(
            title = "TETRIS",
            trailing = "soon",
            enabled = false,
            textColor = fg,
            onClick = {}
        )
    }
}

@Composable
private fun GameOptionRow(
    title: String,
    trailing: String,
    enabled: Boolean,
    textColor: Color,
    onClick: () -> Unit
) {
    val rowAlpha = if (enabled) 1f else 0.45f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.ic_games),
            contentDescription = null,
            modifier = Modifier
                .size(38.dp)
                .graphicsLayer { alpha = rowAlpha }
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            color = textColor.copy(alpha = rowAlpha),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = trailing,
            color = Pink.copy(alpha = rowAlpha),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// ----------------- Snake Game -----------------
@Composable
fun SnakeGameScreen(
    bestScore: Int,
    onNewBest: (Int) -> Unit,
    onBack: () -> Unit
) {
    var snake by remember { mutableStateOf(listOf(Pair(8, 8), Pair(8, 9))) }
    var direction by remember { mutableStateOf(Pair(0, -1)) } // Up
    var food by remember { mutableStateOf(Pair(4, 4)) }
    var score by remember { mutableIntStateOf(0) }
    var isGameOver by remember { mutableStateOf(false) }

    // Game loop
    LaunchedEffect(isGameOver) {
        while (!isGameOver) {
            delay(150)
            val head = snake.first()
            val newHead = Pair(head.first + direction.first, head.second + direction.second)

            if (newHead.first < 0 || newHead.first >= 16 || newHead.second < 0 || newHead.second >= 16 || snake.contains(newHead)) {
                isGameOver = true
                if (score > bestScore) onNewBest(score)
            } else {
                var newSnake = listOf(newHead) + snake
                if (newHead == food) {
                    score += 1
                    food = Pair(Random.nextInt(16), Random.nextInt(16))
                } else {
                    newSnake = newSnake.dropLast(1)
                }
                snake = newSnake
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            T(text = "SNAKE GAME", fontSize = 16, fontWeight = FontWeight.Bold, color = Pink)
            Spacer(Modifier.weight(1f))
            T(text = "Score: $score", fontSize = 14, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(16.dp))

        // Grid display
        val gridPixels = List(256) { idx ->
            val x = idx % 16
            val y = idx / 16
            when {
                snake.contains(Pair(x, y)) -> 3 // Green snake
                food == Pair(x, y) -> 2 // Pink food
                else -> -1
            }
        }

        PixelArtView(
            pixelArt = PixelArt(16, gridPixels),
            modifier = Modifier
                .size(280.dp)
                .border(2.dp, Pink, RoundedCornerShape(8.dp)),
            showGridLines = true
        )

        if (isGameOver) {
            Spacer(Modifier.height(8.dp))
            T(text = "GAME OVER! Score: $score", fontSize = 14, fontWeight = FontWeight.Bold, color = Color.Red)
            Spacer(Modifier.height(8.dp))
            PBtn(text = "RESTART") {
                snake = listOf(Pair(8, 8), Pair(8, 9))
                direction = Pair(0, -1)
                food = Pair(Random.nextInt(16), Random.nextInt(16))
                score = 0
                isGameOver = false
            }
        }

        Spacer(Modifier.height(24.dp))

        // Directional controls
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(onClick = { if (direction.second != 1) direction = Pair(0, -1) }) { T(text = "▲", fontSize = 16) }
            Row {
                Button(onClick = { if (direction.first != 1) direction = Pair(-1, 0) }) { T(text = "◀", fontSize = 16) }
                Spacer(Modifier.width(16.dp))
                Button(onClick = { if (direction.first != -1) direction = Pair(1, 0) }) { T(text = "▶", fontSize = 16) }
            }
            Button(onClick = { if (direction.second != -1) direction = Pair(0, 1) }) { T(text = "▼", fontSize = 16) }
        }
    }
}

// ----------------- Reflex Game -----------------
@Composable
fun ReflexGameScreen(
    bestScore: Int,
    onNewBest: (Int) -> Unit,
    onBack: () -> Unit
) {
    var state by remember { mutableIntStateOf(0) } // 0: Idle, 1: Waiting, 2: Ready, 3: Finished
    var startTime by remember { mutableLongStateOf(0L) }
    var reactionMs by remember { mutableIntStateOf(0) }

    LaunchedEffect(state) {
        if (state == 1) {
            val waitDelay = Random.nextLong(1500L, 3500L)
            delay(waitDelay)
            if (state == 1) {
                state = 2
                startTime = System.currentTimeMillis()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            T(text = "REFLEX TEST", fontSize = 16, fontWeight = FontWeight.Bold, color = Pink)
        }

        Spacer(Modifier.height(32.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    when (state) {
                        0 -> Color.DarkGray
                        1 -> Pink
                        2 -> Color(0xFF3DDC84) // Green
                        else -> Color.DarkGray
                    }
                )
                .clickable {
                    when (state) {
                        0 -> state = 1
                        1 -> {
                            // Too early
                            state = 0
                            reactionMs = -1
                        }
                        2 -> {
                            reactionMs = (System.currentTimeMillis() - startTime).toInt()
                            state = 3
                            if (reactionMs > 0 && (bestScore == 0 || reactionMs < bestScore)) {
                                onNewBest(reactionMs)
                            }
                        }
                        3 -> state = 1
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            T(
                text = when (state) {
                    0 -> "TAP TO START"
                    1 -> "WAIT FOR GREEN..."
                    2 -> "TAP NOW!"
                    else -> if (reactionMs == -1) "TOO EARLY!" else "$reactionMs ms"
                },
                fontSize = 18,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}
