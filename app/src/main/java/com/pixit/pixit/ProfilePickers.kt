package com.pixit.pixit

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.abs

// ============================================================================
// 1. Data Models & UI State
// ============================================================================

data class Trophy(
    val id: String,
    val title: String,
    @param:DrawableRes val iconRes: Int,
    val isUnlocked: Boolean = true
)

data class Sticker(
    val id: String,
    val imageUrlOrRes: String,
    val isPixelArt: Boolean = true
)

data class PickerUiState(
    val trophies: List<Trophy> = emptyList(),
    val selectedTrophyIds: Set<String> = emptySet(),
    val stickers: List<Sticker> = emptyList(),
    val selectedStickerIds: Set<String> = emptySet(),
    val maxTrophies: Int = 4,
    val maxStickers: Int = 8,
    val toastMessage: String? = null
)

// ============================================================================
// 2. ViewModel
// ============================================================================

class ProfilePickerViewModel(
    initialState: PickerUiState = defaultPickerUiState()
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState)
    val uiState: StateFlow<PickerUiState> = _uiState.asStateFlow()

    fun toggleTrophy(id: String): Boolean {
        var accepted = true
        _uiState.update { state ->
            val current = state.selectedTrophyIds
            when {
                current.contains(id) -> state.copy(selectedTrophyIds = current - id)
                current.size >= state.maxTrophies -> {
                    accepted = false
                    state.copy(toastMessage = "You can pick up to ${state.maxTrophies} trophies")
                }
                else -> state.copy(selectedTrophyIds = current + id)
            }
        }
        return accepted
    }

    fun toggleSticker(id: String): Boolean {
        var accepted = true
        _uiState.update { state ->
            val current = state.selectedStickerIds
            when {
                current.contains(id) -> state.copy(selectedStickerIds = current - id)
                current.size >= state.maxStickers -> {
                    accepted = false
                    state.copy(toastMessage = "You can pick up to ${state.maxStickers} stickers")
                }
                else -> state.copy(selectedStickerIds = current + id)
            }
        }
        return accepted
    }

    fun saveSelection() {
        _uiState.update { it.copy(toastMessage = "Profile display saved!") }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}

fun defaultPickerUiState(): PickerUiState = PickerUiState(
    trophies = listOf(
        Trophy("first_pixel", "First Pixel", R.drawable.ic_post),
        Trophy("social_butterfly", "Social Butterfly", R.drawable.ic_chat),
        Trophy("snake_master", "Snake Master", R.drawable.ic_games),
        Trophy("heart_collector", "Heart Collector", R.drawable.ic_like_active),
        Trophy("ghost_hunter", "Ghost Hunter", R.drawable.ic_ghost),
        Trophy("night_owl", "Night Owl", R.drawable.ic_bell_on)
    ),
    selectedTrophyIds = setOf("first_pixel", "social_butterfly"),
    stickers = List(10) { idx ->
        Sticker(
            id = "s_${201 + idx}",
            imageUrlOrRes = "pixel_${201 + idx}",
            isPixelArt = true
        )
    },
    selectedStickerIds = setOf("s_201", "s_202", "s_203"),
    maxTrophies = 4,
    maxStickers = 8
)

// ============================================================================
// 3. Trophy Selector (2-Column Grid, .tpk style)
// ============================================================================

@Composable
fun TrophySelectorGrid(
    trophies: List<Trophy>,
    selectedIds: Set<String>,
    onToggleTrophy: (String) -> Boolean,
    isDarkMode: Boolean,
    modifier: Modifier = Modifier
) {
    val rows = trophies.chunked(2)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (trophies.isEmpty()) {
            Text(
                text = "No trophies yet",
                color = if (isDarkMode) Color.White.copy(alpha = 0.5f) else Color.Black.copy(alpha = 0.5f),
                fontSize = 13.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(vertical = 14.dp)
            )
        } else {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { trophy ->
                        TrophyTile(
                            trophy = trophy,
                            isSelected = selectedIds.contains(trophy.id),
                            isDarkMode = isDarkMode,
                            onClick = { onToggleTrophy(trophy.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun TrophyTile(
    trophy: Trophy,
    isSelected: Boolean,
    isDarkMode: Boolean,
    onClick: () -> Boolean,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "trophyScale"
    )
    var shakeTrigger by remember { mutableIntStateOf(0) }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0) {
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 280
                    -10f at 40
                    10f at 90
                    -7f at 140
                    7f at 190
                    -3f at 240
                    0f at 280
                }
            )
        }
    }

    val fg = if (isDarkMode) Color.White else Color.Black
    val bgColor = when {
        isSelected && isDarkMode -> Color(0xFF222222)
        isSelected && !isDarkMode -> Color(0xFFF3F3F3)
        isDarkMode -> Color(0xFF121212)
        else -> Color(0xFFFAFAFA)
    }
    val borderColor = when {
        isSelected -> Pink
        else -> Color.Gray.copy(alpha = 0.35f)
    }

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = shakeOffset.value
            }
            .alpha(if (trophy.isUnlocked) 1f else 0.45f)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(
                enabled = trophy.isUnlocked,
                interactionSource = interactionSource,
                indication = null
            ) {
                if (!onClick()) {
                    shakeTrigger++
                }
            }
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Image(
            painter = painterResource(id = trophy.iconRes),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            contentScale = ContentScale.Fit
        )
        Text(
            text = trophy.title,
            color = fg,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        CheckmarkBadge(isSelected = isSelected, isDarkMode = isDarkMode)
    }
}

// ============================================================================
// 4. Sticker Selector (4-Column Grid, .spk style)
// ============================================================================

@Composable
fun StickerSelectorGrid(
    stickers: List<Sticker>,
    selectedIds: Set<String>,
    onToggleSticker: (String) -> Boolean,
    isDarkMode: Boolean,
    modifier: Modifier = Modifier
) {
    val rows = stickers.chunked(4)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (stickers.isEmpty()) {
            Text(
                text = "No stickers yet",
                color = if (isDarkMode) Color.White.copy(alpha = 0.5f) else Color.Black.copy(alpha = 0.5f),
                fontSize = 13.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(vertical = 14.dp)
            )
        } else {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { sticker ->
                        StickerTile(
                            sticker = sticker,
                            isSelected = selectedIds.contains(sticker.id),
                            isDarkMode = isDarkMode,
                            onClick = { onToggleSticker(sticker.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(4 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun StickerTile(
    sticker: Sticker,
    isSelected: Boolean,
    isDarkMode: Boolean,
    onClick: () -> Boolean,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "stickerScale"
    )
    var shakeTrigger by remember { mutableIntStateOf(0) }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0) {
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 280
                    -10f at 40
                    10f at 90
                    -7f at 140
                    7f at 190
                    -3f at 240
                    0f at 280
                }
            )
        }
    }

    val surfaceColor = if (isDarkMode) Color(0xFF1A1A1A) else Color(0xFFEEEEEE)
    val borderColor = if (isSelected) Pink else Color.Gray.copy(alpha = 0.25f)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = shakeOffset.value
            }
            .clip(RoundedCornerShape(14.dp))
            .background(surfaceColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                if (!onClick()) {
                    shakeTrigger++
                }
            }
            .padding(8.dp)
    ) {
        // Crisp pixel-art sticker rendering
        PixelStickerArt(
            seed = abs(sticker.id.hashCode()),
            isPixelArt = sticker.isPixelArt,
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        )

        Box(modifier = Modifier.align(Alignment.TopEnd)) {
            CheckmarkBadge(isSelected = isSelected, isDarkMode = isDarkMode, sizeDp = 18)
        }
    }
}

@Composable
private fun PixelStickerArt(
    seed: Int,
    isPixelArt: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = listOf(
        Color(0xFFFF3B7F),
        Color(0xFFFF7A3D),
        Color(0xFFFFC53D),
        Color(0xFF2FA36B),
        Color(0xFF2F80ED),
        Color(0xFF9B51E0)
    )
    val primary = palette[seed % palette.size]
    val secondary = palette[(seed / 3 + 1) % palette.size]
    val gridSize = 6
    val filter = if (isPixelArt) FilterQuality.None else FilterQuality.Medium

    Canvas(
        modifier = modifier.graphicsLayer {
            // Preserve crisp edges when scaling pixel art
            if (filter == FilterQuality.None) {
                clip = false
            }
        }
    ) {
        val cellW = size.width / gridSize
        val cellH = size.height / gridSize
        for (y in 0 until gridSize) {
            for (x in 0 until gridSize / 2) {
                val bit = ((seed shr ((y * 3 + x) % 24)) and 1) == 1
                if (bit || (x == 2 && y in 1..4)) {
                    val color = if ((x + y + seed) % 3 == 0) secondary else primary
                    drawRect(
                        color = color,
                        topLeft = Offset(x * cellW, y * cellH),
                        size = Size(cellW + 0.5f, cellH + 0.5f)
                    )
                    val mx = gridSize - 1 - x
                    drawRect(
                        color = color,
                        topLeft = Offset(mx * cellW, y * cellH),
                        size = Size(cellW + 0.5f, cellH + 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CheckmarkBadge(
    isSelected: Boolean,
    isDarkMode: Boolean,
    sizeDp: Int = 20
) {
    val bgColor = when {
        isSelected -> Pink
        else -> Color.Transparent
    }
    val borderColor = when {
        isSelected -> Pink
        isDarkMode -> Color.White.copy(alpha = 0.35f)
        else -> Color.Black.copy(alpha = 0.3f)
    }

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.5.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = Color.White,
                modifier = Modifier.size((sizeDp - 6).dp)
            )
        }
    }
}

// ============================================================================
// 5. Scrollable Bottom Sheet Container
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileCustomizationSheet(
    viewModel: ProfilePickerViewModel,
    isDarkMode: Boolean,
    onDismiss: () -> Unit,
    onSaved: (PickerUiState) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetBg = if (isDarkMode) Color(0xFF0E0E0E) else Color.White

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        ProfileCustomizationContent(
            state = state,
            isDarkMode = isDarkMode,
            onToggleTrophy = viewModel::toggleTrophy,
            onToggleSticker = viewModel::toggleSticker,
            onSave = {
                viewModel.saveSelection()
                onSaved(viewModel.uiState.value)
                onDismiss()
            },
            onDismissToast = viewModel::clearToast
        )
    }
}

@Composable
fun ProfileCustomizationContent(
    state: PickerUiState,
    isDarkMode: Boolean,
    onToggleTrophy: (String) -> Boolean,
    onToggleSticker: (String) -> Boolean,
    onSave: () -> Unit,
    onDismissToast: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fg = if (isDarkMode) Color.White else Color.Black
    val bg = if (isDarkMode) Color(0xFF0E0E0E) else Color.White

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(bg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            // Trophies section header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Trophies",
                    color = fg,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "(${state.selectedTrophyIds.size}/${state.maxTrophies})",
                    color = fg.copy(alpha = 0.55f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(12.dp))

            TrophySelectorGrid(
                trophies = state.trophies,
                selectedIds = state.selectedTrophyIds,
                onToggleTrophy = onToggleTrophy,
                isDarkMode = isDarkMode
            )

            Spacer(Modifier.height(24.dp))

            // Stickers section header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Stickers",
                    color = fg,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "(${state.selectedStickerIds.size}/${state.maxStickers})",
                    color = fg.copy(alpha = 0.55f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(12.dp))

            StickerSelectorGrid(
                stickers = state.stickers,
                selectedIds = state.selectedStickerIds,
                onToggleSticker = onToggleSticker,
                isDarkMode = isDarkMode
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onSave,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Pink,
                    contentColor = Color.White
                ),
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Done",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(20.dp))
        }

        // Toast overlay
        AnimatedVisibility(
            visible = state.toastMessage != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 78.dp)
        ) {
            state.toastMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF181818).copy(alpha = 0.94f))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = msg,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                LaunchedEffect(msg) {
                    delay(1800)
                    onDismissToast()
                }
            }
        }
    }
}

// ============================================================================
// 6. Previews (Light & Dark)
// ============================================================================

@Preview(name = "Trophy & Sticker Picker - Dark", showBackground = true, backgroundColor = 0xFF0E0E0E)
@Composable
private fun ProfileCustomizationDarkPreview() {
    ProfileCustomizationContent(
        state = defaultPickerUiState(),
        isDarkMode = true,
        onToggleTrophy = { true },
        onToggleSticker = { true },
        onSave = {},
        onDismissToast = {}
    )
}

@Preview(name = "Trophy & Sticker Picker - Light", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun ProfileCustomizationLightPreview() {
    ProfileCustomizationContent(
        state = defaultPickerUiState(),
        isDarkMode = false,
        onToggleTrophy = { true },
        onToggleSticker = { true },
        onSave = {},
        onDismissToast = {}
    )
}
