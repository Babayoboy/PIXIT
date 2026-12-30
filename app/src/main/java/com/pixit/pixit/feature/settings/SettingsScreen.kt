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

// ----------------- Settings Screen -----------------
@Composable
fun SettingsScreen(
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onBack: () -> Unit,
    onOpenSubpage: (String) -> Unit,
    onLogout: () -> Unit
) {
    var bellAnimation by remember { mutableStateOf(true) }
    var hideFriendsList by remember { mutableStateOf(false) }

    val bg = if (isDarkMode) Color.Black else Color.White
    val fg = if (isDarkMode) Color.White else Color.Black
    val lineColor = if (isDarkMode) Color(0xFF1A1A1A) else Color(0xFFECECEC)
    val cardBorder = Color.Gray.copy(alpha = 0.45f)
    val rowDivider = Color.Gray.copy(alpha = 0.2f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
    ) {
        // Top Header: back chevron on left, centered Settings title
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Back",
                    tint = fg,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = "Settings",
                color = fg,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
        HorizontalDivider(thickness = 1.dp, color = lineColor)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 24.dp)
        ) {
            SettingsSectionHeader("APPEARANCE", fg)
            SettingsGroupCard(borderColor = cardBorder) {
                SettingsToggleRow(
                    label = "Dark mode",
                    checked = isDarkMode,
                    textColor = fg,
                    onCheckedChange = onToggleDarkMode
                )
            }

            SettingsSectionHeader("NOTIFICATIONS", fg)
            SettingsGroupCard(borderColor = cardBorder) {
                SettingsToggleRow(
                    label = "Bell animation",
                    checked = bellAnimation,
                    textColor = fg,
                    onCheckedChange = { bellAnimation = it }
                )
            }

            SettingsSectionHeader("PRIVACY", fg)
            SettingsGroupCard(borderColor = cardBorder) {
                SettingsToggleRow(
                    label = "Hide my friends list",
                    checked = hideFriendsList,
                    textColor = fg,
                    onCheckedChange = { hideFriendsList = it }
                )
            }

            SettingsSectionHeader("YOUR ACTIVITY", fg)
            SettingsGroupCard(borderColor = cardBorder) {
                val activityItems = listOf(
                    "Saved posts" to "Saved Posts",
                    "Liked posts" to "Liked Posts",
                    "Archive" to "Archive",
                    "Drafts" to "Drafts"
                )
                activityItems.forEachIndexed { index, [label, route] ->
                    if (index > 0) {
                        HorizontalDivider(thickness = 1.dp, color = rowDivider)
                    }
                    SettingsNavRow(
                        label = label,
                        textColor = fg,
                        onClick = { onOpenSubpage(route) }
                    )
                }
            }

            SettingsSectionHeader("ACCOUNT", fg)
            SettingsGroupCard(borderColor = cardBorder) {
                SettingsNavRow(
                    label = "Analytics",
                    textColor = fg,
                    onClick = { onOpenSubpage("Analytics") }
                )
            }

            Spacer(Modifier.height(24.dp))

            PBtn(text = "LOGOUT", modifier = Modifier.fillMaxWidth()) { onLogout() }
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String, textColor: Color) {
    Text(
        text = title,
        color = textColor.copy(alpha = 0.55f),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.72.sp,
        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsGroupCard(
    borderColor: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(15.dp))
            .padding(horizontal = 16.dp, vertical = 2.dp),
        content = content
    )
}

@Composable
private fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    textColor: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        PixitPillSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsNavRow(
    label: String,
    textColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = textColor.copy(alpha = 0.55f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun PixitPillSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val trackColor = if (checked) Pink else Color.Gray.copy(alpha = 0.4f)
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 18.dp else 0.dp,
        label = "switchThumb"
    )
    Box(
        modifier = Modifier
            .size(width = 46.dp, height = 28.dp)
            .clip(CircleShape)
            .background(trackColor)
            .clickable { onCheckedChange(!checked) }
            .padding(3.dp)
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}
