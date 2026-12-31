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

// ----------------- Profile Screen -----------------
// ----------------- Profile Screen -----------------
// ----------------- Legacy Profile Screen Adapter -----------------
@Composable
fun LegacyProfileScreenAdapter(
    username: String,
    name: String,
    bio: String,
    avatarSeed: Int,
    followers: Int,
    following: Int,
    friends: Int,
    userPosts: List<Post>,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onEditProfile: () -> Unit,
    onOpenConnections: () -> Unit,
    onPostClick: (Long) -> Unit
) {
    var state by remember(username, name, bio, followers, following, friends, userPosts) {
        mutableStateOf(
            ProfileUiState(
                username = username,
                name = name,
                handle = "@$username",
                bio = bio,
                followersCount = followers,
                followingCount = following,
                postsCount = userPosts.size,
                userPosts = userPosts
            )
        )
    }

    ProfileScreen(
        state = state,
        onStateChange = { newState ->
            state = newState
            if (newState.isEditSheetOpen) onEditProfile()
            if (newState.isSettingsSheetOpen) onOpenSettings()
        },
        onBack = onBack,
        onPostClick = { post -> onPostClick(post.id) }
    )
}

// ----------------- User Profile Screen -----------------
@Composable
fun UserProfileScreen(
    username: String,
    isFollowing: Boolean,
    userPosts: List<Post>,
    onBack: () -> Unit,
    onToggleFollow: () -> Unit,
    onMessageClick: () -> Unit,
    onPostClick: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(Pink)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
        }

        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    PixelArtView(
                        pixelArt = generateSprite(username.hashCode(), 8),
                        modifier = Modifier.size(54.dp)
                    )
                }
                Spacer(Modifier.width(16.dp))
                T(text = "@$username", fontSize = 16, fontWeight = FontWeight.Bold, color = Pink)
            }

            Spacer(Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onToggleFollow,
                    colors = ButtonDefaults.buttonColors(containerColor = if (isFollowing) Color.DarkGray else Pink),
                    modifier = Modifier.weight(1f),
                    shape = RectangleShape
                ) {
                    T(text = if (isFollowing) "FOLLOWING" else "FOLLOW", fontSize = 12, color = Color.White)
                }

                Button(
                    onClick = onMessageClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Pink),
                    modifier = Modifier.weight(1f),
                    shape = RectangleShape
                ) {
                    T(text = "MESSAGE", fontSize = 12, color = Color.White)
                }
            }

            Spacer(Modifier.height(16.dp))

            T(text = "Posts", fontSize = 14, fontWeight = FontWeight.Bold, color = Pink)
            Spacer(Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.heightIn(max = 400.dp)
            ) {
                items(userPosts, key = { it.id }) { post ->
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF222222))
                            .clickable { onPostClick(post.id) }
                    ) {
                        PixelArtView(pixelArt = post.pixelArt, modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }
    }
}

// ----------------- Edit Profile Screen -----------------
@Composable
fun EditProfileScreen(
    name: String,
    bio: String,
    onSave: (String, String) -> Unit,
    onBack: () -> Unit
) {
    var nameState by remember { mutableStateOf(name) }
    var bioState by remember { mutableStateOf(bio) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            T(text = "Edit Profile", fontSize = 16, fontWeight = FontWeight.Bold, color = Pink)
            Spacer(Modifier.weight(1f))
            PBtn(text = "SAVE") { onSave(nameState, bioState) }
        }

        Spacer(Modifier.height(24.dp))

        T(text = "Display Name", fontSize = 12)
        OutlinedTextField(
            value = nameState,
            onValueChange = { nameState = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(16.dp))

        T(text = "Bio", fontSize = 12)
        OutlinedTextField(
            value = bioState,
            onValueChange = { bioState = it },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3
        )
    }
}

// ----------------- Connections Screen -----------------
@Composable
fun ConnectionsScreen(
    friends: List<String>,
    followers: List<String>,
    following: List<String>,
    onBack: () -> Unit,
    onUserClick: (String) -> Unit,
    onRemoveFriend: (String) -> Unit,
    username: String = "me",
    initialTab: Int = 0,
    showFriendsTab: Boolean = true
) {
    val maxTab = if (showFriendsTab) 2 else 1
    var selectedTab by remember(initialTab, showFriendsTab) { mutableIntStateOf(initialTab.coerceIn(0, maxTab)) } // 0: Followers, 1: Following, 2: Friends
    val tabs = if (showFriendsTab) listOf("Followers", "Following", "Friends") else listOf("Followers", "Following")
    val list = when (selectedTab) {
        0 -> followers
        1 -> following
        else -> friends
    }
    val emptyLabel = when (selectedTab) {
        0 -> "No followers yet"
        1 -> "No following yet"
        else -> "No friends yet"
    }
    val bg = MaterialTheme.colorScheme.background
    val fg = MaterialTheme.colorScheme.onBackground
    val lineColor = if (bg == Color.Black) Color(0xFF1A1A1A) else Color(0xFFECECEC)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding()
    ) {
        // Header: back chevron + @username
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Back",
                    tint = fg,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = "@${username.ifBlank { "me" }}",
                color = fg,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // 3-tab bar with underline indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            tabs.forEachIndexed { i, label ->
                val isSelected = selectedTab == i
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedTab = i }
                        .padding(top = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) fg else fg.copy(alpha = 0.55f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                    Box(
                        modifier = Modifier
                            .width(72.dp)
                            .height(2.dp)
                            .background(if (isSelected) fg else Color.Transparent)
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = lineColor)

        if (list.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_ghost),
                    contentDescription = null,
                    modifier = Modifier.size(96.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = emptyLabel,
                    color = fg.copy(alpha = 0.4f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(list, key = { it }) { u ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onUserClick(u) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF262626)),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelArtView(
                                pixelArt = HappyPersonPixelArt,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "@$u",
                            color = fg,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        if (selectedTab == 2) {
                            OutlinedButton(
                                onClick = { onRemoveFriend(u) },
                                shape = CircleShape
                            ) {
                                Text(text = "REMOVE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------- Notifications Screen -----------------
@Composable
fun NotificationsScreen(
    requests: List<String> = emptyList(),
    onBack: () -> Unit,
    onUserClick: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            T(text = "Notifications", fontSize = 16, fontWeight = FontWeight.Bold, color = Pink)
        }

        Spacer(Modifier.height(16.dp))

        if (requests.isNotEmpty()) {
            T(text = "Friend Requests", fontSize = 14, fontWeight = FontWeight.Bold, color = Pink)
            Spacer(Modifier.height(8.dp))
            requests.forEach { req ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUserClick(req) }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    T(text = "@$req wants to connect", fontSize = 12)
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        T(text = "Activity", fontSize = 14, fontWeight = FontWeight.Bold, color = Pink)

        Spacer(Modifier.height(8.dp))

        SampleUsers.take(5).forEach { u ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onUserClick(u) }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Favorite, contentDescription = "Like", tint = Pink, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                T(text = "@$u liked your pixel art", fontSize = 12)
            }
        }
    }
}
