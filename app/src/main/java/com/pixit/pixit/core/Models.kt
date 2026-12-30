package com.pixit.pixit

import androidx.compose.ui.graphics.Color
import kotlin.math.abs

val PixelPalette = listOf(
    Color(0xFF000000), // 0: Black
    Color(0xFFFFFFFF), // 1: White
    Color(0xFFFF3B7F), // 2: Pink
    Color(0xFF3DDC84), // 3: Green
    Color(0xFF3D8BFF), // 4: Blue
    Color(0xFFFFC53D), // 5: Yellow
    Color(0xFFA855F7), // 6: Purple
    Color(0xFFFF7A3D), // 7: Orange
    Color(0xFF3D5249)  // 8: Slate Green
)

val GhostPixelArt = PixelArt(
    size = 20,
    pixels = listOf(
        -1,-1,-1,-1,-1,-1,-1, 8, 8, 8, 8, 8, 8, 8,-1,-1,-1,-1,-1,-1,
        -1,-1,-1,-1,-1, 8, 8, 9, 9, 9, 9, 9, 9, 9, 8, 8,-1,-1,-1,-1,
        -1,-1,-1,-1, 8, 8, 9, 9, 9, 9, 9, 9, 9, 9, 9, 8, 8,-1,-1,-1,
        -1,-1,-1, 8, 8, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 8, 8,-1,-1,
        -1,-1, 8, 8, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 8, 8,-1,
        -1,-1, 8, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 8,-1,
        -1, 8, 8, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 8, 8,
        -1, 8, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 8,
        -1, 8, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 8,
        -1, 8, 9, 9, 9, 9, 9, 8, 9, 9, 9, 9, 9, 8, 9, 9, 9, 9, 9, 8,
        -1, 8, 9, 9, 9, 9, 9, 8, 9, 9, 9, 9, 9, 8, 9, 9, 9, 9, 9, 8,
        -1, 8, 9, 9, 9, 9, 9, 8, 9, 9, 9, 9, 9, 8, 9, 9, 9, 9, 9, 8,
        -1, 8, 9, 9, 9, 9, 9, 8, 9, 9, 9, 9, 9, 8, 9, 9, 9, 9, 9, 8,
        -1, 8, 9, 9, 9, 9, 9, 8, 9, 9, 9, 9, 9, 8, 9, 9, 9, 9, 9, 8,
        -1, 8, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 8,
        -1, 8, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 8,
        -1, 8, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 8,
        -1, 8,10, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9,10, 9, 8,
        -1, 8,10,10, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9,10,10, 9, 8,
        -1, 8,10,10,10, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9,10,10,10, 9, 8,
        -1, 8, 8,10,10,10,10, 9, 9, 9, 9, 9, 9,10,10,10,10, 8, 8,-1,
        -1,-1, 8, 8,10,10,10,10,10,10,10,10,10,10,10,10, 8, 8,-1,-1,
        -1,-1,-1, 8, 8, 8,10,10,10,10,10,10,10, 8, 8, 8,-1,-1,-1,-1,
        -1,-1,-1,-1,-1,-1,-1, 8, 8, 8, 8, 8, 8,-1,-1,-1,-1,-1,-1,-1,
        -1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,
        -1,-1, 8, 8,-1, 8,-1, 8, 8, 8, 8,-1, 8,-1, 8, 8,-1,-1,-1,-1
    )
)

val HappyPersonPixelArt = PixelArt(
    size = 8,
    pixels = listOf(
        -1,-1, 8, 8, 8, 8,-1,-1,
        -1, 8, 8, 8, 8, 8, 8,-1,
         8, 8, 0, 8, 8, 0, 8, 8,
         8, 8, 8, 8, 8, 8, 8, 8,
         8, 0, 8, 8, 8, 8, 0, 8,
         8, 8, 0, 0, 0, 0, 8, 8,
        -1, 8, 8, 8, 8, 8, 8,-1,
        -1,-1, 8, 8, 8, 8,-1,-1
    )
)

val OrangeAvatarPixelArt = HappyPersonPixelArt

val GreenCollectible1 = PixelArt(
    size = 12,
    pixels = listOf(
        -1,-1,-1, 3, 3, 3, 3, 3, 3,-1,-1,-1,
        -1,-1, 3, 3,-1, 3, 3,-1, 3, 3,-1,-1,
        -1, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3,-1,
        -1, 3, 3,-1, 3, 3, 3, 3,-1, 3, 3,-1,
        -1, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3,-1,
        -1,-1, 3, 3, 3, 3, 3, 3, 3, 3,-1,-1,
        -1, 3, 3, 3,-1,-1,-1,-1, 3, 3, 3,-1,
        -1, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3,-1,
        -1,-1, 3, 3, 3, 3, 3, 3, 3, 3,-1,-1,
        -1,-1, 3,-1, 3, 3, 3, 3,-1, 3,-1,-1,
        -1, 3, 3,-1, 3,-1,-1, 3,-1, 3, 3,-1,
        -1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1
    )
)

val GreenCollectible2 = PixelArt(
    size = 12,
    pixels = listOf(
        -1,-1, 3, 3, 3, 3, 3, 3, 3, 3,-1,-1,
        -1, 3, 3,-1,-1, 3, 3,-1,-1, 3, 3,-1,
        -1, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3,-1,
        -1, 3,-1, 3, 3,-1,-1, 3, 3,-1, 3,-1,
        -1, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3,-1,
        -1,-1, 3, 3, 3, 3, 3, 3, 3, 3,-1,-1,
        -1,-1, 3, 3,-1, 3, 3,-1, 3, 3,-1,-1,
        -1, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3,-1,
        -1, 3,-1, 3, 3, 3, 3, 3, 3,-1, 3,-1,
        -1, 3, 3,-1, 3, 3, 3, 3,-1, 3, 3,-1,
        -1,-1, 3, 3,-1,-1,-1,-1, 3, 3,-1,-1,
        -1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1
    )
)

data class PixelArt(
    val size: Int = 12,
    val pixels: List<Int> // Color index 0..7 or -1 for transparent
)

fun generateSprite(seed: Int, size: Int = 12): PixelArt {
    val list = MutableList(size * size) { -1 }
    val half = (size + 1) / 2
    val hash = abs(seed)

    for (y in 0 until size) {
        for (x in 0 until half) {
            val v = (hash * (x + 1) * 31 + (y + 1) * 17) % 11
            if (v > 4) {
                val colorIdx = (hash + x * 3 + y * 7) % PixelPalette.size
                list[y * size + x] = colorIdx
                list[y * size + (size - 1 - x)] = colorIdx
            }
        }
    }
    return PixelArt(size = size, pixels = list)
}

data class Post(
    val id: Long,
    val author: String,
    val pixelArt: PixelArt,
    val caption: String,
    var likes: Int,
    var isLiked: Boolean = false,
    var reposts: Int = 0,
    var isReposted: Boolean = false,
    var saves: Int = 0,
    var isSaved: Boolean = false,
    val isEphemeral: Boolean = false,
    val category: String = "Art",
    val timestamp: Long = System.currentTimeMillis(),
    var commentsCount: Int = 0,
    var isPinned: Boolean = false
)

data class ChatMessage(
    val id: Long = System.currentTimeMillis(),
    val sender: String, // "me" or username
    val text: String? = null,
    val pixelArt: PixelArt? = null,
    val replyTo: String? = null,
    var reaction: String? = null,
    var isEdited: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class PixelDraft(
    val id: Long,
    val kind: String, // "Post", "Sticker", "Pfp"
    val pixelArt: PixelArt,
    val timestamp: Long = System.currentTimeMillis()
)

data class UserProfile(
    val username: String,
    val name: String,
    val bio: String,
    val avatarSeed: Int,
    val followersCount: Int,
    val followingCount: Int,
    val friendsCount: Int
)

val SampleUsers = listOf("mochi", "byte", "glitch", "nova", "tofu", "zap", "sprout", "kirby8")

val SampleCaptions = listOf(
    "pixel dreams on a quiet morning",
    "made this one at 2am, no regrets",
    "tiny world, big feelings",
    "what should I draw next?",
    "vibes only",
    "new sprite just dropped",
    "one pixel at a time",
    "sunday doodle session"
)

fun getSamplePosts(): List<Post> {
    return SampleUsers.mapIndexed { i, u ->
        Post(
            id = (100 + i).toLong(),
            author = u,
            pixelArt = generateSprite(i + 1, if (i % 2 == 0) 12 else 16),
            caption = SampleCaptions[i % SampleCaptions.size],
            likes = (i + 1) * 42 + 15,
            isEphemeral = i % 4 == 3,
            category = if (i % 3 == 0) "Art" else if (i % 3 == 1) "Doodle" else "Vibes",
            timestamp = System.currentTimeMillis() - i * 3600000L * 4,
            commentsCount = i * 3 + 2,
            reposts = i * 2 + 1
        )
    }
}
