package com.pixit.pixit

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

data class TrophyRecord(
    val id: String,
    val name: String,
    val description: String,
    val isEarned: Boolean = false,
    val isShown: Boolean = false,
    val earnedAt: String? = null
)

class TrophyRepository {

    companion object {
        const val MAX_SHOWN = 4
    }

    /**
     * Load all trophies from `public.trophies`, merged with the signed-in user's
     * `public.user_trophies` rows so both earned and locked trophies are returned.
     */
    suspend fun fetchMyTrophies(): Result<List<TrophyRecord>> = runCatching {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: return@runCatching emptyList()

        val allTrophies = supabase.from("trophies")
            .select(Columns.raw("id, name, description"))
            .decodeList<JsonObject>()

        val earnedMap = supabase.from("user_trophies")
            .select(Columns.raw("trophy_id, is_shown, earned_at")) {
                filter { eq("user_id", userId) }
            }
            .decodeList<JsonObject>()
            .mapNotNull { row ->
                val tid = row["trophy_id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                val shown = row["is_shown"]?.jsonPrimitive?.booleanOrNull ?: false
                val earnedAt = row["earned_at"]?.jsonPrimitive?.contentOrNull
                tid to (shown to earnedAt)
            }
            .toMap()

        allTrophies.mapNotNull { row ->
            val id = row["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            val name = row["name"]?.jsonPrimitive?.contentOrNull ?: id
            val description = row["description"]?.jsonPrimitive?.contentOrNull.orEmpty()
            val earnedInfo = earnedMap[id]
            TrophyRecord(
                id = id,
                name = name,
                description = description,
                isEarned = earnedInfo != null,
                isShown = earnedInfo?.first ?: false,
                earnedAt = earnedInfo?.second
            )
        }
    }

    /**
     * Load only the shown trophies (`is_shown = true`) for another user's profile.
     */
    suspend fun fetchShownTrophiesForUsername(username: String): Result<List<TrophyRecord>> = runCatching {
        val targetId = supabase.from("profiles")
            .select(Columns.raw("id")) {
                filter { eq("username", username) }
            }
            .decodeSingleOrNull<JsonObject>()
            ?.get("id")?.jsonPrimitive?.contentOrNull
            ?: return@runCatching emptyList()

        val rows = supabase.from("user_trophies")
            .select(Columns.raw("trophy_id, is_shown, earned_at, trophies(id, name, description)")) {
                filter {
                    eq("user_id", targetId)
                    eq("is_shown", true)
                }
            }
            .decodeList<JsonObject>()

        rows.mapNotNull { row ->
            val earnedAt = row["earned_at"]?.jsonPrimitive?.contentOrNull
            val trophyObj = row["trophies"] as? JsonObject ?: return@mapNotNull null
            val id = trophyObj["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            val name = trophyObj["name"]?.jsonPrimitive?.contentOrNull ?: id
            val description = trophyObj["description"]?.jsonPrimitive?.contentOrNull.orEmpty()
            TrophyRecord(
                id = id,
                name = name,
                description = description,
                isEarned = true,
                isShown = true,
                earnedAt = earnedAt
            )
        }
    }

    /**
     * Update `is_shown` on the signed-in user's own `user_trophies` row.
     * Never inserts into `user_trophies`.
     */
    suspend fun setShown(trophyId: String, shown: Boolean): Result<Unit> = runCatching {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Not signed in")

        if (shown) {
            val currentShown = supabase.from("user_trophies")
                .select(Columns.raw("trophy_id")) {
                    filter {
                        eq("user_id", userId)
                        eq("is_shown", true)
                    }
                }
                .decodeList<JsonObject>()
            val alreadyShown = currentShown.any { it["trophy_id"]?.jsonPrimitive?.contentOrNull == trophyId }
            if (!alreadyShown && currentShown.size >= MAX_SHOWN) {
                throw IllegalStateException("You can show up to $MAX_SHOWN trophies on your profile")
            }
        }

        val payload = buildJsonObject { put("is_shown", shown) }
        supabase.from("user_trophies").update(payload) {
            filter {
                eq("user_id", userId)
                eq("trophy_id", trophyId)
            }
        }
    }
}
