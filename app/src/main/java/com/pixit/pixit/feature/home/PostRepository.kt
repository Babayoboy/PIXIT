package com.pixit.pixit

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import java.time.Instant

object PostRepository {

    suspend fun fetchFeed(): List<Post> = runCatching {
        val userId = supabase.auth.currentUserOrNull()?.id
        val rows = supabase.from("feed")
            .select {
                order("created_at", order = Order.DESCENDING)
                limit(50)
            }
            .decodeList<JsonObject>()

        val myReactions = if (userId != null) {
            runCatching {
                supabase.from("post_reactions")
                    .select {
                        filter { eq("user_id", userId) }
                    }
                    .decodeList<JsonObject>()
                    .mapNotNull { r ->
                        val pid = r["post_id"]?.jsonPrimitive?.longOrNull ?: return@mapNotNull null
                        val kind = r["kind"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                        pid to kind
                    }
                    .toSet()
            }.getOrDefault(emptySet())
        } else {
            emptySet()
        }

        rows.mapNotNull { row -> row.toPost(myReactions) }
    }.getOrDefault(emptyList())

    suspend fun createPost(
        art: PixelArt,
        caption: String,
        isEphemeral: Boolean,
        category: String
    ): Result<Post> = runCatching {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Not signed in")
        val expiresAt = if (isEphemeral) {
            Instant.now().plusSeconds(24 * 60 * 60).toString()
        } else {
            null
        }
        val payload = buildJsonObject {
            put("author_id", userId)
            put("size", art.size)
            put("pixels", JsonArray(art.pixels.map { JsonPrimitive(it) }))
            put("caption", caption.ifBlank { "new pixel creation" })
            put("category", category.ifBlank { "Art" })
            expiresAt?.let { put("expires_at", it) }
        }
        val inserted = supabase.from("posts")
            .insert(payload) {
                select()
            }
            .decodeSingle<JsonObject>()

        val id = inserted["id"]?.jsonPrimitive?.longOrNull ?: System.currentTimeMillis()
        Post(
            id = id,
            author = "me",
            pixelArt = art,
            caption = caption.ifBlank { "new pixel creation" },
            likes = 0,
            isEphemeral = isEphemeral,
            category = category.ifBlank { "Art" },
            timestamp = System.currentTimeMillis()
        )
    }

    suspend fun setReaction(postId: Long, kind: String, active: Boolean): Result<Unit> = runCatching {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Not signed in")
        if (active) {
            val payload = buildJsonObject {
                put("post_id", postId)
                put("user_id", userId)
                put("kind", kind)
            }
            supabase.from("post_reactions").insert(payload)
        } else {
            supabase.from("post_reactions").delete {
                filter {
                    eq("post_id", postId)
                    eq("user_id", userId)
                    eq("kind", kind)
                }
            }
        }
    }

    private fun JsonObject.toPost(myReactions: Set<Pair<Long, String>>): Post? {
        val id = this["id"]?.jsonPrimitive?.longOrNull ?: return null
        val size = this["size"]?.jsonPrimitive?.intOrNull ?: return null
        val pixels = this["pixels"]?.jsonArray?.mapNotNull { it.jsonPrimitive.intOrNull } ?: return null
        val author = this["author"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val caption = this["caption"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val category = this["category"]?.jsonPrimitive?.contentOrNull ?: "Art"
        val likes = this["likes"]?.jsonPrimitive?.intOrNull ?: 0
        val createdAtStr = this["created_at"]?.jsonPrimitive?.contentOrNull
        val ts = createdAtStr?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() }
            ?: System.currentTimeMillis()
        val isEph = this["expires_at"]?.jsonPrimitive?.contentOrNull != null

        return Post(
            id = id,
            author = author,
            pixelArt = PixelArt(size = size, pixels = pixels),
            caption = caption,
            likes = likes,
            isLiked = (id to "like") in myReactions,
            isReposted = (id to "repost") in myReactions,
            isSaved = (id to "save") in myReactions,
            isEphemeral = isEph,
            category = category,
            timestamp = ts
        )
    }
}
