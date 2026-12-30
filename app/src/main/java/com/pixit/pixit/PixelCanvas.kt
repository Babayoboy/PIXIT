package com.pixit.pixit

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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    // Sparse infinite canvas map: (cellX, cellY) -> colorIdx in PixelPalette
    var paintedCells by remember {
        val map = mutableMapOf<Pair<Int, Int>, Int>()
        val n = initialArt.size
        for (y in 0 until n) {
            for (x in 0 until n) {
                val c = initialArt.pixels.getOrElse(y * n + x) { -1 }
                if (c in PixelPalette.indices) map[x to y] = c
            }
        }
        mutableStateOf(map.toMap())
    }
    var selectedColorIdx by remember { mutableIntStateOf(2) } // Pink by default
    var tool by remember { mutableStateOf("draw") } // "draw", "erase", "pan"
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var cellPx by remember { mutableFloatStateOf(24f) }
    var isBrushDynamic by remember { mutableStateOf(true) }
    var staticBrushRadius by remember { mutableIntStateOf(0) } // 0=1x1, 1=3x3, 2=5x5, 3=7x7
    var showToolsPanel by remember { mutableStateOf(false) }
    var showPostDialog by remember { mutableStateOf(false) }
    var caption by remember { mutableStateOf("") }
    var isEphemeral by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("Art") }
    var undoStack by remember { mutableStateOf(listOf<Map<Pair<Int, Int>, Int>>()) }

    fun lineCells(a: Pair<Int, Int>, b: Pair<Int, Int>): List<Pair<Int, Int>> {
        val result = mutableListOf<Pair<Int, Int>>()
        var x0 = a.first
        var y0 = a.second
        val x1 = b.first
        val y1 = b.second
        val dx = kotlin.math.abs(x1 - x0)
        val dy = -kotlin.math.abs(y1 - y0)
        val sx = if (x0 < x1) 1 else -1
        val sy = if (y0 < y1) 1 else -1
        var err = dx + dy
        while (true) {
            result.add(x0 to y0)
            if (x0 == x1 && y0 == y1) break
            val e2 = 2 * err
            if (e2 >= dy) {
                err += dy
                x0 += sx
            }
            if (e2 <= dx) {
                err += dx
                y0 += sy
            }
        }
        return result
    }

    fun brushRadiusForZoom(px: Float): Int = when {
        px < 14f -> 2 // 5x5 when far zoomed out
        px < 22f -> 1 // 3x3 when moderately zoomed out
        else -> 0     // 1x1 when zoomed in
    }

    fun applyCells(cells: List<Pair<Int, Int>>, currentTool: String, colorIdx: Int) {
        val r = if (isBrushDynamic) brushRadiusForZoom(cellPx) else staticBrushRadius
        val expanded = if (r == 0) {
            cells
        } else {
            buildList {
                for ((cx, cy) in cells) {
                    for (dy in -r..r) {
                        for (dx in -r..r) {
                            add((cx + dx) to (cy + dy))
                        }
                    }
                }
            }
        }
        if (currentTool == "erase") {
            val next = paintedCells - expanded.toSet()
            if (next.size != paintedCells.size) paintedCells = next
        } else {
            val updates = expanded.associateWith { colorIdx }
            paintedCells = paintedCells + updates
        }
    }

    val currentToolState = rememberUpdatedState(tool)
    val currentColorState = rememberUpdatedState(selectedColorIdx)
    val currentPanState = rememberUpdatedState(panOffset)
    val currentCellPxState = rememberUpdatedState(cellPx)

    fun cellAt(offset: Offset): Pair<Int, Int> {
        val p = currentPanState.value
        val c = currentCellPxState.value
        val cx = kotlin.math.floor((offset.x - p.x) / c).toInt()
        val cy = kotlin.math.floor((offset.y - p.y) / c).toInt()
        return cx to cy
    }

    fun exportPixelArt(): PixelArt {
        if (paintedCells.isEmpty()) return PixelArt(16, List(256) { -1 })
        val minX = paintedCells.keys.minOf { it.first }
        val maxX = paintedCells.keys.maxOf { it.first }
        val minY = paintedCells.keys.minOf { it.second }
        val maxY = paintedCells.keys.maxOf { it.second }
        val w = maxX - minX + 1
        val h = maxY - minY + 1
        val side = maxOf(w, h, 8)
        val ox = (side - w) / 2
        val oy = (side - h) / 2
        val out = MutableList(side * side) { -1 }
        paintedCells.forEach { (coord, colorIdx) ->
            val px = coord.first - minX + ox
            val py = coord.second - minY + oy
            if (px in 0 until side && py in 0 until side) {
                out[py * side + px] = colorIdx
            }
        }
        return PixelArt(side, out)
    }

    val titleText = when (kind) {
        "Sticker" -> "New sticker"
        "Pfp" -> "New pfp"
        "Co-draw" -> "Co-draw"
        else -> "New post"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0B0B))
    ) {
        // Full-screen edge-to-edge infinite canvas (.cvs)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val t = currentToolState.value
                        if (t != "pan") {
                            undoStack = undoStack + listOf(paintedCells)
                            applyCells(listOf(cellAt(offset)), t, currentColorState.value)
                        }
                    }
                }
                .pointerInput(Unit) {
                    var lastCell: Pair<Int, Int>? = null
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            val t = currentToolState.value
                            if (t != "pan") {
                                undoStack = undoStack + listOf(paintedCells)
                                val cell = cellAt(startOffset)
                                lastCell = cell
                                applyCells(listOf(cell), t, currentColorState.value)
                            } else {
                                lastCell = null
                            }
                        },
                        onDragEnd = { lastCell = null },
                        onDragCancel = { lastCell = null },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val t = currentToolState.value
                            if (t == "pan") {
                                panOffset += dragAmount
                            } else {
                                val cell = cellAt(change.position)
                                val prev = lastCell
                                val strokeCells = if (prev != null) lineCells(prev, cell) else listOf(cell)
                                lastCell = cell
                                applyCells(strokeCells, t, currentColorState.value)
                            }
                        }
                    )
                }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val pressed = event.changes.filter { it.pressed }
                            if (pressed.size >= 2) {
                                val p1 = pressed[0]
                                val p2 = pressed[1]
                                val prevDist = (p1.previousPosition - p2.previousPosition).getDistance()
                                val currDist = (p1.position - p2.position).getDistance()
                                if (prevDist > 0f && currDist > 0f) {
                                    val zoom = currDist / prevDist
                                    val oldCell = cellPx
                                    val newCell = (oldCell * zoom).coerceIn(8f, 96f)
                                    val ratio = newCell / oldCell
                                    val centroid = (p1.position + p2.position) / 2f
                                    panOffset = centroid - (centroid - panOffset) * ratio
                                    cellPx = newCell
                                    pressed.forEach { it.consume() }
                                }
                            }
                        }
                    }
                }
        ) {
                val bufferPx = 100f
                val startX = kotlin.math.floor((-panOffset.x - bufferPx) / cellPx).toInt()
                val endX = kotlin.math.ceil((size.width - panOffset.x + bufferPx) / cellPx).toInt()
                val startY = kotlin.math.floor((-panOffset.y - bufferPx) / cellPx).toInt()
                val endY = kotlin.math.ceil((size.height - panOffset.y + bufferPx) / cellPx).toInt()

                // Draw painted cells in view
                paintedCells.forEach { (coord, colorIdx) ->
                    if (coord.first in startX..endX && coord.second in startY..endY && colorIdx in PixelPalette.indices) {
                        drawRect(
                            color = PixelPalette[colorIdx],
                            topLeft = Offset(coord.first * cellPx + panOffset.x, coord.second * cellPx + panOffset.y),
                            size = Size(cellPx, cellPx)
                        )
                    }
                }

                // Draw crisp infinite grid lines
                val lineColor = Color.White.copy(alpha = 0.14f)
                for (x in startX..endX) {
                    val sx = x * cellPx + panOffset.x
                    drawLine(
                        color = lineColor,
                        start = Offset(sx, 0f),
                        end = Offset(sx, size.height),
                        strokeWidth = 1f
                    )
                }
                for (y in startY..endY) {
                    val sy = y * cellPx + panOffset.y
                    drawLine(
                        color = lineColor,
                        start = Offset(0f, sy),
                        end = Offset(size.width, sy),
                        strokeWidth = 1f
                    )
                }
            }

            // Floating top controls (.cvt)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xB8181818))
                        .border(1.dp, Color(0x28FFFFFF), CircleShape)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    T(text = "‹", fontSize = 26, color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.Normal)
                }
                T(
                    text = titleText,
                    fontSize = 15,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xB8181818))
                        .border(1.dp, Color(0x28FFFFFF), CircleShape)
                        .clickable { showToolsPanel = !showToolsPanel },
                    contentAlignment = Alignment.Center
                ) {
                    T(text = "≡", fontSize = 20, color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            }

            // Floating bottom toolbar pill (.cvtb) aligned with main navbar
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, bottom = 26.dp)
                    .height(46.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xB8141414))
                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(26.dp))
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Draw tool with colored underline pill
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (tool == "draw") Color(0xFF2D2D2D) else Color.Transparent)
                            .clickable { tool = "draw" },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            T(text = "✎", fontSize = 17, color = if (tool == "draw") Color.White else Color.White.copy(alpha = 0.7f))
                            Box(
                                modifier = Modifier
                                    .width(12.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(PixelPalette.getOrElse(selectedColorIdx) { Pink })
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (tool == "erase") Color(0xFF2D2D2D) else Color.Transparent)
                            .clickable { tool = "erase" },
                        contentAlignment = Alignment.Center
                    ) {
                        T(text = "⌫", fontSize = 17, color = if (tool == "erase") Color.White else Color.White.copy(alpha = 0.7f))
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (tool == "pan") Color(0xFF2D2D2D) else Color.Transparent)
                            .clickable { tool = "pan" },
                        contentAlignment = Alignment.Center
                    ) {
                        T(text = "✥", fontSize = 17, color = if (tool == "pan") Color.White else Color.White.copy(alpha = 0.7f))
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(enabled = undoStack.isNotEmpty()) {
                                paintedCells = undoStack.last()
                                undoStack = undoStack.dropLast(1)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        T(
                            text = "↶",
                            fontSize = 19,
                            color = if (undoStack.isNotEmpty()) Color.White else Color.White.copy(alpha = 0.35f)
                        )
                    }
                    // Dynamic / Static brush size button (tap to toggle; hold+drag up/down in Static mode)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (!isBrushDynamic) Color(0xFF2D2D2D) else Color.Transparent)
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    isBrushDynamic = !isBrushDynamic
                                }
                            }
                            .pointerInput(isBrushDynamic) {
                                if (!isBrushDynamic) {
                                    var accumulated = 0f
                                    detectDragGestures(
                                        onDragStart = { accumulated = 0f },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            accumulated -= dragAmount.y
                                            if (accumulated >= 28f) {
                                                staticBrushRadius = (staticBrushRadius + 1).coerceAtMost(9)
                                                accumulated = 0f
                                            } else if (accumulated <= -28f) {
                                                staticBrushRadius = (staticBrushRadius - 1).coerceAtLeast(0)
                                                accumulated = 0f
                                            }
                                        }
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        val label = if (isBrushDynamic) "D" else "${staticBrushRadius + 1}"
                        T(
                            text = label,
                            fontSize = 14,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = if (isBrushDynamic) Color.White.copy(alpha = 0.7f) else Pink
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable {
                                panOffset = Offset.Zero
                                cellPx = 24f
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        T(text = "⊡", fontSize = 17, color = Color.White.copy(alpha = 0.7f))
                    }
                }

                // White pill Done / Send button (.cvdn)
                Button(
                    onClick = {
                        if (kind == "Post") {
                            showPostDialog = true
                        } else {
                            onComplete(exportPixelArt(), caption, isEphemeral, selectedCategory)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    T(
                        text = if (kind == "Co-draw") "Send" else "Done",
                        fontSize = 13,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }

            // Side Colors / Tools panel (.cvsp)
            if (showToolsPanel) {
                var recentColors by remember { mutableStateOf(emptyList<Int>()) }
                val cardBorder = Color.Gray.copy(alpha = 0.4f)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable { showToolsPanel = false }
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .width(270.dp)
                        .background(Color(0xFF0E0E0E))
                        .border(1.dp, Color(0xFF262626))
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 16.dp)
                ) {
                    // Save as draft card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, cardBorder, RoundedCornerShape(14.dp))
                            .clickable {
                                showToolsPanel = false
                                showPostDialog = true
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = "Save as draft",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    // COLORS header
                    Text(
                        text = "COLORS",
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // 6-column color palette card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(15.dp))
                            .border(1.dp, cardBorder, RoundedCornerShape(15.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PixelPalette.chunked(6).forEachIndexed { rowIdx, rowColors ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowColors.forEachIndexed { colIdx, color ->
                                    val idx = rowIdx * 6 + colIdx
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(color)
                                            .border(
                                                width = if (tool == "draw" && selectedColorIdx == idx) 2.5.dp else 1.dp,
                                                color = if (tool == "draw" && selectedColorIdx == idx) Color.White else Color(0xFF333333),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable {
                                                selectedColorIdx = idx
                                                tool = "draw"
                                                recentColors = (listOf(idx) + recentColors.filter { it != idx }).take(6)
                                                showToolsPanel = false
                                            }
                                    )
                                }
                                repeat(6 - rowColors.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Create your own card (expands HSV color wheel)
                    var showColorWheel by remember { mutableStateOf(false) }
                    var customHue by remember { mutableFloatStateOf(330f) }
                    var customSat by remember { mutableFloatStateOf(0.75f) }
                    var customVal by remember { mutableFloatStateOf(1f) }
                    val pickedColor = Color.hsv(customHue, customSat, customVal)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, cardBorder, RoundedCornerShape(14.dp))
                            .clickable { showColorWheel = !showColorWheel }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Create your own",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (showColorWheel) "↓" else "→",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (showColorWheel) {
                        Spacer(Modifier.height(16.dp))
                        // Interactive HSV Color Wheel
                        Canvas(
                            modifier = Modifier
                                .size(170.dp)
                                .align(Alignment.CenterHorizontally)
                                .pointerInput(Unit) {
                                    detectTapGestures { offset ->
                                        val cx = size.width / 2f
                                        val cy = size.height / 2f
                                        val dx = offset.x - cx
                                        val dy = offset.y - cy
                                        val r = minOf(cx, cy)
                                        val dist = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtMost(r)
                                        val angle = ((Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())) + 360.0) % 360.0).toFloat()
                                        customHue = angle
                                        customSat = (dist / r).coerceIn(0f, 1f)
                                    }
                                }
                                .pointerInput(Unit) {
                                    detectDragGestures { change, _ ->
                                        val cx = size.width / 2f
                                        val cy = size.height / 2f
                                        val dx = change.position.x - cx
                                        val dy = change.position.y - cy
                                        val r = minOf(cx, cy)
                                        val dist = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtMost(r)
                                        val angle = ((Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())) + 360.0) % 360.0).toFloat()
                                        customHue = angle
                                        customSat = (dist / r).coerceIn(0f, 1f)
                                    }
                                }
                        ) {
                            val sweepColors = List(13) { i ->
                                Color.hsv(((i * 30) % 360).toFloat(), 1f, customVal)
                            }
                            drawCircle(
                                brush = androidx.compose.ui.graphics.Brush.sweepGradient(sweepColors)
                            )
                            drawCircle(
                                brush = androidx.compose.ui.graphics.Brush.radialGradient(
                                    colors = listOf(Color.White.copy(alpha = customVal), Color.Transparent)
                                )
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        // Value / Brightness Slider
                        Slider(
                            value = customVal,
                            onValueChange = { customVal = it },
                            valueRange = 0.05f..1f,
                            modifier = Modifier.fillMaxWidth(),
                            colors = SliderDefaults.colors(
                                thumbColor = Color.Gray,
                                activeTrackColor = Color(0xFF2F80ED),
                                inactiveTrackColor = Color.White
                            )
                        )

                        Spacer(Modifier.height(6.dp))

                        // Picked color pill preview
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .size(width = 48.dp, height = 22.dp)
                                .clip(CircleShape)
                                .background(pickedColor)
                                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                                .clickable {
                                    // Select closest palette swatch and close
                                    var bestIdx = 0
                                    var bestDist = Float.MAX_VALUE
                                    PixelPalette.forEachIndexed { idx, c ->
                                        val dr = c.red - pickedColor.red
                                        val dg = c.green - pickedColor.green
                                        val db = c.blue - pickedColor.blue
                                        val d = dr * dr + dg * dg + db * db
                                        if (d < bestDist) {
                                            bestDist = d
                                            bestIdx = idx
                                        }
                                    }
                                    selectedColorIdx = bestIdx
                                    tool = "draw"
                                    recentColors = (listOf(bestIdx) + recentColors.filter { it != bestIdx }).take(6)
                                    showToolsPanel = false
                                }
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    // RECENT header
                    Text(
                        text = "RECENT",
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Recent colors card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(15.dp))
                            .border(1.dp, cardBorder, RoundedCornerShape(15.dp))
                            .padding(horizontal = 14.dp, vertical = 16.dp)
                    ) {
                        if (recentColors.isEmpty()) {
                            Text(
                                text = "No colors used yet",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 13.sp
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                recentColors.forEach { idx ->
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(PixelPalette[idx])
                                            .border(1.dp, Color(0xFF333333), RoundedCornerShape(7.dp))
                                            .clickable {
                                                selectedColorIdx = idx
                                                tool = "draw"
                                                showToolsPanel = false
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Post caption confirmation dialog (cvpd)
            if (showPostDialog) {
                Dialog(onDismissRequest = { showPostDialog = false }) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF161616),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF2A2A2A), RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            T(text = "Post", fontSize = 16, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = Color.White)
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = caption,
                                onValueChange = { caption = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { T(text = "Write a caption...", color = Color.Gray) },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { isEphemeral = !isEphemeral }
                            ) {
                                Checkbox(
                                    checked = isEphemeral,
                                    onCheckedChange = { isEphemeral = it },
                                    colors = CheckboxDefaults.colors(checkedColor = Pink)
                                )
                                T(text = "Ephemeral (24h)", fontSize = 13, color = Color.White)
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showPostDialog = false },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    T(text = "Cancel", fontSize = 13, color = Color.White)
                                }
                                Button(
                                    onClick = {
                                        showPostDialog = false
                                        onComplete(exportPixelArt(), caption, isEphemeral, selectedCategory)
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Pink),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    T(text = "Post", fontSize = 13, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

