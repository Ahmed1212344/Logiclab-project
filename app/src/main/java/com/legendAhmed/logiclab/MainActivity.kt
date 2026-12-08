package com.legendAhmed.logiclab

import android.Manifest
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.ui.theme.AppPalette
import com.legendAhmed.logiclab.ui.theme.LogicLabTheme
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont
import kotlinx.coroutines.delay
import kotlin.math.max

private val NORMAL_PALETTE_GROUPS = listOf("Gates", "Inputs", "Outputs")
private val FULL_PALETTE_GROUPS = listOf("Gates", "Inputs", "Outputs", "Power", "Parts")

/* ============================ Activity ============================ */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = Store(this)
        setContent { App(store) }
    }
}

@Composable
fun App(store: Store) {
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
    var skipFileRec by remember(store) { mutableStateOf(store.isPermRecSkipped(SecurityRecommendation.FILE_ACCESS)) }
    var skipNotifRec by remember(store) { mutableStateOf(store.isPermRecSkipped(SecurityRecommendation.NOTIFICATIONS)) }
    var skipCameraRec by remember(store) { mutableStateOf(store.isPermRecSkipped(SecurityRecommendation.CAMERA)) }
    var skipMicRec by remember(store) { mutableStateOf(store.isPermRecSkipped(SecurityRecommendation.MICROPHONE)) }
    var showGlobalFileSecurity by remember { mutableStateOf(false) }
    var pendingAfterFileAuth by remember { mutableStateOf<(() -> Unit)?>(null) }

    fun seedDemosIfEmpty() {
        if (store.names().isEmpty()) {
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
        skipFileRec = store.isPermRecSkipped(SecurityRecommendation.FILE_ACCESS)
        skipNotifRec = store.isPermRecSkipped(SecurityRecommendation.NOTIFICATIONS)
        skipCameraRec = store.isPermRecSkipped(SecurityRecommendation.CAMERA)
        skipMicRec = store.isPermRecSkipped(SecurityRecommendation.MICROPHONE)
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
        skipFileRec = store.isPermRecSkipped(SecurityRecommendation.FILE_ACCESS)
        skipNotifRec = store.isPermRecSkipped(SecurityRecommendation.NOTIFICATIONS)
        skipCameraRec = store.isPermRecSkipped(SecurityRecommendation.CAMERA)
        skipMicRec = store.isPermRecSkipped(SecurityRecommendation.MICROPHONE)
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

    val skipRecommendation: (SecurityRecommendation) -> Unit = { rec ->
        store.setPermRecSkipped(rec, true)
        when (rec) {
            SecurityRecommendation.FILE_ACCESS -> skipFileRec = true
            SecurityRecommendation.NOTIFICATIONS -> skipNotifRec = true
            SecurityRecommendation.CAMERA -> skipCameraRec = true
            SecurityRecommendation.MICROPHONE -> skipMicRec = true
        }
    }

    val requireFileSaveAuth: (() -> Unit) -> Unit = { onAuthorized ->
        if (store.canSaveForCurrentMode()) {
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
        if (store.switchUser(targetUsername)) {
            if (app.screen != "home" && app.name.isNotBlank() && store.canSaveForCurrentMode()) {
                store.save(app.name, circuit.serialize())
            }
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
        if (app.screen != "home" && app.name.isNotBlank() && store.canSaveForCurrentMode()) {
            store.save(app.name, circuit.serialize())
        }
        isGuest = false
        activeUser = null
        showSplash = false
        app.tab = 0
        app.screen = "home"
        reloadAccountAppearance()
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
                        skipFileRec = skipFileRec,
                        skipNotifRec = skipNotifRec,
                        skipCameraRec = skipCameraRec,
                        skipMicRec = skipMicRec,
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
                        onSkipRecommendation = skipRecommendation,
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
                        skipFileRec = skipFileRec,
                        skipNotifRec = skipNotifRec,
                        skipCameraRec = skipCameraRec,
                        skipMicRec = skipMicRec,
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
                        onSkipRecommendation = skipRecommendation,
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
                        }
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
                        skipFileRec = skipFileRec,
                        skipNotifRec = skipNotifRec,
                        skipCameraRec = skipCameraRec,
                        skipMicRec = skipMicRec,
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
                        onSkipRecommendation = skipRecommendation,
                        onRequireFileSaveAuth = requireFileSaveAuth,
                        onSwitchUser = switchToUserAccount,
                        onSwitchToLogin = {
                            if (app.name.isNotBlank() && store.canSaveForCurrentMode()) store.save(app.name, circuit.serialize())
                            store.logout()
                            isGuest = false
                            activeUser = null
                            showSplash = false
                            reloadAccountAppearance()
                        },
                        onRequireLogin = requireLoginFromGuest,
                        onLogout = {
                            if (app.name.isNotBlank() && store.canSaveForCurrentMode()) store.save(app.name, circuit.serialize())
                            store.logout()
                            isGuest = false
                            activeUser = null
                            reloadAccountAppearance()
                        }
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
                        store.setFileSaveAuthorized(true)
                        if (storageMode == StorageMode.EXTERNAL && !store.hasValidExternalFolderPermission()) {
                            store.setStorageMode(StorageMode.APP)
                            storageMode = StorageMode.APP
                        }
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

/** Full-screen chooser: pick Normal or Full, then Empty, Import project, or a ready-made template. */
@Composable
fun NewProjectScreen(
    pal: Pal,
    canUseFullMode: Boolean,
    canImport: Boolean,
    onBack: () -> Unit,
    onImportClick: () -> Unit,
    onPick: (String?, Mode) -> Unit
) {
    val s = LocalAppStrings.current
    val ctx = LocalContext.current
    var mode by remember { mutableStateOf(Mode.NORMAL) }
    val templates = remember(mode) {
        lessons.filter { it.mode == mode }.sortedBy { if (it.key == "HALF" || it.key == "FULLADD" || it.key == "SR") 0 else 1 }
    }

    BackHandler { onBack() }

    Column(Modifier.fillMaxSize().background(pal.bg)) {
        val cardShape = RoundedCornerShape(6.dp)
        Column(Modifier.fillMaxWidth().background(pal.topBar).statusBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundGlyph(if (s.isArabic) "›" else "‹", pal = pal) { onBack() }
                Text(s.newProjectTitle, color = pal.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider(thickness = 1.dp, color = pal.border)
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { Text(s.modeLabel, color = pal.sub, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(s.modeNormal, mode == Mode.NORMAL, pal) { mode = Mode.NORMAL }
                    Pill(if (canUseFullMode) s.modeFull else s.modeFullLocked, mode == Mode.FULL, pal) {
                        if (canUseFullMode) mode = Mode.FULL
                        else Toast.makeText(ctx, s.permDisabledFull, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            item {
                Text(
                    if (mode == Mode.NORMAL) s.normalModeDesc else s.fullModeDesc,
                    color = pal.sub, fontSize = 12.sp
                )
            }
            item { Text(s.startFromScratch, color = pal.sub, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(pal.card)
                        .border(1.dp, pal.primary, cardShape)
                        .clickable { onPick(null, mode) }
                        .padding(14.dp)
                        .testTag("empty_project_card"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(4.dp)).background(pal.primary), contentAlignment = Alignment.Center) {
                        Text("+", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(s.emptyProjectTitle, color = pal.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(s.emptyProjectDesc, color = pal.sub, fontSize = 12.5.sp)
                    }
                }
            }
            // Directly below + Empty project -> + Import project
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(pal.card)
                        .border(1.dp, pal.border, cardShape)
                        .clickable { onImportClick() }
                        .padding(14.dp)
                        .testTag("import_project_card"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(4.dp)).background(pal.primary), contentAlignment = Alignment.Center) {
                        if (canImport) {
                            Icon(Icons.Default.UploadFile, contentDescription = s.importAction, tint = Color.White, modifier = Modifier.size(22.dp))
                        } else {
                            Icon(Icons.Default.Lock, contentDescription = s.locked, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(s.importProjectTitle, color = pal.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(s.importProjectDesc, color = pal.sub, fontSize = 12.5.sp)
                    }
                }
            }
            item { Text(s.templatesLabel, color = pal.sub, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            items(templates, key = { it.key }) { l ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(pal.card)
                        .border(1.dp, pal.border, cardShape)
                        .clickable { onPick(l.key, mode) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(pal.bg)
                            .border(1.dp, pal.border, RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(l.key.take(4), color = pal.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = TechMonoFont)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(l.localizedName(s), color = pal.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(l.localizedIdea(s), color = pal.sub, fontSize = 12.5.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

/* ============================ Editor ============================ */
@Composable
fun EditorScreen(
    app: AppState,
    circuit: Circuit,
    history: History,
    store: Store,
    pal: Pal,
    selectedPalette: AppPalette,
    storageMode: StorageMode,
    externalFolderName: String,
    showGrid: Boolean,
    followSystem: Boolean,
    selectedLanguage: AppLanguage,
    isGuest: Boolean = false,
    fileSaveAuthorized: Boolean = false,
    hasExternalFolderPerm: Boolean = false,
    notifPermissionGranted: Boolean = true,
    cameraPermissionGranted: Boolean = false,
    micPermissionGranted: Boolean = false,
    skipFileRec: Boolean = false,
    skipNotifRec: Boolean = false,
    skipCameraRec: Boolean = false,
    skipMicRec: Boolean = false,
    onTheme: () -> Unit,
    onToggleGrid: (Boolean) -> Unit,
    onToggleFollowSystem: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onQuickToggleLanguage: () -> Unit,
    onSelectPalette: (AppPalette) -> Unit,
    onSelectStorageMode: (StorageMode) -> Unit,
    onPickExternalFolder: () -> Unit,
    onAuthorizeFileAccess: () -> Unit = {},
    onRevokeFileAccess: () -> Unit = {},
    onRequestNotificationPermission: () -> Unit = {},
    onRequestCameraPermission: () -> Unit = {},
    onRequestMicrophonePermission: () -> Unit = {},
    onSkipRecommendation: (SecurityRecommendation) -> Unit = {},
    onRequireFileSaveAuth: (onAuthorized: () -> Unit) -> Unit = { it() },
    onSwitchUser: (String) -> Unit,
    onSwitchToLogin: () -> Unit,
    onRequireLogin: () -> Unit = onSwitchToLogin,
    onLogout: () -> Unit
) {
    val s = LocalAppStrings.current
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val d = LocalDensity.current.density
    val tm = rememberTextMeasurer()

    var permVersion by remember { mutableStateOf(0) }
    val activeUserName = store.currentUser() ?: if (isGuest) "guest" else "User"
    val userAcct = remember(permVersion, activeUserName, isGuest) { if (isGuest) null else store.currentUserAccount() }
    val username = userAcct?.username ?: if (isGuest) "Guest" else activeUserName
    val userRole = userAcct?.role ?: UserRole.USER
    val perms = remember(permVersion, activeUserName, isGuest) { if (isGuest) UserPermissions() else store.effectivePermissions() }

    var tablePage by remember { mutableStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }
    var showAvatarPicker by remember { mutableStateOf(false) }
    var showOrgPanel by remember { mutableStateOf(false) }
    var showSwitchUser by remember { mutableStateOf(false) }
    var showTerms by remember { mutableStateOf(false) }
    var showCredits by remember { mutableStateOf(false) }

    var showShareMenu by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var exportKey by remember { mutableStateOf<String?>(null) }

    var tool by remember { mutableStateOf("move") }        // move | pan | erase | label
    var running by remember { mutableStateOf(true) }
    var showPalette by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Node?>(null) }
    var pan by remember { mutableStateOf(Offset(24f * d, 24f * d)) }
    var zoom by remember { mutableStateOf(1f) }
    var viewSize by remember { mutableStateOf(IntSize.Zero) }
    var wireFrom by remember { mutableStateOf<Pair<Node, Int>?>(null) }
    var wireEnd by remember { mutableStateOf(Offset.Zero) }
    var dragNode by remember { mutableStateOf<Node?>(null) }
    var pinching by remember { mutableStateOf(false) }
    var labelTarget by remember { mutableStateOf<Node?>(null) }
    var table by remember { mutableStateOf<TTResult?>(null) }
    var askName by remember { mutableStateOf(false) }
    var fitted by remember { mutableStateOf(false) }

    // Canvas Long-Press Copy & Paste state
    var copiedNode by remember { mutableStateOf<Node?>(null) }
    var contextMenuAnchor by remember { mutableStateOf<Offset?>(null) }
    var contextTargetNode by remember { mutableStateOf<Node?>(null) }
    var contextWorldPos by remember { mutableStateOf(Offset.Zero) }

    fun toWorld(p: Offset): Offset = (p - pan) / (zoom * d)
    fun commit() = history.push(circuit.serialize())
    fun autosave() { if (app.name.isNotBlank() && store.canSaveForCurrentMode()) store.save(app.name, circuit.serialize()) }
    fun saveNow() {
        if (app.name.isBlank()) askName = true
        else {
            onRequireFileSaveAuth {
                store.save(app.name, circuit.serialize())
                store.recordOrgUserActivity(username, "Saved Project", "Saved circuit '${app.name}'.", NotificationType.SYSTEM)
                Toast.makeText(ctx, s.saved, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val localImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val text = runCatching {
            ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
        }.getOrNull()
        if (!isValidCircuitDocument(text)) {
            Toast.makeText(ctx, s.invalidCircuitFile, Toast.LENGTH_SHORT).show()
            return@rememberLauncherForActivityResult
        }
        commit()
        circuit.load(text!!)
        selected = null
        autosave()
        store.recordOrgUserActivity(username, "Imported File", "Imported local circuit file into '${app.name.ifBlank { "editor" }}'.", NotificationType.SYSTEM)
        showImportDialog = false
        Toast.makeText(ctx, s.importedCircuitToast, Toast.LENGTH_SHORT).show()
    }

    val localExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val mdText = circuit.serializeMarkdown(app.name.ifBlank { s.untitledCircuit }, username)
        val ok = store.writeTextToUri(uri, mdText)
        if (ok) {
            store.recordOrgUserActivity(username, "Exported File", "Exported '${app.name.ifBlank { "circuit" }}.md' to device.", NotificationType.SYSTEM)
        }
        Toast.makeText(ctx, if (ok) s.exportedFileToast else s.exportFailedToast, Toast.LENGTH_SHORT).show()
    }

    fun nodeAt(w: Offset): Node? = circuit.nodes.lastOrNull {
        w.x in it.x..(it.x + Dim.rw(it)) && w.y in it.y..(it.y + Dim.rh(it))
    }

    fun pinAt(w: Offset): Pair<Node, Int>? {
        var best: Pair<Node, Int>? = null
        var bd = 16f / zoom
        for (n in circuit.nodes) {
            for (i in 0 until Dim.pinCount(n.kind)) {
                if (!circuit.pinEnabled(n, i)) continue
                val dist = (Dim.pin(n, i) - w).getDistance()
                if (dist < bd) { bd = dist; best = n to i }
            }
        }
        return best
    }

    fun wireAt(w: Offset): Wire? = circuit.wires.firstOrNull { wr ->
        val a = circuit.byId(wr.a)
        val b = circuit.byId(wr.b)
        if (a == null || b == null) false
        else {
            val c = bez(Dim.pin(a, wr.ap), Dim.dir(a, wr.ap), Dim.pin(b, wr.bp), Dim.dir(b, wr.bp))
            (0..30).any { i -> (bezAt(c, i / 30f) - w).getDistance() < 10f / zoom }
        }
    }

    fun finishWire() {
        val from = wireFrom ?: return
        val to = pinAt(wireEnd) ?: return
        val snap = circuit.serialize()
        if (circuit.connect(from.first, from.second, to.first, to.second)) {
            history.push(snap)
            circuit.settle()
        }
    }

    fun rotateSelected() {
        if (!perms.canEditCircuit) {
            Toast.makeText(ctx, s.readOnlyEditingDisabled, Toast.LENGTH_SHORT).show()
            return
        }
        val n = selected ?: return
        commit()
        val oldW = Dim.rw(n)
        val oldH = Dim.rh(n)
        n.rot = (n.rot + 1) % 4
        n.x += (oldW - Dim.rw(n)) / 2f
        n.y += (oldH - Dim.rh(n)) / 2f
    }

    fun zoomBy(f: Float) {
        val nz = (zoom * f).coerceIn(0.25f, 4f)
        val center = Offset(viewSize.width / 2f, viewSize.height / 2f)
        pan = center - (center - pan) * (nz / zoom)
        zoom = nz
    }

    fun fitView() {
        if (circuit.nodes.isEmpty() || viewSize.width == 0) { zoom = 1f; pan = Offset(24f * d, 24f * d); return }
        val minX = circuit.nodes.minOf { it.x }
        val minY = circuit.nodes.minOf { it.y }
        val maxX = circuit.nodes.maxOf { it.x + Dim.w(it.kind) }
        val maxY = circuit.nodes.maxOf { it.y + Dim.h(it.kind) }
        val vw = viewSize.width / d
        val vh = viewSize.height / d
        val bw = max(maxX - minX, 1f)
        val bh = max(maxY - minY, 1f)
        val z = minOf((vw - 48f) / bw, (vh - 96f) / bh).coerceIn(0.25f, 1.5f)
        zoom = z
        pan = Offset(((vw - bw * z) / 2f - minX * z) * d, ((vh - bh * z) / 2f - minY * z) * d)
    }

    fun addNode(k: Kind) {
        if (!perms.canEditCircuit) {
            Toast.makeText(ctx, s.readOnlyEditingDisabled, Toast.LENGTH_SHORT).show()
            showPalette = false
            return
        }
        commit()
        val c = toWorld(Offset(viewSize.width / 2f, viewSize.height / 2f))
        val j = (circuit.nodes.size % 5) * 14f
        selected = circuit.add(k, c.x - Dim.w(k) / 2f + j, c.y - Dim.h(k) / 2f + j)
        circuit.settle()
        showPalette = false
        tool = "move"
    }

    fun toggleMode() {
        if (!perms.canEditCircuit) {
            Toast.makeText(ctx, s.readOnlyEditingDisabled, Toast.LENGTH_SHORT).show()
            return
        }
        if (circuit.mode1 == Mode.NORMAL) {
            if (!perms.canUseFullMode) {
                Toast.makeText(ctx, s.permDisabledFull, Toast.LENGTH_SHORT).show()
                return
            }
            commit(); circuit.setMode(Mode.FULL)
        } else if (circuit.hasFullParts()) {
            Toast.makeText(ctx, s.removeFullPartsFirst, Toast.LENGTH_SHORT).show()
        } else {
            commit(); circuit.setMode(Mode.NORMAL)
        }
    }

    LaunchedEffect(viewSize) {
        if (!fitted && viewSize.width > 0) { fitted = true; fitView() }
    }

    LaunchedEffect(running) {
        if (running) while (true) {
            delay(800)
            var hasClock = false
            for (n in circuit.nodes) {
                if (n.kind == Kind.CLOCK) {
                    n.on = !n.on
                    hasClock = true
                }
            }
            if (hasClock) circuit.settle()
        }
    }

    BackHandler { autosave(); app.screen = "home" }

    Column(Modifier.fillMaxSize().background(pal.bg)) {
        val barBtnShape = RoundedCornerShape(6.dp)
        // top bar
        Column(Modifier.fillMaxWidth().background(pal.topBar).statusBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundGlyph(if (s.isArabic) "›" else "‹", pal = pal) { autosave(); app.screen = "home" }
                Text(
                    app.name.ifBlank { s.untitledCircuit },
                    color = pal.ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                )
                RoundGlyph("↶", pal, history.canUndo && perms.canEditCircuit) {
                    history.undo(circuit.serialize())?.let { circuit.load(it); selected = null }
                }
                RoundGlyph("↷", pal, history.canRedo && perms.canEditCircuit) {
                    history.redo(circuit.serialize())?.let { circuit.load(it); selected = null }
                }
                Text(
                    s.save,
                    color = pal.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(barBtnShape)
                        .background(pal.card)
                        .border(1.dp, pal.border, barBtnShape)
                        .clickable { saveNow() }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                        .testTag("editor_save_button")
                )
                Spacer(Modifier.width(6.dp))
                // Share button directly after Save with scrollable menu (Import / Export)
                Box {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(barBtnShape)
                            .background(pal.card)
                            .border(1.dp, pal.border, barBtnShape)
                            .clickable { showShareMenu = true }
                            .testTag("editor_share_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = s.exportAction,
                            tint = pal.ink,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = showShareMenu,
                        onDismissRequest = { showShareMenu = false },
                        modifier = Modifier.background(pal.card)
                    ) {
                        Column(
                            modifier = Modifier
                                .heightIn(max = 180.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            DropdownMenuItem(
                                text = { Text(s.importAction, color = pal.ink, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = {
                                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = pal.primary)
                                },
                                onClick = {
                                    showShareMenu = false
                                    if (!perms.canImport) {
                                        Toast.makeText(ctx, s.permDisabledImport, Toast.LENGTH_SHORT).show()
                                    } else if (!perms.canEditCircuit) {
                                        Toast.makeText(ctx, s.readOnlyEditingDisabled, Toast.LENGTH_SHORT).show()
                                    } else {
                                        showImportDialog = true
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(s.exportAction, color = pal.ink, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = {
                                    Icon(Icons.Default.Download, contentDescription = null, tint = pal.primary)
                                },
                                onClick = {
                                    showShareMenu = false
                                    if (!perms.canShareExport) {
                                        Toast.makeText(ctx, s.permDisabledExport, Toast.LENGTH_SHORT).show()
                                    } else {
                                        exportKey = store.exportWithKey(circuit.serialize())
                                    }
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.width(6.dp))
                Box(
                    Modifier
                        .height(36.dp)
                        .clip(barBtnShape)
                        .background(pal.card)
                        .border(1.dp, pal.border, barBtnShape)
                        .clickable { onQuickToggleLanguage() }
                        .padding(horizontal = 9.dp)
                        .testTag("editor_lang_toggle_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        s.quickLangBadge,
                        color = pal.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(6.dp))
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(barBtnShape)
                        .background(pal.card)
                        .border(1.dp, pal.border, barBtnShape)
                        .clickable { onTheme() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (pal.dark) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = s.toggleThemeDesc,
                        tint = pal.ink,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(6.dp))
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(barBtnShape)
                        .background(pal.card)
                        .border(1.dp, pal.border, barBtnShape)
                        .clickable { showSettings = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = s.settingsDesc,
                        tint = pal.ink,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = pal.border)
        }

        // tools
        val editorTools = remember(s) {
            listOf("move" to s.toolMove, "pan" to s.toolPan, "erase" to s.toolErase, "label" to s.toolLabel)
        }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            editorTools.forEach { (k, t) ->
                Pill(t, tool == k, pal) { tool = k }
            }
            if (tool == "move" && selected != null && perms.canEditCircuit) {
                Pill(s.rotateBtn, false, pal) { rotateSelected() }
            }
            Pill(if (running) s.pauseBtn else s.runBtn, !running, pal) { running = !running }
            Pill(s.tableBtn, false, pal) { tablePage = 0; table = buildTruthTable(circuit, page = 0, s = s) }
            Pill(if (circuit.mode1 == Mode.FULL) s.modeFull else s.modeNormal, circuit.mode1 == Mode.FULL, pal) { toggleMode() }
        }
        Text(
            if (!perms.canEditCircuit) s.hintReadOnly
            else when (tool) {
                "move" -> s.hintMove
                "pan" -> s.hintPan
                "erase" -> s.hintErase
                else -> s.hintLabel
            },
            color = pal.sub, fontSize = 11.sp, modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 6.dp)
        )

        // canvas (schematic canvas direction stays strictly LTR so IC pins & coordinates never flip in RTL)
        Box(Modifier.weight(1f).fillMaxWidth().onSizeChanged { viewSize = it }) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(Modifier.fillMaxSize()) {
                    Canvas(
                        Modifier
                            .fillMaxSize()
                            .clipToBounds()
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    do {
                                        val ev = awaitPointerEvent()
                                        val pressedCount = ev.changes.count { it.pressed }
                                        if (pressedCount >= 2) {
                                            pinching = true
                                            wireFrom = null
                                            dragNode = null
                                            val zc = ev.calculateZoom()
                                            val pc = ev.calculatePan()
                                            val cen = ev.calculateCentroid(useCurrent = true)
                                            if (zc != 1f || pc != Offset.Zero) {
                                                val nz = (zoom * zc).coerceIn(0.25f, 4f)
                                                pan = cen - (cen - pan) * (nz / zoom) + pc
                                                zoom = nz
                                                ev.changes.forEach { if (it.positionChanged()) it.consume() }
                                            } else if (pressedCount == 0) {
                                                pinching = false
                                            }
                                        }
                                    } while (ev.changes.any { it.pressed })
                                    pinching = false
                                }
                            }
                            .pointerInput(perms.canEditCircuit, s) {
                                detectTapGestures(
                                    onPress = { p ->
                                        if (tool == "move") {
                                            val n = nodeAt(toWorld(p))
                                            if (n?.kind == Kind.BUTTON) {
                                                n.on = true; circuit.settle()
                                                tryAwaitRelease()
                                                n.on = false; circuit.settle()
                                            }
                                        }
                                    },
                                    onLongPress = { p ->
                                        if (!perms.canEditCircuit) {
                                            Toast.makeText(ctx, s.readOnlyEditingDisabled, Toast.LENGTH_SHORT).show()
                                            return@detectTapGestures
                                        }
                                        dragNode = null
                                        wireFrom = null
                                        val w = toWorld(p)
                                        val n = nodeAt(w)
                                        if (n != null) {
                                            selected = n
                                            contextTargetNode = n
                                            contextWorldPos = w
                                            contextMenuAnchor = p
                                        } else {
                                            if (copiedNode != null) {
                                                contextTargetNode = null
                                                contextWorldPos = w
                                                contextMenuAnchor = p
                                            } else {
                                                Toast.makeText(ctx, s.holdItemFirstToCopy, Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    onTap = { p ->
                                        contextMenuAnchor = null
                                        val w = toWorld(p)
                                        when (tool) {
                                            "erase" -> {
                                                if (!perms.canEditCircuit) {
                                                    Toast.makeText(ctx, s.readOnlyEditingDisabled, Toast.LENGTH_SHORT).show()
                                                    return@detectTapGestures
                                                }
                                                val n = nodeAt(w)
                                                if (n != null) {
                                                    commit(); circuit.remove(n); circuit.settle()
                                                    if (selected == n) selected = null
                                                } else {
                                                    val wr = wireAt(w)
                                                    if (wr != null) { commit(); circuit.wires.remove(wr); circuit.settle() }
                                                }
                                            }
                                            "label" -> {
                                                if (!perms.canEditCircuit) {
                                                    Toast.makeText(ctx, s.readOnlyEditingDisabled, Toast.LENGTH_SHORT).show()
                                                    return@detectTapGestures
                                                }
                                                nodeAt(w)?.let { labelTarget = it }
                                            }
                                            "pan" -> {
                                                if (!perms.canEditCircuit) {
                                                    Toast.makeText(ctx, s.readOnlyEditingDisabled, Toast.LENGTH_SHORT).show()
                                                    return@detectTapGestures
                                                }
                                                val pin = pinAt(w)
                                                if (pin != null) {
                                                    val n = pin.first
                                                    val i = pin.second
                                                    if (n.kind.isIC && i != 6 && i != 13) {
                                                        commit()
                                                        n.roles[i] = n.roles[i].next()
                                                        n.memo.fill(false)
                                                        circuit.settle()
                                                    }
                                                }
                                            }
                                            else -> {
                                                val n = nodeAt(w)
                                                selected = n
                                                if (n != null && (n.kind == Kind.SWITCH || n.kind == Kind.SPST)) {
                                                    n.on = !n.on; circuit.settle()
                                                }
                                            }
                                        }
                                    }
                                )
                            }
                    .pointerInput(perms.canEditCircuit) {
                        detectDragGestures(
                            onDragStart = { p ->
                                if (pinching) return@detectDragGestures
                                contextMenuAnchor = null
                                val w = toWorld(p)
                                dragNode = null
                                wireFrom = null
                                if (!perms.canEditCircuit) return@detectDragGestures
                                if (tool == "move") {
                                    dragNode = nodeAt(w)
                                    selected = dragNode
                                    if (dragNode != null) commit()
                                } else if (tool == "pan") {
                                    val pin = pinAt(w)
                                    if (pin != null) { wireFrom = pin; wireEnd = w }
                                }
                            },
                            onDrag = { change, amount ->
                                change.consume()
                                when {
                                    wireFrom != null -> wireEnd = toWorld(change.position)
                                    dragNode != null -> {
                                        dragNode?.let {
                                            it.x += amount.x / (zoom * d)
                                            it.y += amount.y / (zoom * d)
                                        }
                                    }
                                    else -> pan += amount
                                }
                            },
                            onDragEnd = { finishWire(); wireFrom = null; dragNode = null },
                            onDragCancel = { wireFrom = null; dragNode = null }
                        )
                    }
                    ) {
                        @Suppress("UNUSED_VARIABLE")
                        val redrawOnSimulation = circuit.tick
                        val sFactor = zoom * density
                        val step = 24f * sFactor
                        if (showGrid && step > 9f) {
                            var gx = ((pan.x % step) + step) % step
                            while (gx < size.width) {
                                var gy = ((pan.y % step) + step) % step
                                while (gy < size.height) { drawCircle(pal.grid, 1.6f * density, Offset(gx, gy)); gy += step }
                                gx += step
                            }
                        }
                        withTransform({ translate(pan.x, pan.y); scale(sFactor, sFactor, Offset.Zero) }) {
                            circuit.wires.forEach { w ->
                                val a = circuit.byId(w.a)
                                val b = circuit.byId(w.b)
                                if (a != null && b != null) {
                                    drawWire(Dim.pin(a, w.ap), Dim.dir(a, w.ap), Dim.pin(b, w.bp), Dim.dir(b, w.bp), w.high, w.conflict, pal)
                                }
                            }
                            wireFrom?.let { f -> drawWire(Dim.pin(f.first, f.second), Dim.dir(f.first, f.second), wireEnd, 0 to 0, false, false, pal, true) }
                            circuit.nodes.forEach { drawNode(it, circuit, tm, pal, it == selected) }
                        }
                    }

                    // Copy / Paste floating menu anchored at long-press position
                    contextMenuAnchor?.let { anchor ->
                        Box(
                            Modifier
                                .offset { IntOffset(anchor.x.toInt(), anchor.y.toInt()) }
                                .size(1.dp)
                        ) {
                            DropdownMenu(
                                expanded = true,
                                onDismissRequest = { contextMenuAnchor = null },
                                modifier = Modifier.background(pal.card)
                            ) {
                                val target = contextTargetNode
                                if (target != null) {
                                    DropdownMenuItem(
                                        text = { Text(s.copyItem(target.kind.localizedLabel(s)), color = pal.ink, fontWeight = FontWeight.Bold) },
                                        leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null, tint = pal.primary) },
                                        onClick = {
                                            copiedNode = target
                                            contextMenuAnchor = null
                                            Toast.makeText(ctx, s.copiedItemToast(target.kind.localizedLabel(s)), Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                } else {
                                    val template = copiedNode
                                    if (template != null) {
                                        DropdownMenuItem(
                                            text = { Text(s.pasteItem(template.kind.localizedLabel(s)), color = pal.ink, fontWeight = FontWeight.Bold) },
                                            leadingIcon = { Icon(Icons.Default.ContentPaste, contentDescription = null, tint = pal.primary) },
                                            onClick = {
                                                commit()
                                                selected = circuit.pasteFrom(template, contextWorldPos)
                                                contextMenuAnchor = null
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // zoom controls
            Row(
                Modifier.align(Alignment.BottomStart).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                Pill("-", false, pal) { zoomBy(1f / 1.25f) }
                Pill("+", false, pal) { zoomBy(1.25f) }
                Pill(s.fitBtn, false, pal) { fitView() }
                Text(
                    "${(zoom * 100).toInt()}%",
                    color = pal.sub,
                    fontSize = 12.sp,
                    fontFamily = TechMonoFont,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (!showPalette) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .size(50.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(pal.primary)
                        .clickable {
                            if (perms.canEditCircuit) showPalette = true
                            else Toast.makeText(ctx, s.readOnlyEditingDisabled, Toast.LENGTH_SHORT).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = s.addElementTitle,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            } else {
                val groupedKinds = remember(circuit.mode1) {
                    val groups = if (circuit.mode1 == Mode.FULL) FULL_PALETTE_GROUPS else NORMAL_PALETTE_GROUPS
                    groups.map { g -> g to Kind.entries.filter { it.group == g } }
                }
                val sheetShape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                val chipShape = RoundedCornerShape(6.dp)
                Column(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .clip(sheetShape)
                        .background(pal.card)
                        .border(1.dp, pal.border, sheetShape)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(s.addElementTitle, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                        Text(s.close, color = pal.primary, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { showPalette = false }.padding(6.dp))
                    }
                    groupedKinds.forEach { (g, itemsInGroup) ->
                        Text(paletteGroupLabel(g, s), color = pal.sub, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp, bottom = 6.dp))
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsInGroup.forEach { k ->
                                Row(
                                    modifier = Modifier
                                        .clip(chipShape)
                                        .background(pal.bg)
                                        .border(1.dp, pal.border, chipShape)
                                        .clickable { addNode(k) }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(k.localizedLabel(s), color = pal.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    if (k.isIC) {
                                        Text(k.chip, color = pal.primary, fontSize = 12.sp, fontFamily = TechMonoFont, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.navigationBarsPadding())
    }

    labelTarget?.let { n ->
        NodeDialog(n, pal, { labelTarget = null }) { lab, v ->
            commit()
            n.label = lab
            if (v != null) n.value = v
            labelTarget = null
            circuit.settle()
        }
    }
    if (askName) {
        NameDialog(s.projectNameTitle, "", pal, { askName = false }) { t ->
            askName = false
            if (t.isNotBlank()) {
                onRequireFileSaveAuth {
                    app.name = t
                    store.save(t, circuit.serialize())
                    store.recordOrgUserActivity(username, "Saved Project", "Saved circuit '$t'.", NotificationType.SYSTEM)
                    Toast.makeText(ctx, s.saved, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    table?.let { t ->
        TruthTableDialog(
            t = t,
            page = tablePage,
            pal = pal,
            onPageChange = { newPage ->
                tablePage = newPage
                table = buildTruthTable(circuit, page = newPage, pageSize = 64, s = s)
            },
            onClose = { table = null }
        )
    }

    if (showImportDialog) {
        ImportProjectDialog(
            pal = pal,
            onImportByKey = { key ->
                val data = store.importByKey(key)
                if (data == null) {
                    s.noCircuitForKey(key)
                } else {
                    commit()
                    circuit.load(data)
                    selected = null
                    autosave()
                    showImportDialog = false
                    Toast.makeText(ctx, "${s.importedCircuitToast} ($key)", Toast.LENGTH_SHORT).show()
                    null
                }
            },
            onImportFromLocal = {
                localImportLauncher.launch(arrayOf("*/*"))
            },
            onDismiss = { showImportDialog = false }
        )
    }

    exportKey?.let { key ->
        ExportProjectDialog(
            pal = pal,
            generatedKey = key,
            onCopyKey = { k ->
                clipboard.setText(AnnotatedString(k))
                Toast.makeText(ctx, "${s.copied}: $k", Toast.LENGTH_SHORT).show()
            },
            onExportToLocal = {
                onRequireFileSaveAuth {
                    val safeName = app.name.ifBlank { "circuit" }.replace(Regex("[^A-Za-z0-9._-]"), "_")
                    localExportLauncher.launch("$safeName.md")
                }
            },
            onDismiss = { exportKey = null }
        )
    }

    if (showSettings) {
        SettingsDialog(
            username = username,
            userRole = userRole,
            isLoggedIn = !isGuest,
            dark = pal.dark,
            showGrid = showGrid,
            followSystem = followSystem,
            selectedLanguage = selectedLanguage,
            selectedPalette = selectedPalette,
            storageMode = storageMode,
            externalFolderName = externalFolderName,
            fileSaveAuthorized = fileSaveAuthorized,
            hasExternalFolderPerm = hasExternalFolderPerm,
            notifPermissionGranted = notifPermissionGranted,
            cameraPermissionGranted = cameraPermissionGranted,
            micPermissionGranted = micPermissionGranted,
            skipFileRec = skipFileRec,
            skipNotifRec = skipNotifRec,
            skipCameraRec = skipCameraRec,
            skipMicRec = skipMicRec,
            pal = pal,
            onToggleDark = { onTheme() },
            onToggleGrid = onToggleGrid,
            onToggleFollowSystem = onToggleFollowSystem,
            onSelectLanguage = onSelectLanguage,
            onSelectPalette = onSelectPalette,
            onSelectStorageMode = onSelectStorageMode,
            onPickExternalFolder = onPickExternalFolder,
            onAuthorizeFileAccess = onAuthorizeFileAccess,
            onRevokeFileAccess = onRevokeFileAccess,
            onRequestNotificationPermission = onRequestNotificationPermission,
            onRequestCameraPermission = onRequestCameraPermission,
            onRequestMicrophonePermission = onRequestMicrophonePermission,
            onSkipRecommendation = onSkipRecommendation,
            onOpenAvatarPicker = {
                showSettings = false
                showAvatarPicker = true
            },
            onOpenOrganizationPanel = {
                showSettings = false
                showOrgPanel = true
            },
            onSwitchUser = {
                showSettings = false
                showSwitchUser = true
            },
            onSignIn = {
                showSettings = false
                autosave()
                onRequireLogin()
            },
            onOpenTerms = { showTerms = true },
            onOpenCredits = { showCredits = true },
            onLogout = {
                showSettings = false
                autosave()
                onLogout()
            },
            onClose = { showSettings = false }
        )
    }

    if (showAvatarPicker) {
        ProfileIconPickerDialog(
            username = username,
            role = userRole,
            currentIcon = userAcct?.avatarIcon ?: "",
            currentPhotoPath = userAcct?.avatarPhotoPath,
            pal = pal,
            onSelectIcon = { icon ->
                store.updateProfileAvatar(username, icon = icon, clearPhoto = true)
                permVersion++
            },
            onPickPhoto = { uri ->
                store.updateProfileAvatar(username, photoUri = uri)
                permVersion++
            },
            onResetPhoto = {
                store.updateProfileAvatar(username, clearPhoto = true)
                permVersion++
            },
            onClose = { showAvatarPicker = false }
        )
    }

    if (showSwitchUser) {
        SwitchUserDialog(
            store = store,
            currentUsername = username,
            pal = pal,
            onSwitchAccount = { target ->
                showSwitchUser = false
                onSwitchUser(target)
            },
            onSignInAnother = {
                showSwitchUser = false
                onSwitchToLogin()
            },
            onClose = { showSwitchUser = false }
        )
    }

    if (showOrgPanel && userAcct != null) {
        OrganizationOwnerDialog(
            store = store,
            pal = pal,
            ownerAccount = userAcct,
            onCopyKey = { k ->
                clipboard.setText(AnnotatedString(k))
                Toast.makeText(ctx, s.copiedOrgKeyToast, Toast.LENGTH_SHORT).show()
            },
            onMembersUpdated = { permVersion++ },
            onClose = { showOrgPanel = false }
        )
    }

    if (showTerms) TermsDialog(pal) { showTerms = false }
    if (showCredits) CreditsDialog(pal) { showCredits = false }
}

@Composable
fun TruthTableDialog(t: TTResult, page: Int, pal: Pal, onPageChange: (Int) -> Unit, onClose: () -> Unit) {
    val s = LocalAppStrings.current
    val pageSize = 64
    val totalPages = max(1, (t.totalRows + pageSize - 1) / pageSize)

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(s.truthTableTitle, color = pal.ink, modifier = Modifier.weight(1f))
                if (t.error == null && totalPages > 1) {
                    Text(s.pageOf(page + 1, totalPages), color = pal.sub, fontSize = 12.sp, fontFamily = TechMonoFont)
                }
            }
        },
        text = {
            if (t.error != null) {
                Text(t.error, color = pal.sub)
            } else {
                Column {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(pal.primary)
                                    .padding(vertical = 8.dp)
                            ) {
                                t.heads.forEach { h ->
                                    Text(
                                        h,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = TechMonoFont,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            LazyColumn(Modifier.heightIn(max = 320.dp)) {
                                items(t.rows.size) { rowIdx ->
                                    val r = t.rows[rowIdx]
                                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                        r.forEachIndexed { i, v ->
                                            Text(
                                                v,
                                                color = if (i < t.nIn) pal.ink else pal.primary,
                                                fontSize = 14.sp,
                                                fontWeight = if (i < t.nIn) FontWeight.Normal else FontWeight.Bold,
                                                fontFamily = TechMonoFont,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (totalPages > 1) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Pill(s.prevPage, page > 0, pal) {
                                if (page > 0) onPageChange(page - 1)
                            }
                            Text(
                                s.rowsRange(page * pageSize + 1, minOf((page + 1) * pageSize, t.totalRows), t.totalRows),
                                color = pal.sub,
                                fontSize = 11.sp,
                                fontFamily = TechMonoFont
                            )
                            Pill(s.nextPage, page < totalPages - 1, pal) {
                                if (page < totalPages - 1) onPageChange(page + 1)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text(s.close, color = pal.primary) } }
    )
}
