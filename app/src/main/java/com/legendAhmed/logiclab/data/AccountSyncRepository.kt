package com.legendAhmed.logiclab.data

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import com.legendAhmed.logiclab.R
import com.legendAhmed.logiclab.core.model.ChatMediaType
import com.legendAhmed.logiclab.core.model.Team
import com.legendAhmed.logiclab.core.model.TeamMessage
import com.legendAhmed.logiclab.core.model.TeamRoleDef
import com.legendAhmed.logiclab.core.model.UserRole
import com.legendAhmed.logiclab.core.model.defaultTeamRoles
import com.legendAhmed.logiclab.core.model.generateEnrollKey
import com.legendAhmed.logiclab.core.model.normalizeKeyCode
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

data class SyncedProfile(
    val username: String = "",
    val email: String = "",
    val role: String = UserRole.USER.name,
    val orgName: String = "",
    val nickname: String? = null,
    val avatarIcon: String? = null,
    val darkPref: Int? = null,
    val paletteId: String? = null,
    val showGrid: Boolean? = null,
    val languagePref: String? = null,
    val followSystemPref: Boolean? = null,
    val updatedAtMs: Long = 0L
)

data class SyncedProject(
    val docId: String,
    val name: String,
    val data: String,
    val isPublic: Boolean,
    val deleted: Boolean,
    val updatedAtMs: Long
)

data class SyncedTeam(
    val team: Team,
    val leaderUid: String,
    val memberUids: List<String>,
    val bannedUids: List<String>
)

data class SharedCircuitPayload(
    val shareKey: String,
    val projectName: String,
    val data: String,
    val ownerUsername: String
)

sealed interface SyncMutation {
    data object ProfileSettings : SyncMutation
    data class ProjectSaved(val name: String, val data: String, val isPublic: Boolean, val updatedAtMs: Long) : SyncMutation
    data class ProjectDeleted(val name: String, val updatedAtMs: Long) : SyncMutation
    data class ProjectRenamed(
        val oldName: String,
        val newName: String,
        val data: String,
        val isPublic: Boolean,
        val updatedAtMs: Long
    ) : SyncMutation
    data class TeamCreated(val team: Team) : SyncMutation
    data class TeamUpdated(val team: Team, val previousInviteKey: String? = null) : SyncMutation
    data class TeamLeftOrDeleted(val team: Team, val deleted: Boolean) : SyncMutation
    data class TeamMessageSent(val teamId: String, val message: TeamMessage) : SyncMutation
}

/**
 * Cross-device Firestore sync repository covering user profile/nickname/settings,
 * saved projects, teams, team chat messages, and 8-character circuit share codes.
 *
 * Always targets the provisioned named database (`R.string.firestore_database_id`).
 */
class AccountSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val MAX_PROJECT_DATA_CHARS = 200_000
        const val MAX_PROJECT_NAME_CHARS = 128

        fun projectDocId(projectName: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
                .digest(projectName.trim().lowercase().toByteArray(Charsets.UTF_8))
            val hex = digest.joinToString("") { "%02x".format(it) }.take(40)
            return "p_$hex"
        }

        fun formatShareKey(rawKey: String): String? {
            val clean = rawKey.uppercase().filter { it.isLetterOrDigit() }
            if (clean.length != 8) return null
            return "${clean.substring(0, 4)}-${clean.substring(4, 8)}"
        }

        fun safeTeamInviteDocId(rawKey: String): String =
            normalizeKeyCode(rawKey).take(32)

        fun safeFirestoreId(raw: String): String =
            raw.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "id_${System.currentTimeMillis()}" }

        fun formatFirestoreErrorShort(error: Throwable?): String {
            if (error == null) return "UNKNOWN"
            if (error is TimeoutCancellationException) return "TIMEOUT"
            val fs = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fs != null) {
                return fs.code.name
            }
            val msg = error.message?.trim().orEmpty()
            return if (msg.isNotBlank()) msg.take(80) else error::class.simpleName.orEmpty().ifBlank { "ERROR" }
        }
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before syncing with Firestore.")

    private fun <T> Flow<T>.guardErrors(op: OperationType, path: String, expectedUid: String): Flow<T> =
        catch { error ->
            val fs = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fs == null && error is CancellationException) throw error
            if (auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(fs ?: error, op, path)
            }
            throw error
        }

    // --- 1. Profile, Nickname & Settings Sync (/user_profiles/{uid}) ---
    fun observeProfile(uid: String): Flow<SyncedProfile?> = flow {
        val path = "user_profiles/$uid"
        emitAll(
            db.collection("user_profiles").document(uid)
                .snapshots()
                .map { snap -> snap.toSyncedProfile() }
                .guardErrors(OperationType.GET, path, uid)
        )
    }

    private fun DocumentSnapshot.toSyncedProfile(): SyncedProfile? {
        if (!exists()) return null
        val updatedTs = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        return SyncedProfile(
            username = getString("username").orEmpty(),
            email = getString("email").orEmpty(),
            role = getString("role") ?: UserRole.USER.name,
            orgName = getString("orgName").orEmpty(),
            nickname = if (contains("nickname")) getString("nickname").orEmpty() else null,
            avatarIcon = if (contains("avatarIcon")) getString("avatarIcon").orEmpty() else null,
            darkPref = (get("darkPref") as? Number)?.toInt(),
            paletteId = getString("paletteId"),
            showGrid = getBoolean("showGrid"),
            languagePref = getString("languagePref"),
            followSystemPref = getBoolean("followSystemPref"),
            updatedAtMs = updatedTs?.toDate()?.time ?: 0L
        )
    }

    suspend fun pushProfileAndSettings(
        username: String,
        role: String,
        orgName: String,
        authProvider: String,
        migratedFromLocal: Boolean,
        nickname: String,
        avatarIcon: String,
        darkPref: Int,
        paletteId: String,
        showGrid: Boolean,
        languagePref: String,
        followSystemPref: Boolean
    ): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val verifiedEmail = user.email?.trim()?.lowercase().orEmpty()
        if (!user.isEmailVerified || verifiedEmail.length < 3) {
            return Result.failure(IllegalStateException("A verified email is required to sync profile."))
        }
        val path = "user_profiles/$uid"
        return try {
            val safeUsername = username.trim().ifBlank { verifiedEmail.substringBefore('@') }.take(64)
            val safeRole = if (role.equals("ORGANIZATION", ignoreCase = true)) "ORGANIZATION" else "USER"
            val safeOrg = orgName.trim().take(120)
            val safeProvider = if (authProvider == "firebase_linked") "firebase_linked" else "google"
            val safeNick = nickname.trim().take(64)
            val safeAvatar = avatarIcon.trim().take(64)
            val safeDark = darkPref.coerceIn(-1, 1).toLong()
            val safePalette = paletteId.trim().ifBlank { "violet" }.take(32)
            val safeLang = if (languagePref == "ar") "ar" else "en"

            val docRef = db.collection("user_profiles").document(uid)
            withTimeout(12_000L) {
                val snap = docRef.get().await()
                if (!snap.exists()) {
                    docRef.set(
                        mapOf(
                            "ownerUid" to uid,
                            "username" to safeUsername,
                            "email" to verifiedEmail.take(160),
                            "role" to safeRole,
                            "orgName" to safeOrg,
                            "authProvider" to safeProvider,
                            "emailVerified" to true,
                            "migratedFromLocal" to migratedFromLocal,
                            "nickname" to safeNick,
                            "avatarIcon" to safeAvatar,
                            "darkPref" to safeDark,
                            "paletteId" to safePalette,
                            "showGrid" to showGrid,
                            "languagePref" to safeLang,
                            "followSystemPref" to followSystemPref,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.update(
                        mapOf(
                            "username" to safeUsername,
                            "email" to verifiedEmail.take(160),
                            "role" to safeRole,
                            "orgName" to safeOrg,
                            "authProvider" to safeProvider,
                            "emailVerified" to true,
                            "migratedFromLocal" to (migratedFromLocal || (snap.getBoolean("migratedFromLocal") == true)),
                            "nickname" to safeNick,
                            "avatarIcon" to safeAvatar,
                            "darkPref" to safeDark,
                            "paletteId" to safePalette,
                            "showGrid" to showGrid,
                            "languagePref" to safeLang,
                            "followSystemPref" to followSystemPref,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: TimeoutCancellationException) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchProfileOnce(uid: String): Result<SyncedProfile?> = try {
        val snap = withTimeout(12_000L) {
            db.collection("user_profiles").document(uid).get().await()
        }
        Result.success(snap.toSyncedProfile())
    } catch (e: TimeoutCancellationException) {
        handleFirestoreError(e, OperationType.GET, "user_profiles/$uid")
        Result.failure(e)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.GET, "user_profiles/$uid")
        Result.failure(e)
    }

    // --- 2. Projects Sync (/users/{uid}/projects/{projectId}) ---
    fun observeProjects(uid: String): Flow<List<SyncedProject>> = flow {
        val path = "users/$uid/projects"
        emitAll(
            db.collection("users").document(uid).collection("projects")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        val name = doc.getString("name")?.trim().orEmpty()
                        if (name.isBlank()) return@mapNotNull null
                        SyncedProject(
                            docId = doc.id,
                            name = name,
                            data = doc.getString("data").orEmpty(),
                            isPublic = doc.getBoolean("isPublic") ?: false,
                            deleted = doc.getBoolean("deleted") ?: false,
                            updatedAtMs = (doc.get("updatedAtMs") as? Number)?.toLong() ?: 0L
                        )
                    }
                }
                .guardErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun fetchProjectsOnce(uid: String): Result<List<SyncedProject>> = try {
        val snap = withTimeout(12_000L) {
            db.collection("users").document(uid).collection("projects").get().await()
        }
        val items = snap.documents.mapNotNull { doc ->
            val name = doc.getString("name")?.trim().orEmpty()
            if (name.isBlank()) return@mapNotNull null
            SyncedProject(
                docId = doc.id,
                name = name,
                data = doc.getString("data").orEmpty(),
                isPublic = doc.getBoolean("isPublic") ?: false,
                deleted = doc.getBoolean("deleted") ?: false,
                updatedAtMs = (doc.get("updatedAtMs") as? Number)?.toLong() ?: 0L
            )
        }
        Result.success(items)
    } catch (e: TimeoutCancellationException) {
        handleFirestoreError(e, OperationType.LIST, "users/$uid/projects")
        Result.failure(e)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.LIST, "users/$uid/projects")
        Result.failure(e)
    }

    suspend fun pushProject(
        name: String,
        data: String,
        isPublic: Boolean,
        updatedAtMs: Long,
        deleted: Boolean = false
    ): Result<Unit> {
        val safeName = name.trim().take(MAX_PROJECT_NAME_CHARS)
        if (safeName.isBlank()) return Result.failure(IllegalArgumentException("Project name cannot be blank"))
        val safeData = data.take(MAX_PROJECT_DATA_CHARS)
        val docId = projectDocId(safeName)
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("projects").document(docId)
            withTimeout(12_000L) {
                val existing = docRef.get().await()
                if (!existing.exists()) {
                    docRef.set(
                        mapOf(
                            "name" to safeName,
                            "data" to safeData,
                            "isPublic" to isPublic,
                            "deleted" to deleted,
                            "updatedAtMs" to updatedAtMs.coerceAtLeast(0L),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.update(
                        mapOf(
                            "name" to safeName,
                            "data" to safeData,
                            "isPublic" to isPublic,
                            "deleted" to deleted,
                            "updatedAtMs" to updatedAtMs.coerceAtLeast(0L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: TimeoutCancellationException) {
            handleFirestoreError(e, OperationType.WRITE, "users/self/projects/$docId")
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/self/projects/$docId")
            Result.failure(e)
        }
    }

    // --- 3. Teams & Chat Sync (/teams, /team_invites, /teams/{id}/messages) ---
    fun observeMyTeams(uid: String): Flow<List<SyncedTeam>> = flow {
        val path = "teams"
        emitAll(
            db.collection("teams")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap -> snap.documents.mapNotNull { it.toSyncedTeam() } }
                .guardErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun fetchMyTeamsOnce(uid: String): Result<List<SyncedTeam>> = try {
        val snap = withTimeout(12_000L) {
            db.collection("teams").whereArrayContains("memberUids", uid).get().await()
        }
        Result.success(snap.documents.mapNotNull { it.toSyncedTeam() })
    } catch (e: TimeoutCancellationException) {
        handleFirestoreError(e, OperationType.LIST, "teams")
        Result.failure(e)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.LIST, "teams")
        Result.failure(e)
    }

    private fun DocumentSnapshot.toSyncedTeam(): SyncedTeam? {
        if (!exists()) return null
        val name = getString("name")?.trim().orEmpty()
        if (name.isBlank()) return null
        val members = (get("members") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        val memberUids = (get("memberUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        val bannedUsers = (get("bannedUsers") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        val bannedUids = (get("bannedUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        val rolesRaw = (get("customRoles") as? List<*>)?.mapNotNull { it as? Map<*, *> } ?: emptyList()
        val customRoles = if (rolesRaw.isNotEmpty()) {
            rolesRaw.mapNotNull { m ->
                val rName = m["name"] as? String ?: return@mapNotNull null
                val rColor = (m["color"] as? Number)?.toLong() ?: 0xFF64748BL
                TeamRoleDef(rName, rColor)
            }
        } else {
            defaultTeamRoles()
        }
        val memberRolesRaw = get("memberRoles") as? Map<*, *>
        val memberRoles = LinkedHashMap<String, String>()
        memberRolesRaw?.forEach { (k, v) ->
            if (k is String && v is String) memberRoles[k] = v
        }
        return SyncedTeam(
            team = Team(
                id = id,
                name = name,
                description = getString("description").orEmpty(),
                leaderUsername = getString("leaderUsername").orEmpty(),
                inviteKey = getString("inviteKey").orEmpty(),
                members = members,
                customRoles = customRoles,
                memberRoles = memberRoles,
                bannedUsers = bannedUsers
            ),
            leaderUid = getString("leaderUid").orEmpty(),
            memberUids = memberUids,
            bannedUids = bannedUids
        )
    }

    private fun teamToPayload(
        team: Team,
        leaderUid: String,
        memberUids: List<String>,
        bannedUids: List<String>,
        includeCreatedAt: Boolean
    ): Map<String, Any> = buildMap {
        put("name", team.name.trim().take(80))
        put("description", team.description.trim().take(400))
        put("leaderUid", leaderUid)
        put("leaderUsername", team.leaderUsername.trim().take(64))
        put("inviteKey", safeTeamInviteDocId(team.inviteKey).ifBlank { team.inviteKey.trim().uppercase().take(32) })
        put("members", team.members.distinct().take(100))
        put("memberUids", memberUids.distinct().take(100))
        put(
            "customRoles",
            team.customRoles.take(20).map { mapOf("name" to it.name.take(40), "color" to it.colorHex) }
        )
        put("memberRoles", team.memberRoles.entries.take(100).associate { it.key to it.value.take(40) })
        put("bannedUsers", team.bannedUsers.distinct().take(100))
        put("bannedUids", bannedUids.distinct().take(100))
        if (includeCreatedAt) {
            put("createdAt", FieldValue.serverTimestamp())
        }
        put("updatedAt", FieldValue.serverTimestamp())
    }

    suspend fun createTeamInCloud(team: Team): Result<Unit> {
        val teamId = safeFirestoreId(team.id)
        val inviteDocId = safeTeamInviteDocId(team.inviteKey)
        return try {
            val uid = requireUserId()
            val teamRef = db.collection("teams").document(teamId)
            val existing = teamRef.get().await()
            if (!existing.exists()) {
                teamRef.set(teamToPayload(team, uid, listOf(uid), emptyList(), includeCreatedAt = true)).await()
            }
            if (inviteDocId.length >= 3) {
                val inviteRef = db.collection("team_invites").document(inviteDocId)
                if (!inviteRef.get().await().exists()) {
                    inviteRef.set(
                        mapOf(
                            "teamId" to teamId,
                            "leaderUid" to uid,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "teams/$teamId")
            Result.failure(e)
        }
    }

    suspend fun updateTeamInCloud(team: Team, previousInviteKey: String? = null): Result<Unit> {
        val teamId = safeFirestoreId(team.id)
        return try {
            val uid = requireUserId()
            val teamRef = db.collection("teams").document(teamId)
            val snap = teamRef.get().await()
            if (!snap.exists()) {
                return createTeamInCloud(team)
            }
            val existingLeaderUid = snap.getString("leaderUid").orEmpty()
            val existingMemberUids = (snap.get("memberUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val existingBannedUids = (snap.get("bannedUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            if (existingLeaderUid != uid) {
                return Result.success(Unit)
            }
            teamRef.update(
                teamToPayload(team, existingLeaderUid, existingMemberUids, existingBannedUids, includeCreatedAt = false)
            ).await()
            val newKey = safeTeamInviteDocId(team.inviteKey)
            val oldKey = previousInviteKey?.let { safeTeamInviteDocId(it) }.orEmpty()
            if (oldKey.isNotBlank() && oldKey != newKey) {
                runCatching { db.collection("team_invites").document(oldKey).delete().await() }
            }
            if (newKey.length >= 3) {
                val inviteRef = db.collection("team_invites").document(newKey)
                if (!inviteRef.get().await().exists()) {
                    inviteRef.set(
                        mapOf(
                            "teamId" to teamId,
                            "leaderUid" to uid,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "teams/$teamId")
            Result.failure(e)
        }
    }

    suspend fun joinTeamByKeyInCloud(rawKey: String, username: String): Result<Team?> {
        val inviteId = safeTeamInviteDocId(rawKey)
        if (inviteId.length < 3) return Result.success(null)
        return try {
            val uid = requireUserId()
            val inviteSnap = db.collection("team_invites").document(inviteId).get().await()
            val teamId = inviteSnap.getString("teamId") ?: return Result.success(null)
            val teamRef = db.collection("teams").document(teamId)
            val snap = teamRef.get().await()
            val synced = snap.toSyncedTeam() ?: return Result.success(null)
            if (uid in synced.bannedUids || synced.team.bannedUsers.any { it.equals(username, ignoreCase = true) }) {
                return Result.failure(IllegalStateException("You are banned from joining team '${synced.team.name}'."))
            }
            if (uid in synced.memberUids) {
                return Result.success(synced.team)
            }
            val nextMembers = (synced.team.members + username).distinct()
            val nextMemberUids = (synced.memberUids + uid).distinct()
            val nextRoles = synced.team.memberRoles.toMutableMap().apply {
                putIfAbsent(username, "Standard")
            }
            teamRef.update(
                mapOf(
                    "members" to nextMembers,
                    "memberUids" to nextMemberUids,
                    "memberRoles" to nextRoles,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(synced.team.copy(members = nextMembers, memberRoles = nextRoles))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "team_invites/$inviteId")
            Result.failure(e)
        }
    }

    suspend fun leaveOrDeleteTeamInCloud(team: Team, username: String, deleteIfEmpty: Boolean): Result<Unit> {
        val teamId = safeFirestoreId(team.id)
        return try {
            val uid = requireUserId()
            val teamRef = db.collection("teams").document(teamId)
            val snap = teamRef.get().await()
            val synced = snap.toSyncedTeam() ?: return Result.success(Unit)
            if (deleteIfEmpty && synced.leaderUid == uid) {
                runCatching {
                    val keyId = safeTeamInviteDocId(synced.team.inviteKey)
                    if (keyId.isNotBlank()) db.collection("team_invites").document(keyId).delete().await()
                }
                teamRef.delete().await()
            } else if (uid in synced.memberUids) {
                val nextMemberUids = synced.memberUids.filterNot { it == uid }
                val nextMembers = synced.team.members.filterNot { it.equals(username, ignoreCase = true) }
                val nextRoles = synced.team.memberRoles.filterKeys { !it.equals(username, ignoreCase = true) }
                teamRef.update(
                    mapOf(
                        "members" to nextMembers,
                        "memberUids" to nextMemberUids,
                        "memberRoles" to nextRoles,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "teams/$teamId")
            Result.failure(e)
        }
    }

    fun observeTeamMessages(uid: String, teamId: String): Flow<List<TeamMessage>> = flow {
        val safeId = safeFirestoreId(teamId)
        val path = "teams/$safeId/messages"
        emitAll(
            db.collection("teams").document(safeId).collection("messages")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        val sender = doc.getString("senderUsername") ?: return@mapNotNull null
                        val rawType = doc.getString("mediaType") ?: ChatMediaType.TEXT.name
                        val mediaType = ChatMediaType.entries.firstOrNull { it.name == rawType } ?: ChatMediaType.TEXT
                        TeamMessage(
                            id = doc.id,
                            senderUsername = sender,
                            text = doc.getString("text").orEmpty(),
                            timestamp = (doc.get("timestampMs") as? Number)?.toLong() ?: 0L,
                            mediaType = mediaType,
                            mediaPath = null,
                            durationSec = (doc.get("durationSec") as? Number)?.toInt() ?: 0
                        )
                    }.sortedBy { it.timestamp }
                }
                .guardErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun sendTeamMessageInCloud(teamId: String, message: TeamMessage): Result<Unit> {
        val safeTeamId = safeFirestoreId(teamId)
        val safeMsgId = safeFirestoreId(message.id)
        return try {
            val uid = requireUserId()
            db.collection("teams").document(safeTeamId).collection("messages").document(safeMsgId)
                .set(
                    mapOf(
                        "senderUid" to uid,
                        "senderUsername" to message.senderUsername.trim().take(64),
                        "text" to message.text.trim().take(2000),
                        "mediaType" to message.mediaType.name,
                        "durationSec" to message.durationSec.coerceIn(0, 3600).toLong(),
                        "timestampMs" to message.timestamp.coerceAtLeast(0L),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "teams/$safeTeamId/messages/$safeMsgId")
            Result.failure(e)
        }
    }

    // --- 4. Cross-Device 8-Character Share / Import Project Codes (/shared_circuits/{XXXX-XXXX}) ---
    suspend fun createShareCode(projectName: String, data: String, ownerUsername: String): Result<String> {
        return try {
            val uid = requireUserId()
            val safeName = projectName.trim().ifBlank { "Shared Circuit" }.take(MAX_PROJECT_NAME_CHARS)
            val safeData = data.take(MAX_PROJECT_DATA_CHARS)
            require(safeData.isNotBlank()) { "Cannot share an empty circuit." }
            val safeOwner = ownerUsername.trim().take(64)

            var lastError: Exception? = null
            repeat(4) {
                val key = generateEnrollKey()
                val docRef = db.collection("shared_circuits").document(key)
                try {
                    withTimeout(12_000L) {
                        docRef.set(
                            mapOf(
                                "ownerUid" to uid,
                                "ownerUsername" to safeOwner,
                                "projectName" to safeName,
                                "data" to safeData,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                    return Result.success(key)
                } catch (e: FirebaseFirestoreException) {
                    if (e.code == FirebaseFirestoreException.Code.ALREADY_EXISTS) {
                        lastError = e
                    } else {
                        throw e
                    }
                }
            }
            Result.failure(lastError ?: IllegalStateException("Could not allocate a unique share key. Please try again."))
        } catch (e: TimeoutCancellationException) {
            handleFirestoreError(e, OperationType.CREATE, "shared_circuits")
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "shared_circuits")
            Result.failure(e)
        }
    }

    suspend fun fetchShareCode(rawKey: String): Result<SharedCircuitPayload?> {
        val formatted = formatShareKey(rawKey) ?: return Result.success(null)
        return try {
            requireUserId()
            val snap = withTimeout(12_000L) {
                db.collection("shared_circuits").document(formatted).get().await()
            }
            if (!snap.exists()) return Result.success(null)
            val data = snap.getString("data").orEmpty()
            if (data.isBlank()) return Result.success(null)
            Result.success(
                SharedCircuitPayload(
                    shareKey = formatted,
                    projectName = snap.getString("projectName").orEmpty().ifBlank { "Shared $formatted" },
                    data = data,
                    ownerUsername = snap.getString("ownerUsername").orEmpty()
                )
            )
        } catch (e: TimeoutCancellationException) {
            handleFirestoreError(e, OperationType.GET, "shared_circuits/$formatted")
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "shared_circuits/$formatted")
            Result.failure(e)
        }
    }
}
