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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class SyncState {
    IDLE,
    SYNCING,
    SYNCED,
    ERROR
}

data class SyncStatus(
    val state: SyncState = SyncState.IDLE,
    val lastSyncMs: Long = 0L,
    val projectCount: Int = 0,
    val teamCount: Int = 0,
    val errorCode: String? = null
)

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

    private val _syncStatus = MutableStateFlow(SyncStatus())
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    fun formatErrorShort(error: Throwable?): String =
        AccountSyncRepository.formatFirestoreErrorShort(error)

    private fun markSynced(projectCount: Int? = null, teamCount: Int? = null) {
        val prev = _syncStatus.value
        _syncStatus.value = prev.copy(
            state = SyncState.SYNCED,
            lastSyncMs = System.currentTimeMillis(),
            projectCount = projectCount ?: prev.projectCount,
            teamCount = teamCount ?: prev.teamCount,
            errorCode = null
        )
    }

    private fun markError(error: Throwable?) {
        val code = formatErrorShort(error)
        _syncStatus.value = _syncStatus.value.copy(
            state = SyncState.ERROR,
            errorCode = code
        )
    }

    fun attachListeners() {
        detach()
        _syncStatus.value = _syncStatus.value.copy(state = SyncState.SYNCING, errorCode = null)

        // 1. Real-time profile, nickname, avatar icon, & appearance settings sync
        listenerJobs += scope.launch {
            repository.observeProfile(uid)
                .catch { e ->
                    if (e is CancellationException) throw e
                    markError(e)
                }
                .collect { remoteProfile ->
                    if (remoteProfile != null) {
                        val changed = withContext(Dispatchers.IO) {
                            store.applyRemoteProfileAndSettings(remoteProfile)
                        }
                        if (changed) {
                            withContext(Dispatchers.Main) { onSettingsSynced() }
                        }
                        if (!didInitialProfileSync) {
                            didInitialProfileSync = true
                            // If remote profile didn't have settings yet (legacy profile doc), seed them once
                            if (remoteProfile.nickname == null || remoteProfile.paletteId == null) {
                                pushProfileSettings()
                            }
                        }
                        markSynced()
                    } else if (!didInitialProfileSync) {
                        didInitialProfileSync = true
                        pushProfileSettings()
                    }
                }
        }

        // 2. Real-time projects sync (pull remote first, then upload any local-only/newer circuits)
        listenerJobs += scope.launch {
            repository.observeProjects(uid)
                .catch { e ->
                    if (e is CancellationException) throw e
                    markError(e)
                }
                .collect { remoteProjects ->
                    val toUpload = withContext(Dispatchers.IO) {
                        store.applyRemoteProjects(remoteProjects)
                        if (!didInitialProjectSync) {
                            didInitialProjectSync = true
                            val remoteByName = remoteProjects.associateBy { it.name }
                            store.localSyncableProjects().mapNotNull { (name, data, isPublic) ->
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
                                    Triple(name, data, isPublic to pushTs)
                                } else null
                            }
                        } else emptyList()
                    }
                    var anyError: Throwable? = null
                    toUpload.forEach { (name, data, meta) ->
                        val res = repository.pushProject(name, data, meta.first, meta.second, deleted = false)
                        if (res.isSuccess) {
                            withContext(Dispatchers.IO) {
                                store.markProjectSyncedAt(name, meta.second)
                            }
                        } else {
                            anyError = res.exceptionOrNull()
                        }
                    }
                    val activeCount = withContext(Dispatchers.IO) { store.names().size }
                    if (anyError != null) markError(anyError) else markSynced(projectCount = activeCount)
                }
        }

        // 3. Real-time teams sync
        listenerJobs += scope.launch {
            repository.observeMyTeams(uid)
                .catch { e ->
                    if (e is CancellationException) throw e
                    markError(e)
                }
                .collect { remoteTeams ->
                    val localTeamsToCreate = withContext(Dispatchers.IO) {
                        store.applyRemoteTeams(remoteTeams.map { it.team })
                        if (!didInitialTeamSync) {
                            didInitialTeamSync = true
                            val activeUser = store.currentUser().orEmpty()
                            val remoteIds = remoteTeams.map { it.team.id }.toSet()
                            if (activeUser.isNotBlank()) {
                                store.teamsForUser(activeUser)
                                    .filter { it.id !in remoteIds && it.leaderUsername.equals(activeUser, ignoreCase = true) }
                            } else emptyList()
                        } else emptyList()
                    }
                    var anyError: Throwable? = null
                    localTeamsToCreate.forEach { localTeam ->
                        val res = repository.createTeamInCloud(localTeam)
                        if (res.isFailure) anyError = res.exceptionOrNull()
                    }
                    if (anyError != null) markError(anyError) else markSynced(teamCount = remoteTeams.size + localTeamsToCreate.size)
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

    fun triggerSyncNow() {
        scope.launch { syncNow() }
    }

    /**
     * Performs an explicit on-demand round-trip sync (profile/settings, projects, teams)
     * and re-attaches live listeners if any had stopped after a transient error.
     */
    suspend fun syncNow(): Result<Unit> {
        _syncStatus.value = _syncStatus.value.copy(state = SyncState.SYNCING, errorCode = null)
        var firstError: Throwable? = null

        val profileRes = repository.fetchProfileOnce(uid)
        val remoteProfile = profileRes.getOrNull()
        if (profileRes.isFailure) {
            firstError = profileRes.exceptionOrNull()
        } else if (remoteProfile != null) {
            val changed = withContext(Dispatchers.IO) {
                store.applyRemoteProfileAndSettings(remoteProfile)
            }
            if (changed) {
                withContext(Dispatchers.Main) { onSettingsSynced() }
            }
            if (remoteProfile.nickname == null || remoteProfile.paletteId == null) {
                val pushRes = pushProfileSettingsSuspend()
                if (pushRes.isFailure && firstError == null) firstError = pushRes.exceptionOrNull()
            }
        } else {
            val pushRes = pushProfileSettingsSuspend()
            if (pushRes.isFailure && firstError == null) firstError = pushRes.exceptionOrNull()
        }

        val projRes = repository.fetchProjectsOnce(uid)
        var projectCount = _syncStatus.value.projectCount
        if (projRes.isFailure) {
            if (firstError == null) firstError = projRes.exceptionOrNull()
        } else {
            val remoteProjects = projRes.getOrDefault(emptyList())
            val toUpload = withContext(Dispatchers.IO) {
                store.applyRemoteProjects(remoteProjects)
                val remoteByName = remoteProjects.associateBy { it.name }
                store.localSyncableProjects().mapNotNull { (name, data, isPublic) ->
                    val localTs = store.projectUpdatedAtMs(name)
                    val remote = remoteByName[name]
                    val shouldUpload = when {
                        remote == null -> true
                        remote.deleted && localTs > remote.updatedAtMs -> true
                        !remote.deleted && localTs > remote.updatedAtMs -> true
                        else -> false
                    }
                    if (shouldUpload && !(localTs <= 1L && remote != null)) {
                        val pushTs = if (localTs > 1L) localTs else System.currentTimeMillis()
                        Triple(name, data, isPublic to pushTs)
                    } else null
                }
            }
            toUpload.forEach { (name, data, meta) ->
                val res = repository.pushProject(name, data, meta.first, meta.second, deleted = false)
                if (res.isSuccess) {
                    withContext(Dispatchers.IO) { store.markProjectSyncedAt(name, meta.second) }
                } else if (firstError == null) {
                    firstError = res.exceptionOrNull()
                }
            }
            projectCount = withContext(Dispatchers.IO) { store.names().size }
        }

        val teamsRes = repository.fetchMyTeamsOnce(uid)
        var teamCount = _syncStatus.value.teamCount
        if (teamsRes.isFailure) {
            if (firstError == null) firstError = teamsRes.exceptionOrNull()
        } else {
            val remoteTeams = teamsRes.getOrDefault(emptyList())
            val localTeamsToCreate = withContext(Dispatchers.IO) {
                store.applyRemoteTeams(remoteTeams.map { it.team })
                val activeUser = store.currentUser().orEmpty()
                val remoteIds = remoteTeams.map { it.team.id }.toSet()
                if (activeUser.isNotBlank()) {
                    store.teamsForUser(activeUser)
                        .filter { it.id !in remoteIds && it.leaderUsername.equals(activeUser, ignoreCase = true) }
                } else emptyList()
            }
            localTeamsToCreate.forEach { localTeam ->
                val res = repository.createTeamInCloud(localTeam)
                if (res.isFailure && firstError == null) firstError = res.exceptionOrNull()
            }
            teamCount = remoteTeams.size + localTeamsToCreate.size
        }

        didInitialProfileSync = true
        didInitialProjectSync = true
        didInitialTeamSync = true
        if (listenerJobs.isEmpty() || listenerJobs.any { !it.isActive }) {
            attachListeners()
        }

        return if (firstError != null) {
            markError(firstError)
            Result.failure(firstError!!)
        } else {
            markSynced(projectCount = projectCount, teamCount = teamCount)
            Result.success(Unit)
        }
    }

    private suspend fun pushProfileSettingsSuspend(): Result<Unit> {
        val activeName = store.currentUser()?.takeIf { it.isNotBlank() } ?: return Result.success(Unit)
        val acct = store.userByUsername(activeName)
        val orgName = acct?.organizationId?.let { store.organizationById(it)?.name }.orEmpty()
        val roleStr = acct?.role?.name ?: UserRole.USER.name
        val provider = acct?.authProvider ?: "google"
        return repository.pushProfileAndSettings(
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

    fun pushProfileSettings() {
        scope.launch {
            val res = pushProfileSettingsSuspend()
            if (res.isFailure) markError(res.exceptionOrNull()) else markSynced()
        }
    }

    private fun handleLocalMutation(mutation: SyncMutation) {
        when (mutation) {
            SyncMutation.ProfileSettings -> pushProfileSettings()
            is SyncMutation.ProjectSaved -> scope.launch {
                val res = repository.pushProject(mutation.name, mutation.data, mutation.isPublic, mutation.updatedAtMs, deleted = false)
                if (res.isFailure) markError(res.exceptionOrNull()) else markSynced()
            }
            is SyncMutation.ProjectDeleted -> scope.launch {
                val res = repository.pushProject(mutation.name, "", isPublic = false, updatedAtMs = mutation.updatedAtMs, deleted = true)
                if (res.isFailure) markError(res.exceptionOrNull()) else markSynced()
            }
            is SyncMutation.ProjectRenamed -> scope.launch {
                val r1 = repository.pushProject(mutation.oldName, "", isPublic = false, updatedAtMs = mutation.updatedAtMs, deleted = true)
                val r2 = repository.pushProject(mutation.newName, mutation.data, mutation.isPublic, mutation.updatedAtMs, deleted = false)
                val err = r1.exceptionOrNull() ?: r2.exceptionOrNull()
                if (err != null) markError(err) else markSynced()
            }
            is SyncMutation.TeamCreated -> scope.launch {
                val res = repository.createTeamInCloud(mutation.team)
                if (res.isFailure) markError(res.exceptionOrNull()) else markSynced()
            }
            is SyncMutation.TeamUpdated -> scope.launch {
                val res = repository.updateTeamInCloud(mutation.team, mutation.previousInviteKey)
                if (res.isFailure) markError(res.exceptionOrNull()) else markSynced()
            }
            is SyncMutation.TeamLeftOrDeleted -> scope.launch {
                val activeName = store.currentUser().orEmpty()
                val res = repository.leaveOrDeleteTeamInCloud(mutation.team, activeName, deleteIfEmpty = mutation.deleted)
                if (res.isFailure) markError(res.exceptionOrNull()) else markSynced()
            }
            is SyncMutation.TeamMessageSent -> scope.launch {
                val res = repository.sendTeamMessageInCloud(mutation.teamId, mutation.message)
                if (res.isFailure) markError(res.exceptionOrNull()) else markSynced()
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
