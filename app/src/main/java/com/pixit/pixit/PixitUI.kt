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

// Main App Composable
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PixitApp(onLogout: () -> Unit) {
    val context = LocalContext.current

    // Global State
    var isDarkMode by remember { mutableStateOf(true) }
    var currentTab by remember { mutableIntStateOf(0) } // 0: Home, 1: Explore, 2: Editor, 3: Chat, 4: Games
    var currentView by remember { mutableStateOf<String?>(null) } // null = tab view, "profile", "user:mochi", "settings", "chat:byte", etc.
    var isNavHiddenByScroll by remember { mutableStateOf(false) }
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -10f) {
                    isNavHiddenByScroll = true
                } else if (available.y > 10f) {
                    isNavHiddenByScroll = false
                }
                return Offset.Zero
            }
        }
    }
    LaunchedEffect(currentTab) {
        isNavHiddenByScroll = false
    }

    // Data lists
    var posts by remember { mutableStateOf(getSamplePosts()) }
    var myPosts by remember { mutableStateOf(listOf<Post>()) }
    val friends = remember { mutableStateListOf("mochi", "byte", "glitch") }
    val following = remember { mutableStateListOf("mochi", "byte", "nova") }
    val followers = remember { mutableStateListOf("zap", "sprout", "kirby8") }
    val sentRequests = remember { mutableStateListOf<String>() }
    val drafts = remember { mutableStateListOf<PixelDraft>() }
    val chats = remember {
        mutableStateMapOf(
            "mochi" to mutableStateListOf(
                ChatMessage(sender = "mochi", text = "hey! draw with me? 👾", timestamp = System.currentTimeMillis() - 120000)
            ),
            "byte" to mutableStateListOf(
                ChatMessage(sender = "byte", text = "loved your last pixel art! 🎨", timestamp = System.currentTimeMillis() - 360000)
            )
        )
    }

    var unreadCount by remember { mutableIntStateOf(2) }
    var snakeBest by remember { mutableIntStateOf(5) }
    var reflexBest by remember { mutableIntStateOf(680) }

    // User profile state
    var myName by remember { mutableStateOf("Pixel Artist") }
    var myBio by remember { mutableStateOf("pixels & coffee ☕ | 8-bit lover") }
    val myUsername = "me"
    val avatarSeed = 99
    var showCreateMenu by remember { mutableStateOf(false) }
    var showMessagesMenu by remember { mutableStateOf(false) }
    var showCreateEditor by remember { mutableStateOf(false) }
    var createEditorKind by remember { mutableStateOf("Post") }
    var coDrawTargetUser by remember { mutableStateOf<String?>(null) }
    val savedPfps = remember { mutableStateListOf<PixelArt>() }
    val savedBanners = remember { mutableStateListOf<PixelArt>() }
    var selectedPfp by remember { mutableStateOf(HappyPersonPixelArt) }
    var selectedBanner by remember { mutableStateOf<PixelArt?>(null) }

    val allPosts = (myPosts + posts).sortedByDescending { it.timestamp }

    PixitTheme(darkTheme = isDarkMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Scaffold(
                topBar = {
                    if (currentView == null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black)
                                .statusBarsPadding()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                // Left: circular PFP with double ring
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .size(38.dp)
                                        .border(1.dp, Color(0xFF444444), CircleShape)
                                        .padding(2.dp)
                                        .border(1.5.dp, Color.White, CircleShape)
                                        .clip(CircleShape)
                                        .clickable { currentView = "profile" },
                                    contentAlignment = Alignment.Center
                                ) {
                                    PixelArtView(
                                        pixelArt = selectedPfp,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                                    )
                                }

                                // Center: pixit logo (or messages wordmark on tab 3)
                                Image(
                                    painter = painterResource(
                                        if (currentTab == 3) R.drawable.ic_messages_header
                                        else R.drawable.ic_pixit_logo
                                    ),
                                    contentDescription = if (currentTab == 3) "messages" else "Pixit",
                                    modifier = Modifier.height(if (currentTab == 3) 24.dp else 26.dp),
                                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.White)
                                )

                                // Right: bell icon (.bn) with top pivot ring animation & halo dot
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .size(30.dp)
                                        .clickable {
                                            if (currentTab == 3) {
                                                showMessagesMenu = true
                                            } else {
                                                unreadCount = 0
                                                currentView = "notifications"
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (currentTab == 3) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_nav_list),
                                            contentDescription = "Options",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        DropdownMenu(
                                            expanded = showMessagesMenu,
                                            onDismissRequest = { showMessagesMenu = false },
                                            modifier = Modifier
                                                .width(200.dp)
                                                .background(if (isDarkMode) Color(0xFF0A0A0A) else Color.White)
                                                .border(
                                                    1.dp,
                                                    Color.Gray.copy(alpha = 0.28f),
                                                    RoundedCornerShape(18.dp)
                                                ),
                                            shape = RoundedCornerShape(18.dp)
                                        ) {
                                            val dmUnread = friends.count { u ->
                                                chats[u]?.lastOrNull()?.let { it.sender != "me" } == true
                                            }
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = "All",
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isDarkMode) Color.White else Color.Black
                                                    )
                                                },
                                                onClick = { showMessagesMenu = false }
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "Unread",
                                                            fontSize = 15.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            color = if (isDarkMode) Color.White else Color.Black
                                                        )
                                                        Text(
                                                            text = "$dmUnread",
                                                            fontSize = 14.sp,
                                                            color = Color.Gray
                                                        )
                                                    }
                                                },
                                                onClick = { showMessagesMenu = false }
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "Requests",
                                                            fontSize = 15.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            color = if (isDarkMode) Color.White else Color.Black
                                                        )
                                                        Text(
                                                            text = "${sentRequests.size}",
                                                            fontSize = 14.sp,
                                                            color = Color.Gray
                                                        )
                                                    }
                                                },
                                                onClick = {
                                                    showMessagesMenu = false
                                                    currentView = "notifications"
                                                }
                                            )
                                            HorizontalDivider(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                                thickness = 1.dp,
                                                color = Color.Gray.copy(alpha = 0.2f)
                                            )
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = "Mark all as read",
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = if (isDarkMode) Color.White else Color.Black
                                                    )
                                                },
                                                onClick = {
                                                    showMessagesMenu = false
                                                    unreadCount = 0
                                                    Toast.makeText(context, "All marked as read", Toast.LENGTH_SHORT).show()
                                                }
                                            )
                                        }
                                    } else if (unreadCount > 0) {
                                        val bellTransition = rememberInfiniteTransition(label = "bellRing")
                                        val bellRotation by bellTransition.animateFloat(
                                            initialValue = 0f,
                                            targetValue = 0f,
                                            animationSpec = infiniteRepeatable(
                                                animation = keyframes {
                                                    durationMillis = 2600
                                                    0f at 0
                                                    18f at 160 using FastOutSlowInEasing
                                                    (-16f) at 320 using FastOutSlowInEasing
                                                    13f at 480 using FastOutSlowInEasing
                                                    (-10f) at 640 using FastOutSlowInEasing
                                                    6f at 800 using FastOutSlowInEasing
                                                    (-3f) at 960 using FastOutSlowInEasing
                                                    0f at 1092
                                                    0f at 2600
                                                },
                                                repeatMode = RepeatMode.Restart
                                            ),
                                            label = "bellAngle"
                                        )
                                        Icon(
                                            painter = painterResource(R.drawable.ic_bell),
                                            contentDescription = "Notifications",
                                            tint = Color(0xFFFFC53D),
                                            modifier = Modifier
                                                .size(28.dp)
                                                .graphicsLayer {
                                                    rotationZ = bellRotation
                                                    transformOrigin = TransformOrigin(0.5f, 0.08f)
                                                }
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 1.dp, y = (-1).dp)
                                                .size(11.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black)
                                                .padding(2.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFFF3B30))
                                        )
                                    } else {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_bell),
                                            contentDescription = "Notifications",
                                            tint = Color.White,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = Color(0xFF141414), thickness = 0.75.dp)
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = innerPadding.calculateTopPadding())
                        .nestedScroll(nestedScrollConnection)
                ) {
                    when (val view = currentView) {
                        "profile" -> {
                            var profileState by remember(myName, myBio, isDarkMode, selectedPfp, selectedBanner, savedPfps.size, savedBanners.size) {
                                mutableStateOf(
                                    ProfileUiState(
                                        username = myUsername,
                                        name = myName,
                                        handle = "@$myUsername",
                                        bio = myBio,
                                        followersCount = followers.size,
                                        followingCount = following.size,
                                        postsCount = allPosts.count { it.author == "me" },
                                        userPosts = allPosts.filter { it.author == "me" },
                                        avatarPixelArt = selectedPfp,
                                        bannerPixelArt = selectedBanner,
                                        savedPfps = savedPfps.toList(),
                                        savedBanners = savedBanners.toList(),
                                        isDarkMode = isDarkMode,
                                        isOwnProfile = true,
                                        floatingNavVisible = !isNavHiddenByScroll
                                    )
                                )
                            }
                            ProfileScreen(
                                state = profileState,
                                onStateChange = { newState ->
                                    profileState = newState
                                    if (newState.name != myName) myName = newState.name
                                    if (newState.bio != myBio) myBio = newState.bio
                                    if (newState.isDarkMode != isDarkMode) isDarkMode = newState.isDarkMode
                                    if (newState.avatarPixelArt != selectedPfp) selectedPfp = newState.avatarPixelArt
                                    if (newState.bannerPixelArt != selectedBanner) selectedBanner = newState.bannerPixelArt
                                },
                                onBack = { currentView = null },
                                onPostClick = { post -> currentView = "feed:${post.id}" },
                                onOpenSettings = { currentView = "settings" },
                                onCreatePfp = {
                                    createEditorKind = "Pfp"
                                    showCreateEditor = true
                                },
                                onCreateBanner = {
                                    createEditorKind = "Banner"
                                    showCreateEditor = true
                                },
                                onLogout = onLogout
                            )
                        }
                        "settings" -> SettingsScreen(
                            isDarkMode = isDarkMode,
                            onToggleDarkMode = { isDarkMode = it },
                            onBack = { currentView = "profile" },
                            onOpenSubpage = { sub -> currentView = "subpage:$sub" },
                            onLogout = onLogout
                        )
                        "editprofile" -> EditProfileScreen(
                            name = myName,
                            bio = myBio,
                            onSave = { newName, newBio ->
                                myName = newName
                                myBio = newBio
                                currentView = "profile"
                                Toast.makeText(context, "Profile updated!", Toast.LENGTH_SHORT).show()
                            },
                            onBack = { currentView = "profile" }
                        )
                        "connections" -> ConnectionsScreen(
                            friends = friends,
                            followers = followers,
                            following = following,
                            onBack = { currentView = "profile" },
                            onUserClick = { u -> currentView = "user:$u" },
                            onRemoveFriend = { u -> friends.remove(u) }
                        )
                        "notifications" -> NotificationsScreen(
                            requests = sentRequests,
                            onBack = { currentView = null },
                            onUserClick = { u -> currentView = "user:$u" }
                        )
                        else -> {
                            if (view != null && view.startsWith("user:")) {
                                val targetUser = view.removePrefix("user:")
                                val targetPosts = allPosts.filter { it.author == targetUser }
                                var otherProfileState by remember(targetUser, isDarkMode, following.contains(targetUser)) {
                                    mutableStateOf(
                                        ProfileUiState(
                                            isOwnProfile = false,
                                            name = targetUser,
                                            handle = "@${targetUser.lowercase().replace(" ", "")}",
                                            bio = "Pixel artist on Pixit ✨",
                                            postsCount = targetPosts.size,
                                            followersCount = 128 + targetPosts.size * 7,
                                            followingCount = 64,
                                            friendsCount = 12,
                                            isDarkMode = isDarkMode,
                                            isFollowing = following.contains(targetUser),
                                            userPosts = targetPosts
                                        )
                                    )
                                }
                                ProfileScreen(
                                    state = otherProfileState,
                                    onStateChange = { newState ->
                                        if (newState.isFollowing != otherProfileState.isFollowing) {
                                            if (newState.isFollowing) following.add(targetUser)
                                            else following.remove(targetUser)
                                        }
                                        if (newState.toastMessage == "Opening chat...") {
                                            currentView = "chat:$targetUser"
                                        } else {
                                            otherProfileState = newState
                                        }
                                    },
                                    onBack = { currentView = null },
                                    onPostClick = { post -> currentView = "feed:${post.id}" }
                                )
                            } else if (view != null && view.startsWith("chat:")) {
                                val targetUser = view.removePrefix("chat:")
                                val targetChatMessages = chats[targetUser] ?: remember { mutableStateListOf() }
                                ChatRoomScreen(
                                    targetUser = targetUser,
                                    messages = targetChatMessages,
                                    onBack = { currentView = null },
                                    onSendMessage = { msg ->
                                        val list = chats.getOrPut(targetUser) { mutableStateListOf() }
                                        list.add(msg)
                                    },
                                    onCoDrawClick = {
                                        coDrawTargetUser = targetUser
                                        createEditorKind = "Co-draw"
                                        showCreateEditor = true
                                    }
                                )
                            } else if (view != null && view.startsWith("feed:")) {
                                val targetPostId = view.removePrefix("feed:").toLongOrNull()
                                SingleFeedScreen(
                                    posts = allPosts,
                                    targetPostId = targetPostId,
                                    onBack = { currentView = null },
                                    onUserClick = { u -> currentView = "user:$u" }
                                )
                            } else if (view != null && view.startsWith("game:")) {
                                val gameKind = view.removePrefix("game:")
                                if (gameKind == "snake") {
                                    SnakeGameScreen(
                                        bestScore = snakeBest,
                                        onNewBest = { snakeBest = it },
                                        onBack = { currentView = null }
                                    )
                                } else if (gameKind == "reflex") {
                                    ReflexGameScreen(
                                        bestScore = reflexBest,
                                        onNewBest = { reflexBest = it },
                                        onBack = { currentView = null }
                                    )
                                }
                            } else if (view != null && view.startsWith("subpage:")) {
                                val subName = view.removePrefix("subpage:")
                                SubPageScreen(
                                    title = subName,
                                    drafts = drafts,
                                    allPosts = allPosts,
                                    onBack = { currentView = "settings" },
                                    onDeleteDraft = { drafts.remove(it) }
                                )
                            } else {
                                // Default tab screens
                                when (currentTab) {
                                    0 -> HomeFeedScreen(
                                        posts = allPosts,
                                        onUserClick = { u -> if (u == "me") currentView = "profile" else currentView = "user:$u" },
                                        onToggleLike = { post ->
                                            post.isLiked = !post.isLiked
                                            post.likes += if (post.isLiked) 1 else -1
                                            posts = posts.toList()
                                        },
                                        onToggleRepost = { post ->
                                            post.isReposted = !post.isReposted
                                            post.reposts += if (post.isReposted) 1 else -1
                                            posts = posts.toList()
                                        },
                                        onToggleSave = { post ->
                                            post.isSaved = !post.isSaved
                                            post.saves += if (post.isSaved) 1 else -1
                                            posts = posts.toList()
                                        }
                                    )
                                    1 -> ExploreScreen(
                                        posts = allPosts,
                                        onPostClick = { postId -> currentView = "feed:$postId" }
                                    )
                                    3 -> ChatListScreen(
                                        friends = friends,
                                        chats = chats,
                                        onOpenChat = { u -> currentView = "chat:$u" }
                                    )
                                    4 -> GamesScreen(
                                        snakeBest = snakeBest,
                                        reflexBest = reflexBest,
                                        onOpenGame = { game -> currentView = "game:$game" }
                                    )
                                }
                            }
                        }
                    }

                    // Floating translucent bottom nav pill matching pixit.html (with 420ms hide/reveal)
                    val navVisible = currentView == null && !showCreateEditor && !isNavHiddenByScroll
                    val navAlpha by animateFloatAsState(
                        targetValue = if (navVisible) 1f else 0f,
                        animationSpec = tween(420),
                        label = "navAlpha"
                    )
                    val navOffsetY by animateFloatAsState(
                        targetValue = if (navVisible) 0f else 220f,
                        animationSpec = tween(420),
                        label = "navOffsetY"
                    )
                    val createRotation by animateFloatAsState(
                        targetValue = if (showCreateEditor) 45f else 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "createRotation"
                    )
                    val createTint by animateColorAsState(
                        targetValue = if (showCreateEditor) Color(0xFF8FAE8B) else Color.White.copy(alpha = 0.65f),
                        animationSpec = tween(500),
                        label = "createTint"
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(bottom = 26.dp)
                            .graphicsLayer {
                                alpha = navAlpha
                                translationY = navOffsetY
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .height(46.dp)
                                .clip(RoundedCornerShape(26.dp))
                                .background(Color(0xB8141414))
                                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(26.dp))
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 44.dp, height = 46.dp)
                                    .clickable(enabled = navVisible) { currentTab = 0 },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_nav_home),
                                    contentDescription = "Home",
                                    tint = if (currentTab == 0) Color.White else Color.White.copy(alpha = 0.65f),
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(width = 44.dp, height = 46.dp)
                                    .clickable(enabled = navVisible) { currentTab = 1 },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_nav_search),
                                    contentDescription = "Explore",
                                    tint = if (currentTab == 1) Color.White else Color.White.copy(alpha = 0.65f),
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(width = 44.dp, height = 46.dp)
                                    .clickable(enabled = navVisible) {
                                        showCreateMenu = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_post),
                                    contentDescription = "Create",
                                    tint = createTint,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .graphicsLayer { rotationZ = createRotation }
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(width = 44.dp, height = 46.dp)
                                    .clickable(enabled = navVisible) { currentTab = 3 },
                                contentAlignment = Alignment.Center
                            ) {
                                Box {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_nav_chat),
                                        contentDescription = "Chat",
                                        tint = if (currentTab == 3) Color.White else Color.White.copy(alpha = 0.65f),
                                        modifier = Modifier.size(26.dp)
                                    )
                                    if (unreadCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(Pink)
                                        )
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(width = 44.dp, height = 46.dp)
                                    .clickable(enabled = navVisible) { currentTab = 4 },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_nav_games),
                                    contentDescription = "Arcade",
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Create Options Bottom Sheet
            if (showCreateMenu) {
                CreateOptionsSheet(
                    isDarkMode = isDarkMode,
                    onDismiss = { showCreateMenu = false },
                    onSelect = { kind ->
                        showCreateMenu = false
                        createEditorKind = kind
                        showCreateEditor = true
                    }
                )
            }

            // Create Sheet Dialog / Editor
            if (showCreateEditor) {
                PixelEditorDialog(
                    kind = createEditorKind,
                    onDismiss = { showCreateEditor = false },
                    onComplete = { art, caption, isEph, category ->
                        showCreateEditor = false
                        when {
                            createEditorKind == "Co-draw" && coDrawTargetUser != null -> {
                                val list = chats.getOrPut(coDrawTargetUser!!) { mutableStateListOf() }
                                list.add(ChatMessage(sender = "me", pixelArt = art))
                                Toast.makeText(context, "Co-draw sent!", Toast.LENGTH_SHORT).show()
                            }
                            createEditorKind == "Sticker" -> {
                                Toast.makeText(context, "Sticker saved!", Toast.LENGTH_SHORT).show()
                            }
                            createEditorKind == "Pfp" -> {
                                savedPfps.add(art)
                                Toast.makeText(context, "PFP saved! Pick it in Edit Profile.", Toast.LENGTH_SHORT).show()
                            }
                            createEditorKind == "Banner" -> {
                                savedBanners.add(art)
                                Toast.makeText(context, "Banner saved! Pick it in Edit Profile.", Toast.LENGTH_SHORT).show()
                            }
                            else -> {
                            val newPost = Post(
                                id = System.currentTimeMillis(),
                                author = "me",
                                pixelArt = art,
                                caption = caption.ifBlank { "new pixel creation" },
                                likes = 0,
                                isEphemeral = isEph,
                                category = category,
                                timestamp = System.currentTimeMillis()
                            )
                            myPosts = listOf(newPost) + myPosts
                            Toast.makeText(context, "Posted to Pixit!", Toast.LENGTH_SHORT).show()
                            currentTab = 0
                            currentView = null
                            }
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateOptionsSheet(
    isDarkMode: Boolean,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val sheetBg = if (isDarkMode) Color(0xFF0E0E0E) else Color.White
    val fg = if (isDarkMode) Color.White else Color.Black
    val rowDivider = Color.Gray.copy(alpha = 0.2f)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            CreateOptionRow(
                icon = Icons.Default.Add,
                label = "Create post",
                textColor = fg,
                onClick = { onSelect("Post") }
            )
            HorizontalDivider(thickness = 1.dp, color = rowDivider)
            CreateOptionRow(
                icon = Icons.Default.Face,
                label = "Create sticker",
                textColor = fg,
                onClick = { onSelect("Sticker") }
            )
            HorizontalDivider(thickness = 1.dp, color = rowDivider)
            CreateOptionRow(
                icon = Icons.Default.Person,
                label = "Create pfp",
                textColor = fg,
                onClick = { onSelect("Pfp") }
            )
            HorizontalDivider(thickness = 1.dp, color = rowDivider)
            CreateOptionRow(
                icon = Icons.Default.Edit,
                label = "Create banner",
                textColor = fg,
                onClick = { onSelect("Banner") }
            )

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color.Gray.copy(alpha = 0.4f), CircleShape)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Cancel",
                    color = fg,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun CreateOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    textColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = label,
            color = textColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ----------------- Home Feed Screen -----------------
@Composable
fun HomeFeedScreen(
    posts: List<Post>,
    onUserClick: (String) -> Unit,
    onToggleLike: (Post) -> Unit,
    onToggleRepost: (Post) -> Unit,
    onToggleSave: (Post) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        items(posts, key = { it.id }) { post ->
            PostCard(
                post = post,
                onUserClick = { onUserClick(post.author) },
                onLike = { onToggleLike(post) },
                onRepost = { onToggleRepost(post) },
                onSave = { onToggleSave(post) }
            )
        }
    }
}

@Composable
fun PostCard(
    post: Post,
    onUserClick: () -> Unit,
    onLike: () -> Unit,
    onRepost: () -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF262626))
                    .clickable { onUserClick() },
                contentAlignment = Alignment.Center
            ) {
                PixelArtView(
                    pixelArt = HappyPersonPixelArt,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            T(
                text = post.author,
                fontSize = 14,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.clickable { onUserClick() }
            )
            Spacer(Modifier.weight(1f))
            if (post.isEphemeral) {
                T(text = "⏳ 24h", fontSize = 11, fontWeight = FontWeight.Bold, color = Pink)
                Spacer(Modifier.width(8.dp))
            }
            Box(
                modifier = Modifier
                    .height(28.dp)
                    .border(1.5.dp, Color(0xFF555555), RoundedCornerShape(6.dp))
                    .clickable { onUserClick() }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                T(
                    text = "FOLLOW",
                    fontSize = 11,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(Modifier.width(10.dp))
            T(
                text = "•••",
                fontSize = 14,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        // Pixel Art canvas view
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            PixelArtView(
                pixelArt = post.pixelArt,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Actions row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onLike) {
                    Icon(
                        painter = painterResource(if (post.isLiked) R.drawable.ic_like_active else R.drawable.ic_like),
                        contentDescription = "Like",
                        tint = if (post.isLiked) Color.Unspecified else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(26.dp)
                    )
                }
                T(text = "${post.likes}", fontSize = 13, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.width(6.dp))

            IconButton(onClick = { }) {
                Icon(
                    painter = painterResource(R.drawable.ic_comment),
                    contentDescription = "Comment",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(26.dp)
                )
            }

            IconButton(onClick = onRepost) {
                Icon(
                    painter = painterResource(R.drawable.ic_repost),
                    contentDescription = "Repost",
                    tint = if (post.isReposted) Color(0xFF2FA36B) else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(26.dp)
                )
            }

            IconButton(onClick = { }) {
                Icon(
                    painter = painterResource(R.drawable.ic_share),
                    contentDescription = "Share",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(Modifier.weight(1f))

            IconButton(onClick = onSave) {
                Icon(
                    painter = painterResource(R.drawable.ic_share),
                    contentDescription = "Save",
                    tint = if (post.isSaved) Color(0xFF93C572) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        if (post.caption.isNotBlank()) {
            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)) {
                T(text = "${post.author} ", fontSize = 13, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.clickable { onUserClick() })
                T(text = post.caption, fontSize = 13, fontWeight = FontWeight.Normal, color = Color.White)
            }
        }
        T(
            text = "7 MINUTES AGO",
            fontSize = 11,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF777777),
            modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 14.dp)
        )
    }
}

// ----------------- Explore Screen -----------------
@Composable
fun ExploreScreen(
    posts: List<Post>,
    onPostClick: (Long) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredPosts = posts.filter {
        it.author.contains(searchQuery, ignoreCase = true) || it.caption.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { T(text = "Search pixel art & creators...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(Modifier.height(12.dp))

        // Grid of posts
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredPosts, key = { it.id }) { post ->
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF222222))
                        .clickable { onPostClick(post.id) }
                ) {
                    PixelArtView(
                        pixelArt = post.pixelArt,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

// ----------------- Chat List Screen -----------------
@Composable
fun ChatListScreen(
    friends: List<String>,
    chats: Map<String, List<ChatMessage>>,
    onOpenChat: (String) -> Unit,
    avatarPixelArt: PixelArt = HappyPersonPixelArt,
    onProfileClick: () -> Unit = {}
) {
    val fg = MaterialTheme.colorScheme.onBackground
    val bg = MaterialTheme.colorScheme.background
    val lineColor = if (bg == Color.Black) Color(0xFF1A1A1A) else Color(0xFFECECEC)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(friends, key = { it }) { user ->
                val userMsgs = chats[user]
                val hasUnread = userMsgs?.lastOrNull()?.let { it.sender != "me" } == true

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenChat(user) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF262626)),
                        contentAlignment = Alignment.Center
                    ) {
                        PixelArtView(
                            pixelArt = HappyPersonPixelArt,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(Modifier.width(16.dp))

                    Text(
                        text = user,
                        color = fg,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )

                    if (hasUnread) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Pink)
                        )
                    }
                }
            }
        }
    }
}

// ----------------- Chat Room Screen -----------------
@Composable
fun ChatRoomScreen(
    targetUser: String,
    messages: List<ChatMessage>,
    onBack: () -> Unit,
    onSendMessage: (ChatMessage) -> Unit,
    onCoDrawClick: () -> Unit
) {
    var textInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        // Chat Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(Modifier.width(8.dp))
            T(text = "@$targetUser", fontSize = 16, fontWeight = FontWeight.Bold, color = Pink)
            Spacer(Modifier.weight(1f))
            PBtn(text = "CO-DRAW") { onCoDrawClick() }
        }

        HorizontalDivider(color = Color.DarkGray.copy(alpha = 0.3f))

        // Messages list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { msg ->
                val isMe = msg.sender == "me"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (isMe) Pink else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.widthIn(max = 260.dp)
                    ) {
                        Column(Modifier.padding(10.dp)) {
                            if (msg.pixelArt != null) {
                                PixelArtView(
                                    pixelArt = msg.pixelArt,
                                    modifier = Modifier
                                        .size(120.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            }
                            if (!msg.text.isNullOrEmpty()) {
                                T(text = msg.text, fontSize = 13, fontWeight = FontWeight.Medium, color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        }

        // Input bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                modifier = Modifier.weight(1f),
                placeholder = { T(text = "Message...") },
                singleLine = true,
                shape = RoundedCornerShape(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            PBtn(text = "SEND") {
                if (textInput.isNotBlank()) {
                    onSendMessage(ChatMessage(sender = "me", text = textInput))
                    textInput = ""
                }
            }
        }
    }
}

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
    onRemoveFriend: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Followers, 1: Following, 2: Friends
    val list = when (selectedTab) {
        0 -> followers
        1 -> following
        else -> friends
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            T(text = "Connections", fontSize = 16, fontWeight = FontWeight.Bold, color = Pink)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("Followers", "Following", "Friends").forEachIndexed { i, label ->
                TextButton(onClick = { selectedTab = i }) {
                    T(text = label, fontSize = 14, color = if (selectedTab == i) Pink else Color.Gray)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(list, key = { it }) { u ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUserClick(u) }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Pink),
                        contentAlignment = Alignment.Center
                    ) {
                        PixelArtView(pixelArt = generateSprite(u.hashCode(), 8), modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    T(text = "@$u", fontSize = 14, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    if (selectedTab == 2) {
                        OutlinedButton(onClick = { onRemoveFriend(u) }) { T(text = "REMOVE", fontSize = 10) }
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

// ----------------- Single Feed View Screen -----------------
@Composable
fun SingleFeedScreen(
    posts: List<Post>,
    targetPostId: Long?,
    onBack: () -> Unit,
    onUserClick: (String) -> Unit
) {
    val post = posts.find { it.id == targetPostId } ?: posts.firstOrNull()

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            T(text = "Post View", fontSize = 16, fontWeight = FontWeight.Bold, color = Pink)
        }

        if (post != null) {
            PostCard(
                post = post,
                onUserClick = { onUserClick(post.author) },
                onLike = { post.isLiked = !post.isLiked },
                onRepost = { post.isReposted = !post.isReposted },
                onSave = { post.isSaved = !post.isSaved }
            )
        }
    }
}

// ----------------- Subpage Screen -----------------
@Composable
fun SubPageScreen(
    title: String,
    drafts: List<PixelDraft> = emptyList(),
    allPosts: List<Post>,
    onBack: () -> Unit,
    onDeleteDraft: (PixelDraft) -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            T(text = title, fontSize = 16, fontWeight = FontWeight.Bold, color = Pink)
        }

        Spacer(Modifier.height(16.dp))

        when (title) {
            "Saved Posts" -> {
                val saved = allPosts.filter { it.isSaved }
                if (saved.isEmpty()) T(text = "No saved posts yet", fontSize = 12, color = Color.Gray)
                else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(saved, key = { it.id }) { post ->
                            PostCard(post = post, onUserClick = {}, onLike = {}, onRepost = {}, onSave = {})
                        }
                    }
                }
            }
            "Liked Posts" -> {
                val liked = allPosts.filter { it.isLiked }
                if (liked.isEmpty()) T(text = "No liked posts yet", fontSize = 12, color = Color.Gray)
                else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(liked, key = { it.id }) { post ->
                            PostCard(post = post, onUserClick = {}, onLike = {}, onRepost = {}, onSave = {})
                        }
                    }
                }
            }
            "Drafts" -> {
                if (drafts.isEmpty()) T(text = "No drafts saved yet", fontSize = 12, color = Color.Gray)
                else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(drafts, key = { it.id }) { draft ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PixelArtView(pixelArt = draft.pixelArt, modifier = Modifier.size(48.dp))
                                Spacer(Modifier.width(12.dp))
                                T(text = "${draft.kind} Draft", fontSize = 14, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.weight(1f))
                                IconButton(onClick = { onDeleteDraft(draft) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                T(text = "No content available", fontSize = 12, color = Color.Gray)
            }
        }
    }
}
