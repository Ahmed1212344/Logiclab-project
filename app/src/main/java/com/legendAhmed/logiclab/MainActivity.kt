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
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.legendAhmed.logiclab.core.localization.AppLanguage
import com.legendAhmed.logiclab.core.localization.LocalAppLanguage
import com.legendAhmed.logiclab.core.localization.LocalAppStrings
import com.legendAhmed.logiclab.core.localization.stringsFor
import com.legendAhmed.logiclab.core.model.AppState
import com.legendAhmed.logiclab.core.model.History
import com.legendAhmed.logiclab.core.model.StorageMode
import com.legendAhmed.logiclab.core.simulation.Circuit
import com.legendAhmed.logiclab.core.simulation.buildDemo
import com.legendAhmed.logiclab.data.Store
import com.legendAhmed.logiclab.data.isValidCircuitDocument
import com.legendAhmed.logiclab.ui.dialogs.FileSecurityPermissionDialog
import com.legendAhmed.logiclab.ui.screens.EditorScreen
import com.legendAhmed.logiclab.ui.screens.HomeScreen
import com.legendAhmed.logiclab.ui.screens.LoginScreen
import com.legendAhmed.logiclab.ui.screens.SplashScreen
import com.legendAhmed.logiclab.ui.theme.AppPalette
import com.legendAhmed.logiclab.ui.theme.LogicLabTheme
import com.legendAhmed.logiclab.ui.theme.Pal

class MainActivity : ComponentActivity() {
    private val pendingOpenUriState = mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingOpenUriState.value = extractOpenUri(intent)
        val store = Store(this)
        setContent {
            App(
                store = store,
                externalOpenUri = pendingOpenUriState.value,
                onConsumedExternalOpenUri = { pendingOpenUriState.value = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractOpenUri(intent)?.let { pendingOpenUriState.value = it }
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
fun App(
    store: Store,
    externalOpenUri: Uri? = null,
    onConsumedExternalOpenUri: () -> Unit = {}
) {
    val ctx = LocalContext.current
    val config = LocalConfiguration.current
    val sysDark = isSystemInDarkTheme()
    val systemIsArabic = config.locales[0]?.language?.equals("ar", ignoreCase = true) == true
    val sysFontWeightAdj = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) config.fontWeightAdjustment else 0

    var storeReady by remember(store) { mutableStateOf(store.isReady) }
    var themePref by remember(store) { mutableStateOf(if (storeReady) store.darkPref() else -1) }
    var selectedPalette by remember(store) {
        mutableStateOf(if (storeReady) AppPalette.fromId(store.paletteId()) else AppPalette.fromId("violet"))
    }
    var storageMode by remember(store) { mutableStateOf(if (storeReady) store.storageMode() else StorageMode.APP) }
    var externalFolderName by remember(store) {
        mutableStateOf(if (storeReady) store.externalFolderLabel() else "Not selected")
    }
    var activeUser by remember(store) { mutableStateOf(if (storeReady) store.currentUser() else null) }
    var isGuest by remember(store) { mutableStateOf(false) }
    var showSplash by remember(store) { mutableStateOf(activeUser == null) }
    var openNewChooserOnHome by remember { mutableStateOf(false) }
    var showGrid by remember(store) { mutableStateOf(if (storeReady) store.showGrid() else true) }
    var followSystem by remember(store) { mutableStateOf(if (storeReady) store.followSystemPref() else false) }
    var selectedLanguage by remember(store) {
        mutableStateOf(if (storeReady) AppLanguage.fromCode(store.languagePref()) else AppLanguage.EN)
    }
    var permTick by remember { mutableStateOf(0) }
    var notifPermGranted by remember(store) { mutableStateOf(store.hasNotificationPermission()) }
    var cameraPermGranted by remember(store) { mutableStateOf(store.hasCameraPermission()) }
    var micPermGranted by remember(store) { mutableStateOf(store.hasMicrophonePermission()) }
    var showGlobalFileSecurity by remember { mutableStateOf(false) }
    var pendingAfterFileAuth by remember { mutableStateOf<(() -> Unit)?>(null) }

    fun seedDemosIfEmpty() {
        if (store.names().isEmpty() && store.canCurrentAccountSave()) {
            listOf("SR latch" to "SR", "Full adder" to "FULLADD", "Half adder" to "HALF").forEach { (n, k) ->
                val c = Circuit()
                buildDemo(c, k)
                store.save(n, c.serialize())
            }
        }
    }

    LaunchedEffect(store) {
        if (!store.isReady) {
            store.awaitReady()
        }
        seedDemosIfEmpty()
        themePref = store.darkPref()
        selectedPalette = AppPalette.fromId(store.paletteId())
        storageMode = store.storageMode()
        externalFolderName = store.externalFolderLabel()
        activeUser = store.currentUser()
        showSplash = activeUser == null
        showGrid = store.showGrid()
        followSystem = store.followSystemPref()
        selectedLanguage = AppLanguage.fromCode(store.languagePref())
        notifPermGranted = store.hasNotificationPermission()
        cameraPermGranted = store.hasCameraPermission()
        micPermGranted = store.hasMicrophonePermission()
        permTick++
        storeReady = true
    }

    fun reloadAccountAppearance() {
        themePref = store.darkPref()
        selectedPalette = AppPalette.fromId(store.paletteId())
        showGrid = store.showGrid()
        followSystem = store.followSystemPref()
        selectedLanguage = AppLanguage.fromCode(store.languagePref())
        notifPermGranted = store.hasNotificationPermission()
        cameraPermGranted = store.hasCameraPermission()
        micPermGranted = store.hasMicrophonePermission()
        permTick++
    }

    val effectiveDark = if (followSystem) {
        sysDark
    } else {
        when (themePref) {
            1 -> true
            0 -> false
            else -> sysDark
        }
    }
    val effectiveLanguage = if (followSystem) {
        if (systemIsArabic) AppLanguage.AR else AppLanguage.EN
    } else {
        selectedLanguage
    }
    val effectiveLayoutDir = if (effectiveLanguage == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    val appStrings = remember(effectiveLanguage) { stringsFor(effectiveLanguage) }
    val pal = remember(effectiveDark, selectedPalette) { Pal(effectiveDark, selectedPalette) }
    val app = remember { AppState() }
    val circuit = remember { Circuit() }
    val history = remember { History() }

    LaunchedEffect(externalOpenUri, storeReady) {
        val uri = externalOpenUri ?: return@LaunchedEffect
        if (!storeReady) return@LaunchedEffect
        val text = runCatching {
            ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
        }.getOrNull()
        if (isValidCircuitDocument(text)) {
            if (activeUser == null && !isGuest) {
                isGuest = true
            }
            showSplash = false
            history.clear()
            circuit.load(text!!)
            app.name = resolveUriDisplayName(ctx, uri, appStrings.untitledCircuit)
            app.screen = "editor"
            Toast.makeText(ctx, appStrings.importedCircuitToast, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(ctx, appStrings.invalidCircuitFile, Toast.LENGTH_SHORT).show()
        }
        onConsumedExternalOpenUri()
    }

    val fileSaveAuthorized = remember(permTick, activeUser, isGuest) { store.isFileSaveAuthorized() }
    val hasExternalFolderPerm = remember(permTick, storageMode, externalFolderName) { store.hasValidExternalFolderPermission() }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) {
            store.setExternalTreeUri(uri)
            store.setStorageMode(StorageMode.EXTERNAL)
            storageMode = StorageMode.EXTERNAL
            externalFolderName = store.externalFolderLabel()
            permTick++
            Toast.makeText(ctx, appStrings.externalSub(externalFolderName), Toast.LENGTH_SHORT).show()
            pendingAfterFileAuth?.invoke()
            pendingAfterFileAuth = null
        } else {
            pendingAfterFileAuth = null
        }
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifPermGranted = granted || store.hasNotificationPermission()
        permTick++
        Toast.makeText(
            ctx,
            if (notifPermGranted) appStrings.notifPermissionGrantedToast else appStrings.notifPermissionDeniedToast,
            Toast.LENGTH_SHORT
        ).show()
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !store.hasNotificationPermission()) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            notifPermGranted = true
            permTick++
            Toast.makeText(ctx, appStrings.notifPermissionGrantedToast, Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraPermGranted = granted || store.hasCameraPermission()
        permTick++
        Toast.makeText(
            ctx,
            if (cameraPermGranted) appStrings.cameraPermGrantedToast else appStrings.cameraPermDeniedToast,
            Toast.LENGTH_SHORT
        ).show()
    }

    val requestCameraPermission: () -> Unit = {
        if (!store.hasCameraPermission()) {
            cameraPermLauncher.launch(Manifest.permission.CAMERA)
        } else {
            cameraPermGranted = true
            permTick++
            Toast.makeText(ctx, appStrings.cameraPermGrantedToast, Toast.LENGTH_SHORT).show()
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        micPermGranted = granted || store.hasMicrophonePermission()
        permTick++
        Toast.makeText(
            ctx,
            if (micPermGranted) appStrings.micPermGrantedToast else appStrings.micPermDeniedToast,
            Toast.LENGTH_SHORT
        ).show()
    }

    val requestMicrophonePermission: () -> Unit = {
        if (!store.hasMicrophonePermission()) {
            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
        } else {
            micPermGranted = true
            permTick++
            Toast.makeText(ctx, appStrings.micPermGrantedToast, Toast.LENGTH_SHORT).show()
        }
    }

    val refreshPermissions: () -> Unit = {
        notifPermGranted = store.hasNotificationPermission()
        cameraPermGranted = store.hasCameraPermission()
        micPermGranted = store.hasMicrophonePermission()
        permTick++
    }

    val requireFileSaveAuth: (() -> Unit) -> Unit = { onAuthorized ->
        if (!store.canCurrentAccountSave()) {
            pendingAfterFileAuth = null
            Toast.makeText(ctx, appStrings.permDisabledSave, Toast.LENGTH_SHORT).show()
        } else if (store.canSaveForCurrentMode()) {
            onAuthorized()
        } else {
            pendingAfterFileAuth = onAuthorized
            showGlobalFileSecurity = true
        }
    }

    val authorizeFileAccess: () -> Unit = {
        pendingAfterFileAuth = null
        showGlobalFileSecurity = true
    }

    val revokeFileAccess: () -> Unit = {
        store.revokeFileAccessPermissions()
        storageMode = StorageMode.APP
        externalFolderName = store.externalFolderLabel()
        permTick++
        Toast.makeText(ctx, appStrings.fileAccessRevokedToast, Toast.LENGTH_SHORT).show()
    }

    val toggleTheme: () -> Unit = {
        val nextDark = !effectiveDark
        if (followSystem) {
            followSystem = false
            store.setFollowSystemPref(false)
        }
        themePref = if (nextDark) 1 else 0
        store.setDark(nextDark)
    }

    val toggleFollowSystem: (Boolean) -> Unit = { enabled ->
        followSystem = enabled
        store.setFollowSystemPref(enabled)
    }

    val changeLanguage: (AppLanguage) -> Unit = { lang ->
        if (followSystem) {
            followSystem = false
            store.setFollowSystemPref(false)
        }
        selectedLanguage = lang
        store.setLanguagePref(lang.code)
    }

    val quickToggleLanguage: () -> Unit = {
        val next = if (effectiveLanguage == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
        if (followSystem) {
            followSystem = false
            store.setFollowSystemPref(false)
        }
        selectedLanguage = next
        store.setLanguagePref(next.code)
    }

    val changePalette: (AppPalette) -> Unit = { p ->
        selectedPalette = p
        store.setPaletteId(p.id)
    }

    val changeStorageMode: (StorageMode) -> Unit = { mode ->
        if (mode == StorageMode.EXTERNAL && !store.hasValidExternalFolderPermission()) {
            Toast.makeText(ctx, appStrings.chooseExternalFolderToast, Toast.LENGTH_SHORT).show()
            pendingAfterFileAuth = null
            folderPickerLauncher.launch(null)
        } else {
            store.setStorageMode(mode)
            storageMode = mode
            permTick++
        }
    }

    val switchToUserAccount: (String) -> Unit = { targetUsername ->
        if (app.screen != "home" && app.name.isNotBlank() && store.canCurrentAccountSave() && store.canSaveForCurrentMode()) {
            store.save(app.name, circuit.serialize())
        }
        if (store.switchUser(targetUsername)) {
            history.clear()
            circuit.clearAll()
            seedDemosIfEmpty()
            app.name = ""
            app.screen = "home"
            isGuest = false
            activeUser = store.currentUser()
            reloadAccountAppearance()
            Toast.makeText(ctx, appStrings.switchedAccountToast(targetUsername), Toast.LENGTH_SHORT).show()
        }
    }

    val requireLoginFromGuest: () -> Unit = {
        if (app.screen != "home" && app.name.isNotBlank() && store.canCurrentAccountSave() && store.canSaveForCurrentMode()) {
            store.save(app.name, circuit.serialize())
        }
        isGuest = false
        activeUser = null
        showSplash = false
        app.tab = 0
        app.screen = "home"
        reloadAccountAppearance()
    }

    val deleteCurrentAccount: () -> Unit = {
        val target = store.currentUser()
        if (target != null && store.deleteAccount(target)) {
            history.clear()
            circuit.clearAll()
            app.name = ""
            app.tab = 0
            app.screen = "home"
            isGuest = false
            activeUser = null
            showSplash = false
            reloadAccountAppearance()
            Toast.makeText(ctx, appStrings.accountDeletedToast, Toast.LENGTH_SHORT).show()
        }
    }

    LogicLabTheme(
        dark = effectiveDark,
        palette = selectedPalette,
        followSystem = followSystem,
        fontWeightAdjustment = sysFontWeightAdj
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides effectiveLayoutDir,
            LocalAppLanguage provides effectiveLanguage,
            LocalAppStrings provides appStrings
        ) {
            Box(Modifier.fillMaxSize().background(pal.bg)) {
                if (!storeReady) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = pal.primary)
                    }
                } else if (activeUser == null && !isGuest && showSplash) {
                    SplashScreen(
                        pal = pal,
                        onToggleLanguage = quickToggleLanguage,
                        onNewCircuit = {
                            seedDemosIfEmpty()
                            isGuest = true
                            showSplash = false
                            app.tab = 0
                            app.screen = "home"
                            openNewChooserOnHome = true
                            reloadAccountAppearance()
                        },
                        onOpenProject = {
                            seedDemosIfEmpty()
                            isGuest = true
                            showSplash = false
                            app.tab = 0
                            app.screen = "home"
                            reloadAccountAppearance()
                        },
                        onOpenIcLibrary = {
                            seedDemosIfEmpty()
                            isGuest = true
                            showSplash = false
                            app.tab = 1
                            app.screen = "home"
                            reloadAccountAppearance()
                        },
                        onExplore = { showSplash = false }
                    )
                } else if (activeUser == null && !isGuest) {
                    LoginScreen(
                        store = store,
                        pal = pal,
                        selectedPalette = selectedPalette,
                        storageMode = storageMode,
                        externalFolderName = externalFolderName,
                        showGrid = showGrid,
                        followSystem = followSystem,
                        selectedLanguage = selectedLanguage,
                        fileSaveAuthorized = fileSaveAuthorized,
                        hasExternalFolderPerm = hasExternalFolderPerm,
                        notifPermissionGranted = notifPermGranted,
                        cameraPermissionGranted = cameraPermGranted,
                        micPermissionGranted = micPermGranted,
                        onTheme = toggleTheme,
                        onToggleGrid = { showGrid = it; store.setShowGrid(it) },
                        onToggleFollowSystem = toggleFollowSystem,
                        onSelectLanguage = changeLanguage,
                        onQuickToggleLanguage = quickToggleLanguage,
                        onSelectPalette = changePalette,
                        onSelectStorageMode = changeStorageMode,
                        onPickExternalFolder = { folderPickerLauncher.launch(null) },
                        onAuthorizeFileAccess = authorizeFileAccess,
                        onRevokeFileAccess = revokeFileAccess,
                        onRequestNotificationPermission = requestNotificationPermission,
                        onRequestCameraPermission = requestCameraPermission,
                        onRequestMicrophonePermission = requestMicrophonePermission,
                        onBackToSplash = { showSplash = true },
                        onContinueAsGuest = {
                            seedDemosIfEmpty()
                            isGuest = true
                            showSplash = false
                            app.tab = 0
                            app.screen = "home"
                            reloadAccountAppearance()
                        },
                        onAuthenticated = {
                            isGuest = false
                            seedDemosIfEmpty()
                            app.screen = "home"
                            activeUser = store.currentUser()
                            reloadAccountAppearance()
                        }
                    )
                } else if (app.screen == "home") {
                    HomeScreen(
                        app = app,
                        circuit = circuit,
                        history = history,
                        store = store,
                        pal = pal,
                        selectedPalette = selectedPalette,
                        storageMode = storageMode,
                        externalFolderName = externalFolderName,
                        showGrid = showGrid,
                        followSystem = followSystem,
                        selectedLanguage = selectedLanguage,
                        isGuest = isGuest,
                        initialChooserOpen = openNewChooserOnHome,
                        fileSaveAuthorized = fileSaveAuthorized,
                        hasExternalFolderPerm = hasExternalFolderPerm,
                        notifPermissionGranted = notifPermGranted,
                        cameraPermissionGranted = cameraPermGranted,
                        micPermissionGranted = micPermGranted,
                        onConsumedInitialChooser = { openNewChooserOnHome = false },
                        onTheme = toggleTheme,
                        onToggleGrid = { showGrid = it; store.setShowGrid(it) },
                        onToggleFollowSystem = toggleFollowSystem,
                        onSelectLanguage = changeLanguage,
                        onQuickToggleLanguage = quickToggleLanguage,
                        onSelectPalette = changePalette,
                        onSelectStorageMode = changeStorageMode,
                        onPickExternalFolder = { folderPickerLauncher.launch(null) },
                        onAuthorizeFileAccess = authorizeFileAccess,
                        onRevokeFileAccess = revokeFileAccess,
                        onRequestNotificationPermission = requestNotificationPermission,
                        onRequestCameraPermission = requestCameraPermission,
                        onRequestMicrophonePermission = requestMicrophonePermission,
                        onPermissionsChanged = refreshPermissions,
                        onRequireFileSaveAuth = requireFileSaveAuth,
                        onSwitchUser = switchToUserAccount,
                        onSwitchToLogin = {
                            store.logout()
                            isGuest = false
                            activeUser = null
                            showSplash = false
                            reloadAccountAppearance()
                        },
                        onRequireLogin = requireLoginFromGuest,
                        onLogout = {
                            isGuest = false
                            activeUser = null
                            reloadAccountAppearance()
                        },
                        onDeleteAccount = deleteCurrentAccount
                    )
                } else {
                    EditorScreen(
                        app = app,
                        circuit = circuit,
                        history = history,
                        store = store,
                        pal = pal,
                        selectedPalette = selectedPalette,
                        storageMode = storageMode,
                        externalFolderName = externalFolderName,
                        showGrid = showGrid,
                        followSystem = followSystem,
                        selectedLanguage = selectedLanguage,
                        isGuest = isGuest,
                        fileSaveAuthorized = fileSaveAuthorized,
                        hasExternalFolderPerm = hasExternalFolderPerm,
                        notifPermissionGranted = notifPermGranted,
                        cameraPermissionGranted = cameraPermGranted,
                        micPermissionGranted = micPermGranted,
                        onTheme = toggleTheme,
                        onToggleGrid = { showGrid = it; store.setShowGrid(it) },
                        onToggleFollowSystem = toggleFollowSystem,
                        onSelectLanguage = changeLanguage,
                        onQuickToggleLanguage = quickToggleLanguage,
                        onSelectPalette = changePalette,
                        onSelectStorageMode = changeStorageMode,
                        onPickExternalFolder = { folderPickerLauncher.launch(null) },
                        onAuthorizeFileAccess = authorizeFileAccess,
                        onRevokeFileAccess = revokeFileAccess,
                        onRequestNotificationPermission = requestNotificationPermission,
                        onRequestCameraPermission = requestCameraPermission,
                        onRequestMicrophonePermission = requestMicrophonePermission,
                        onRequireFileSaveAuth = requireFileSaveAuth,
                        onSwitchUser = switchToUserAccount,
                        onSwitchToLogin = {
                            if (app.name.isNotBlank() && store.canCurrentAccountSave() && store.canSaveForCurrentMode()) {
                                store.save(app.name, circuit.serialize())
                            }
                            store.logout()
                            isGuest = false
                            activeUser = null
                            showSplash = false
                            reloadAccountAppearance()
                        },
                        onRequireLogin = requireLoginFromGuest,
                        onLogout = {
                            if (app.name.isNotBlank() && store.canCurrentAccountSave() && store.canSaveForCurrentMode()) {
                                store.save(app.name, circuit.serialize())
                            }
                            store.logout()
                            isGuest = false
                            activeUser = null
                            reloadAccountAppearance()
                        },
                        onDeleteAccount = deleteCurrentAccount
                    )
                }
            }

            if (showGlobalFileSecurity) {
                FileSecurityPermissionDialog(
                    pal = pal,
                    onAuthorizeFolder = {
                        showGlobalFileSecurity = false
                        folderPickerLauncher.launch(null)
                    },
                    onAuthorizeAppStorage = {
                        showGlobalFileSecurity = false
                        store.setStorageMode(StorageMode.APP)
                        storageMode = StorageMode.APP
                        externalFolderName = store.externalFolderLabel()
                        store.setFileSaveAuthorized(true)
                        permTick++
                        Toast.makeText(ctx, appStrings.fileAccessAuthorizedToast, Toast.LENGTH_SHORT).show()
                        pendingAfterFileAuth?.invoke()
                        pendingAfterFileAuth = null
                    },
                    onDeny = {
                        val hadPending = pendingAfterFileAuth != null
                        showGlobalFileSecurity = false
                        pendingAfterFileAuth = null
                        if (hadPending) {
                            Toast.makeText(ctx, appStrings.saveBlockedNoPermToast, Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    }
}
