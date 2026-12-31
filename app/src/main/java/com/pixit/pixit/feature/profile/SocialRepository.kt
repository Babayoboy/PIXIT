package com.pixit.pixit

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

data class UserConnections(
    val followers: List<String> = emptyList(),
    val following: List<String> = emptyList(),
    val friends: List<String> = emptyList()
)

object SocialRepository {

    private suspend fun getUserIdByUsername(username: String): String? = runCatching {
        supabase.from("profiles")
            .select {
                filter { eq("username", username) }
            }
            .decodeSingleOrNull<JsonObject>()
            ?.get("id")?.jsonPrimitive?.contentOrNull
    }.getOrNull()

    private suspend fun getUsernamesByIds(ids: Set<String>): Map<String, String> {
        if (ids.isEmpty()) return emptyMap()
        return runCatching {
            supabase.from("profiles")
                .select {
                    filter { isIn("id", ids.toList()) }
                }
                .decodeList<JsonObject>()
                .mapNotNull { row ->
                    val id = row["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                    val uname = row["username"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                    id to uname
                }
                .toMap()
        }.getOrDefault(emptyMap())
    }

    suspend fun fetchConnectionsForUsername(username: String): UserConnections = runCatching {
        val targetId = getUserIdByUsername(username) ?: return UserConnections()
        fetchConnectionsForUserId(targetId)
    }.getOrDefault(UserConnections())

    suspend fun fetchMyConnections(): UserConnections = runCatching {
        val myId = supabase.auth.currentUserOrNull()?.id ?: return UserConnections()
        fetchConnectionsForUserId(myId)
    }.getOrDefault(UserConnections())

    private suspend fun fetchConnectionsForUserId(userId: String): UserConnections {
        val followerIds = supabase.from("follows")
            .select { filter { eq("following_id", userId) } }
            .decodeList<JsonObject>()
            .mapNotNull { it["follower_id"]?.jsonPrimitive?.contentOrNull }

        val followingIds = supabase.from("follows")
            .select { filter { eq("follower_id", userId) } }
            .decodeList<JsonObject>()
            .mapNotNull { it["following_id"]?.jsonPrimitive?.contentOrNull }

        val myId = supabase.auth.currentUserOrNull()?.id
        val friendIds = if (myId == userId) {
            supabase.from("friend_requests")
                .select {
                    filter {
                        eq("status", "accepted")
                        or {
                            eq("sender_id", userId)
                            eq("receiver_id", userId)
                        }
                    }
                }
                .decodeList<JsonObject>()
                .mapNotNull { row ->
                    val s = row["sender_id"]?.jsonPrimitive?.contentOrNull
                    val r = row["receiver_id"]?.jsonPrimitive?.contentOrNull
                    if (s == userId) r else s
                }
        } else {
            emptyList()
        }

        val allIds = (followerIds + followingIds + friendIds).toSet()
        val idToName = getUsernamesByIds(allIds)

        return UserConnections(
            followers = followerIds.mapNotNull { idToName[it] },
            following = followingIds.mapNotNull { idToName[it] },
            friends = friendIds.mapNotNull { idToName[it] }
        )
    }

    suspend fun setFollowing(targetUsername: String, follow: Boolean): Result<Unit> = runCatching {
        val myId = supabase.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Not signed in")
        val targetId = getUserIdByUsername(targetUsername)
            ?: throw IllegalStateException("User not found")
        if (follow) {
            val payload = buildJsonObject {
                put("follower_id", myId)
                put("following_id", targetId)
            }
            supabase.from("follows").insert(payload)
        } else {
            supabase.from("follows").delete {
                filter {
                    eq("follower_id", myId)
                    eq("following_id", targetId)
                }
            }
        }
    }

    suspend fun sendFriendRequest(targetUsername: String): Result<Unit> = runCatching {
        val myId = supabase.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Not signed in")
        val targetId = getUserIdByUsername(targetUsername)
            ?: throw IllegalStateException("User not found")
        val payload = buildJsonObject {
            put("sender_id", myId)
            put("receiver_id", targetId)
            put("status", "pending")
        }
        supabase.from("friend_requests").insert(payload)
    }

    suspend fun fetchSentRequests(): List<String> = runCatching {
        val myId = supabase.auth.currentUserOrNull()?.id ?: return emptyList()
        val receiverIds = supabase.from("friend_requests")
            .select {
                filter {
                    eq("sender_id", myId)
                    eq("status", "pending")
                }
            }
            .decodeList<JsonObject>()
            .mapNotNull { it["receiver_id"]?.jsonPrimitive?.contentOrNull }
        val idToName = getUsernamesByIds(receiverIds.toSet())
        receiverIds.mapNotNull { idToName[it] }
    }.getOrDefault(emptyList())

    suspend fun removeFriend(targetUsername: String): Result<Unit> = runCatching {
        val myId = supabase.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Not signed in")
        val targetId = getUserIdByUsername(targetUsername)
            ?: throw IllegalStateException("User not found")
        supabase.from("friend_requests").delete {
            filter {
                or {
                    and {
                        eq("sender_id", myId)
                        eq("receiver_id", targetId)
                    }
                    and {
                        eq("sender_id", targetId)
                        eq("receiver_id", myId)
                    }
                }
            }
        }
    }
}
