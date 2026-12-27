package com.legendAhmed.logiclab.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestoreException
import com.legendAhmed.logiclab.BuildConfig
import com.legendAhmed.logiclab.core.model.AccessRule
import com.legendAhmed.logiclab.core.model.AppPolicy
import com.legendAhmed.logiclab.core.model.EffectiveAppPolicy
import com.legendAhmed.logiclab.core.model.PolicyEvaluator
import com.legendAhmed.logiclab.core.model.isBootstrapDevEmail
import com.legendAhmed.logiclab.data.RemoteControlRepository
import com.legendAhmed.logiclab.data.Store
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Observes the live Firestore policy, user-scoped access rules, and dev-admin allowlist
 * for the signed-in Google account, caching the last snapshot locally for offline enforcement.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RemoteControlViewModel(
    private val repository: RemoteControlRepository,
    private val store: Store,
    private val currentUserId: String,
    private val email: String,
    private val isEmailVerified: Boolean,
    private val localUsernameProvider: () -> String
) : ViewModel() {

    val deviceId: String = store.installId()
    val installedVersionCode: Int = BuildConfig.VERSION_CODE
    val installedVersionName: String = BuildConfig.VERSION_NAME

    private val _localUsername = MutableStateFlow(localUsernameProvider().ifBlank { email.substringBefore('@') })
    private val _refreshTick = MutableStateFlow(0)

    private val cachedPolicy = AppPolicy.fromCacheJson(store.cachedRemotePolicyJson()) ?: AppPolicy()
    private val cachedRules = AccessRule.fromCacheJson(store.cachedAccessRulesJson())
    private val isBootstrapDev = isBootstrapDevEmail(email, isEmailVerified)

    private val policyFlow: StateFlow<Pair<AppPolicy, Boolean>> = _refreshTick
        .flatMapLatest {
            repository.observePolicy(currentUserId)
                .onEach { p -> store.saveCachedRemotePolicyJson(p.toCacheJson()) }
                .map { p -> p to true }
                .catch { error ->
                    val fs = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fs == null && error is CancellationException) throw error
                    emit(cachedPolicy to false)
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = cachedPolicy to false
        )

    private val devAdminDocFlow: StateFlow<Boolean> = _refreshTick
        .flatMapLatest {
            repository.observeDevAdminDoc(currentUserId)
                .catch { error ->
                    val fs = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fs == null && error is CancellationException) throw error
                    emit(false)
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = false
        )

    private val myRulesFlow: StateFlow<List<AccessRule>> = combine(_localUsername, _refreshTick) { uname, _ -> uname }
        .flatMapLatest { uname ->
            repository.observeMyAccessRules(
                currentUserId = currentUserId,
                deviceId = deviceId,
                email = email,
                isEmailVerified = isEmailVerified,
                username = uname,
                versionCode = installedVersionCode
            )
                .onEach { rules -> store.saveCachedAccessRulesJson(AccessRule.toCacheJson(rules)) }
                .catch { error ->
                    val fs = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fs == null && error is CancellationException) throw error
                    emit(cachedRules)
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = cachedRules
        )

    val effectivePolicy: StateFlow<EffectiveAppPolicy> = combine(
        policyFlow,
        myRulesFlow,
        devAdminDocFlow,
        _localUsername
    ) { (policy, synced), rules, isExtraDev, username ->
        val devAccount = isBootstrapDev || isExtraDev
        PolicyEvaluator.evaluate(
            policy = policy,
            rules = rules,
            deviceId = deviceId,
            email = email,
            username = username,
            versionCode = installedVersionCode,
            versionName = installedVersionName,
            isDevAccount = devAccount,
            syncedFromCloud = synced
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = PolicyEvaluator.evaluate(
            policy = cachedPolicy,
            rules = cachedRules,
            deviceId = deviceId,
            email = email,
            username = _localUsername.value,
            versionCode = installedVersionCode,
            versionName = installedVersionName,
            isDevAccount = isBootstrapDev,
            syncedFromCloud = false
        )
    )

    init {
        checkInDevice()
    }

    fun updateLocalUsername(username: String) {
        val cleaned = username.trim()
        if (cleaned != _localUsername.value) {
            _localUsername.value = cleaned
            checkInDevice()
        }
    }

    fun refresh() {
        _refreshTick.value += 1
        checkInDevice()
    }

    private fun checkInDevice() {
        viewModelScope.launch {
            repository.registerOrHeartbeatDevice(
                deviceId = deviceId,
                email = email,
                username = _localUsername.value.ifBlank { email.substringBefore('@') },
                versionName = installedVersionName,
                versionCode = installedVersionCode
            )
        }
    }
}
