package com.legendAhmed.logiclab

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.legendAhmed.logiclab.core.localization.AppLanguage
import com.legendAhmed.logiclab.core.localization.LocalAppLanguage
import com.legendAhmed.logiclab.core.localization.LocalAppStrings
import com.legendAhmed.logiclab.core.localization.stringsFor
import com.legendAhmed.logiclab.ui.dialogs.FileSecurityPermissionDialog
import com.legendAhmed.logiclab.ui.screens.EditorScreen
import com.legendAhmed.logiclab.ui.screens.HomeScreen
import com.legendAhmed.logiclab.ui.screens.LoginScreen
import com.legendAhmed.logiclab.ui.screens.SplashScreen
import com.legendAhmed.logiclab.ui.theme.LogicLabTheme
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.viewmodel.AppEvent
import com.legendAhmed.logiclab.ui.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    private val appViewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            extractOpenUri(intent)?.let { appViewModel.setPendingOpenUri(it) }
        }
        setContent {
            App(appViewModel = appViewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractOpenUri(intent)?.let { appViewModel.setPendingOpenUri(it) }
    }

    private fun extractOpenUri(intent: Intent?): Uri? {
        if (intent == null) return null
        if (intent.action == Intent.ACTION_VIEW) {
            return intent.data ?: intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri
        }
        return null
    }
}

private fun resolveUriDisplayName(ctx: android.content.Context, uri: Uri, fallback: String): String {
    val queried = runCatching {
        ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) cursor.getString(idx) else null
            } else null
        }
    }.getOrNull()
    val rawName = queried ?: uri.lastPathSegment?.substringAfterLast('/')
    val stripped = rawName
        ?.removeSuffix(".md")
        ?.removeSuffix(".MD")
        ?.removeSuffix(".logiclab")
        ?.removeSuffix(".txt")
        ?.trim()
    return if (!stripped.isNullOrBlank()) stripped else fallback
}

@Composable
fun App(appViewModel: AppViewModel) {
    val ctx = LocalContext.current
    val config = LocalConfiguration.current
    val sysDark = isSystemInDarkTheme()
    val systemIsArabic = config.locales[0]?.language?.equals("ar", ignoreCase = true) == true
    val sysFontWeightAdj = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) config.fontWeightAdjustment else 0

    val state by appViewModel.uiState.collectAsStateWithLifecycle()
    val recoveredCopiedJson by appViewModel.recoveredCopiedGroupJson.collectAsStateWithLifecycle()
    val store = appViewModel.store

    val effectiveDark = if (state.followSystem) {
        sysDark
    } else {
        when (state.themePref) {
            1 -> true
            0 -> false
            else -> sysDark
        }
    }
    val effectiveLanguage = if (state.followSystem) {
        if (systemIsArabic) AppLanguage.AR else AppLanguage.EN
    } else {
        state.selectedLanguage
    }
    val effectiveLayoutDir = if (effectiveLanguage == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    val appStrings = remember(effectiveLanguage) { stringsFor(effectiveLanguage) }
    val latestStrings by rememberUpdatedState(appStrings)
    val pal = remember(effectiveDark, state.selectedPalette) { Pal(effectiveDark, state.selectedPalette) }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        appViewModel.onExternalFolderPicked(uri)
    }

    LaunchedEffect(appViewModel) {
        appViewModel.events.collect { event ->
            val s = latestStrings
            when (event) {
                AppEvent.LaunchFolderPicker -> folderPickerLauncher.launch(null)
                AppEvent.PermDisabledSaveToast ->
                    Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
                AppEvent.ImportedCircuitToast ->
                    Toast.makeText(ctx, s.importedCircuitToast, Toast.LENGTH_SHORT).show()
                AppEvent.InvalidCircuitFileToast ->
                    Toast.makeText(ctx, s.invalidCircuitFile, Toast.LENGTH_SHORT).show()
                AppEvent.AccountDeletedToast ->
                    Toast.makeText(ctx, s.accountDeletedToast, Toast.LENGTH_SHORT).show()
                AppEvent.FileAccessAuthorizedToast ->
                    Toast.makeText(ctx, s.fileAccessAuthorizedToast, Toast.LENGTH_SHORT).show()
                AppEvent.FileAccessRevokedToast ->
                    Toast.makeText(ctx, s.fileAccessRevokedToast, Toast.LENGTH_SHORT).show()
                AppEvent.SaveBlockedNoPermToast ->
                    Toast.makeText(ctx, s.saveBlockedNoPermToast, Toast.LENGTH_SHORT).show()
                AppEvent.ChooseExternalFolderToast ->
                    Toast.makeText(ctx, s.chooseExternalFolderToast, Toast.LENGTH_SHORT).show()
                is AppEvent.ExternalFolderSelectedToast ->
                    Toast.makeText(ctx, s.externalSub(event.folderLabel), Toast.LENGTH_SHORT).show()
                is AppEvent.SwitchedAccountToast ->
                    Toast.makeText(ctx, s.switchedAccountToast(event.username), Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(state.pendingOpenUriString, state.storeReady) {
        val uriStr = state.pendingOpenUriString ?: return@LaunchedEffect
        if (!state.storeReady) return@LaunchedEffect
        val uri = runCatching { Uri.parse(uriStr) }.getOrNull()
        val text = uri?.let {
            runCatching {
                ctx.contentResolver.openInputStream(it)?.bufferedReader()?.use { r -> r.readText() }
            }.getOrNull()
        }
        val name = uri?.let { resolveUriDisplayName(ctx, it, appStrings.untitledCircuit) }
            ?: appStrings.untitledCircuit
        appViewModel.handleExternalOpenDocument(text, name)
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        appViewModel.refreshPermissions()
        val ok = granted || store.hasNotificationPermission()
        Toast.makeText(
            ctx,
            if (ok) latestStrings.notifPermissionGrantedToast else latestStrings.notifPermissionDeniedToast,
            Toast.LENGTH_SHORT
        ).show()
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !store.hasNotificationPermission()) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            appViewModel.refreshPermissions()
            Toast.makeText(ctx, appStrings.notifPermissionGrantedToast, Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        appViewModel.refreshPermissions()
        val ok = granted || store.hasCameraPermission()
        Toast.makeText(
            ctx,
            if (ok) latestStrings.cameraPermGrantedToast else latestStrings.cameraPermDeniedToast,
            Toast.LENGTH_SHORT
        ).show()
    }

    val requestCameraPermission: () -> Unit = {
        if (!store.hasCameraPermission()) {
            cameraPermLauncher.launch(Manifest.permission.CAMERA)
        } else {
            appViewModel.refreshPermissions()
            Toast.makeText(ctx, appStrings.cameraPermGrantedToast, Toast.LENGTH_SHORT).show()
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        appViewModel.refreshPermissions()
        val ok = granted || store.hasMicrophonePermission()
        Toast.makeText(
            ctx,
            if (ok) latestStrings.micPermGrantedToast else latestStrings.micPermDeniedToast,
            Toast.LENGTH_SHORT
        ).show()
    }

    val requestMicrophonePermission: () -> Unit = {
        if (!store.hasMicrophonePermission()) {
            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
        } else {
            appViewModel.refreshPermissions()
            Toast.makeText(ctx, appStrings.micPermGrantedToast, Toast.LENGTH_SHORT).show()
        }
    }

    LogicLabTheme(
        dark = effectiveDark,
        palette = state.selectedPalette,
        followSystem = state.followSystem,
        fontWeightAdjustment = sysFontWeightAdj
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides effectiveLayoutDir,
            LocalAppLanguage provides effectiveLanguage,
            LocalAppStrings provides appStrings
        ) {
            Box(Modifier.fillMaxSize().background(pal.bg)) {
                if (!state.storeReady) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = pal.primary)
                    }
                } else if (state.activeUser == null && !state.isGuest && state.showSplash) {
                    SplashScreen(
                        pal = pal,
                        onToggleLanguage = { appViewModel.quickToggleLanguage(effectiveLanguage) },
                        onNewCircuit = { appViewModel.onSplashContinueAsGuest(tab = 0, openChooser = true) },
                        onOpenProject = { appViewModel.onSplashContinueAsGuest(tab = 0, openChooser = false) },
                        onOpenIcLibrary = { appViewModel.onSplashContinueAsGuest(tab = 1, openChooser = false) },
                        onExplore = appViewModel::onExploreFromSplash
                    )
                } else if (state.activeUser == null && !state.isGuest) {
                    LoginScreen(
                        store = store,
                        pal = pal,
                        selectedPalette = state.selectedPalette,
                        storageMode = state.storageMode,
                        externalFolderName = state.externalFolderName,
                        showGrid = state.showGrid,
                        followSystem = state.followSystem,
                        selectedLanguage = state.selectedLanguage,
                        fileSaveAuthorized = state.fileSaveAuthorized,
                        hasExternalFolderPerm = state.hasExternalFolderPerm,
                        notifPermissionGranted = state.notifPermGranted,
                        cameraPermissionGranted = state.cameraPermGranted,
                        micPermissionGranted = state.micPermGranted,
                        onTheme = { appViewModel.toggleTheme(effectiveDark) },
                        onToggleGrid = appViewModel::toggleGrid,
                        onToggleFollowSystem = appViewModel::toggleFollowSystem,
                        onSelectLanguage = appViewModel::changeLanguage,
                        onQuickToggleLanguage = { appViewModel.quickToggleLanguage(effectiveLanguage) },
                        onSelectPalette = appViewModel::changePalette,
                        onSelectStorageMode = appViewModel::changeStorageMode,
                        onPickExternalFolder = { folderPickerLauncher.launch(null) },
                        onAuthorizeFileAccess = appViewModel::authorizeFileAccessDialog,
                        onRevokeFileAccess = appViewModel::revokeFileAccess,
                        onRequestNotificationPermission = requestNotificationPermission,
                        onRequestCameraPermission = requestCameraPermission,
                        onRequestMicrophonePermission = requestMicrophonePermission,
                        onBackToSplash = appViewModel::onBackToSplash,
                        onContinueAsGuest = appViewModel::onLoginContinueAsGuest,
                        onAuthenticated = appViewModel::onAuthenticated
                    )
                } else if (state.screen == "home") {
                    HomeScreen(
                        app = appViewModel.appState,
                        circuit = appViewModel.circuit,
                        history = appViewModel.history,
                        store = store,
                        pal = pal,
                        selectedPalette = state.selectedPalette,
                        storageMode = state.storageMode,
                        externalFolderName = state.externalFolderName,
                        showGrid = state.showGrid,
                        followSystem = state.followSystem,
                        selectedLanguage = state.selectedLanguage,
                        homeTab = state.homeTab,
                        isGuest = state.isGuest,
                        initialChooserOpen = state.openNewChooserOnHome,
                        fileSaveAuthorized = state.fileSaveAuthorized,
                        hasExternalFolderPerm = state.hasExternalFolderPerm,
                        notifPermissionGranted = state.notifPermGranted,
                        cameraPermissionGranted = state.cameraPermGranted,
                        micPermissionGranted = state.micPermGranted,
                        authorizedFileAction = state.authorizedFileAction,
                        onConsumeAuthorizedFileAction = appViewModel::consumeAuthorizedFileAction,
                        onConsumedInitialChooser = appViewModel::consumeInitialChooser,
                        onSelectHomeTab = appViewModel::setHomeTab,
                        onOpenProjectInEditor = appViewModel::openProjectInEditor,
                        onEnterEditorAfterCreate = appViewModel::enterEditorAfterHomeCreation,
                        onTheme = { appViewModel.toggleTheme(effectiveDark) },
                        onToggleGrid = appViewModel::toggleGrid,
                        onToggleFollowSystem = appViewModel::toggleFollowSystem,
                        onSelectLanguage = appViewModel::changeLanguage,
                        onQuickToggleLanguage = { appViewModel.quickToggleLanguage(effectiveLanguage) },
                        onSelectPalette = appViewModel::changePalette,
                        onSelectStorageMode = appViewModel::changeStorageMode,
                        onPickExternalFolder = { folderPickerLauncher.launch(null) },
                        onAuthorizeFileAccess = appViewModel::authorizeFileAccessDialog,
                        onRevokeFileAccess = appViewModel::revokeFileAccess,
                        onRequestNotificationPermission = requestNotificationPermission,
                        onRequestCameraPermission = requestCameraPermission,
                        onRequestMicrophonePermission = requestMicrophonePermission,
                        onPermissionsChanged = appViewModel::refreshPermissions,
                        onRequireFileSaveAuth = appViewModel::requestFileSaveAuth,
                        onSwitchUser = appViewModel::switchToUserAccount,
                        onSwitchToLogin = appViewModel::switchToLogin,
                        onRequireLogin = appViewModel::requireLoginFromGuest,
                        onLogout = appViewModel::logout,
                        onDeleteAccount = appViewModel::deleteCurrentAccount
                    )
                } else {
                    EditorScreen(
                        app = appViewModel.appState,
                        circuit = appViewModel.circuit,
                        history = appViewModel.history,
                        store = store,
                        pal = pal,
                        selectedPalette = state.selectedPalette,
                        storageMode = state.storageMode,
                        externalFolderName = state.externalFolderName,
                        showGrid = state.showGrid,
                        followSystem = state.followSystem,
                        selectedLanguage = state.selectedLanguage,
                        projectName = state.projectName,
                        circuitSessionId = state.circuitSessionId,
                        recoveredCopiedGroupJson = recoveredCopiedJson,
                        isGuest = state.isGuest,
                        fileSaveAuthorized = state.fileSaveAuthorized,
                        hasExternalFolderPerm = state.hasExternalFolderPerm,
                        notifPermissionGranted = state.notifPermGranted,
                        cameraPermissionGranted = state.cameraPermGranted,
                        micPermissionGranted = state.micPermGranted,
                        authorizedFileAction = state.authorizedFileAction,
                        onConsumeAuthorizedFileAction = appViewModel::consumeAuthorizedFileAction,
                        onConsumedRecoveredCopiedGroup = appViewModel::clearRecoveredCopiedGroup,
                        onProjectNameChanged = appViewModel::setProjectName,
                        onExitEditor = appViewModel::exitEditorToHome,
                        onPersistRecoverySnapshot = appViewModel::persistRecoverySnapshot,
                        onTheme = { appViewModel.toggleTheme(effectiveDark) },
                        onToggleGrid = appViewModel::toggleGrid,
                        onToggleFollowSystem = appViewModel::toggleFollowSystem,
                        onSelectLanguage = appViewModel::changeLanguage,
                        onQuickToggleLanguage = { appViewModel.quickToggleLanguage(effectiveLanguage) },
                        onSelectPalette = appViewModel::changePalette,
                        onSelectStorageMode = appViewModel::changeStorageMode,
                        onPickExternalFolder = { folderPickerLauncher.launch(null) },
                        onAuthorizeFileAccess = appViewModel::authorizeFileAccessDialog,
                        onRevokeFileAccess = appViewModel::revokeFileAccess,
                        onRequestNotificationPermission = requestNotificationPermission,
                        onRequestCameraPermission = requestCameraPermission,
                        onRequestMicrophonePermission = requestMicrophonePermission,
                        onRequireFileSaveAuth = appViewModel::requestFileSaveAuth,
                        onSwitchUser = appViewModel::switchToUserAccount,
                        onSwitchToLogin = appViewModel::switchToLogin,
                        onRequireLogin = appViewModel::requireLoginFromGuest,
                        onLogout = appViewModel::logout,
                        onDeleteAccount = appViewModel::deleteCurrentAccount
                    )
                }
            }

            if (state.showGlobalFileSecurity) {
                FileSecurityPermissionDialog(
                    pal = pal,
                    onAuthorizeFolder = appViewModel::onStartExternalFolderAuth,
                    onAuthorizeAppStorage = appViewModel::onAppStorageAuthorized,
                    onDeny = appViewModel::onDenyFileSecurity
                )
            }
        }
    }
}
