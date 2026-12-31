package com.pixit.pixit

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

object SavedArtRepository {

    suspend fun fetchSavedArt(kind: String): List<PixelArt> = runCatching {
        val userId = supabase.auth.currentUserOrNull()?.id ?: return emptyList()
        supabase.from("saved_art")
            .select {
                filter {
                    eq("user_id", userId)
                    eq("kind", kind)
                }
            }
            .decodeList<JsonObject>()
            .mapNotNull { row ->
                (row["pixel_art"] as? JsonObject)?.toPixelArt()
            }
    }.getOrDefault(emptyList())

    suspend fun saveArt(kind: String, art: PixelArt): Result<Unit> = runCatching {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Not signed in")
        val payload = buildJsonObject {
            put("user_id", userId)
            put("kind", kind)
            put("pixel_art", art.toJsonObject())
        }
        supabase.from("saved_art").insert(payload)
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
