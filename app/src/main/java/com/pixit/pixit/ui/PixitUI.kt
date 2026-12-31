package com.pixit.pixit

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import kotlinx.coroutines.launch
import kotlin.random.Random

// Main App Composable
@Composable
fun PixitApp(onLogout: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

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
    var posts by remember { mutableStateOf(emptyList<Post>()) }
    var myPosts by remember { mutableStateOf(emptyList<Post>()) }
    val friends = remember { mutableStateListOf<String>() }
    val following = remember { mutableStateListOf<String>() }
    val followers = remember { mutableStateListOf<String>() }
    val sentRequests = remember { mutableStateListOf<String>() }
    val drafts = remember { mutableStateListOf<PixelDraft>() }
    val chats = remember { mutableStateMapOf<String, androidx.compose.runtime.snapshots.SnapshotStateList<ChatMessage>>() }

    var unreadCount by remember { mutableIntStateOf(0) }
    var snakeBest by remember { mutableIntStateOf(0) }
    var reflexBest by remember { mutableIntStateOf(0) }

    // User profile state
    var myName by remember { mutableStateOf("") }
    var myBio by remember { mutableStateOf("") }
    var myUsername by remember { mutableStateOf("") }
    var connectionsTab by remember { mutableIntStateOf(0) }
    var connectionsUser by remember { mutableStateOf<String?>(null) }
    var showCreateMenu by remember { mutableStateOf(false) }
    var showMessagesMenu by remember { mutableStateOf(false) }
    var showCreateEditor by remember { mutableStateOf(false) }
    var createEditorKind by remember { mutableStateOf("Post") }
    var coDrawTargetUser by remember { mutableStateOf<String?>(null) }
    val savedPfps = remember { mutableStateListOf<PixelArt>() }
    val savedBanners = remember { mutableStateListOf<PixelArt>() }
    val stickerRepo = remember { StickerRepository() }
    val myStickers = remember { mutableStateListOf<StickerRecord>() }
    val trophyRepo = remember { TrophyRepository() }
    val myTrophies = remember { mutableStateListOf<TrophyRecord>() }
    var isLoadingMyTrophies by remember { mutableStateOf(false) }
    var selectedPfp by remember { mutableStateOf(HappyPersonPixelArt) }
    var selectedBanner by remember { mutableStateOf<PixelArt?>(null) }

    val allPosts = remember(myPosts, posts) {
        (myPosts + posts).shuffled()
    }

    LaunchedEffect(Unit) {
        ProfileRepository.fetchMyProfile()?.let { remote ->
            if (remote.username.isNotBlank()) myUsername = remote.username
            if (remote.name.isNotBlank()) myName = remote.name
            myBio = remote.bio
            remote.avatarArt?.let { selectedPfp = it }
            remote.bannerArt?.let { selectedBanner = it }
        }
        posts = PostRepository.fetchFeed()
        val conns = SocialRepository.fetchMyConnections()
        followers.clear(); followers.addAll(conns.followers)
        following.clear(); following.addAll(conns.following)
        friends.clear(); friends.addAll(conns.friends)
        val pending = SocialRepository.fetchSentRequests()
        sentRequests.clear(); sentRequests.addAll(pending)
        val remotePfps = SavedArtRepository.fetchSavedArt("pfp")
        savedPfps.clear(); savedPfps.addAll(remotePfps)
        val remoteBanners = SavedArtRepository.fetchSavedArt("banner")
        savedBanners.clear(); savedBanners.addAll(remoteBanners)
        stickerRepo.fetchMyCollection().onSuccess { list ->
            myStickers.clear(); myStickers.addAll(list)
        }
        isLoadingMyTrophies = true
        trophyRepo.fetchMyTrophies().onSuccess { list ->
            myTrophies.clear(); myTrophies.addAll(list)
        }
        isLoadingMyTrophies = false
    }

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
                            var profileState by remember(myName, myUsername, myBio, isDarkMode, selectedPfp, selectedBanner, savedPfps.size, savedBanners.size) {
                                mutableStateOf(
                                    ProfileUiState(
                                        username = myUsername,
                                        name = myName,
                                        handle = "@$myUsername",
                                        bio = myBio,
                                        followersCount = followers.size,
                                        followingCount = following.size,
                                        friendsCount = friends.size,
                                        postsCount = allPosts.count { it.author == "me" },
                                        userPosts = allPosts.filter { it.author == "me" },
                                        avatarPixelArt = selectedPfp,
                                        bannerPixelArt = selectedBanner,
                                        savedPfps = savedPfps.toList(),
                                        savedBanners = savedBanners.toList(),
                                        shownStickers = myStickers.filter { it.isShown },
                                        savedStickerIds = myStickers.map { it.id }.toSet(),
                                        trophyRecords = myTrophies.toList(),
                                        isTrophiesLoading = isLoadingMyTrophies,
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
                                    val changed = newState.name != myName ||
                                        newState.username != myUsername ||
                                        newState.bio != myBio ||
                                        newState.avatarPixelArt != selectedPfp ||
                                        newState.bannerPixelArt != selectedBanner
                                    if (newState.name != myName) myName = newState.name
                                    if (newState.username != myUsername) myUsername = newState.username
                                    if (newState.bio != myBio) myBio = newState.bio
                                    if (newState.isDarkMode != isDarkMode) isDarkMode = newState.isDarkMode
                                    if (newState.avatarPixelArt != selectedPfp) selectedPfp = newState.avatarPixelArt
                                    if (newState.bannerPixelArt != selectedBanner) selectedBanner = newState.bannerPixelArt
                                    if (changed) {
                                        scope.launch {
                                            ProfileRepository.updateMyProfile(
                                                username = myUsername,
                                                name = myName,
                                                bio = myBio,
                                                avatarArt = selectedPfp,
                                                bannerArt = selectedBanner
                                            ).onFailure { err ->
                                                Toast.makeText(context, "Save failed: ${err.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                },
                                onBack = { currentView = null },
                                onPostClick = { post -> currentView = "feed:${post.id}" },
                                onOpenSettings = { currentView = "settings" },
                                onOpenConnections = { tab ->
                                    connectionsUser = null
                                    connectionsTab = tab
                                    currentView = "connections"
                                },
                                onCreatePfp = {
                                    createEditorKind = "Pfp"
                                    showCreateEditor = true
                                },
                                onCreateBanner = {
                                    createEditorKind = "Banner"
                                    showCreateEditor = true
                                },
                                onToggleTrophyShown = { trophyId, shown ->
                                    scope.launch {
                                        trophyRepo.setShown(trophyId, shown)
                                            .onSuccess {
                                                val idx = myTrophies.indexOfFirst { it.id == trophyId }
                                                if (idx >= 0) {
                                                    myTrophies[idx] = myTrophies[idx].copy(isShown = shown)
                                                }
                                            }
                                            .onFailure { err ->
                                                Toast.makeText(context, err.message ?: "Could not update trophy", Toast.LENGTH_SHORT).show()
                                            }
                                    }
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
                        "connections" -> {
                            val viewingOther = connectionsUser != null && connectionsUser != myUsername
                            var otherConns by remember(connectionsUser) { mutableStateOf(UserConnections()) }
                            if (viewingOther) {
                                LaunchedEffect(connectionsUser) {
                                    otherConns = SocialRepository.fetchConnectionsForUsername(connectionsUser!!)
                                }
                            }
                            ConnectionsScreen(
                                friends = if (viewingOther) emptyList() else friends,
                                followers = if (viewingOther) otherConns.followers else followers,
                                following = if (viewingOther) otherConns.following else following,
                                onBack = { currentView = if (viewingOther) "user:${connectionsUser}" else "profile" },
                                onUserClick = { u -> currentView = if (u == myUsername) "profile" else "user:$u" },
                                onRemoveFriend = { u ->
                                    if (!viewingOther) {
                                        friends.remove(u)
                                        scope.launch { SocialRepository.removeFriend(u) }
                                    }
                                },
                                username = connectionsUser ?: myUsername,
                                initialTab = if (viewingOther && connectionsTab == 2) 0 else connectionsTab,
                                showFriendsTab = !viewingOther
                            )
                        }
                        "notifications" -> NotificationsScreen(
                            requests = sentRequests,
                            onBack = { currentView = null },
                            onUserClick = { u -> currentView = "user:$u" }
                        )
                        else -> {
                            if (view != null && view.startsWith("user:")) {
                                val targetUser = view.removePrefix("user:")
                                val targetPosts = allPosts.filter { it.author == targetUser }
                                var targetProfile by remember(targetUser) { mutableStateOf<RemoteProfile?>(null) }
                                var targetConns by remember(targetUser) { mutableStateOf(UserConnections()) }
                                var otherStickers by remember(targetUser) { mutableStateOf(emptyList<StickerRecord>()) }
                                var isLoadingOtherStickers by remember(targetUser) { mutableStateOf(true) }
                                var otherTrophies by remember(targetUser) { mutableStateOf(emptyList<TrophyRecord>()) }
                                var isLoadingOtherTrophies by remember(targetUser) { mutableStateOf(true) }
                                LaunchedEffect(targetUser) {
                                    targetProfile = ProfileRepository.fetchProfileByUsername(targetUser)
                                    targetConns = SocialRepository.fetchConnectionsForUsername(targetUser)
                                    isLoadingOtherStickers = true
                                    stickerRepo.fetchShownStickersForUsername(targetUser)
                                        .onSuccess { otherStickers = it }
                                        .onFailure { err ->
                                            Toast.makeText(context, "Stickers failed: ${err.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    isLoadingOtherStickers = false
                                    isLoadingOtherTrophies = true
                                    trophyRepo.fetchShownTrophiesForUsername(targetUser)
                                        .onSuccess { otherTrophies = it }
                                        .onFailure { err ->
                                            Toast.makeText(context, "Trophies failed: ${err.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    isLoadingOtherTrophies = false
                                }
                                var otherProfileState by remember(targetUser, targetProfile, isDarkMode, following.contains(targetUser), targetConns, otherStickers, isLoadingOtherStickers, otherTrophies, isLoadingOtherTrophies, myStickers.size) {
                                    mutableStateOf(
                                        ProfileUiState(
                                            isOwnProfile = false,
                                            username = targetUser,
                                            name = targetProfile?.name?.ifBlank { targetUser } ?: targetUser,
                                            handle = "@${targetUser.lowercase().replace(" ", "")}",
                                            bio = targetProfile?.bio.orEmpty(),
                                            avatarPixelArt = targetProfile?.avatarArt ?: HappyPersonPixelArt,
                                            bannerPixelArt = targetProfile?.bannerArt,
                                            postsCount = targetPosts.size,
                                            followersCount = targetConns.followers.size,
                                            followingCount = targetConns.following.size,
                                            friendsCount = 0,
                                            isDarkMode = isDarkMode,
                                            isFollowing = following.contains(targetUser),
                                            isFriend = friends.contains(targetUser),
                                            isFriendRequested = sentRequests.contains(targetUser),
                                            shownStickers = otherStickers,
                                            savedStickerIds = myStickers.map { it.id }.toSet(),
                                            isStickersLoading = isLoadingOtherStickers,
                                            trophyRecords = otherTrophies,
                                            isTrophiesLoading = isLoadingOtherTrophies,
                                            userPosts = targetPosts
                                        )
                                    )
                                }
                                ProfileScreen(
                                    state = otherProfileState,
                                    onStateChange = { newState ->
                                        if (newState.isFollowing != otherProfileState.isFollowing) {
                                            val nowFollowing = newState.isFollowing
                                            if (nowFollowing) {
                                                if (!following.contains(targetUser)) following.add(targetUser)
                                            } else {
                                                following.remove(targetUser)
                                            }
                                            otherProfileState = newState
                                            scope.launch {
                                                SocialRepository.setFollowing(targetUser, nowFollowing)
                                                    .onSuccess {
                                                        targetConns = SocialRepository.fetchConnectionsForUsername(targetUser)
                                                    }
                                                    .onFailure { err ->
                                                        // Roll back UI state so it matches the database
                                                        if (nowFollowing) following.remove(targetUser)
                                                        else if (!following.contains(targetUser)) following.add(targetUser)
                                                        otherProfileState = otherProfileState.copy(isFollowing = !nowFollowing)
                                                        Toast.makeText(context, "Follow failed: ${err.message}", Toast.LENGTH_SHORT).show()
                                                    }
                                            }
                                        }
                                        when (newState.toastMessage) {
                                            "Opening chat..." -> currentView = "chat:$targetUser"
                                            "SEND_FRIEND_REQUEST" -> {
                                                if (!sentRequests.contains(targetUser)) sentRequests.add(targetUser)
                                                otherProfileState = newState.copy(isFriendRequested = true, toastMessage = "Friend request sent!")
                                                scope.launch {
                                                    SocialRepository.sendFriendRequest(targetUser)
                                                        .onFailure { err ->
                                                            sentRequests.remove(targetUser)
                                                            otherProfileState = otherProfileState.copy(isFriendRequested = false)
                                                            Toast.makeText(context, "Request failed: ${err.message}", Toast.LENGTH_SHORT).show()
                                                        }
                                                }
                                            }
                                            "CANCEL_FRIEND_REQUEST" -> {
                                                sentRequests.remove(targetUser)
                                                otherProfileState = newState.copy(isFriendRequested = false, toastMessage = "Friend request canceled")
                                                scope.launch {
                                                    SocialRepository.removeFriend(targetUser)
                                                        .onFailure { err ->
                                                            if (!sentRequests.contains(targetUser)) sentRequests.add(targetUser)
                                                            otherProfileState = otherProfileState.copy(isFriendRequested = true)
                                                            Toast.makeText(context, "Cancel failed: ${err.message}", Toast.LENGTH_SHORT).show()
                                                        }
                                                }
                                            }
                                            else -> otherProfileState = newState
                                        }
                                    },
                                    onBack = { currentView = null },
                                    onPostClick = { post -> currentView = "feed:${post.id}" },
                                    onOpenConnections = { tab ->
                                        if (tab != 2) {
                                            connectionsUser = targetUser
                                            connectionsTab = tab
                                            currentView = "connections"
                                        }
                                    },
                                    onSaveSticker = { stickerId ->
                                        scope.launch {
                                            stickerRepo.saveStickerPointer(stickerId)
                                                .onSuccess {
                                                    val record = otherStickers.find { it.id == stickerId }
                                                    if (record != null && myStickers.none { it.id == stickerId }) {
                                                        myStickers.add(record.copy(isShown = false))
                                                    }
                                                    Toast.makeText(context, "Sticker saved!", Toast.LENGTH_SHORT).show()
                                                }
                                                .onFailure { err ->
                                                    Toast.makeText(context, "Save failed: ${err.message}", Toast.LENGTH_SHORT).show()
                                                }
                                        }
                                    }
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
                                        posts = allPosts.filter { post ->
                                            post.author == myUsername ||
                                                post.author == "me" ||
                                                following.contains(post.author) ||
                                                friends.contains(post.author)
                                        },
                                        onUserClick = { u -> currentView = if (u == "me" || u == myUsername) "profile" else "user:$u" },
                                        onToggleLike = { post ->
                                            val active = !post.isLiked
                                            post.isLiked = active
                                            post.likes += if (active) 1 else -1
                                            posts = posts.toList()
                                            scope.launch {
                                                PostRepository.setReaction(post.id, "like", active)
                                            }
                                        },
                                        onToggleRepost = { post ->
                                            val active = !post.isReposted
                                            post.isReposted = active
                                            post.reposts += if (active) 1 else -1
                                            posts = posts.toList()
                                            scope.launch {
                                                PostRepository.setReaction(post.id, "repost", active)
                                            }
                                        },
                                        onToggleSave = { post ->
                                            val active = !post.isSaved
                                            post.isSaved = active
                                            post.saves += if (active) 1 else -1
                                            posts = posts.toList()
                                            scope.launch {
                                                PostRepository.setReaction(post.id, "save", active)
                                            }
                                        }
                                    )
                                    1 -> ExploreScreen(
                                        posts = allPosts,
                                        onPostClick = { postId -> currentView = "feed:$postId" },
                                        onUserClick = { u -> currentView = if (u == myUsername) "profile" else "user:$u" }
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
                                scope.launch {
                                    stickerRepo.createSticker(caption.ifBlank { "Sticker" }, art)
                                        .onSuccess { created ->
                                            myStickers.add(created)
                                            Toast.makeText(context, "Sticker saved!", Toast.LENGTH_SHORT).show()
                                        }
                                        .onFailure { err ->
                                            Toast.makeText(context, "Save failed: ${err.message}", Toast.LENGTH_SHORT).show()
                                        }
                                }
                            }
                            createEditorKind == "Pfp" -> {
                                savedPfps.add(art)
                                scope.launch {
                                    SavedArtRepository.saveArt("pfp", art)
                                        .onSuccess {
                                            Toast.makeText(context, "PFP saved! Pick it in Edit Profile.", Toast.LENGTH_SHORT).show()
                                        }
                                        .onFailure { err ->
                                            Toast.makeText(context, "Save failed: ${err.message}", Toast.LENGTH_SHORT).show()
                                        }
                                }
                            }
                            createEditorKind == "Banner" -> {
                                savedBanners.add(art)
                                scope.launch {
                                    SavedArtRepository.saveArt("banner", art)
                                        .onSuccess {
                                            Toast.makeText(context, "Banner saved! Pick it in Edit Profile.", Toast.LENGTH_SHORT).show()
                                        }
                                        .onFailure { err ->
                                            Toast.makeText(context, "Save failed: ${err.message}", Toast.LENGTH_SHORT).show()
                                        }
                                }
                            }
                            else -> {
                                scope.launch {
                                    PostRepository.createPost(
                                        art = art,
                                        caption = caption,
                                        isEphemeral = isEph,
                                        category = category
                                    ).onSuccess { created ->
                                        val withAuthor = created.copy(author = myUsername.ifBlank { "me" })
                                        myPosts = listOf(withAuthor) + myPosts
                                        Toast.makeText(context, "Posted to Pixit!", Toast.LENGTH_SHORT).show()
                                    }.onFailure { err ->
                                        Toast.makeText(context, "Post failed: ${err.message}", Toast.LENGTH_SHORT).show()
                                    }
                                    currentTab = 0
                                    currentView = null
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}
