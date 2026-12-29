package com.example.pixit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
fun PixelArtView(
    pixelArt: PixelArt,
    modifier: Modifier = Modifier,
    showGridLines: Boolean = false,
    backgroundColor: Color = Color.Transparent
) {
    val cachedBitmap = remember(pixelArt.size, pixelArt.pixels) {
        val n = pixelArt.size
        val argbPixels = IntArray(n * n)
        for (i in 0 until n * n) {
            val colorIdx = pixelArt.pixels.getOrElse(i) { -1 }
            argbPixels[i] = if (colorIdx in PixelPalette.indices) {
                PixelPalette[colorIdx].toArgb()
            } else {
                android.graphics.Color.TRANSPARENT
            }
        }
        Bitmap.createBitmap(argbPixels, n, n, Bitmap.Config.ARGB_8888).asImageBitmap()
    }

    Canvas(
        modifier = modifier.background(backgroundColor)
    ) {
        drawImage(
            image = cachedBitmap,
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
            filterQuality = FilterQuality.None
        )

        if (showGridLines) {
            val n = pixelArt.size
            val cellW = size.width / n
            val cellH = size.height / n
            val lineColor = Color.White.copy(alpha = 0.2f)
            val stroke = 1f
            for (i in 0..n) {
                drawLine(
                    color = lineColor,
                    start = Offset(i * cellW, 0f),
                    end = Offset(i * cellW, size.height),
                    strokeWidth = stroke
                )
                drawLine(
                    color = lineColor,
                    start = Offset(0f, i * cellH),
                    end = Offset(size.width, i * cellH),
                    strokeWidth = stroke
                )
            }
        }
    }
}

@Composable
fun PixelEditorDialog(
    kind: String = "Post", // "Post", "Sticker", "Pfp", "Co-draw"
    initialArt: PixelArt = PixelArt(16, List(256) { -1 }),
    onDismiss: () -> Unit,
    onComplete: (PixelArt, String, Boolean, String) -> Unit // art, caption, isEphemeral, category
) {
    val size by remember { mutableIntStateOf(initialArt.size) }
    var currentPixels by remember { mutableStateOf(initialArt.pixels.toMutableList()) }
    var selectedColorIdx by remember { mutableIntStateOf(2) } // Pink by default
    var isEraser by remember { mutableStateOf(false) }
    var caption by remember { mutableStateOf("") }
    var isEphemeral by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("Art") }
    var undoStack by remember { mutableStateOf(listOf<List<Int>>()) }

    fun paintCell(x: Int, y: Int) {
        if (x in 0 until size && y in 0 until size) {
            val idx = y * size + x
            val targetColor = if (isEraser) -1 else selectedColorIdx
            if (currentPixels[idx] != targetColor) {
                undoStack = undoStack + listOf(currentPixels.toList())
                val newList = currentPixels.toMutableList()
                newList[idx] = targetColor
                currentPixels = newList
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    T(text = "New $kind", fontSize = 16, color = Pink)
                    Row {
                        if (undoStack.isNotEmpty()) {
                            TextButton(onClick = {
                                currentPixels = undoStack.last().toMutableList()
                                undoStack = undoStack.dropLast(1)
                            }) {
                                T(text = "UNDO", fontSize = 12, color = Pink)
                            }
                        }
                        TextButton(onClick = {
                            undoStack = undoStack + listOf(currentPixels.toList())
                            currentPixels = List(size * size) { -1 }.toMutableList()
                        }) {
                            T(text = "CLEAR", fontSize = 12, color = Color.Gray)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Canvas area
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .border(2.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        .background(Color(0xFF1E1E1E))
                ) {
                    var canvasSizePx by remember { mutableStateOf(Size.Zero) }

                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(size, selectedColorIdx, isEraser) {
                                detectTapGestures { offset ->
                                    val cellW = canvasSizePx.width / size
                                    val cellH = canvasSizePx.height / size
                                    val x = (offset.x / cellW).toInt()
                                    val y = (offset.y / cellH).toInt()
                                    paintCell(x, y)
                                }
                            }
                            .pointerInput(size, selectedColorIdx, isEraser) {
                                detectDragGestures { change, _ ->
                                    val cellW = canvasSizePx.width / size
                                    val cellH = canvasSizePx.height / size
                                    val x = (change.position.x / cellW).toInt()
                                    val y = (change.position.y / cellH).toInt()
                                    paintCell(x, y)
                                }
                            }
                    ) {
                        canvasSizePx = this.size
                        val cellW = this.size.width / size
                        val cellH = this.size.height / size

                        for (y in 0 until size) {
                            for (x in 0 until size) {
                                val colorIdx = currentPixels.getOrElse(y * size + x) { -1 }
                                if (colorIdx in PixelPalette.indices) {
                                    drawRect(
                                        color = PixelPalette[colorIdx],
                                        topLeft = Offset(x * cellW, y * cellH),
                                        size = Size(cellW, cellH)
                                    )
                                }
                            }
                        }

                        // Grid lines
                        val lineColor = Color.White.copy(alpha = 0.15f)
                        for (i in 0..size) {
                            drawLine(
                                color = lineColor,
                                start = Offset(i * cellW, 0f),
                                end = Offset(i * cellW, this.size.height),
                                strokeWidth = 1f
                            )
                            drawLine(
                                color = lineColor,
                                start = Offset(0f, i * cellH),
                                end = Offset(this.size.width, i * cellH),
                                strokeWidth = 1f
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Color Palette
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PixelPalette.forEachIndexed { i, color ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (!isEraser && selectedColorIdx == i) 3.dp else 1.dp,
                                    color = if (!isEraser && selectedColorIdx == i) Pink else Color.Gray,
                                    shape = CircleShape
                                )
                                .clickable {
                                    selectedColorIdx = i
                                    isEraser = false
                                }
                        )
                    }
                    // Eraser Button
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (isEraser) Pink else Color.DarkGray)
                            .clickable { isEraser = !isEraser },
                        contentAlignment = Alignment.Center
                    ) {
                        T(text = "✕", fontSize = 12, color = Color.White)
                    }
                }

                if (kind == "Post") {
                    Spacer(Modifier.height(12.dp))

                    // Category row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf("Art", "Doodle", "Vibes").forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { T(text = cat, fontSize = 11) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Pink,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { T(text = "Write a caption...") },
                        singleLine = true,
                        shape = RectangleShape
                    )

                    Spacer(Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isEphemeral,
                            onCheckedChange = { isEphemeral = it },
                            colors = CheckboxDefaults.colors(checkedColor = Pink)
                        )
                        T(text = "Ephemeral (24h)", fontSize = 12)
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RectangleShape
                    ) {
                        T(text = "CANCEL", fontSize = 12)
                    }

                    PBtn(
                        text = if (kind == "Post") "POST" else "DONE",
                        modifier = Modifier.width(120.dp)
                    ) {
                        val art = PixelArt(size = size, pixels = currentPixels.toList())
                        onComplete(art, caption, isEphemeral, selectedCategory)
                    }
                }
            }
        }
    }
}
