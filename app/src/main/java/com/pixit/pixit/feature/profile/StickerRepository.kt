package com.pixit.pixit

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

data class StickerRecord(
    val id: Long,
    val creatorId: String,
    val name: String,
    val pixelArt: PixelArt,
    val isShown: Boolean = false
)

class StickerRepository {

    companion object {
        const val MAX_SHOWN = 8
    }

    /**
     * 1. Create: insert original into `stickers`, then add a pointer in `user_stickers`.
     */
    suspend fun createSticker(name: String, art: PixelArt): Result<StickerRecord> = runCatching {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Not signed in")

        val stickerPayload = buildJsonObject {
            put("creator_id", userId)
            put("name", name.ifBlank { "Sticker" })
            put("pixel_art", art.toJsonObject())
        }
        val inserted = supabase.from("stickers")
            .insert(stickerPayload) { select() }
            .decodeSingle<JsonObject>()

        val stickerId = inserted["id"]?.jsonPrimitive?.longOrNull
            ?: throw IllegalStateException("Failed to read created sticker id")

        val pointerPayload = buildJsonObject {
            put("user_id", userId)
            put("sticker_id", stickerId)
            put("is_shown", false)
        }
        supabase.from("user_stickers").insert(pointerPayload)

        StickerRecord(
            id = stickerId,
            creatorId = userId,
            name = name.ifBlank { "Sticker" },
            pixelArt = art,
            isShown = false
        )
    }

    /**
     * 2. My collection: load my `user_stickers` joined with `stickers`.
     */
    suspend fun fetchMyCollection(): Result<List<StickerRecord>> = runCatching {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: return@runCatching emptyList()

        val rows = supabase.from("user_stickers")
            .select(Columns.raw("sticker_id, is_shown, stickers(id, creator_id, name, pixel_art)")) {
                filter { eq("user_id", userId) }
            }
            .decodeList<JsonObject>()

        rows.mapNotNull { it.toStickerRecord() }
    }

    /**
     * 3. Show on profile: toggle `is_shown`, maximum 8.
     */
    suspend fun setShown(stickerId: Long, shown: Boolean): Result<Unit> = runCatching {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Not signed in")

        if (shown) {
            val currentShown = supabase.from("user_stickers")
                .select(Columns.raw("sticker_id")) {
                    filter {
                        eq("user_id", userId)
                        eq("is_shown", true)
                    }
                }
                .decodeList<JsonObject>()
            val alreadyShown = currentShown.any { it["sticker_id"]?.jsonPrimitive?.longOrNull == stickerId }
            if (!alreadyShown && currentShown.size >= MAX_SHOWN) {
                throw IllegalStateException("You can show up to $MAX_SHOWN stickers on your profile")
            }
        }

        val payload = buildJsonObject { put("is_shown", shown) }
        supabase.from("user_stickers").update(payload) {
            filter {
                eq("user_id", userId)
                eq("sticker_id", stickerId)
            }
        }
    }

    /**
     * 4. Other profiles: load only their shown stickers (`is_shown = true`).
     */
    suspend fun fetchShownStickersForUsername(username: String): Result<List<StickerRecord>> = runCatching {
        val targetId = supabase.from("profiles")
            .select(Columns.raw("id")) {
                filter { eq("username", username) }
            }
            .decodeSingleOrNull<JsonObject>()
            ?.get("id")?.jsonPrimitive?.contentOrNull
            ?: return@runCatching emptyList()

        val rows = supabase.from("user_stickers")
            .select(Columns.raw("sticker_id, is_shown, stickers(id, creator_id, name, pixel_art)")) {
                filter {
                    eq("user_id", targetId)
                    eq("is_shown", true)
                }
            }
            .decodeList<JsonObject>()

        rows.mapNotNull { it.toStickerRecord() }
    }

    /**
     * 4b. Save someone's sticker by adding only a pointer in `user_stickers`.
     * Handles duplicate saves without returning an error.
     */
    suspend fun saveStickerPointer(stickerId: Long): Result<Unit> = runCatching {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Not signed in")

        val existing = supabase.from("user_stickers")
            .select(Columns.raw("sticker_id")) {
                filter {
                    eq("user_id", userId)
                    eq("sticker_id", stickerId)
                }
            }
            .decodeSingleOrNull<JsonObject>()

        if (existing != null) return@runCatching

        val payload = buildJsonObject {
            put("user_id", userId)
            put("sticker_id", stickerId)
            put("is_shown", false)
        }
        supabase.from("user_stickers").insert(payload)
    }.recoverCatching { err ->
        val msg = err.message.orEmpty().lowercase()
        if (msg.contains("duplicate") || msg.contains("23505") || msg.contains("already exists")) {
            Unit
        } else {
            throw err
        }
    }

    /**
     * 5. Remove: delete only my `user_stickers` row, never the original in `stickers`.
     */
    suspend fun removeFromCollection(stickerId: Long): Result<Unit> = runCatching {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Not signed in")

        supabase.from("user_stickers").delete {
            filter {
                eq("user_id", userId)
                eq("sticker_id", stickerId)
            }
        }
    }

    private fun JsonObject.toStickerRecord(): StickerRecord? {
        val isShown = this["is_shown"]?.jsonPrimitive?.booleanOrNull ?: false
        val stickerObj = this["stickers"] as? JsonObject ?: return null
        val id = stickerObj["id"]?.jsonPrimitive?.longOrNull ?: return null
        val creatorId = stickerObj["creator_id"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val name = stickerObj["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val artObj = stickerObj["pixel_art"] as? JsonObject ?: return null
        val art = artObj.toPixelArt() ?: return null
        return StickerRecord(
            id = id,
            creatorId = creatorId,
            name = name,
            pixelArt = art,
            isShown = isShown
        )
    }

    private fun PixelArt.toJsonObject(): JsonObject = buildJsonObject {
        put("size", size)
        put("pixels", JsonArray(pixels.map { JsonPrimitive(it) }))
    }

    private fun JsonObject.toPixelArt(): PixelArt? {
        val s = this["size"]?.jsonPrimitive?.intOrNull ?: return null
        val px = this["pixels"]?.jsonArray?.mapNotNull { it.jsonPrimitive.intOrNull } ?: return null
        return PixelArt(size = s, pixels = px)
    }
}
