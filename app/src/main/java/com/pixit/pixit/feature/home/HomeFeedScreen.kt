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
