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
