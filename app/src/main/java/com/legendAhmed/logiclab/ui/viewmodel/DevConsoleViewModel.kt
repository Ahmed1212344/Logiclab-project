package com.legendAhmed.logiclab.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestoreException
import com.legendAhmed.logiclab.core.model.AccessRule
import com.legendAhmed.logiclab.core.model.AppFeatureFlag
import com.legendAhmed.logiclab.core.model.AppPolicy
import com.legendAhmed.logiclab.core.model.DevAdminRecord
import com.legendAhmed.logiclab.core.model.DeviceRecord
import com.legendAhmed.logiclab.core.model.EnforcementMode
import com.legendAhmed.logiclab.core.model.FeatureGroup
import com.legendAhmed.logiclab.core.model.RuleType
import com.legendAhmed.logiclab.core.model.TargetType
import com.legendAhmed.logiclab.core.model.VersionFeatureOverride
import com.legendAhmed.logiclab.core.model.accessRuleDocId
import com.legendAhmed.logiclab.core.model.normalizeTargetValue
import com.legendAhmed.logiclab.data.RemoteControlRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SyncStatus { SYNCED, SAVING, ERROR }

sealed interface DevConsoleUiState<out T> {
    data object Loading : DevConsoleUiState<Nothing>
    data class Success<T>(val data: T) : DevConsoleUiState<T>
    data class Error(val message: String) : DevConsoleUiState<Nothing>
}

class DevConsoleViewModel(
    private val repository: RemoteControlRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _syncStatus = MutableStateFlow(SyncStatus.SYNCED)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    val policyState: StateFlow<DevConsoleUiState<AppPolicy>> = repository.observePolicy(currentUserId)
        .map<AppPolicy, DevConsoleUiState<AppPolicy>> { DevConsoleUiState.Success(it) }
        .catch { error ->
            val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fs == null && error is CancellationException) throw error
            emit(DevConsoleUiState.Error((fs ?: error).message ?: "Failed to load policy"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DevConsoleUiState.Loading)

    val rulesState: StateFlow<DevConsoleUiState<List<AccessRule>>> = repository.observeAllAccessRules(currentUserId)
        .map<List<AccessRule>, DevConsoleUiState<List<AccessRule>>> { DevConsoleUiState.Success(it) }
        .catch { error ->
            val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fs == null && error is CancellationException) throw error
            emit(DevConsoleUiState.Error((fs ?: error).message ?: "Failed to load access rules"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DevConsoleUiState.Loading)

    val devicesState: StateFlow<DevConsoleUiState<List<DeviceRecord>>> = repository.observeAllDevices(currentUserId)
        .map<List<DeviceRecord>, DevConsoleUiState<List<DeviceRecord>>> { DevConsoleUiState.Success(it) }
        .catch { error ->
            val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fs == null && error is CancellationException) throw error
            emit(DevConsoleUiState.Error((fs ?: error).message ?: "Failed to load devices"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DevConsoleUiState.Loading)

    val adminsState: StateFlow<DevConsoleUiState<List<DevAdminRecord>>> = repository.observeAllDevAdmins(currentUserId)
        .map<List<DevAdminRecord>, DevConsoleUiState<List<DevAdminRecord>>> { DevConsoleUiState.Success(it) }
        .catch { error ->
            val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fs == null && error is CancellationException) throw error
            emit(DevConsoleUiState.Error((fs ?: error).message ?: "Failed to load dev admins"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DevConsoleUiState.Loading)

    private fun currentPolicyOrDefault(): AppPolicy =
        (policyState.value as? DevConsoleUiState.Success)?.data ?: AppPolicy()

    private fun savePolicy(updated: AppPolicy, successMsg: String? = null) {
        viewModelScope.launch {
            _syncStatus.value = SyncStatus.SAVING
            val res = repository.savePolicy(updated)
            if (res.isSuccess) {
                _syncStatus.value = SyncStatus.SYNCED
                successMsg?.let { _toastMessage.tryEmit(it) }
            } else {
                _syncStatus.value = SyncStatus.ERROR
                _toastMessage.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Failed to save policy")
            }
        }
    }

    fun toggleFeature(flag: AppFeatureFlag, enabled: Boolean) {
        val current = currentPolicyOrDefault()
        val nextFlags = current.featureFlags.toMutableMap().apply { put(flag.key, enabled) }
        savePolicy(current.copy(featureFlags = nextFlags))
    }

    fun setGroupEnabled(group: FeatureGroup, enabled: Boolean) {
        val current = currentPolicyOrDefault()
        val nextFlags = current.featureFlags.toMutableMap()
        AppFeatureFlag.entries.filter { it.group == group }.forEach { nextFlags[it.key] = enabled }
        savePolicy(current.copy(featureFlags = nextFlags))
    }

    fun resetAllFeaturesEnabled() {
        val current = currentPolicyOrDefault()
        savePolicy(current.copy(featureFlags = AppFeatureFlag.defaultFlagsMap()), "All features enabled")
    }

    fun setMaintenanceMode(enabled: Boolean, message: String) {
        val current = currentPolicyOrDefault()
        savePolicy(
            current.copy(maintenanceMode = enabled, maintenanceMessage = message.trim().take(400)),
            if (enabled) "Maintenance mode enabled" else "Maintenance mode disabled"
        )
    }

    fun setEnforcementMode(mode: EnforcementMode) {
        val current = currentPolicyOrDefault()
        savePolicy(
            current.copy(enforcementMode = mode.wire),
            if (mode == EnforcementMode.WHITELIST_ONLY) "Whitelist-only mode active" else "Blacklist mode active"
        )
    }

    fun updateMinVersion(
        minVersionCode: Int,
        latestVersionName: String,
        latestVersionCode: Int,
        updateUrl: String,
        updateMessage: String
    ) {
        val cleanUrl = updateUrl.trim()
        if (cleanUrl.isNotEmpty() && !com.legendAhmed.logiclab.core.model.isSafeUpdateUrl(cleanUrl)) {
            _toastMessage.tryEmit("Update URL must start with https:// and contain a valid host")
            return
        }
        val current = currentPolicyOrDefault()
        savePolicy(
            current.copy(
                minVersionCode = minVersionCode.coerceIn(0, 1_000_000),
                latestVersionName = latestVersionName.trim().take(32),
                latestVersionCode = latestVersionCode.coerceIn(0, 1_000_000),
                updateUrl = cleanUrl.take(300),
                updateMessage = updateMessage.trim().take(400)
            ),
            "Version & release settings saved"
        )
    }

    fun addVersionOverride(override: VersionFeatureOverride) {
        val current = currentPolicyOrDefault()
        if (current.versionOverrides.size >= 40) {
            _toastMessage.tryEmit("Maximum 40 version rules reached")
            return
        }
        val next = current.versionOverrides + override
        savePolicy(current.copy(versionOverrides = next), "Version rule added")
    }

    fun removeVersionOverride(index: Int) {
        val current = currentPolicyOrDefault()
        if (index !in current.versionOverrides.indices) return
        val next = current.versionOverrides.toMutableList().apply { removeAt(index) }
        savePolicy(current.copy(versionOverrides = next), "Version rule removed")
    }

    fun addOrUpdateAccessRule(
        ruleType: RuleType,
        targetType: TargetType,
        rawTarget: String,
        reason: String
    ) {
        val norm = normalizeTargetValue(targetType, rawTarget)
        if (norm.isBlank()) {
            _toastMessage.tryEmit("Enter a valid target value")
            return
        }
        val rule = AccessRule(
            id = accessRuleDocId(targetType, norm),
            ruleType = ruleType.wire,
            targetType = targetType.wire,
            targetValue = norm,
            reason = reason.trim().take(240),
            active = true
        )
        viewModelScope.launch {
            _syncStatus.value = SyncStatus.SAVING
            val res = repository.upsertAccessRule(rule)
            if (res.isSuccess) {
                _syncStatus.value = SyncStatus.SYNCED
                _toastMessage.tryEmit(
                    if (ruleType == RuleType.BLACKLIST) "Added to Blacklist" else "Added to Whitelist"
                )
            } else {
                _syncStatus.value = SyncStatus.ERROR
                _toastMessage.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Failed to save rule")
            }
        }
    }

    fun toggleRuleActive(ruleId: String, active: Boolean) {
        viewModelScope.launch {
            _syncStatus.value = SyncStatus.SAVING
            val res = repository.toggleAccessRuleActive(ruleId, active)
            _syncStatus.value = if (res.isSuccess) SyncStatus.SYNCED else SyncStatus.ERROR
            if (res.isFailure) {
                _toastMessage.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Failed to update rule")
            }
        }
    }

    fun deleteRule(ruleId: String) {
        viewModelScope.launch {
            _syncStatus.value = SyncStatus.SAVING
            val res = repository.deleteAccessRule(ruleId)
            if (res.isSuccess) {
                _syncStatus.value = SyncStatus.SYNCED
                _toastMessage.tryEmit("Rule removed")
            } else {
                _syncStatus.value = SyncStatus.ERROR
                _toastMessage.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Failed to remove rule")
            }
        }
    }

    fun addDevAdmin(adminUid: String, email: String, displayName: String) {
        viewModelScope.launch {
            _syncStatus.value = SyncStatus.SAVING
            val res = repository.addDevAdmin(adminUid, email, displayName)
            if (res.isSuccess) {
                _syncStatus.value = SyncStatus.SYNCED
                _toastMessage.tryEmit("Developer admin added")
            } else {
                _syncStatus.value = SyncStatus.ERROR
                _toastMessage.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Failed to add developer admin")
            }
        }
    }

    fun removeDevAdmin(adminUid: String) {
        viewModelScope.launch {
            _syncStatus.value = SyncStatus.SAVING
            val res = repository.removeDevAdmin(adminUid)
            if (res.isSuccess) {
                _syncStatus.value = SyncStatus.SYNCED
                _toastMessage.tryEmit("Developer admin removed")
            } else {
                _syncStatus.value = SyncStatus.ERROR
                _toastMessage.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Failed to remove developer admin")
            }
        }
    }
}
