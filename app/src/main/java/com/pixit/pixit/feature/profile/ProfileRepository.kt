package com.pixit.pixit

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

data class RemoteProfile(
    val id: String,
    val username: String,
    val name: String,
    val bio: String,
    val avatarSeed: Int = 0,
    val avatarArt: PixelArt? = null,
    val bannerArt: PixelArt? = null
)

object ProfileRepository {

    suspend fun fetchMyProfile(): RemoteProfile? = runCatching {
        val userId = supabase.auth.currentUserOrNull()?.id ?: return null
        val row = supabase.from("profiles")
            .select {
                filter { eq("id", userId) }
            }
            .decodeSingleOrNull<JsonObject>() ?: return null
        row.toRemoteProfile()
    }.getOrNull()

    suspend fun fetchProfileByUsername(username: String): RemoteProfile? = runCatching {
        val row = supabase.from("profiles")
            .select {
                filter { eq("username", username) }
            }
            .decodeSingleOrNull<JsonObject>() ?: return null
        row.toRemoteProfile()
    }.getOrNull()

    suspend fun searchProfiles(query: String): List<RemoteProfile> = runCatching {
        val clean = query.trim().removePrefix("@")
        if (clean.isEmpty()) return emptyList()
        supabase.from("profiles")
            .select {
                filter {
                    or {
                        ilike("username", "%$clean%")
                        ilike("name", "%$clean%")
                    }
                }
                limit(20)
            }
            .decodeList<JsonObject>()
            .map { it.toRemoteProfile() }
    }.getOrDefault(emptyList())

    suspend fun updateMyProfile(
        username: String,
        name: String,
        bio: String,
        avatarArt: PixelArt? = null,
        bannerArt: PixelArt? = null
    ): Result<Unit> = runCatching {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Not signed in")
        val payload = buildJsonObject {
            put("username", username)
            put("name", name)
            put("bio", bio)
            avatarArt?.let { put("avatar_art", it.toJsonObject()) }
            if (bannerArt != null) {
                put("banner", bannerArt.toJsonObject())
            }
        }
        supabase.from("profiles").update(payload) {
            filter { eq("id", userId) }
        }
    }

    private fun JsonObject.toRemoteProfile(): RemoteProfile {
        val id = this["id"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val username = this["username"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val name = this["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val bio = this["bio"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val avatarSeed = this["avatar_seed"]?.jsonPrimitive?.intOrNull ?: 0
        val avatarArt = (this["avatar_art"] as? JsonObject)?.toPixelArt()
        val bannerArt = (this["banner"] as? JsonObject)?.toPixelArt()
        return RemoteProfile(
            id = id,
            username = username,
            name = name,
            bio = bio,
            avatarSeed = avatarSeed,
            avatarArt = avatarArt,
            bannerArt = bannerArt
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
