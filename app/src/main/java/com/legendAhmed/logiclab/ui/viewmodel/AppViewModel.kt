package com.legendAhmed.logiclab.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.legendAhmed.logiclab.core.localization.AppLanguage
import com.legendAhmed.logiclab.core.model.AppState
import com.legendAhmed.logiclab.core.model.History
import com.legendAhmed.logiclab.core.model.StorageMode
import com.legendAhmed.logiclab.core.model.UserAccount
import com.legendAhmed.logiclab.core.simulation.Circuit
import com.legendAhmed.logiclab.core.simulation.buildDemo
import com.legendAhmed.logiclab.data.Store
import com.legendAhmed.logiclab.data.isValidCircuitDocument
import com.legendAhmed.logiclab.ui.theme.AppPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class PendingFileAction {
    HOME_CREATE_PROJECT,
    HOME_COPY_PROJECT,
    HOME_RENAME_PROJECT,
    HOME_RESTORE_DELETED,
    EDITOR_SAVE_CURRENT,
    EDITOR_SAVE_NAMED,
    EDITOR_EXPORT_LOCAL_MD
}

sealed interface AppEvent {
    data object LaunchFolderPicker : AppEvent
    data object PermDisabledSaveToast : AppEvent
    data object ImportedCircuitToast : AppEvent
    data object InvalidCircuitFileToast : AppEvent
    data object AccountDeletedToast : AppEvent
    data object FileAccessAuthorizedToast : AppEvent
    data object FileAccessRevokedToast : AppEvent
    data object SaveBlockedNoPermToast : AppEvent
    data object ChooseExternalFolderToast : AppEvent
    data class ExternalFolderSelectedToast(val folderLabel: String) : AppEvent
    data class SwitchedAccountToast(val username: String) : AppEvent
}

data class AppUiState(
    val storeReady: Boolean = false,
    val activeUser: String? = null,
    val pendingMigrationUsername: String? = null,
    val isGuest: Boolean = false,
    val showSplash: Boolean = true,
    val screen: String = "home",
    val projectName: String = "",
    val homeTab: Int = 0,
    val openNewChooserOnHome: Boolean = false,
    val themePref: Int = -1,
    val selectedPalette: AppPalette = AppPalette.fromId("violet"),
    val storageMode: StorageMode = StorageMode.APP,
    val externalFolderName: String = "Not selected",
    val showGrid: Boolean = true,
    val followSystem: Boolean = false,
    val selectedLanguage: AppLanguage = AppLanguage.EN,
    val permTick: Int = 0,
    val fileSaveAuthorized: Boolean = false,
    val hasExternalFolderPerm: Boolean = false,
    val notifPermGranted: Boolean = true,
    val cameraPermGranted: Boolean = false,
    val micPermGranted: Boolean = false,
    val showGlobalFileSecurity: Boolean = false,
    val pendingFileAction: PendingFileAction? = null,
    val authorizedFileAction: PendingFileAction? = null,
    val pendingOpenUriString: String? = null,
    val circuitSessionId: Long = 0L
)

class AppViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    companion object {
        private const val KEY_IS_GUEST = "app_is_guest"
        private const val KEY_SHOW_SPLASH = "app_show_splash"
        private const val KEY_PENDING_MIGRATION_USER = "app_pending_migration_user"
        private const val KEY_SCREEN = "app_screen"
        private const val KEY_PROJECT_NAME = "app_project_name"
        private const val KEY_HOME_TAB = "app_home_tab"
        private const val KEY_OPEN_CHOOSER = "app_open_chooser"
        private const val KEY_SHOW_FILE_SEC = "app_show_file_sec"
        private const val KEY_PENDING_FILE_ACTION = "app_pending_file_action"
        private const val KEY_PENDING_OPEN_URI = "app_pending_open_uri"
        private const val KEY_CIRCUIT_SESSION_ID = "app_circuit_session_id"
    }

    val store = Store(application)
    val appState = AppState()
    val circuit = Circuit()
    val history = History()

    private val _uiState = MutableStateFlow(
        AppUiState(
            pendingMigrationUsername = savedStateHandle.get<String>(KEY_PENDING_MIGRATION_USER),
            isGuest = savedStateHandle.get<Boolean>(KEY_IS_GUEST) ?: false,
            showSplash = savedStateHandle.get<Boolean>(KEY_SHOW_SPLASH) ?: true,
            screen = savedStateHandle.get<String>(KEY_SCREEN) ?: "home",
            projectName = savedStateHandle.get<String>(KEY_PROJECT_NAME) ?: "",
            homeTab = savedStateHandle.get<Int>(KEY_HOME_TAB) ?: 0,
            openNewChooserOnHome = savedStateHandle.get<Boolean>(KEY_OPEN_CHOOSER) ?: false,
            showGlobalFileSecurity = savedStateHandle.get<Boolean>(KEY_SHOW_FILE_SEC) ?: false,
            pendingFileAction = savedStateHandle.get<String>(KEY_PENDING_FILE_ACTION)
                ?.let { runCatching { PendingFileAction.valueOf(it) }.getOrNull() },
            pendingOpenUriString = savedStateHandle.get<String>(KEY_PENDING_OPEN_URI),
            circuitSessionId = savedStateHandle.get<Long>(KEY_CIRCUIT_SESSION_ID) ?: 0L
        )
    )
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<AppEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<AppEvent> = _events.asSharedFlow()

    private val _recoveredCopiedGroupJson = MutableStateFlow<String?>(null)
    val recoveredCopiedGroupJson: StateFlow<String?> = _recoveredCopiedGroupJson.asStateFlow()

    init {
        viewModelScope.launch {
            if (!store.isReady) {
                store.awaitReady()
            }
            val (activeUser, savedPendingMigration) = withContext(Dispatchers.IO) {
                seedDemosIfEmpty()
                val user = store.currentUser()
                val pending = savedStateHandle.get<String>(KEY_PENDING_MIGRATION_USER)
                    ?: user?.takeIf { store.userByUsername(it)?.isLegacyUnverified() == true }
                user to pending
            }
            val savedGuest = savedStateHandle.get<Boolean>(KEY_IS_GUEST) ?: false
            val hasSplashSaved = savedStateHandle.contains(KEY_SHOW_SPLASH)
            // Always show SplashScreen on every fresh app launch
            val restoredSplash = if (hasSplashSaved) {
                savedStateHandle.get<Boolean>(KEY_SHOW_SPLASH) ?: true
            } else {
                true
            }
            val restoredScreen = savedStateHandle.get<String>(KEY_SCREEN) ?: "home"
            var restoredName = savedStateHandle.get<String>(KEY_PROJECT_NAME) ?: ""
            val restoredTab = savedStateHandle.get<Int>(KEY_HOME_TAB) ?: 0

            // Restore active schematic, undo/redo stacks, and copied clipboard group after process death
            if (restoredScreen == "editor" && circuit.nodes.isEmpty()) {
                val snapshot = withContext(Dispatchers.IO) { store.loadEditorRecoverySnapshot() }
                if (snapshot != null && snapshot.circuitData.isNotBlank()) {
                    circuit.load(snapshot.circuitData)
                    history.restoreStacks(snapshot.undoStack, snapshot.redoStack)
                    if (restoredName.isBlank()) restoredName = snapshot.projectName
                    _recoveredCopiedGroupJson.value = snapshot.copiedGroupJson
                } else if (restoredName.isNotBlank()) {
                    val savedData = withContext(Dispatchers.IO) { store.read(restoredName) }
                    if (savedData.isNotBlank()) {
                        circuit.load(savedData)
                    }
                }
            }

            savedStateHandle[KEY_SHOW_SPLASH] = restoredSplash
            savedStateHandle[KEY_PENDING_MIGRATION_USER] = savedPendingMigration
            savedStateHandle[KEY_PROJECT_NAME] = restoredName
            appState.screen = restoredScreen
            appState.name = restoredName
            appState.tab = restoredTab

            _uiState.update { cur ->
                cur.copy(
                    storeReady = true,
                    activeUser = activeUser,
                    pendingMigrationUsername = savedPendingMigration,
                    isGuest = savedGuest,
                    showSplash = restoredSplash,
                    screen = restoredScreen,
                    projectName = restoredName,
                    homeTab = restoredTab,
                    themePref = store.darkPref(),
                    selectedPalette = AppPalette.fromId(store.paletteId()),
                    storageMode = store.storageMode(),
                    externalFolderName = store.externalFolderLabel(),
                    showGrid = store.showGrid(),
                    followSystem = store.followSystemPref(),
                    selectedLanguage = AppLanguage.fromCode(store.languagePref()),
                    permTick = cur.permTick + 1,
                    fileSaveAuthorized = store.isFileSaveAuthorized(),
                    hasExternalFolderPerm = store.hasValidExternalFolderPermission(),
                    notifPermGranted = store.hasNotificationPermission(),
                    cameraPermGranted = store.hasCameraPermission(),
                    micPermGranted = store.hasMicrophonePermission()
                )
            }
        }
    }

    private fun seedDemosIfEmpty() {
        if (store.names().isEmpty() && store.canCurrentAccountSave()) {
            listOf("SR latch" to "SR", "Full adder" to "FULLADD", "Half adder" to "HALF").forEach { (n, k) ->
                val c = Circuit()
                buildDemo(c, k)
                store.save(n, c.serialize())
            }
        }
    }

    private fun refreshAppearanceFromStore() {
        _uiState.update { cur ->
            cur.copy(
                themePref = store.darkPref(),
                selectedPalette = AppPalette.fromId(store.paletteId()),
                storageMode = store.storageMode(),
                externalFolderName = store.externalFolderLabel(),
                showGrid = store.showGrid(),
                followSystem = store.followSystemPref(),
                selectedLanguage = AppLanguage.fromCode(store.languagePref()),
                fileSaveAuthorized = store.isFileSaveAuthorized(),
                hasExternalFolderPerm = store.hasValidExternalFolderPermission(),
                notifPermGranted = store.hasNotificationPermission(),
                cameraPermGranted = store.hasCameraPermission(),
                micPermGranted = store.hasMicrophonePermission(),
                permTick = cur.permTick + 1
            )
        }
    }

    fun setPendingOpenUri(uri: Uri?) {
        val raw = uri?.toString()
        savedStateHandle[KEY_PENDING_OPEN_URI] = raw
        _uiState.update { it.copy(pendingOpenUriString = raw) }
    }

    fun clearRecoveredCopiedGroup() {
        _recoveredCopiedGroupJson.value = null
    }

    fun persistRecoverySnapshot(copiedGroupJson: String? = null) {
        if (_uiState.value.screen != "editor") return
        val (undo, redo) = history.exportStacks()
        store.saveEditorRecoverySnapshot(
            Store.EditorRecoverySnapshot(
                circuitData = circuit.serialize(),
                undoStack = undo,
                redoStack = redo,
                copiedGroupJson = copiedGroupJson,
                projectName = _uiState.value.projectName
            )
        )
    }

    fun setHomeTab(tab: Int) {
        val clamped = tab.coerceIn(0, 2)
        appState.tab = clamped
        savedStateHandle[KEY_HOME_TAB] = clamped
        _uiState.update { it.copy(homeTab = clamped) }
    }

    fun setProjectName(name: String) {
        appState.name = name
        savedStateHandle[KEY_PROJECT_NAME] = name
        _uiState.update { it.copy(projectName = name) }
        if (_uiState.value.screen == "editor") {
            persistRecoverySnapshot()
        }
    }

    fun openProjectInEditor(name: String, data: String) {
        circuit.load(data)
        history.clear()
        val nextSessionId = _uiState.value.circuitSessionId + 1L
        appState.name = name
        appState.screen = "editor"
        savedStateHandle[KEY_PROJECT_NAME] = name
        savedStateHandle[KEY_SCREEN] = "editor"
        savedStateHandle[KEY_CIRCUIT_SESSION_ID] = nextSessionId
        _uiState.update { it.copy(projectName = name, screen = "editor", circuitSessionId = nextSessionId) }
        persistRecoverySnapshot(null)
    }

    fun enterEditorAfterHomeCreation(name: String) {
        val nextSessionId = _uiState.value.circuitSessionId + 1L
        appState.name = name
        appState.screen = "editor"
        savedStateHandle[KEY_PROJECT_NAME] = name
        savedStateHandle[KEY_SCREEN] = "editor"
        savedStateHandle[KEY_CIRCUIT_SESSION_ID] = nextSessionId
        _uiState.update { it.copy(projectName = name, screen = "editor", circuitSessionId = nextSessionId) }
        persistRecoverySnapshot(null)
    }

    fun exitEditorToHome(saveIfAllowed: Boolean = true) {
        val name = _uiState.value.projectName
        if (saveIfAllowed && name.isNotBlank() && store.canCurrentAccountSave() && store.canSaveForCurrentMode()) {
            store.save(name, circuit.serialize())
        }
        store.clearEditorRecoverySnapshot()
        appState.screen = "home"
        savedStateHandle[KEY_SCREEN] = "home"
        _uiState.update { it.copy(screen = "home") }
    }

    fun consumeInitialChooser() {
        savedStateHandle[KEY_OPEN_CHOOSER] = false
        _uiState.update { it.copy(openNewChooserOnHome = false) }
    }

    fun handleExternalOpenDocument(text: String?, resolvedName: String) {
        if (isValidCircuitDocument(text)) {
            val wasUnauthenticated = _uiState.value.activeUser == null && !_uiState.value.isGuest
            val nextSessionId = _uiState.value.circuitSessionId + 1L
            if (wasUnauthenticated) {
                savedStateHandle[KEY_IS_GUEST] = true
            }
            savedStateHandle[KEY_SHOW_SPLASH] = false
            savedStateHandle[KEY_PROJECT_NAME] = resolvedName
            savedStateHandle[KEY_SCREEN] = "editor"
            savedStateHandle[KEY_CIRCUIT_SESSION_ID] = nextSessionId
            history.clear()
            circuit.load(text!!)
            appState.name = resolvedName
            appState.screen = "editor"
            _uiState.update {
                it.copy(
                    isGuest = it.isGuest || wasUnauthenticated,
                    showSplash = false,
                    projectName = resolvedName,
                    screen = "editor",
                    circuitSessionId = nextSessionId
                )
            }
            persistRecoverySnapshot(null)
            _events.tryEmit(AppEvent.ImportedCircuitToast)
        } else {
            _events.tryEmit(AppEvent.InvalidCircuitFileToast)
        }
        setPendingOpenUri(null)
    }

    fun requestFileSaveAuth(action: PendingFileAction) {
        if (!store.canCurrentAccountSave()) {
            setPendingFileAction(null)
            _events.tryEmit(AppEvent.PermDisabledSaveToast)
        } else if (store.canSaveForCurrentMode()) {
            _uiState.update { it.copy(authorizedFileAction = action) }
        } else {
            setPendingFileAction(action)
            setShowGlobalFileSecurity(true)
        }
    }

    fun authorizeFileAccessDialog() {
        setPendingFileAction(null)
        setShowGlobalFileSecurity(true)
    }

    fun consumeAuthorizedFileAction() {
        _uiState.update { it.copy(authorizedFileAction = null) }
    }

    private fun setPendingFileAction(action: PendingFileAction?) {
        savedStateHandle[KEY_PENDING_FILE_ACTION] = action?.name
        _uiState.update { it.copy(pendingFileAction = action) }
    }

    private fun setShowGlobalFileSecurity(show: Boolean) {
        savedStateHandle[KEY_SHOW_FILE_SEC] = show
        _uiState.update { it.copy(showGlobalFileSecurity = show) }
    }

    fun onStartExternalFolderAuth() {
        setShowGlobalFileSecurity(false)
        _events.tryEmit(AppEvent.LaunchFolderPicker)
    }

    fun onExternalFolderPicked(uri: Uri?) {
        val pending = _uiState.value.pendingFileAction
        if (uri != null) {
            store.setExternalTreeUri(uri)
            store.setStorageMode(StorageMode.EXTERNAL)
            val label = store.externalFolderLabel()
            setPendingFileAction(null)
            _uiState.update {
                it.copy(
                    storageMode = StorageMode.EXTERNAL,
                    externalFolderName = label,
                    fileSaveAuthorized = store.isFileSaveAuthorized(),
                    hasExternalFolderPerm = store.hasValidExternalFolderPermission(),
                    permTick = it.permTick + 1,
                    authorizedFileAction = pending
                )
            }
            _events.tryEmit(AppEvent.ExternalFolderSelectedToast(label))
        } else {
            setPendingFileAction(null)
        }
    }

    fun onAppStorageAuthorized() {
        val pending = _uiState.value.pendingFileAction
        setShowGlobalFileSecurity(false)
        store.setStorageMode(StorageMode.APP)
        store.setFileSaveAuthorized(true)
        val label = store.externalFolderLabel()
        setPendingFileAction(null)
        _uiState.update {
            it.copy(
                storageMode = StorageMode.APP,
                externalFolderName = label,
                fileSaveAuthorized = store.isFileSaveAuthorized(),
                hasExternalFolderPerm = store.hasValidExternalFolderPermission(),
                permTick = it.permTick + 1,
                authorizedFileAction = pending
            )
        }
        _events.tryEmit(AppEvent.FileAccessAuthorizedToast)
    }

    fun onDenyFileSecurity() {
        val hadPending = _uiState.value.pendingFileAction != null
        setShowGlobalFileSecurity(false)
        setPendingFileAction(null)
        if (hadPending) {
            _events.tryEmit(AppEvent.SaveBlockedNoPermToast)
        }
    }

    fun revokeFileAccess() {
        store.revokeFileAccessPermissions()
        _uiState.update {
            it.copy(
                storageMode = StorageMode.APP,
                externalFolderName = store.externalFolderLabel(),
                fileSaveAuthorized = store.isFileSaveAuthorized(),
                hasExternalFolderPerm = store.hasValidExternalFolderPermission(),
                permTick = it.permTick + 1
            )
        }
        _events.tryEmit(AppEvent.FileAccessRevokedToast)
    }

    fun refreshPermissions() {
        _uiState.update {
            it.copy(
                notifPermGranted = store.hasNotificationPermission(),
                cameraPermGranted = store.hasCameraPermission(),
                micPermGranted = store.hasMicrophonePermission(),
                fileSaveAuthorized = store.isFileSaveAuthorized(),
                hasExternalFolderPerm = store.hasValidExternalFolderPermission(),
                permTick = it.permTick + 1
            )
        }
    }

    fun toggleTheme(currentEffectiveDark: Boolean) {
        val nextDark = !currentEffectiveDark
        if (_uiState.value.followSystem) {
            store.setFollowSystemPref(false)
        }
        val nextPref = if (nextDark) 1 else 0
        store.setDark(nextDark)
        _uiState.update { it.copy(followSystem = false, themePref = nextPref) }
    }

    fun toggleGrid(enabled: Boolean) {
        store.setShowGrid(enabled)
        _uiState.update { it.copy(showGrid = enabled) }
    }

    fun toggleFollowSystem(enabled: Boolean) {
        store.setFollowSystemPref(enabled)
        _uiState.update { it.copy(followSystem = enabled) }
    }

    fun changeLanguage(lang: AppLanguage) {
        if (_uiState.value.followSystem) {
            store.setFollowSystemPref(false)
        }
        store.setLanguagePref(lang.code)
        _uiState.update { it.copy(followSystem = false, selectedLanguage = lang) }
    }

    fun quickToggleLanguage(currentEffectiveLanguage: AppLanguage) {
        val next = if (currentEffectiveLanguage == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
        changeLanguage(next)
    }

    fun changePalette(palette: AppPalette) {
        store.setPaletteId(palette.id)
        _uiState.update { it.copy(selectedPalette = palette) }
    }

    fun changeStorageMode(mode: StorageMode) {
        if (mode == StorageMode.EXTERNAL && !store.hasValidExternalFolderPermission()) {
            _events.tryEmit(AppEvent.ChooseExternalFolderToast)
            setPendingFileAction(null)
            _events.tryEmit(AppEvent.LaunchFolderPicker)
        } else {
            store.setStorageMode(mode)
            _uiState.update {
                it.copy(
                    storageMode = mode,
                    fileSaveAuthorized = store.isFileSaveAuthorized(),
                    hasExternalFolderPerm = store.hasValidExternalFolderPermission(),
                    permTick = it.permTick + 1
                )
            }
        }
    }

    fun onSplashContinueAsGuest(tab: Int = 0, openChooser: Boolean = false) {
        val acct = store.currentUserAccount()
        val hasVerifiedActiveUser = acct != null && !acct.isLegacyUnverified()
        val hasLegacyActiveUser = acct != null && acct.isLegacyUnverified()
        if (hasLegacyActiveUser) {
            startPendingMigration(acct!!.username)
            return
        }
        seedDemosIfEmpty()
        appState.tab = tab
        appState.screen = "home"
        val enterGuest = !hasVerifiedActiveUser
        savedStateHandle[KEY_IS_GUEST] = enterGuest
        savedStateHandle[KEY_SHOW_SPLASH] = false
        savedStateHandle[KEY_PENDING_MIGRATION_USER] = null
        savedStateHandle[KEY_HOME_TAB] = tab
        savedStateHandle[KEY_SCREEN] = "home"
        savedStateHandle[KEY_OPEN_CHOOSER] = openChooser
        _uiState.update {
            it.copy(
                isGuest = enterGuest,
                showSplash = false,
                pendingMigrationUsername = null,
                homeTab = tab,
                screen = "home",
                openNewChooserOnHome = openChooser,
                activeUser = store.currentUser()
            )
        }
        refreshAppearanceFromStore()
    }

    fun onExploreFromSplash() {
        savedStateHandle[KEY_SHOW_SPLASH] = false
        _uiState.update { it.copy(showSplash = false) }
    }

    fun onBackToSplash() {
        savedStateHandle[KEY_SHOW_SPLASH] = true
        _uiState.update { it.copy(showSplash = true) }
    }

    fun onLoginContinueAsGuest() {
        store.logout()
        seedDemosIfEmpty()
        appState.tab = 0
        appState.screen = "home"
        savedStateHandle[KEY_IS_GUEST] = true
        savedStateHandle[KEY_SHOW_SPLASH] = false
        savedStateHandle[KEY_PENDING_MIGRATION_USER] = null
        savedStateHandle[KEY_HOME_TAB] = 0
        savedStateHandle[KEY_SCREEN] = "home"
        savedStateHandle[KEY_OPEN_CHOOSER] = false
        _uiState.update {
            it.copy(
                isGuest = true,
                showSplash = false,
                pendingMigrationUsername = null,
                activeUser = null,
                homeTab = 0,
                screen = "home",
                openNewChooserOnHome = false
            )
        }
        refreshAppearanceFromStore()
    }

    fun startPendingMigration(username: String) {
        savedStateHandle[KEY_PENDING_MIGRATION_USER] = username
        savedStateHandle[KEY_SHOW_SPLASH] = false
        savedStateHandle[KEY_IS_GUEST] = false
        _uiState.update {
            it.copy(
                pendingMigrationUsername = username,
                showSplash = false,
                isGuest = false
            )
        }
    }

    fun clearPendingMigrationAndSignOut() {
        store.logout()
        savedStateHandle[KEY_PENDING_MIGRATION_USER] = null
        savedStateHandle[KEY_IS_GUEST] = false
        savedStateHandle[KEY_SHOW_SPLASH] = false
        _uiState.update {
            it.copy(
                pendingMigrationUsername = null,
                activeUser = null,
                isGuest = false,
                showSplash = false
            )
        }
        refreshAppearanceFromStore()
    }

    fun onAuthenticated() {
        val currentAcct = store.currentUserAccount()
        if (currentAcct != null && currentAcct.isLegacyUnverified()) {
            startPendingMigration(currentAcct.username)
            return
        }
        seedDemosIfEmpty()
        appState.screen = "home"
        savedStateHandle[KEY_IS_GUEST] = false
        savedStateHandle[KEY_SHOW_SPLASH] = false
        savedStateHandle[KEY_PENDING_MIGRATION_USER] = null
        savedStateHandle[KEY_SCREEN] = "home"
        _uiState.update {
            it.copy(
                isGuest = false,
                showSplash = false,
                pendingMigrationUsername = null,
                screen = "home",
                activeUser = store.currentUser(),
                permTick = it.permTick + 1
            )
        }
        refreshAppearanceFromStore()
    }

    fun switchToUserAccount(targetUsername: String) {
        if (_uiState.value.screen != "home" &&
            _uiState.value.projectName.isNotBlank() &&
            store.canCurrentAccountSave() &&
            store.canSaveForCurrentMode()
        ) {
            store.save(_uiState.value.projectName, circuit.serialize())
        }
        if (store.switchUser(targetUsername)) {
            store.clearEditorRecoverySnapshot()
            history.clear()
            circuit.clearAll()
            seedDemosIfEmpty()
            appState.name = ""
            appState.screen = "home"
            savedStateHandle[KEY_PROJECT_NAME] = ""
            savedStateHandle[KEY_SCREEN] = "home"
            savedStateHandle[KEY_IS_GUEST] = false
            savedStateHandle[KEY_SHOW_SPLASH] = false
            _uiState.update {
                it.copy(
                    projectName = "",
                    screen = "home",
                    isGuest = false,
                    showSplash = false,
                    activeUser = store.currentUser()
                )
            }
            refreshAppearanceFromStore()
            _events.tryEmit(AppEvent.SwitchedAccountToast(targetUsername))
        }
    }

    fun switchToLogin() {
        if (_uiState.value.screen != "home" &&
            _uiState.value.projectName.isNotBlank() &&
            store.canCurrentAccountSave() &&
            store.canSaveForCurrentMode()
        ) {
            store.save(_uiState.value.projectName, circuit.serialize())
        }
        store.clearEditorRecoverySnapshot()
        store.logout()
        appState.name = ""
        appState.tab = 0
        appState.screen = "home"
        savedStateHandle[KEY_PROJECT_NAME] = ""
        savedStateHandle[KEY_HOME_TAB] = 0
        savedStateHandle[KEY_SCREEN] = "home"
        savedStateHandle[KEY_IS_GUEST] = false
        savedStateHandle[KEY_SHOW_SPLASH] = false
        _uiState.update {
            it.copy(
                projectName = "",
                homeTab = 0,
                screen = "home",
                isGuest = false,
                activeUser = null,
                showSplash = false
            )
        }
        refreshAppearanceFromStore()
    }

    fun requireLoginFromGuest() {
        if (_uiState.value.screen != "home" &&
            _uiState.value.projectName.isNotBlank() &&
            store.canCurrentAccountSave() &&
            store.canSaveForCurrentMode()
        ) {
            store.save(_uiState.value.projectName, circuit.serialize())
        }
        store.clearEditorRecoverySnapshot()
        appState.tab = 0
        appState.screen = "home"
        savedStateHandle[KEY_HOME_TAB] = 0
        savedStateHandle[KEY_SCREEN] = "home"
        savedStateHandle[KEY_IS_GUEST] = false
        savedStateHandle[KEY_SHOW_SPLASH] = false
        _uiState.update {
            it.copy(
                homeTab = 0,
                screen = "home",
                isGuest = false,
                activeUser = null,
                showSplash = false
            )
        }
        refreshAppearanceFromStore()
    }

    fun logout() {
        if (_uiState.value.screen != "home" &&
            _uiState.value.projectName.isNotBlank() &&
            store.canCurrentAccountSave() &&
            store.canSaveForCurrentMode()
        ) {
            store.save(_uiState.value.projectName, circuit.serialize())
        }
        store.clearEditorRecoverySnapshot()
        store.logout()
        appState.name = ""
        appState.tab = 0
        appState.screen = "home"
        savedStateHandle[KEY_PROJECT_NAME] = ""
        savedStateHandle[KEY_HOME_TAB] = 0
        savedStateHandle[KEY_SCREEN] = "home"
        savedStateHandle[KEY_IS_GUEST] = false
        savedStateHandle[KEY_SHOW_SPLASH] = false
        _uiState.update {
            it.copy(
                projectName = "",
                homeTab = 0,
                screen = "home",
                isGuest = false,
                activeUser = null,
                showSplash = false
            )
        }
        refreshAppearanceFromStore()
    }

    fun deleteCurrentAccount() {
        val target = store.currentUser()
        if (target != null && store.deleteAccount(target)) {
            store.clearEditorRecoverySnapshot()
            history.clear()
            circuit.clearAll()
            appState.name = ""
            appState.tab = 0
            appState.screen = "home"
            savedStateHandle[KEY_PROJECT_NAME] = ""
            savedStateHandle[KEY_HOME_TAB] = 0
            savedStateHandle[KEY_SCREEN] = "home"
            savedStateHandle[KEY_IS_GUEST] = false
            savedStateHandle[KEY_SHOW_SPLASH] = false
            _uiState.update {
                it.copy(
                    projectName = "",
                    homeTab = 0,
                    screen = "home",
                    isGuest = false,
                    activeUser = null,
                    showSplash = false
                )
            }
            refreshAppearanceFromStore()
            _events.tryEmit(AppEvent.AccountDeletedToast)
        }
    }
}
