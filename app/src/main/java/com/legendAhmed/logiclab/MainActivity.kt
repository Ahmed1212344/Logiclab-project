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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.legendAhmed.logiclab.core.localization.AppLanguage
import com.legendAhmed.logiclab.core.localization.LocalAppLanguage
import com.legendAhmed.logiclab.core.localization.LocalAppStrings
import com.legendAhmed.logiclab.core.localization.stringsFor
import com.legendAhmed.logiclab.core.model.AccessRule
import com.legendAhmed.logiclab.core.model.AppPolicy
import com.legendAhmed.logiclab.core.model.LocalEffectivePolicy
import com.legendAhmed.logiclab.core.model.PolicyEvaluator
import com.legendAhmed.logiclab.core.model.UserRole
import com.legendAhmed.logiclab.data.AccountSyncRepository
import com.legendAhmed.logiclab.data.RemoteControlRepository
import com.legendAhmed.logiclab.data.attemptAutoSignIn
import com.legendAhmed.logiclab.data.signOutGoogle
import com.legendAhmed.logiclab.ui.AccountSyncController
import com.legendAhmed.logiclab.ui.LocalAccountSync
import com.legendAhmed.logiclab.ui.dialogs.FileSecurityPermissionDialog
import com.legendAhmed.logiclab.ui.screens.AccessRestrictedScreen
import com.legendAhmed.logiclab.ui.screens.DevConsoleScreen
import com.legendAhmed.logiclab.ui.screens.EditorScreen
import com.legendAhmed.logiclab.ui.screens.HomeScreen
import com.legendAhmed.logiclab.ui.screens.LegacyMigrationScreen
import com.legendAhmed.logiclab.ui.screens.LoginScreen
import com.legendAhmed.logiclab.ui.screens.SplashScreen
import com.legendAhmed.logiclab.ui.screens.WhatsNewScreen
import com.legendAhmed.logiclab.ui.theme.LogicLabTheme
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.viewmodel.AppEvent
import com.legendAhmed.logiclab.ui.viewmodel.AppViewModel
import com.legendAhmed.logiclab.ui.viewmodel.RemoteControlViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    val authScope = rememberCoroutineScope()
    val sysDark = isSystemInDarkTheme()
    val systemIsArabic = config.locales[0]?.language?.equals("ar", ignoreCase = true) == true
    val sysFontWeightAdj = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) config.fontWeightAdjustment else 0

    val state by appViewModel.uiState.collectAsStateWithLifecycle()
    val recoveredCopiedJson by appViewModel.recoveredCopiedGroupJson.collectAsStateWithLifecycle()
    val store = appViewModel.store

    val firebaseAuth = remember { Firebase.auth }
    var firebaseUser by remember { mutableStateOf<FirebaseUser?>(firebaseAuth.currentUser) }
    var showDevConsole by rememberSaveable { mutableStateOf(false) }
    var showWhatsNew by rememberSaveable { mutableStateOf(false) }
    var migrationError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(firebaseAuth) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            val user = auth.currentUser
            if (user?.uid != firebaseUser?.uid) {
                showDevConsole = false
            }
            firebaseUser = user
        }
        firebaseAuth.addAuthStateListener(listener)
        onDispose { firebaseAuth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(state.storeReady) {
        if (state.storeReady && firebaseAuth.currentUser == null) {
            withFrameNanos { }
            withFrameNanos { }
            delay(250L)
            val credentialManager = CredentialManager.create(ctx)
            attemptAutoSignIn(
                context = ctx,
                credentialManager = credentialManager,
                onAuthSuccess = { user ->
                    firebaseUser = user
                },
                onUnauthenticated = { },
                scope = authScope
            )
        }
    }

    val onGoogleSignOut: () -> Unit = {
        showDevConsole = false
        showWhatsNew = false
        store.onLocalMutation = null
        appViewModel.logout()
        signOutGoogle(
            context = ctx,
            scope = authScope,
            onSignOutComplete = {
                firebaseUser = null
            }
        )
    }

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
            val appCtx = ctx.applicationContext
            val activeFirebaseUser = firebaseUser
            val currentLocalAcct = remember(state.activeUser, state.permTick, state.storeReady) {
                if (state.storeReady) store.currentUserAccount() else null
            }
            val legacyAccountToMigrate = remember(state.pendingMigrationUsername, currentLocalAcct, state.isGuest, state.storeReady) {
                if (!state.storeReady || state.isGuest) null
                else {
                    val explicit = state.pendingMigrationUsername?.let { store.userByUsername(it) }
                    when {
                        explicit != null && explicit.isLegacyUnverified() -> explicit
                        currentLocalAcct != null && currentLocalAcct.isLegacyUnverified() -> currentLocalAcct
                        else -> null
                    }
                }
            }

            // Helper to sync verified profile document to Firestore when signed into Firebase
            val syncVerifiedProfile: (FirebaseUser, String, Boolean) -> Unit = { fbUser, username, migrated ->
                val acct = store.userByUsername(username)
                val orgName = acct?.organizationId?.let { store.organizationById(it)?.name }.orEmpty()
                val roleStr = acct?.role?.name ?: UserRole.USER.name
                val provider = acct?.authProvider ?: "google"
                authScope.launch {
                    RemoteControlRepository(appCtx).upsertVerifiedUserProfile(
                        username = username,
                        role = roleStr,
                        orgName = orgName,
                        authProvider = provider,
                        migratedFromLocal = migrated
                    )
                }
            }

            val workspaceContent: @Composable (
                remoteRepository: RemoteControlRepository?,
                onRetryPolicy: () -> Unit
            ) -> Unit = { remoteRepository, onRetryPolicy ->
                val effectivePolicy = LocalEffectivePolicy.current
                Box(Modifier.fillMaxSize().background(pal.bg)) {
                    when {
                        effectivePolicy.isBlocked && !effectivePolicy.isDevAccount -> {
                            AccessRestrictedScreen(
                                reason = effectivePolicy.blockReason,
                                deviceId = effectivePolicy.deviceId,
                                versionName = effectivePolicy.installedVersionName,
                                versionCode = effectivePolicy.installedVersionCode,
                                updateUrl = effectivePolicy.updateUrl,
                                pal = pal,
                                onRetry = onRetryPolicy,
                                onSignOut = {
                                    onGoogleSignOut()
                                }
                            )
                        }
                        showWhatsNew -> {
                            WhatsNewScreen(
                                pal = pal,
                                onBack = { showWhatsNew = false }
                            )
                        }
                        state.showSplash -> {
                            SplashScreen(
                                pal = pal,
                                onToggleLanguage = { appViewModel.quickToggleLanguage(effectiveLanguage) },
                                onNewCircuit = { appViewModel.onSplashContinueAsGuest(tab = 0, openChooser = true) },
                                onOpenProject = { appViewModel.onSplashContinueAsGuest(tab = 0, openChooser = false) },
                                onOpenIcLibrary = { appViewModel.onSplashContinueAsGuest(tab = 1, openChooser = false) },
                                onExplore = appViewModel::onExploreFromSplash,
                                onOpenWhatsNew = { showWhatsNew = true }
                            )
                        }
                        legacyAccountToMigrate != null -> {
                            val roleLabel = if (legacyAccountToMigrate.role == UserRole.ORGANIZATION) {
                                appStrings.roleOrganization
                            } else {
                                appStrings.roleUser
                            }
                            val savedProjectsCount = remember(legacyAccountToMigrate.username) {
                                store.names().size
                            }
                            val completeLegacyMigration: (FirebaseUser) -> Unit = { fbUser ->
                                val fbEmail = fbUser.email.orEmpty()
                                if (!fbUser.isEmailVerified || fbEmail.isBlank()) {
                                    migrationError = if (effectiveLanguage == AppLanguage.AR) {
                                        "يرجى اختيار حساب Google ببريد إلكتروني موثّق."
                                    } else {
                                        "Please select a Google account with a verified email."
                                    }
                                } else {
                                    val (migrated, err) = store.migrateAccountToFirebase(
                                        username = legacyAccountToMigrate.username,
                                        firebaseUid = fbUser.uid,
                                        verifiedEmail = fbEmail,
                                        provider = "firebase_linked",
                                        ar = effectiveLanguage == AppLanguage.AR
                                    )
                                    if (migrated != null) {
                                        migrationError = null
                                        firebaseUser = fbUser
                                        syncVerifiedProfile(fbUser, migrated.username, true)
                                        appViewModel.onAuthenticated()
                                        Toast.makeText(
                                            ctx,
                                            if (effectiveLanguage == AppLanguage.AR) {
                                                "تم ترحيل '${migrated.username}' بنجاح وحفظ جميع مشاريعك."
                                            } else {
                                                "Migrated '${migrated.username}' with all local projects preserved."
                                            },
                                            Toast.LENGTH_LONG
                                        ).show()
                                    } else {
                                        migrationError = err
                                    }
                                }
                            }
                            val currentVerifiedFb = activeFirebaseUser?.takeIf {
                                it.isEmailVerified && !it.email.isNullOrBlank()
                            }
                            LegacyMigrationScreen(
                                username = legacyAccountToMigrate.username,
                                existingEmail = legacyAccountToMigrate.email,
                                roleLabel = roleLabel,
                                projectCount = savedProjectsCount,
                                pal = pal,
                                errorMessage = migrationError,
                                currentVerifiedEmail = currentVerifiedFb?.email,
                                onUseCurrentGoogleAccount = currentVerifiedFb?.let { fb ->
                                    { completeLegacyMigration(fb) }
                                },
                                onAuthVerified = completeLegacyMigration,
                                onAuthError = { msg -> migrationError = msg },
                                onSignOutAccount = {
                                    migrationError = null
                                    appViewModel.clearPendingMigrationAndSignOut()
                                },
                                onContinueAsGuest = {
                                    migrationError = null
                                    appViewModel.onLoginContinueAsGuest()
                                },
                                onToggleTheme = { appViewModel.toggleTheme(effectiveDark) },
                                onToggleLanguage = { appViewModel.quickToggleLanguage(effectiveLanguage) }
                            )
                        }
                        showDevConsole && effectivePolicy.isDevAccount && activeFirebaseUser != null && remoteRepository != null -> {
                            DevConsoleScreen(
                                repository = remoteRepository,
                                currentUserId = activeFirebaseUser.uid,
                                currentEmail = activeFirebaseUser.email.orEmpty(),
                                isEmailVerified = activeFirebaseUser.isEmailVerified,
                                installedVersionCode = effectivePolicy.installedVersionCode,
                                installedVersionName = effectivePolicy.installedVersionName,
                                currentDeviceId = effectivePolicy.deviceId,
                                pal = pal,
                                onBack = { showDevConsole = false }
                            )
                        }
                        state.activeUser == null && !state.isGuest -> {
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
                                onAuthenticated = {
                                    appViewModel.onAuthenticated()
                                    val activeName = store.currentUser()
                                    val fb = firebaseAuth.currentUser
                                    if (fb != null && !activeName.isNullOrBlank()) {
                                        syncVerifiedProfile(fb, activeName, false)
                                    }
                                },
                                onGoogleAuthSuccess = { fbUser ->
                                    val (linkedAcct, wasMigrated) = store.findOrLinkGoogleAccount(
                                        firebaseUid = fbUser.uid,
                                        email = fbUser.email.orEmpty(),
                                        displayName = fbUser.displayName.orEmpty()
                                    )
                                    firebaseUser = fbUser
                                    syncVerifiedProfile(fbUser, linkedAcct.username, wasMigrated)
                                    appViewModel.onAuthenticated()
                                    if (wasMigrated) {
                                        Toast.makeText(
                                            ctx,
                                            if (effectiveLanguage == AppLanguage.AR) {
                                                "تم ترحيل حسابك المحلي '${linkedAcct.username}' تلقائياً."
                                            } else {
                                                "Migrated your existing local account '${linkedAcct.username}'."
                                            },
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                },
                                onMigrationRequired = { legacyUsername ->
                                    migrationError = null
                                    appViewModel.startPendingMigration(legacyUsername)
                                },
                                onOpenDevConsole = { showDevConsole = true },
                                onCheckForUpdates = onRetryPolicy,
                                onOpenWhatsNew = { showWhatsNew = true },
                                onGoogleSignOut = onGoogleSignOut
                            )
                        }
                        state.screen == "home" -> {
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
                                onDeleteAccount = appViewModel::deleteCurrentAccount,
                                onOpenDevConsole = { showDevConsole = true },
                                onCheckForUpdates = onRetryPolicy,
                                onOpenWhatsNew = { showWhatsNew = true },
                                onGoogleSignOut = onGoogleSignOut
                            )
                        }
                        else -> {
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
                                onDeleteAccount = appViewModel::deleteCurrentAccount,
                                onOpenDevConsole = { showDevConsole = true },
                                onCheckForUpdates = onRetryPolicy,
                                onOpenWhatsNew = { showWhatsNew = true },
                                onGoogleSignOut = onGoogleSignOut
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

            if (!state.storeReady) {
                Box(Modifier.fillMaxSize().background(pal.bg), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = pal.primary)
                }
            } else if (activeFirebaseUser != null) {
                key(activeFirebaseUser.uid) {
                    val cachedFallbackPolicy = remember(state.storeReady, state.activeUser, state.isGuest) {
                        val cachedPolicy = AppPolicy.fromCacheJson(store.cachedRemotePolicyJson()) ?: AppPolicy()
                        val cachedRules = AccessRule.fromCacheJson(store.cachedAccessRulesJson())
                        PolicyEvaluator.evaluate(
                            policy = cachedPolicy,
                            rules = cachedRules,
                            deviceId = store.installId(),
                            email = activeFirebaseUser.email.orEmpty(),
                            username = state.activeUser.orEmpty(),
                            versionCode = BuildConfig.VERSION_CODE,
                            versionName = BuildConfig.VERSION_NAME,
                            isDevAccount = false,
                            syncedFromCloud = false
                        )
                    }
                    // Initialize Firestore repositories off the main thread so first frame never stalls SurfaceSyncGroup
                    val repos by produceState<Pair<RemoteControlRepository, AccountSyncRepository>?>(
                        initialValue = null,
                        key1 = activeFirebaseUser.uid
                    ) {
                        withFrameNanos { }
                        value = withContext(Dispatchers.IO) {
                            RemoteControlRepository(appCtx) to AccountSyncRepository(appCtx)
                        }
                    }
                    val loadedRepos = repos
                    if (loadedRepos != null) {
                        val remoteRepository = loadedRepos.first
                        val syncRepository = loadedRepos.second
                        val remoteVm: RemoteControlViewModel = viewModel(
                            key = "remote_control_${activeFirebaseUser.uid}",
                            factory = viewModelFactory {
                                initializer {
                                    RemoteControlViewModel(
                                        repository = remoteRepository,
                                        store = store,
                                        currentUserId = activeFirebaseUser.uid,
                                        email = activeFirebaseUser.email.orEmpty(),
                                        isEmailVerified = activeFirebaseUser.isEmailVerified,
                                        localUsernameProvider = { store.currentUser().orEmpty() }
                                    )
                                }
                            }
                        )
                        val effectivePolicy by remoteVm.effectivePolicy.collectAsStateWithLifecycle()

                        LaunchedEffect(state.activeUser) {
                            remoteVm.updateLocalUsername(state.activeUser.orEmpty())
                        }

                        val syncScope = rememberCoroutineScope()
                        val accountSync = remember(activeFirebaseUser.uid, syncRepository) {
                            AccountSyncController(
                                uid = activeFirebaseUser.uid,
                                repository = syncRepository,
                                store = store,
                                scope = syncScope,
                                onSettingsSynced = { appViewModel.refreshAppearanceFromStore() }
                            )
                        }
                        val canAttachSync = !state.isGuest &&
                            !state.activeUser.isNullOrBlank() &&
                            legacyAccountToMigrate == null
                        LaunchedEffect(accountSync, canAttachSync, state.activeUser) {
                            if (canAttachSync) {
                                withFrameNanos { }
                                accountSync.attachListeners()
                            } else {
                                accountSync.detach()
                            }
                        }
                        DisposableEffect(accountSync) {
                            onDispose {
                                accountSync.detach()
                            }
                        }

                        CompositionLocalProvider(
                            LocalEffectivePolicy provides effectivePolicy,
                            LocalAccountSync provides if (canAttachSync) accountSync else null
                        ) {
                            workspaceContent(remoteRepository) { remoteVm.refresh() }
                        }
                    } else {
                        CompositionLocalProvider(
                            LocalEffectivePolicy provides cachedFallbackPolicy,
                            LocalAccountSync provides null
                        ) {
                            workspaceContent(null) { }
                        }
                    }
                }
            } else {
                // Offline/Guest/Unauthenticated mode: evaluate cached policy locally with ZERO Firestore listeners
                val cachedEffectivePolicy = remember(state.storeReady, state.activeUser, state.isGuest) {
                    val cachedPolicy = AppPolicy.fromCacheJson(store.cachedRemotePolicyJson()) ?: AppPolicy()
                    val cachedRules = AccessRule.fromCacheJson(store.cachedAccessRulesJson())
                    PolicyEvaluator.evaluate(
                        policy = cachedPolicy,
                        rules = cachedRules,
                        deviceId = store.installId(),
                        email = "",
                        username = state.activeUser.orEmpty(),
                        versionCode = BuildConfig.VERSION_CODE,
                        versionName = BuildConfig.VERSION_NAME,
                        isDevAccount = false,
                        syncedFromCloud = false
                    )
                }
                CompositionLocalProvider(
                    LocalEffectivePolicy provides cachedEffectivePolicy,
                    LocalAccountSync provides null
                ) {
                    workspaceContent(null) { }
                }
            }
        }
    }
}
