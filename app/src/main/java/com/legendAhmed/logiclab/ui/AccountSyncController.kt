package com.legendAhmed.logiclab.ui

import androidx.compose.runtime.compositionLocalOf
import com.legendAhmed.logiclab.core.model.Team
import com.legendAhmed.logiclab.core.model.TeamMessage
import com.legendAhmed.logiclab.core.model.UserRole
import com.legendAhmed.logiclab.data.AccountSyncRepository
import com.legendAhmed.logiclab.data.SharedCircuitPayload
import com.legendAhmed.logiclab.data.Store
import com.legendAhmed.logiclab.data.SyncMutation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

/**
 * Coordinates real-time bidirectional Firestore sync for the currently signed-in Google user.
 * Scoped inside `key(activeFirebaseUser.uid)` in MainActivity so all listeners detach cleanly
 * when signing out or switching accounts.
 */
class AccountSyncController(
    val uid: String,
    private val repository: AccountSyncRepository,
    private val store: Store,
    private val scope: CoroutineScope,
    private val onSettingsSynced: () -> Unit
) {
    private var didInitialProjectSync = false
    private var didInitialTeamSync = false
    private var didInitialProfileSync = false
    private val listenerJobs = mutableListOf<Job>()

    fun attachListeners() {
        detach()
        // 1. Real-time profile, nickname, avatar icon, & appearance settings sync
        listenerJobs += scope.launch {
            repository.observeProfile(uid)
                .catch { e -> if (e is CancellationException) throw e }
                .collect { remoteProfile ->
                    if (remoteProfile != null) {
                        val changed = store.applyRemoteProfileAndSettings(remoteProfile)
                        if (changed) onSettingsSynced()
                        if (!didInitialProfileSync) {
                            didInitialProfileSync = true
                            // If remote profile didn't have settings yet (legacy profile doc), seed them once
                            if (remoteProfile.nickname == null || remoteProfile.paletteId == null) {
                                pushProfileSettings()
                            }
                        }
                    } else if (!didInitialProfileSync) {
                        didInitialProfileSync = true
                        pushProfileSettings()
                    }
                }
        }

        // 2. Real-time projects sync (pull remote first, then upload any local-only/newer circuits)
        listenerJobs += scope.launch {
            repository.observeProjects(uid)
                .catch { e -> if (e is CancellationException) throw e }
                .collect { remoteProjects ->
                    store.applyRemoteProjects(remoteProjects)
                    if (!didInitialProjectSync) {
                        didInitialProjectSync = true
                        val remoteByName = remoteProjects.associateBy { it.name }
                        store.localSyncableProjects().forEach { (name, data, isPublic) ->
                            val localTs = store.projectUpdatedAtMs(name)
                            val remote = remoteByName[name]
                            val shouldUpload = when {
                                remote == null -> true
                                remote.deleted && localTs > remote.updatedAtMs -> true
                                !remote.deleted && localTs > remote.updatedAtMs -> true
                                else -> false
                            }
                            // Never re-upload untouched starter demos (ts == 1L) if remote already exists or was deleted
                            if (shouldUpload && !(localTs <= 1L && remote != null)) {
                                val pushTs = if (localTs > 1L) localTs else System.currentTimeMillis()
                                repository.pushProject(name, data, isPublic, pushTs, deleted = false)
                            }
                        }
                    }
                }
        }

        // 3. Real-time teams sync
        listenerJobs += scope.launch {
            repository.observeMyTeams(uid)
                .catch { e -> if (e is CancellationException) throw e }
                .collect { remoteTeams ->
                    store.applyRemoteTeams(remoteTeams.map { it.team })
                    if (!didInitialTeamSync) {
                        didInitialTeamSync = true
                        val activeUser = store.currentUser().orEmpty()
                        val remoteIds = remoteTeams.map { it.team.id }.toSet()
                        if (activeUser.isNotBlank()) {
                            store.teamsForUser(activeUser)
                                .filter { it.id !in remoteIds && it.leaderUsername.equals(activeUser, ignoreCase = true) }
                                .forEach { localTeam ->
                                    repository.createTeamInCloud(localTeam)
                                }
                        }
                    }
                }
        }

        // 4. Push local changes immediately to cloud
        store.onLocalMutation = { mutation ->
            handleLocalMutation(mutation)
        }
    }

    fun detach() {
        listenerJobs.forEach { it.cancel() }
        listenerJobs.clear()
        store.onLocalMutation = null
    }

    fun pushProfileSettings() {
        val activeName = store.currentUser()?.takeIf { it.isNotBlank() } ?: return
        val acct = store.userByUsername(activeName)
        val orgName = acct?.organizationId?.let { store.organizationById(it)?.name }.orEmpty()
        val roleStr = acct?.role?.name ?: UserRole.USER.name
        val provider = acct?.authProvider ?: "google"
        scope.launch {
            repository.pushProfileAndSettings(
                username = activeName,
                role = roleStr,
                orgName = orgName,
                authProvider = provider,
                migratedFromLocal = provider == "firebase_linked",
                nickname = acct?.nickname.orEmpty(),
                avatarIcon = acct?.avatarIcon.orEmpty(),
                darkPref = store.darkPref(),
                paletteId = store.paletteId(),
                showGrid = store.showGrid(),
                languagePref = store.languagePref(),
                followSystemPref = store.followSystemPref()
            )
        }
    }

    private fun handleLocalMutation(mutation: SyncMutation) {
        when (mutation) {
            SyncMutation.ProfileSettings -> pushProfileSettings()
            is SyncMutation.ProjectSaved -> scope.launch {
                repository.pushProject(mutation.name, mutation.data, mutation.isPublic, mutation.updatedAtMs, deleted = false)
            }
            is SyncMutation.ProjectDeleted -> scope.launch {
                repository.pushProject(mutation.name, "", isPublic = false, updatedAtMs = mutation.updatedAtMs, deleted = true)
            }
            is SyncMutation.ProjectRenamed -> scope.launch {
                repository.pushProject(mutation.oldName, "", isPublic = false, updatedAtMs = mutation.updatedAtMs, deleted = true)
                repository.pushProject(mutation.newName, mutation.data, mutation.isPublic, mutation.updatedAtMs, deleted = false)
            }
            is SyncMutation.TeamCreated -> scope.launch {
                repository.createTeamInCloud(mutation.team)
            }
            is SyncMutation.TeamUpdated -> scope.launch {
                repository.updateTeamInCloud(mutation.team, mutation.previousInviteKey)
            }
            is SyncMutation.TeamLeftOrDeleted -> scope.launch {
                val activeName = store.currentUser().orEmpty()
                repository.leaveOrDeleteTeamInCloud(mutation.team, activeName, deleteIfEmpty = mutation.deleted)
            }
            is SyncMutation.TeamMessageSent -> scope.launch {
                repository.sendTeamMessageInCloud(mutation.teamId, mutation.message)
            }
        }
    }

    suspend fun createShareCode(projectName: String, data: String): Result<String> {
        val owner = store.currentUser().orEmpty().ifBlank { "User" }
        return repository.createShareCode(projectName, data, owner)
    }

    suspend fun fetchShareCode(rawKey: String): Result<SharedCircuitPayload?> =
        repository.fetchShareCode(rawKey)

    suspend fun joinTeamByKey(rawKey: String, username: String): Result<Team?> {
        val res = repository.joinTeamByKeyInCloud(rawKey, username)
        res.getOrNull()?.let { store.upsertLocalTeamFromCloud(it) }
        return res
    }

    fun observeTeamMessages(teamId: String): Flow<List<TeamMessage>> =
        repository.observeTeamMessages(uid, teamId)
            .catch { e -> if (e is CancellationException) throw e }
}

val LocalAccountSync = compositionLocalOf<AccountSyncController?> { null }
