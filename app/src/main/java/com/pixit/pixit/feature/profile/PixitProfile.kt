package com.pixit.pixit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ============================================================================
// 1. Theme, Tokens & Typography
// ============================================================================

@Stable
data class PixitColors(
    val background: Color,
    val foreground: Color,
    val accent: Color = Color(0xFFFF3B7F),
    val hairline: Color,
    val border: Color,
    val surface: Color
)

val LightPixitColors = PixitColors(
    background = Color(0xFFFFFFFF),
    foreground = Color(0xFF000000),
    accent = Color(0xFFFF3B7F),
    hairline = Color(0xFFECECEC),
    border = Color(0xFFE3E3E3),
    surface = Color(0xFFE6E6E6)
)

val DarkPixitColors = PixitColors(
    background = Color(0xFF000000),
    foreground = Color(0xFFFFFFFF),
    accent = Color(0xFFFF3B7F),
    hairline = Color(0xFF1A1A1A),
    border = Color(0xFF262626),
    surface = Color(0xFF262626)
)

val LocalPixitColors = staticCompositionLocalOf { DarkPixitColors }

val PlusJakartaSans = FontFamily.SansSerif

val TabularNumbersStyle = TextStyle(
    fontFamily = PlusJakartaSans,
    fontFeatureSettings = "tnum"
)

@Composable
fun PixitProfileTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkPixitColors else LightPixitColors
    val materialColors = if (darkTheme) {
        darkColorScheme(
            background = colors.background,
            surface = colors.surface,
            onBackground = colors.foreground,
            onSurface = colors.foreground,
            primary = colors.accent
        )
    } else {
        lightColorScheme(
            background = colors.background,
            surface = colors.surface,
            onBackground = colors.foreground,
            onSurface = colors.foreground,
            primary = colors.accent
        )
    }

    CompositionLocalProvider(LocalPixitColors provides colors) {
        MaterialTheme(
            colorScheme = materialColors,
            typography = MaterialTheme.typography,
            content = content
        )
    }
}

// Layout helper for full bleed elements inside 24.dp padded containers
fun Modifier.fullBleed(horizontalPadding: Dp = 24.dp): Modifier = this.layout { measurable, constraints ->
    val paddingPx = horizontalPadding.roundToPx()
    val targetWidth = constraints.maxWidth + paddingPx * 2
    val childConstraints = constraints.copy(minWidth = targetWidth, maxWidth = targetWidth)
    val placeable = measurable.measure(childConstraints)
    layout(constraints.maxWidth, placeable.height) {
        placeable.placeRelative(-paddingPx, 0)
    }
}

// ============================================================================
// Data Models & State
// ============================================================================

sealed class ProfileBannerStyle {
    data class Gradient(val colors: List<Color>, val stops: List<Float>? = null) : ProfileBannerStyle()
    data class Solid(val color: Color) : ProfileBannerStyle()
    data class Image(val pixelArt: PixelArt) : ProfileBannerStyle()

    companion object {
        val DefaultGradient = Gradient(
            colors = listOf(
                Color(0xFFFF3B7F),
                Color(0xFFFF7A3D),
                Color(0xFFFFC53D)
            ),
            stops = listOf(0.0f, 0.55f, 1.0f)
        )
        val OceanGradient = Gradient(
            colors = listOf(Color(0xFF2F80ED), Color(0xFF56CCF2))
        )
        val PurpleGradient = Gradient(
            colors = listOf(Color(0xFFA855F7), Color(0xFFFF3B7F))
        )
        val CyberSolid = Solid(Color(0xFF1E1E2E))
    }
}

data class ProfileUiState(
    val username: String = "me",
    val name: String = "Me",
    val handle: String = "@me",
    val bio: String = "",
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val friendsCount: Int = 0,
    val postsCount: Int = 0,
    val avatarPixelArt: PixelArt = HappyPersonPixelArt,
    val bannerPixelArt: PixelArt? = null,
    val savedPfps: List<PixelArt> = emptyList(),
    val savedBanners: List<PixelArt> = emptyList(),
    val bannerStyle: ProfileBannerStyle = ProfileBannerStyle.DefaultGradient,
    val userPosts: List<Post> = emptyList(),
    val reposts: List<Post> = emptyList(),
    val stickers: List<Post> = emptyList(),
    val selectedTrophies: List<Trophy> = emptyList(),
    val selectedStickers: List<Sticker> = emptyList(),
    val shownStickers: List<StickerRecord> = emptyList(),
    val savedStickerIds: Set<Long> = emptySet(),
    val isStickersLoading: Boolean = false,
    val trophyRecords: List<TrophyRecord> = emptyList(),
    val isTrophiesLoading: Boolean = false,
    val selectedTab: Int = 0, // 0: Posts, 1: Reposts, 2: Stickers
    val isDarkMode: Boolean = true,
    val isFollowing: Boolean = false,
    val isFriend: Boolean = false,
    val isFriendRequested: Boolean = false,
    val isOwnProfile: Boolean = true,
    val isEditSheetOpen: Boolean = false,
    val isSettingsSheetOpen: Boolean = false,
    val isActionSheetOpen: Boolean = false,
    val isPixelCanvasOpen: Boolean = false,
    val toastMessage: String? = null,
    val floatingNavVisible: Boolean = true
)

enum class ProfileActionButtonStyle {
    DEFAULT,
    PRIMARY_WHITE,
    DESTRUCTIVE
}

// ============================================================================
// 5. Action Buttons Component
// ============================================================================

@Composable
fun ProfileActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ProfileActionButtonStyle = ProfileActionButtonStyle.DEFAULT,
    icon: ImageVector? = null
) {
    val colors = LocalPixitColors.current

    val containerColor = when (style) {
        ProfileActionButtonStyle.PRIMARY_WHITE -> Color.White
        ProfileActionButtonStyle.DEFAULT -> colors.background
        ProfileActionButtonStyle.DESTRUCTIVE -> colors.background
    }

    val contentColor = when (style) {
        ProfileActionButtonStyle.PRIMARY_WHITE -> Color.Black
        ProfileActionButtonStyle.DEFAULT -> colors.foreground
        ProfileActionButtonStyle.DESTRUCTIVE -> Color(0xFFE5484D)
    }

    val borderColor = when (style) {
        ProfileActionButtonStyle.PRIMARY_WHITE -> Color.White
        ProfileActionButtonStyle.DEFAULT -> Color.Gray.copy(alpha = 0.45f)
        ProfileActionButtonStyle.DESTRUCTIVE -> Color(0xFFE5484D).copy(alpha = 0.5f)
    }

    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = CircleShape,
        border = BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 11.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = contentColor
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = PlusJakartaSans,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ============================================================================
// Stat Item with Press Feedback & Tabular Numbers
// ============================================================================

@Composable
fun StatItem(
    count: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPixitColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val alpha = if (isPressed) 0.55f else 1.0f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .alpha(alpha)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = "$count",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = PlusJakartaSans,
            style = TabularNumbersStyle,
            color = colors.foreground
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = PlusJakartaSans,
            color = colors.foreground.copy(alpha = 0.55f)
        )
    }
}

// ============================================================================
// 3 & 4. Profile Header Section Component
// ============================================================================

@Composable
fun ProfileHeaderSection(
    state: ProfileUiState,
    onBack: () -> Unit,
    onEditBanner: () -> Unit,
    onAvatarClick: () -> Unit,
    onFollowersClick: () -> Unit,
    onFollowingClick: () -> Unit,
    onFriendsClick: () -> Unit,
    onPrimaryButtonClick: () -> Unit,
    onSecondaryButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSettingsClick: (() -> Unit)? = null,
    onSaveSticker: (Long) -> Unit = {},
    onToggleTrophyShown: (String, Boolean) -> Unit = { _, _ -> }
) {
    val colors = LocalPixitColors.current

    Column(modifier = modifier.fillMaxWidth()) {
        // --- 3. Banner & Floating Controls ---
        val customBanner = state.bannerPixelArt ?: (state.bannerStyle as? ProfileBannerStyle.Image)?.pixelArt
        Box(
            modifier = Modifier
                .fullBleed(24.dp)
                .fillMaxWidth()
                .height(96.dp)
                .then(
                    if (customBanner != null) {
                        Modifier.background(colors.surface)
                    } else {
                        when (val b = state.bannerStyle) {
                            is ProfileBannerStyle.Gradient -> {
                                val brush = if (b.stops != null && b.stops.size == b.colors.size) {
                                    Brush.linearGradient(
                                        colorStops = b.stops.zip(b.colors).toTypedArray(),
                                        start = Offset(0f, 0f),
                                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                                    )
                                } else {
                                    Brush.linearGradient(
                                        colors = b.colors,
                                        start = Offset(0f, 0f),
                                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                                    )
                                }
                                Modifier.background(brush)
                            }
                            is ProfileBannerStyle.Solid -> Modifier.background(b.color)
                            is ProfileBannerStyle.Image -> Modifier.background(colors.surface)
                        }
                    }
                )
        ) {
            if (customBanner != null) {
                PixelArtView(
                    pixelArt = customBanner,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Top-left Back Button (36.dp circle)
            Box(
                modifier = Modifier
                    .padding(start = 10.dp, top = 10.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.28f))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Top-right Settings Button (34.dp circle) - only on own profile
            if (state.isOwnProfile) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 10.dp, top = 10.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.35f))
                        .clickable(onClick = { (onSettingsClick ?: onEditBanner)() }),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // --- 4. Profile Avatar & Stats Row ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-22).dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Avatar (88.dp circle, zIndex 2, 4.dp outer ring in background color)
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .zIndex(2f)
                    .border(4.dp, colors.background, CircleShape)
                    .shadow(elevation = 2.dp, shape = CircleShape)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .clickable(onClick = onAvatarClick),
                contentAlignment = Alignment.Center
            ) {
                PixelArtView(
                    pixelArt = state.avatarPixelArt,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Right Stats Column (aligned closer to avatar baseline)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 34.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatItem(
                        count = state.followersCount,
                        label = "Followers",
                        onClick = onFollowersClick
                    )
                    StatItem(
                        count = state.followingCount,
                        label = "Following",
                        onClick = onFollowingClick
                    )
                    if (state.isOwnProfile) {
                        StatItem(
                            count = state.friendsCount,
                            label = "Friends",
                            onClick = onFriendsClick
                        )
                    }
                }
            }
        }

        // Identity (below avatar)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-10).dp)
        ) {
            Text(
                text = state.name.ifBlank { "Me" },
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = PlusJakartaSans,
                color = colors.foreground,
                lineHeight = 18.7.sp
            )

            Text(
                text = if (state.handle.startsWith("@")) state.handle else "@${state.handle}",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = PlusJakartaSans,
                color = colors.foreground.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 1.dp)
            )

            if (state.bio.isNotBlank()) {
                Text(
                    text = state.bio,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = PlusJakartaSans,
                    color = colors.foreground,
                    lineHeight = 19.5.sp,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // --- TROPHIES Section ---
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "TROPHIES",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = PlusJakartaSans,
                letterSpacing = 1.2.sp,
                color = colors.foreground.copy(alpha = 0.5f)
            )
            Spacer(Modifier.height(6.dp))
            when {
                state.isTrophiesLoading -> {
                    Text(
                        text = "Loading trophies...",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = PlusJakartaSans,
                        color = colors.foreground.copy(alpha = 0.55f)
                    )
                }
                state.trophyRecords.isNotEmpty() -> {
                    val displayed = state.trophyRecords.filter { it.isEarned && it.isShown }
                    if (displayed.isEmpty()) {
                        Text(
                            text = if (state.isOwnProfile) "Play games, post & add friends to earn trophies" else "No trophies shown yet",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = PlusJakartaSans,
                            color = colors.foreground.copy(alpha = 0.7f)
                        )
                    } else {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            displayed.forEach { trophy ->
                                val iconRes = when (trophy.id) {
                                    "first_pixel" -> R.drawable.ic_post
                                    "social_butterfly" -> R.drawable.ic_chat
                                    "snake_charmer" -> R.drawable.ic_games
                                    "quick_draw" -> R.drawable.ic_bell_on
                                    "early_lads" -> R.drawable.ic_like_active
                                    else -> R.drawable.ic_like_active
                                }
                                val pillAlpha = if (trophy.isEarned) 1f else 0.4f
                                val borderColor = if (state.isOwnProfile && trophy.isShown) Pink else colors.border
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.surface)
                                        .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                                        .clickable(enabled = state.isOwnProfile && trophy.isEarned) {
                                            onToggleTrophyShown(trophy.id, !trophy.isShown)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Image(
                                        painter = painterResource(iconRes),
                                        contentDescription = trophy.name,
                                        modifier = Modifier.size(16.dp).alpha(pillAlpha)
                                    )
                                    Text(
                                        text = trophy.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.foreground.copy(alpha = pillAlpha)
                                    )
                                }
                            }
                        }
                    }
                }
                state.selectedTrophies.isEmpty() -> {
                    Text(
                        text = if (state.isOwnProfile) "Play games, post & add friends to earn trophies" else "No trophies shown yet",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = PlusJakartaSans,
                        color = colors.foreground.copy(alpha = 0.7f)
                    )
                }
                else -> {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        state.selectedTrophies.forEach { trophy ->
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.surface)
                                    .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Image(
                                    painter = painterResource(trophy.iconRes),
                                    contentDescription = trophy.title,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = trophy.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.foreground
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // --- COLLECTIBLES (Stickers) Section ---
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "COLLECTIBLES",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = PlusJakartaSans,
                letterSpacing = 1.2.sp,
                color = colors.foreground.copy(alpha = 0.5f)
            )
            Spacer(Modifier.height(8.dp))
            when {
                state.isStickersLoading -> {
                    Text(
                        text = "Loading stickers...",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = PlusJakartaSans,
                        color = colors.foreground.copy(alpha = 0.55f)
                    )
                }
                state.shownStickers.isNotEmpty() -> {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        state.shownStickers.forEach { sticker ->
                            val isSaved = state.savedStickerIds.contains(sticker.id)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(colors.surface)
                                        .padding(4.dp)
                                ) {
                                    PixelArtView(
                                        pixelArt = sticker.pixelArt,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                if (!state.isOwnProfile) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (isSaved) colors.surface else Pink)
                                            .border(
                                                width = 1.dp,
                                                color = if (isSaved) colors.border else Pink,
                                                shape = CircleShape
                                            )
                                            .clickable(enabled = !isSaved) { onSaveSticker(sticker.id) }
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (isSaved) "Saved" else "Save",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSaved) colors.foreground.copy(alpha = 0.7f) else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                state.selectedStickers.isEmpty() -> {
                    Text(
                        text = if (state.isOwnProfile) "Select stickers in Edit Profile" else "No stickers shown yet",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = PlusJakartaSans,
                        color = colors.foreground.copy(alpha = 0.7f)
                    )
                }
                else -> {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        state.selectedStickers.forEach { sticker ->
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.surface)
                                    .padding(4.dp)
                            ) {
                                PixelStickerArt(
                                    seed = kotlin.math.abs(sticker.id.hashCode()),
                                    isPixelArt = sticker.isPixelArt,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // --- Action Buttons ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.isOwnProfile) {
                ProfileActionButton(
                    text = "Share",
                    onClick = onSecondaryButtonClick,
                    modifier = Modifier.weight(1f),
                    style = ProfileActionButtonStyle.DEFAULT
                )
                ProfileActionButton(
                    text = "Edit profile",
                    onClick = onPrimaryButtonClick,
                    modifier = Modifier.weight(1f),
                    style = ProfileActionButtonStyle.DEFAULT
                )
            } else {
                ProfileActionButton(
                    text = if (state.isFollowing) "Following" else "Follow",
                    onClick = onPrimaryButtonClick,
                    modifier = Modifier.weight(1f),
                    style = if (state.isFollowing) ProfileActionButtonStyle.DEFAULT else ProfileActionButtonStyle.PRIMARY_WHITE
                )
                ProfileActionButton(
                    text = when {
                        state.isFriend -> "Message"
                        state.isFriendRequested -> "Requested"
                        else -> "Add Friend"
                    },
                    onClick = onSecondaryButtonClick,
                    modifier = Modifier.weight(1f),
                    style = ProfileActionButtonStyle.DEFAULT
                )
            }
        }
    }
}

// ============================================================================
// 6. Tabs, Animated Indicator & Grid Component
// ============================================================================

@Composable
fun ProfileTabsAndGrid(
    state: ProfileUiState,
    onTabSelected: (Int) -> Unit,
    onPostClick: (Post) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPixitColors.current
    val tabs = listOf("Posts", "Reposts", "Stickers")

    Column(modifier = modifier.fillMaxWidth()) {
        // --- 3-tab Strip ---
        Box(
            modifier = Modifier
                .fullBleed(24.dp)
                .fillMaxWidth()
                .padding(top = 20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { index, title ->
                        val isSelected = state.selectedTab == index
                        val opacity by animateFloatAsState(
                            targetValue = if (isSelected) 1.0f else 0.55f,
                            animationSpec = tween(200),
                            label = "tabOpacity"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onTabSelected(index) }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                fontFamily = PlusJakartaSans,
                                color = colors.foreground.copy(alpha = opacity)
                            )
                        }
                    }
                }

                // 1.dp Bottom Divider at 0.25f gray alpha
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colors.foreground.copy(alpha = 0.25f))
                )
            }

            // --- Animated Bottom Indicator ---
            // Track width = 1/3 of bar, height = 2.dp, centered inner bar at 50% of track width (1/6 of bar)
            val animatedTabOffset by animateFloatAsState(
                targetValue = state.selectedTab.toFloat(),
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                label = "tabIndicator"
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.BottomStart)
            ) {
                val totalWidth = size.width
                val tabTrackWidth = totalWidth / 3f
                val innerWidth = tabTrackWidth * 0.5f // 50% of track width
                val leftOffset = animatedTabOffset * tabTrackWidth + (tabTrackWidth - innerWidth) / 2f

                drawRect(
                    color = colors.foreground,
                    topLeft = Offset(leftOffset, 0f),
                    size = androidx.compose.ui.geometry.Size(innerWidth, size.height)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // --- Tab Pager Content (minHeight = 300.dp) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 300.dp)
        ) {
            val currentItems = when (state.selectedTab) {
                0 -> state.userPosts
                1 -> state.reposts
                else -> state.stickers
            }

            if (currentItems.isEmpty()) {
                // Empty State Artwork & Caption
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_ghost),
                        contentDescription = "No posts yet",
                        modifier = Modifier.size(96.dp)
                    )

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = when (state.selectedTab) {
                            0 -> "No posts yet"
                            1 -> "No reposts yet"
                            else -> "No stickers saved"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = PlusJakartaSans,
                        color = colors.foreground.copy(alpha = 0.55f)
                    )
                }
            } else {
                // 3-Column Square Grid (2.dp gaps, full bleed)
                Box(modifier = Modifier.fullBleed(24.dp)) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 600.dp)
                    ) {
                        items(currentItems, key = { it.id }) { post ->
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .background(colors.surface)
                                    .clickable { onPostClick(post) }
                            ) {
                                // Pixel Art View (Nearest Neighbor / FilterQuality.None)
                                PixelArtView(
                                    pixelArt = post.pixelArt,
                                    modifier = Modifier.fillMaxSize()
                                )

                                // Bottom Gradient Scrim (transparent -> black 0.5f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(36.dp)
                                        .align(Alignment.BottomCenter)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    Color.Black.copy(alpha = 0.5f)
                                                )
                                            )
                                        )
                                )

                                // 10.sp White Caption Overlay
                                Text(
                                    text = post.caption,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = PlusJakartaSans,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(start = 6.dp, bottom = 4.dp, end = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// 7. Secondary Profile Surfaces & Modals
// ============================================================================

// --- Edit Profile Sheet ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditSheet(
    state: ProfileUiState,
    onDismiss: () -> Unit,
    onSave: (name: String, handle: String, bio: String) -> Unit
) {
    val colors = LocalPixitColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var nameText by remember { mutableStateOf(state.name) }
    var handleText by remember { mutableStateOf(state.handle) }
    var bioText by remember { mutableStateOf(state.bio) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.background,
        scrimColor = Color.Black.copy(alpha = 0.5f),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Drag Handle
            Box(
                modifier = Modifier
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(colors.foreground.copy(alpha = 0.25f))
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "EDIT PROFILE",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = PlusJakartaSans,
                color = colors.foreground,
                letterSpacing = 1.sp
            )

            Spacer(Modifier.height(20.dp))

            // Name Field
            EditProfileInputField(
                label = "DISPLAY NAME",
                value = nameText,
                onValueChange = { nameText = it },
                placeholder = "Your name"
            )

            Spacer(Modifier.height(16.dp))

            // Handle Field
            EditProfileInputField(
                label = "USERNAME / HANDLE",
                value = handleText,
                onValueChange = { handleText = it },
                placeholder = "@handle"
            )

            Spacer(Modifier.height(16.dp))

            // Bio Field
            EditProfileInputField(
                label = "BIO",
                value = bioText,
                onValueChange = { bioText = it },
                placeholder = "Tell the world about your pixels...",
                singleLine = false,
                maxLines = 4
            )

            Spacer(Modifier.height(24.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileActionButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    style = ProfileActionButtonStyle.DEFAULT
                )
                ProfileActionButton(
                    text = "Save Changes",
                    onClick = {
                        onSave(nameText, handleText, bioText)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                    style = ProfileActionButtonStyle.PRIMARY_WHITE
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun EditProfileInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean = true,
    maxLines: Int = 1
) {
    val colors = LocalPixitColors.current
    var isFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) colors.foreground else colors.foreground.copy(alpha = 0.45f),
        animationSpec = tween(200),
        label = "inputBorder"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = PlusJakartaSans,
            color = colors.foreground.copy(alpha = 0.6f),
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(15.dp))
                .border(1.dp, borderColor, RoundedCornerShape(15.dp))
                .background(Color.Transparent)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                maxLines = maxLines,
                textStyle = TextStyle(
                    fontSize = 15.sp,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Medium,
                    color = colors.foreground
                ),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused },
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            fontSize = 15.sp,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Normal,
                            color = colors.foreground.copy(alpha = 0.4f)
                        )
                    }
                    innerTextField()
                }
            )
        }
    }
}

// --- Custom 46.dp x 28.dp Pill Switch ---
@Composable
fun PixitPillSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPixitColors.current

    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.accent else colors.hairline,
        animationSpec = tween(200),
        label = "switchTrack"
    )

    val thumbOffset by animateFloatAsState(
        targetValue = if (checked) 18f else 0f,
        animationSpec = tween(200),
        label = "switchThumb"
    )

    Box(
        modifier = modifier
            .size(width = 46.dp, height = 28.dp)
            .clip(CircleShape)
            .background(trackColor)
            .clickable { onCheckedChange(!checked) }
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.White)
                .shadow(1.dp, CircleShape)
        )
    }
}

// --- Settings & Analytics Sheet ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSettingsSheet(
    state: ProfileUiState,
    onDismiss: () -> Unit,
    onToggleTheme: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    val colors = LocalPixitColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.background,
        scrimColor = Color.Black.copy(alpha = 0.5f),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(colors.foreground.copy(alpha = 0.25f))
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "SETTINGS & PREFERENCES",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = PlusJakartaSans,
                color = colors.foreground,
                letterSpacing = 1.sp
            )

            Spacer(Modifier.height(20.dp))

            // Theme Toggle Card (15.dp rounded outlined card)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(1.dp, colors.border),
                colors = CardDefaults.cardColors(containerColor = colors.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Dark Mode",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = PlusJakartaSans,
                            color = colors.foreground
                        )
                        Text(
                            text = if (state.isDarkMode) "Enabled" else "Disabled",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = PlusJakartaSans,
                            color = colors.foreground.copy(alpha = 0.55f)
                        )
                    }
                    PixitPillSwitch(
                        checked = state.isDarkMode,
                        onCheckedChange = onToggleTheme
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Analytics Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(1.dp, colors.border),
                colors = CardDefaults.cardColors(containerColor = colors.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "PROFILE ANALYTICS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = PlusJakartaSans,
                        color = colors.foreground.copy(alpha = 0.55f),
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Profile views this week", fontSize = 13.sp, color = colors.foreground)
                        Text(text = "342", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.accent)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Logout Button
            ProfileActionButton(
                text = "Log Out",
                onClick = {
                    onDismiss()
                    onLogout()
                },
                modifier = Modifier.fillMaxWidth(),
                style = ProfileActionButtonStyle.DESTRUCTIVE
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

// --- Bottom Action Sheet ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileBottomActionSheet(
    onDismiss: () -> Unit,
    onOptionSelected: (String) -> Unit
) {
    val colors = LocalPixitColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.background,
        scrimColor = Color.Black.copy(alpha = 0.5f),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            // Drag Handle (38.dp x 4.dp)
            Box(
                modifier = Modifier
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(colors.foreground.copy(alpha = 0.25f))
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(16.dp))

            listOf("Share profile link", "Copy username", "Report user", "Block user").forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onOptionSelected(option)
                            onDismiss()
                        }
                        .padding(vertical = 14.dp, horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = option,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = PlusJakartaSans,
                        color = if (option.contains("Report") || option.contains("Block")) Color(0xFFE5484D) else colors.foreground
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Outlined pill Cancel button
            ProfileActionButton(
                text = "Cancel",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                style = ProfileActionButtonStyle.DEFAULT
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

// --- Floating Toast Component ---
@Composable
fun PixitToast(
    message: String,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 110.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = bottomPadding)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            color = Color(0xFF1E1E1E).copy(alpha = 0.92f),
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 6.dp
        ) {
            Text(
                text = message,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = PlusJakartaSans,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
        }
    }
}

// --- Stub for Pixel Canvas Editor Overlay ---
@Composable
fun PixelCanvasEditorStub(
    onDone: () -> Unit
) {
    val colors = LocalPixitColors.current
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PIXEL CANVAS EDITOR",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = PlusJakartaSans,
                    color = colors.foreground
                )
                IconButton(onClick = onDone) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = colors.foreground)
                }
            }

            // Canvas view stub
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, colors.accent, RoundedCornerShape(16.dp))
                    .background(colors.surface),
                contentAlignment = Alignment.Center
            ) {
                PixelArtView(
                    pixelArt = OrangeAvatarPixelArt,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Brush & Color controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.accent)
                )
                PixelPalette.take(5).forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }

            ProfileActionButton(
                text = "Done & Save Sprite",
                onClick = onDone,
                modifier = Modifier.fillMaxWidth(),
                style = ProfileActionButtonStyle.PRIMARY_WHITE
            )
        }
    }
}

// ============================================================================
// 8. Main ProfileScreen Deliverable
// ============================================================================

@Composable
fun ProfileScreen(
    state: ProfileUiState = ProfileUiState(),
    onStateChange: (ProfileUiState) -> Unit = {},
    onBack: () -> Unit = {},
    onPostClick: (Post) -> Unit = {},
    onOpenSettings: (() -> Unit)? = null,
    onOpenConnections: (Int) -> Unit = {},
    onCreatePfp: () -> Unit = {},
    onCreateBanner: () -> Unit = {},
    onSaveSticker: (Long) -> Unit = {},
    onToggleTrophyShown: (String, Boolean) -> Unit = { _, _ -> },
    onLogout: () -> Unit = {}
) {
    PixitProfileTheme(darkTheme = state.isDarkMode) {
        val colors = LocalPixitColors.current

        val bottomClearance = if (state.floatingNavVisible) 110.dp else 24.dp

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background),
            contentAlignment = Alignment.TopCenter
        ) {
            // Main Outer Scroll Container (maxWidth = 440.dp centered on large screens)
            Column(
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 0.dp)
            ) {
                // Profile Header Section
                ProfileHeaderSection(
                    state = state,
                    onBack = onBack,
                    onEditBanner = {
                        onStateChange(state.copy(toastMessage = "Banner editor opened"))
                    },
                    onAvatarClick = { },
                    onFollowersClick = { onOpenConnections(0) },
                    onFollowingClick = { onOpenConnections(1) },
                    onFriendsClick = { if (state.isOwnProfile) onOpenConnections(2) },
                    onPrimaryButtonClick = {
                        if (state.isOwnProfile) {
                            onStateChange(state.copy(isEditSheetOpen = true))
                        } else {
                            onStateChange(state.copy(isFollowing = !state.isFollowing))
                        }
                    },
                    onSecondaryButtonClick = {
                        when {
                            state.isOwnProfile -> onStateChange(state.copy(isActionSheetOpen = true))
                            state.isFriend -> onStateChange(state.copy(toastMessage = "Opening chat..."))
                            state.isFriendRequested -> onStateChange(state.copy(isFriendRequested = false, toastMessage = "CANCEL_FRIEND_REQUEST"))
                            else -> onStateChange(state.copy(isFriendRequested = true, toastMessage = "SEND_FRIEND_REQUEST"))
                        }
                    },
                    onSettingsClick = {
                        if (onOpenSettings != null) {
                            onOpenSettings()
                        } else {
                            onStateChange(state.copy(isSettingsSheetOpen = true))
                        }
                    },
                    onSaveSticker = onSaveSticker,
                    onToggleTrophyShown = onToggleTrophyShown
                )

                // Tabs & 3-Column Post Grid
                ProfileTabsAndGrid(
                    state = state,
                    onTabSelected = { tabIdx ->
                        onStateChange(state.copy(selectedTab = tabIdx))
                    },
                    onPostClick = onPostClick
                )

                // Bottom Clearance (110.dp when floating nav is visible, 24.dp otherwise)
                Spacer(Modifier.height(bottomClearance))
            }

            // --- Floating Toast Pill ---
            AnimatedVisibility(
                visible = state.toastMessage != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                state.toastMessage?.let { msg ->
                    PixitToast(
                        message = msg,
                        bottomPadding = bottomClearance
                    )

                    LaunchedEffect(msg) {
                        delay(2500)
                        onStateChange(state.copy(toastMessage = null))
                    }
                }
            }

            // --- Full-Screen Edit Profile Page ---
            if (state.isEditSheetOpen) {
                ProfileEditPage(
                    state = state,
                    onBack = { onStateChange(state.copy(isEditSheetOpen = false)) },
                    onSave = { newName, newUsername, newBio ->
                        onStateChange(
                            state.copy(
                                name = newName,
                                username = newUsername,
                                handle = "@$newUsername",
                                bio = newBio,
                                isEditSheetOpen = false,
                                toastMessage = "Profile saved successfully!"
                            )
                        )
                    },
                    onActionToast = { msg ->
                        onStateChange(state.copy(toastMessage = msg))
                    },
                    onSelectPfp = { art ->
                        onStateChange(state.copy(avatarPixelArt = art, toastMessage = "Profile picture updated!"))
                    },
                    onSelectBanner = { art ->
                        onStateChange(state.copy(bannerPixelArt = art, toastMessage = "Banner updated!"))
                    },
                    onCreatePfp = onCreatePfp,
                    onCreateBanner = onCreateBanner,
                    onCustomizationSaved = { trophies, stickers ->
                        val selectedIds = trophies.map { it.id }.toSet()
                        val updatedRecords = state.trophyRecords.map { record ->
                            if (!record.isEarned) record
                            else {
                                val shouldShow = record.id in selectedIds
                                if (shouldShow != record.isShown) {
                                    onToggleTrophyShown(record.id, shouldShow)
                                }
                                record.copy(isShown = shouldShow)
                            }
                        }
                        onStateChange(
                            state.copy(
                                trophyRecords = updatedRecords,
                                selectedTrophies = trophies,
                                selectedStickers = stickers,
                                toastMessage = "Profile display saved!"
                            )
                        )
                    }
                )
            }

            // --- Settings & Preferences Modal Sheet ---
            if (state.isSettingsSheetOpen) {
                ProfileSettingsSheet(
                    state = state,
                    onDismiss = { onStateChange(state.copy(isSettingsSheetOpen = false)) },
                    onToggleTheme = { dark ->
                        onStateChange(state.copy(isDarkMode = dark))
                    },
                    onLogout = onLogout
                )
            }

            // --- Bottom Action Sheet ---
            if (state.isActionSheetOpen) {
                ProfileBottomActionSheet(
                    onDismiss = { onStateChange(state.copy(isActionSheetOpen = false)) },
                    onOptionSelected = { option ->
                        onStateChange(
                            state.copy(
                                isActionSheetOpen = false,
                                toastMessage = "Selected: $option"
                            )
                        )
                    }
                )
            }

            // --- Pixel Canvas Editor Overlay ---
            if (state.isPixelCanvasOpen) {
                PixelCanvasEditorStub(
                    onDone = {
                        onStateChange(
                            state.copy(
                                isPixelCanvasOpen = false,
                                toastMessage = "New avatar saved!"
                            )
                        )
                    }
                )
            }
        }
    }
}

// ============================================================================
// Previews (Light and Dark Mode)
// ============================================================================

@Preview(name = "Pixit Profile Screen - Dark Theme", showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun ProfileScreenDarkPreview() {
    PixitProfileTheme(darkTheme = true) {
        ProfileScreen(
            state = ProfileUiState(
                isDarkMode = true,
                floatingNavVisible = true
            )
        )
    }
}

@Preview(name = "Pixit Profile Screen - Light Theme", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun ProfileScreenLightPreview() {
    PixitProfileTheme(darkTheme = false) {
        ProfileScreen(
            state = ProfileUiState(
                isDarkMode = false,
                floatingNavVisible = true
            )
        )
    }
}

// ============================================================================
// 9. Full-Screen Edit Profile Page
// ============================================================================

@Composable
fun ProfileEditPage(
    state: ProfileUiState,
    onBack: () -> Unit,
    onSave: (name: String, username: String, bio: String) -> Unit,
    onActionToast: (String) -> Unit = {},
    onSelectPfp: (PixelArt) -> Unit = {},
    onSelectBanner: (PixelArt?) -> Unit = {},
    onCreatePfp: () -> Unit = {},
    onCreateBanner: () -> Unit = {},
    onCustomizationSaved: (List<Trophy>, List<Sticker>) -> Unit = { _, _ -> }
) {
    var name by remember(state.name) { mutableStateOf(state.name) }
    var username by remember(state.username) { mutableStateOf(state.username) }
    var bio by remember(state.bio) { mutableStateOf(state.bio) }
    var showPickerSheet by remember { mutableStateOf(false) }
    var showPfpPicker by remember { mutableStateOf(false) }
    var showBannerPicker by remember { mutableStateOf(false) }
    val pickerViewModel = remember(state.trophyRecords, state.shownStickers) {
        val earnedTrophies = state.trophyRecords.filter { it.isEarned }.map { tr ->
            val iconRes = when (tr.id) {
                "first_pixel" -> R.drawable.ic_post
                "social_butterfly" -> R.drawable.ic_chat
                "snake_charmer" -> R.drawable.ic_games
                "quick_draw" -> R.drawable.ic_bell_on
                else -> R.drawable.ic_like_active
            }
            Trophy(id = tr.id, title = tr.name, iconRes = iconRes, isUnlocked = true)
        }
        val selectedTrophyIds = state.trophyRecords.filter { it.isEarned && it.isShown }.map { it.id }.toSet()
        val stickerItems = state.shownStickers.map { sr ->
            Sticker(id = sr.id.toString(), imageUrlOrRes = sr.name, isPixelArt = true)
        }
        val selectedStickerIds = state.shownStickers.filter { it.isShown }.map { it.id.toString() }.toSet()
        ProfilePickerViewModel(
            initialState = PickerUiState(
                trophies = earnedTrophies,
                selectedTrophyIds = selectedTrophyIds,
                stickers = stickerItems,
                selectedStickerIds = selectedStickerIds,
                maxTrophies = 4,
                maxStickers = 8
            )
        )
    }

    val bg = if (state.isDarkMode) Color.Black else Color.White
    val fg = if (state.isDarkMode) Color.White else Color.Black
    val outlineColor = Color.Gray.copy(alpha = 0.45f)
    val bannerBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF9C2C55), Color(0xFFB55F33), Color(0xFF9E8724))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .verticalScroll(rememberScrollState())
    ) {
        // Full-bleed banner (.pbn: height 96dp) with overlapping avatar (.phd: margin-top -22dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .then(
                        if (state.bannerPixelArt != null) Modifier.background(bg)
                        else Modifier.background(bannerBrush)
                    )
                    .clickable { showBannerPicker = true }
            ) {
                state.bannerPixelArt?.let { bannerArt ->
                    PixelArtView(
                        pixelArt = bannerArt,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                // Top-left back button (left: 16dp)
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 8.dp, top = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                // Center edit banner pencil button
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.35f))
                        .clickable { showBannerPicker = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Banner",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Top-right Save pill button
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 14.dp, top = 10.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.35f))
                        .clickable {
                            val cleanName = name.trim().ifEmpty { state.name }
                            val cleanUsername = username.trim().lowercase().replace(" ", "").ifEmpty { state.username }
                            onSave(cleanName, cleanUsername, bio)
                        }
                        .padding(horizontal = 18.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Save",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Overlapping avatar with centered edit pencil badge
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 24.dp, bottom = 12.dp)
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(bg)
                    .border(3.dp, bg, CircleShape)
                    .clickable { showPfpPicker = true },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color.Black, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    PixelArtView(
                        pixelArt = state.avatarPixelArt,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Avatar",
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        // Form fields
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = "NAME",
                color = fg.copy(alpha = 0.55f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.72.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
            )
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 24) name = it },
                singleLine = true,
                shape = RoundedCornerShape(15.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = fg,
                    unfocusedTextColor = fg,
                    focusedBorderColor = outlineColor,
                    unfocusedBorderColor = outlineColor,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    cursorColor = fg
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "USERNAME",
                color = fg.copy(alpha = 0.55f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.72.sp,
                modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
            )
            OutlinedTextField(
                value = username,
                onValueChange = { input ->
                    val filtered = input.lowercase().filter { it.isLetterOrDigit() || it == '_' }
                    if (filtered.length <= 20) username = filtered
                },
                prefix = {
                    Text(
                        text = "@",
                        color = fg.copy(alpha = 0.55f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(15.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = fg,
                    unfocusedTextColor = fg,
                    focusedBorderColor = outlineColor,
                    unfocusedBorderColor = outlineColor,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    cursorColor = fg
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "BIO",
                color = fg.copy(alpha = 0.55f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.72.sp,
                modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { if (it.length <= 120) bio = it },
                placeholder = {
                    Text(
                        text = "Write something about you",
                        color = fg.copy(alpha = 0.5f),
                        fontSize = 14.sp
                    )
                },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(15.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = fg,
                    unfocusedTextColor = fg,
                    focusedBorderColor = outlineColor,
                    unfocusedBorderColor = outlineColor,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    cursorColor = fg
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(22.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(CircleShape)
                    .border(1.dp, outlineColor, CircleShape)
                    .clickable { showPickerSheet = true },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Trophies & Stickers",
                    color = fg,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }

    if (showPickerSheet) {
        ProfileCustomizationSheet(
            viewModel = pickerViewModel,
            isDarkMode = state.isDarkMode,
            onDismiss = { showPickerSheet = false },
            onSaved = { pickerState ->
                val trophies = pickerState.trophies.filter { it.id in pickerState.selectedTrophyIds }
                val stickers = pickerState.stickers.filter { it.id in pickerState.selectedStickerIds }
                onCustomizationSaved(trophies, stickers)
            }
        )
    }

    if (showPfpPicker) {
        PfpPickerSheet(
            currentPfp = state.avatarPixelArt,
            savedPfps = state.savedPfps,
            isDarkMode = state.isDarkMode,
            onSelect = { art ->
                showPfpPicker = false
                onSelectPfp(art)
            },
            onCreateNew = {
                showPfpPicker = false
                onCreatePfp()
            },
            onDismiss = { showPfpPicker = false }
        )
    }

    if (showBannerPicker) {
        BannerPickerSheet(
            currentBanner = state.bannerPixelArt,
            savedBanners = state.savedBanners,
            isDarkMode = state.isDarkMode,
            onSelect = { art ->
                showBannerPicker = false
                onSelectBanner(art)
            },
            onCreateNew = {
                showBannerPicker = false
                onCreateBanner()
            },
            onDismiss = { showBannerPicker = false }
        )
    }
}

@Composable
private fun PfpPickerSheet(
    currentPfp: PixelArt,
    savedPfps: List<PixelArt>,
    isDarkMode: Boolean,
    onSelect: (PixelArt) -> Unit,
    onCreateNew: () -> Unit,
    onDismiss: () -> Unit
) {
    val cardBg = if (isDarkMode) Color(0xFF141414) else Color.White
    val fg = if (isDarkMode) Color.White else Color.Black
    val options = listOf(HappyPersonPixelArt) + savedPfps
    val rows = options.chunked(4)

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(cardBg)
                .border(1.dp, Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(22.dp))
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Edit profile picture",
                color = fg.copy(alpha = 0.85f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { art ->
                            val isSelected = art == currentPfp
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) fg else Color.Gray.copy(alpha = 0.35f),
                                        shape = CircleShape
                                    )
                                    .padding(if (isSelected) 3.dp else 0.dp)
                                    .clip(CircleShape)
                                    .clickable { onSelect(art) }
                            ) {
                                PixelArtView(pixelArt = art, modifier = Modifier.fillMaxSize())
                            }
                        }
                        repeat(4 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            Text(
                text = "Create your own",
                color = fg,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onCreateNew)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Close",
                color = fg.copy(alpha = 0.6f),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun BannerPickerSheet(
    currentBanner: PixelArt?,
    savedBanners: List<PixelArt>,
    isDarkMode: Boolean,
    onSelect: (PixelArt?) -> Unit,
    onCreateNew: () -> Unit,
    onDismiss: () -> Unit
) {
    val cardBg = if (isDarkMode) Color(0xFF141414) else Color.White
    val fg = if (isDarkMode) Color.White else Color.Black
    val defaultBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF9C2C55), Color(0xFFB55F33), Color(0xFF9E8724))
    )

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(cardBg)
                .border(1.dp, Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(22.dp))
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Edit banner",
                color = fg.copy(alpha = 0.85f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(16.dp))

            // Default gradient option
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(
                        width = if (currentBanner == null) 2.5.dp else 1.dp,
                        color = if (currentBanner == null) fg else Color.Gray.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(if (currentBanner == null) 3.dp else 0.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(defaultBrush)
                    .clickable { onSelect(null) }
            )

            savedBanners.forEach { art ->
                Spacer(Modifier.height(10.dp))
                val isSelected = currentBanner == art
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) fg else Color.Gray.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(if (isSelected) 3.dp else 0.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(art) }
                ) {
                    PixelArtView(pixelArt = art, modifier = Modifier.fillMaxSize())
                }
            }

            Spacer(Modifier.height(22.dp))

            Text(
                text = "Create your own",
                color = fg,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onCreateNew)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Close",
                color = fg.copy(alpha = 0.6f),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

