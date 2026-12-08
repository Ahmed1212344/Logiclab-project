@file:Suppress("DEPRECATION")

package com.legendAhmed.logiclab

import android.net.Uri
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role as SemanticsRole
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.legendAhmed.logiclab.ui.theme.AppPalette
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.OnlineGreen
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont

private val USER_PLANS = listOf("Basic", "Standard", "Premium")

private data class DeletedProjectSnapshot(
    val name: String,
    val data: String,
    val isPublic: Boolean
)

/**
 * Main screen after Login showing saved projects, lessons, teams, notifications, and clickable UserProfileHeader.
 */
@Composable
fun HomeScreen(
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
    initialChooserOpen: Boolean = false,
    fileSaveAuthorized: Boolean = false,
    hasExternalFolderPerm: Boolean = false,
    notifPermissionGranted: Boolean = true,
    cameraPermissionGranted: Boolean = false,
    micPermissionGranted: Boolean = false,
    skipFileRec: Boolean = false,
    skipNotifRec: Boolean = false,
    skipCameraRec: Boolean = false,
    skipMicRec: Boolean = false,
    onConsumedInitialChooser: () -> Unit = {},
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
    onPermissionsChanged: () -> Unit = {},
    onRequireFileSaveAuth: (onAuthorized: () -> Unit) -> Unit = { it() },
    onSwitchUser: (String) -> Unit,
    onSwitchToLogin: () -> Unit,
    onRequireLogin: () -> Unit = onSwitchToLogin,
    onLogout: () -> Unit
) {
    val s = LocalAppStrings.current
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var version by remember { mutableStateOf(0) }
    val activeUserName = store.currentUser() ?: if (isGuest) "guest" else "User"

    LaunchedEffect(activeUserName, isGuest) {
        if (!isGuest) {
            store.ensureWelcomeNotification()
        }
        version++
    }

    val names = remember(version, activeUserName, storageMode, externalFolderName) { store.names() }
    val userAcct = remember(version, activeUserName, isGuest) { if (isGuest) null else store.currentUserAccount() }
    val username = userAcct?.username ?: if (isGuest) "Guest" else activeUserName
    val userRole = userAcct?.role ?: UserRole.USER
    val customRoleTitle = userAcct?.customRoleTitle ?: ""
    val perms = remember(version, activeUserName, isGuest) { if (isGuest) UserPermissions() else store.effectivePermissions() }
    val unreadNotifs = remember(version, activeUserName, isGuest) { if (isGuest) 0 else store.unreadNotificationCount(username) }
    val notifications = remember(version, activeUserName, isGuest) { if (isGuest) emptyList() else store.notificationsForUser(username) }

    var chooser by remember { mutableStateOf(false) }
    LaunchedEffect(initialChooserOpen) {
        if (initialChooserOpen) {
            chooser = true
            onConsumedInitialChooser()
        }
    }
    var nameStep by remember { mutableStateOf(false) }
    var templateKey by remember { mutableStateOf<String?>(null) }
    var pickedMode by remember { mutableStateOf(Mode.NORMAL) }
    var importedData by remember { mutableStateOf<String?>(null) }
    var importedDefaultName by remember { mutableStateOf("") }

    var showSettings by remember { mutableStateOf(false) }
    var showAvatarPicker by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var showOrgPanel by remember { mutableStateOf(false) }
    var showSwitchUser by remember { mutableStateOf(false) }
    var showTerms by remember { mutableStateOf(false) }
    var showCredits by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var deletedSnapshot by remember { mutableStateOf<DeletedProjectSnapshot?>(null) }

    fun open(name: String, data: String) {
        circuit.load(data)
        history.clear()
        app.name = name
        app.screen = "editor"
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
        val rawName = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.') ?: "Imported"
        importedData = text
        importedDefaultName = rawName.take(28).ifBlank { "Imported" }
        templateKey = null
        showImportDialog = false
        nameStep = true
    }

    Box(Modifier.fillMaxSize().background(pal.bg)) {
        val controlShape = RoundedCornerShape(6.dp)
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(pal.topBar)
                    .statusBarsPadding()
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(s.appName, color = pal.ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (storageMode == StorageMode.EXTERNAL) s.externalSub(externalFolderName)
                                else if (isGuest) s.guestSub
                                else s.workspaceSub,
                                color = pal.sub,
                                fontSize = 11.5.sp
                            )
                        }
                        if (!isGuest) {
                            Box(
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .size(38.dp)
                                    .clip(controlShape)
                                    .background(pal.card)
                                    .border(1.dp, pal.border, controlShape)
                                    .clickable { showNotifications = true }
                                    .testTag("notifications_bell_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = s.notificationsDesc,
                                    tint = pal.ink,
                                    modifier = Modifier.size(18.dp)
                                )
                                if (unreadNotifs > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(3.dp)
                                            .size(15.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Danger),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (unreadNotifs > 9) "9+" else unreadNotifs.toString(),
                                            color = Color.White,
                                            fontSize = 8.5.sp,
                                            fontFamily = TechMonoFont,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            UserProfileHeader(
                                username = username,
                                role = userRole,
                                customRoleTitle = customRoleTitle,
                                avatarIcon = userAcct?.avatarIcon ?: "",
                                avatarPhotoPath = userAcct?.avatarPhotoPath,
                                pal = pal,
                                modifier = Modifier.widthIn(max = 205.dp),
                                onClick = { showSettings = true }
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onRequireLogin,
                                    border = BorderStroke(1.dp, pal.primary),
                                    shape = controlShape,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.height(36.dp).testTag("header_sign_in_button")
                                ) {
                                    Text(s.signInBtn, color = pal.primary, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(controlShape)
                                        .background(pal.card)
                                        .border(1.dp, pal.border, controlShape)
                                        .clickable { showSettings = true }
                                        .testTag("header_settings_button"),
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
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    val homeTabs = listOf(
                        "projects" to s.tabProjects,
                        "learn" to s.tabLearn,
                        "teams" to s.tabTeams
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        homeTabs.forEachIndexed { i, (tagKey, label) ->
                            val selected = app.tab == i
                            Text(
                                label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else pal.ink,
                                modifier = Modifier
                                    .clip(controlShape)
                                    .background(if (selected) pal.primary else pal.card)
                                    .border(1.dp, if (selected) pal.primary else pal.border, controlShape)
                                    .clickable {
                                        if (i == 2 && isGuest) {
                                            Toast.makeText(ctx, s.signInTeamsToast, Toast.LENGTH_SHORT).show()
                                            onRequireLogin()
                                        } else {
                                            app.tab = i
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag("home_tab_$tagKey")
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Box(
                            Modifier
                                .height(36.dp)
                                .clip(controlShape)
                                .background(pal.card)
                                .border(1.dp, pal.border, controlShape)
                                .clickable { onQuickToggleLanguage() }
                                .padding(horizontal = 10.dp)
                                .testTag("home_lang_toggle_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                s.quickLangBadge,
                                color = pal.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(controlShape)
                                .background(pal.card)
                                .border(1.dp, pal.border, controlShape)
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
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = pal.border)
            }

            if (app.tab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 130.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(names, key = { it }) { n ->
                        val data = remember(n, version, activeUserName, storageMode) { store.read(n) }
                        val isPublic = remember(n, version, activeUserName, isGuest) {
                            if (isGuest) false else store.isProjectPublic(n, username)
                        }
                        val (nodeCount, wireCount, isFullMode) = remember(data) {
                            val lines = data.lines()
                            Triple(
                                lines.count { it.startsWith("N|") },
                                lines.count { it.startsWith("W|") },
                                lines.any { it == "M|FULL" }
                            )
                        }
                        val modeName = if (isFullMode) s.modeFull else s.modeNormal
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(controlShape)
                                .background(pal.card)
                                .border(1.dp, pal.border, controlShape)
                                .clickable { open(n, data) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(pal.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    n.first().uppercase(),
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = TechMonoFont
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(n, color = pal.ink, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    s.projectStats(nodeCount, wireCount, modeName),
                                    color = pal.sub,
                                    fontSize = 11.5.sp,
                                    fontFamily = if (s.isArabic) null else TechMonoFont
                                )
                                Spacer(Modifier.height(6.dp))
                                val visShape = RoundedCornerShape(4.dp)
                                Row(
                                    modifier = Modifier
                                        .clip(visShape)
                                        .background(if (isPublic) OnlineGreen.copy(alpha = 0.14f) else pal.bg)
                                        .border(1.dp, if (isPublic) OnlineGreen else pal.border, visShape)
                                        .clickable {
                                            if (isGuest) {
                                                Toast.makeText(ctx, s.signInPublishToast, Toast.LENGTH_SHORT).show()
                                                onRequireLogin()
                                            } else {
                                                store.setProjectPublic(n, !isPublic)
                                                version++
                                                Toast.makeText(
                                                    ctx,
                                                    if (!isPublic) s.markedPublicToast(n) else s.markedPrivateToast(n),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                        .testTag("visibility_toggle_$n"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isPublic) Icons.Default.Public else Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = if (isPublic) OnlineGreen else pal.sub,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        if (isPublic) s.statusPublic else s.statusPrivate,
                                        color = if (isPublic) OnlineGreen else pal.sub,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                if (perms.canDeleteProject) s.delete else s.locked,
                                color = if (perms.canDeleteProject) pal.sub else Danger.copy(alpha = 0.7f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clickable {
                                        if (perms.canDeleteProject) {
                                            deletedSnapshot = DeletedProjectSnapshot(n, data, isPublic)
                                            store.delete(n)
                                            version++
                                        } else {
                                            Toast.makeText(ctx, s.permDisabledDelete, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    .padding(8.dp)
                            )
                        }
                    }
                }
            } else if (app.tab == 1) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(lessons, key = { it.key }) { l ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(controlShape)
                                .background(pal.card)
                                .border(1.dp, pal.border, controlShape)
                                .padding(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(l.localizedName(s), color = pal.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(
                                    if (l.mode == Mode.FULL) s.modeFull else s.modeNormal,
                                    color = pal.primary,
                                    fontSize = 10.sp,
                                    fontFamily = if (s.isArabic) null else TechMonoFont,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(pal.bg)
                                        .border(1.dp, pal.border, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(l.localizedIdea(s), color = pal.sub, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        l.table,
                                        color = pal.ink,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp,
                                        fontFamily = TechMonoFont,
                                        modifier = Modifier
                                            .weight(0.95f)
                                            .heightIn(min = 165.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(pal.bg)
                                            .border(1.dp, pal.border, RoundedCornerShape(4.dp))
                                            .padding(10.dp)
                                    )
                                    CircuitPreviewCanvas(
                                        lessonKey = l.key,
                                        pal = pal,
                                        modifier = Modifier
                                            .weight(1.25f)
                                            .testTag("lesson_preview_${l.key}")
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Pill(s.loadCircuit, true, pal) {
                                if (l.mode == Mode.FULL && !perms.canUseFullMode) {
                                    Toast.makeText(ctx, s.permDisabledFull, Toast.LENGTH_SHORT).show()
                                } else {
                                    val c = Circuit()
                                    buildDemo(c, l.key)
                                    open("", c.serialize())
                                }
                            }
                        }
                    }
                }
            } else {
                TeamsTabContent(
                    store = store,
                    username = username,
                    pal = pal,
                    onTeamChanged = { version++ },
                    onPermissionsChanged = onPermissionsChanged,
                    onOpenTeamProject = { proj ->
                        if (proj.ownerUsername.equals(username, ignoreCase = true)) {
                            open(proj.projectName, proj.data)
                        } else {
                            Toast.makeText(
                                ctx,
                                s.viewingPublicProjectToast(proj.ownerUsername, proj.projectName),
                                Toast.LENGTH_LONG
                            ).show()
                            open("", proj.data)
                        }
                    }
                )
            }
        }

        // Undo Delete Project floating banner
        deletedSnapshot?.let { snap ->
            if (app.tab == 0) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, bottom = 84.dp)
                        .fillMaxWidth()
                        .clip(controlShape)
                        .background(pal.card)
                        .border(1.dp, pal.primary, controlShape)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        s.deletedBanner(snap.name),
                        color = pal.ink,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            val doRestore = {
                                store.save(snap.name, snap.data)
                                if (!isGuest) {
                                    store.setProjectPublic(snap.name, snap.isPublic)
                                    store.recordOrgUserActivity(
                                        actorUsername = username,
                                        title = "Restored Project",
                                        detail = "Restored deleted circuit '${snap.name}'.",
                                        type = NotificationType.SYSTEM
                                    )
                                }
                                deletedSnapshot = null
                                version++
                                Toast.makeText(ctx, s.restoredToast(snap.name), Toast.LENGTH_SHORT).show()
                            }
                            if (store.canSaveForCurrentMode()) {
                                doRestore()
                            } else {
                                onRequireFileSaveAuth { doRestore() }
                            }
                        },
                        modifier = Modifier.testTag("undo_delete_project_button")
                    ) {
                        Icon(Icons.Default.Undo, contentDescription = null, tint = pal.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.undoUpper, color = pal.primary, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                    IconButton(
                        onClick = { deletedSnapshot = null },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = s.close, tint = pal.sub, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        if (app.tab == 0) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(20.dp)
                    .clip(controlShape)
                    .background(pal.primary)
                    .clickable {
                        if (perms.canCreateProject) {
                            chooser = true
                        } else {
                            Toast.makeText(ctx, s.permDisabledCreate, Toast.LENGTH_SHORT).show()
                        }
                    }
                    .padding(horizontal = 18.dp, vertical = 13.dp)
                    .testTag("new_project_button"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!perms.canCreateProject) {
                    Icon(Icons.Default.Lock, contentDescription = s.locked, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    s.newProjectFab,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    BackHandler(enabled = chooser) { chooser = false }
    if (chooser) {
        NewProjectScreen(
            pal = pal,
            canUseFullMode = perms.canUseFullMode,
            canImport = perms.canImport,
            onBack = { chooser = false },
            onImportClick = {
                if (perms.canImport) {
                    showImportDialog = true
                } else {
                    Toast.makeText(ctx, s.permDisabledImport, Toast.LENGTH_SHORT).show()
                }
            },
            onPick = { key, mode ->
                importedData = null
                importedDefaultName = ""
                templateKey = key
                pickedMode = mode
                nameStep = true
            }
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
                    importedData = data
                    importedDefaultName = "Shared $key"
                    templateKey = null
                    showImportDialog = false
                    nameStep = true
                    null
                }
            },
            onImportFromLocal = {
                localImportLauncher.launch(arrayOf("*/*"))
            },
            onDismiss = { showImportDialog = false }
        )
    }

    if (nameStep) {
        val tpl = lessons.firstOrNull { it.key == templateKey }
        val initial = if (importedData != null) importedDefaultName else (tpl?.localizedName(s) ?: "")
        NameDialog(s.projectNameTitle, initial, pal, {
            nameStep = false
            importedData = null
        }) { n ->
            val name = n.ifBlank { "${s.untitledPrefix} ${names.size + 1}" }
            val pendingImport = importedData
            val pendingTemplate = templateKey
            val pendingMode = pickedMode
            val finalizeCreateAndSave: () -> Unit = {
                nameStep = false
                chooser = false
                circuit.clearAll()
                if (pendingImport != null) {
                    circuit.load(pendingImport)
                    importedData = null
                } else {
                    circuit.mode1 = pendingMode
                    pendingTemplate?.let { buildDemo(circuit, it) }
                }
                history.clear()
                app.name = name
                app.screen = "editor"
                store.save(name, circuit.serialize())
                store.recordOrgUserActivity(
                    actorUsername = username,
                    title = "Created Project",
                    detail = "Created circuit '$name'.",
                    type = NotificationType.SYSTEM
                )
                version++
            }
            if (store.canSaveForCurrentMode()) {
                finalizeCreateAndSave()
            } else {
                nameStep = false
                onRequireFileSaveAuth { finalizeCreateAndSave() }
            }
        }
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
            onSelectStorageMode = { mode ->
                onSelectStorageMode(mode)
                version++
            },
            onPickExternalFolder = onPickExternalFolder,
            onAuthorizeFileAccess = onAuthorizeFileAccess,
            onRevokeFileAccess = {
                onRevokeFileAccess()
                version++
            },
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
                onRequireLogin()
            },
            onOpenTerms = { showTerms = true },
            onOpenCredits = { showCredits = true },
            onLogout = {
                showSettings = false
                store.logout()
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
                version++
            },
            onPickPhoto = { uri ->
                store.updateProfileAvatar(username, photoUri = uri)
                version++
            },
            onResetPhoto = {
                store.updateProfileAvatar(username, clearPhoto = true)
                version++
            },
            onClose = { showAvatarPicker = false }
        )
    }

    if (showNotifications) {
        NotificationsDialog(
            notifications = notifications,
            pal = pal,
            notifPermissionGranted = notifPermissionGranted,
            onRequestNotificationPermission = onRequestNotificationPermission,
            onMarkAllRead = {
                store.markAllNotificationsRead(username)
                version++
            },
            onClearAll = {
                store.clearNotifications(username)
                version++
            },
            onClose = {
                store.markAllNotificationsRead(username)
                version++
                showNotifications = false
            }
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
                version++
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
            onMembersUpdated = { version++ },
            onClose = { showOrgPanel = false }
        )
    }

    if (showTerms) TermsDialog(pal) { showTerms = false }
    if (showCredits) CreditsDialog(pal) { showCredits = false }
}

@Composable
fun LoginScreen(
    store: Store,
    pal: Pal,
    selectedPalette: AppPalette,
    storageMode: StorageMode,
    externalFolderName: String,
    showGrid: Boolean,
    followSystem: Boolean,
    selectedLanguage: AppLanguage,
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
    onBackToSplash: () -> Unit,
    onContinueAsGuest: () -> Unit,
    onAuthenticated: () -> Unit
) {
    val s = LocalAppStrings.current
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var isRegister by remember { mutableStateOf(false) }
    var identifier by remember { mutableStateOf("") } // Username or Email on Login; Username on Register
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf(UserRole.USER) }
    var selectedPlan by remember { mutableStateOf("Basic") }
    var age by remember { mutableStateOf(20f) }

    // Email OTP verification state
    var sentOtp by remember { mutableStateOf<String?>(null) }
    var otpInput by remember { mutableStateOf("") }
    var emailVerified by remember { mutableStateOf(false) }

    // Organization registration state
    var orgName by remember { mutableStateOf("") }
    var orgDepartment by remember { mutableStateOf("") }
    var orgContact by remember { mutableStateOf("") }
    var accountCountText by remember { mutableStateOf("2") }
    val memberRoles = remember { mutableStateListOf("Engineer", "Tester") }
    var generatedOrgKey by remember { mutableStateOf(generateOrgKey()) }
    var orgProvisionSummary by remember { mutableStateOf<Pair<String, List<UserAccount>>?>(null) }

    var agreedToTerms by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    var showSettings by remember { mutableStateOf(false) }
    var showTerms by remember { mutableStateOf(false) }
    var showCredits by remember { mutableStateOf(false) }

    fun syncRoleListCount(count: Int) {
        val clamped = count.coerceIn(1, 20)
        while (memberRoles.size < clamped) {
            memberRoles.add("Role ${memberRoles.size + 1}")
        }
        while (memberRoles.size > clamped) {
            memberRoles.removeAt(memberRoles.lastIndex)
        }
    }

    BackHandler { onBackToSplash() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pal.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        val shape = RoundedCornerShape(8.dp)
        val fieldShape = RoundedCornerShape(6.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(pal.card)
                .border(1.dp, pal.border, shape)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBackToSplash, shape = fieldShape) {
                    Text(s.backToGuide, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .height(36.dp)
                            .clip(fieldShape)
                            .background(pal.bg)
                            .border(1.dp, pal.border, fieldShape)
                            .clickable(onClick = onQuickToggleLanguage)
                            .padding(horizontal = 10.dp)
                            .testTag("login_lang_toggle_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            s.quickLangBadge,
                            color = pal.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(fieldShape)
                            .background(pal.bg)
                            .border(1.dp, pal.border, fieldShape)
                            .clickable(onClick = onTheme),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (pal.dark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = s.toggleThemeDesc,
                            tint = pal.ink,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(fieldShape)
                            .background(pal.bg)
                            .border(1.dp, pal.border, fieldShape)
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
            }

            Box(
                Modifier
                    .size(52.dp)
                    .clip(fieldShape)
                    .background(pal.bg)
                    .border(1.dp, pal.border, fieldShape),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { context ->
                        ImageView(context).apply {
                            setImageResource(R.mipmap.ic_launcher)
                            scaleType = ImageView.ScaleType.CENTER_CROP
                        }
                    },
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(s.appName, color = pal.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(
                if (isRegister) s.createWorkspaceAccount else s.signInWithUserOrEmail,
                color = pal.sub,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(16.dp))

            // Role Radio Buttons: User vs Organization (shown in BOTH Login and Register)
            Text(
                s.accountRole,
                color = pal.ink,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            val roleOptions = listOf(
                UserRole.USER to s.roleUser,
                UserRole.ORGANIZATION to s.roleOrganization
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                roleOptions.forEach { (role, label) ->
                    val picked = selectedRole == role
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(fieldShape)
                            .background(if (picked) pal.primary.copy(alpha = 0.14f) else pal.bg)
                            .border(1.dp, if (picked) pal.primary else pal.border, fieldShape)
                            .selectable(
                                selected = picked,
                                onClick = { selectedRole = role; error = null },
                                role = SemanticsRole.RadioButton
                            )
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                            .testTag("role_radio_${role.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = picked,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(selectedColor = pal.primary, unselectedColor = pal.sub)
                        )
                        Spacer(Modifier.width(4.dp))
                        Column {
                            Text(
                                label,
                                color = if (picked) pal.primary else pal.ink,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (role == UserRole.ORGANIZATION) s.roleOrgSub else s.roleUserSub,
                                color = pal.sub,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Username (or Username/Email on Login)
            OutlinedTextField(
                value = identifier,
                onValueChange = { identifier = it; error = null },
                label = {
                    Text(
                        when {
                            !isRegister -> s.usernameOrEmail
                            selectedRole == UserRole.ORGANIZATION -> s.ownerUsername
                            else -> s.usernameLabel
                        }
                    )
                },
                singleLine = true,
                shape = fieldShape,
                modifier = Modifier.fillMaxWidth().testTag("username_input")
            )

            // Email + Simulated OTP Verification (Register mode)
            if (isRegister) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailVerified = false
                            sentOtp = null
                            otpInput = ""
                            error = null
                        },
                        label = { Text(s.emailAddress) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = pal.primary) },
                        trailingIcon = {
                            if (emailVerified) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = OnlineGreen)
                            }
                        },
                        shape = fieldShape,
                        modifier = Modifier.weight(1f).testTag("register_email_input")
                    )
                    Button(
                        onClick = {
                            if (!isValidEmail(email)) {
                                error = s.enterValidEmailFirst
                            } else {
                                val code = generateOtpCode()
                                sentOtp = code
                                emailVerified = false
                                otpInput = ""
                                error = null
                                Toast.makeText(ctx, s.otpSentToast(email.trim(), code), Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                        shape = fieldShape,
                        modifier = Modifier.height(52.dp).testTag("send_otp_button")
                    ) {
                        Text(if (sentOtp == null) s.sendOtp else s.resendOtp, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                AnimatedVisibility(visible = sentOtp != null && !emailVerified) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .clip(fieldShape)
                            .background(pal.primary.copy(alpha = 0.1f))
                            .border(1.dp, pal.primary, fieldShape)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            s.testOtpBanner(email.trim(), sentOtp ?: ""),
                            color = pal.primary,
                            fontWeight = FontWeight.Bold,
                            fontFamily = if (s.isArabic) null else TechMonoFont,
                            fontSize = 13.sp,
                            modifier = Modifier.testTag("otp_banner_text")
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = otpInput,
                                onValueChange = { v -> otpInput = v.filter { it.isDigit() }.take(6); error = null },
                                label = { Text(s.enterSixDigitOtp) },
                                singleLine = true,
                                shape = fieldShape,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("otp_code_input")
                            )
                            Button(
                                onClick = {
                                    if (otpInput == sentOtp) {
                                        emailVerified = true
                                        error = null
                                        Toast.makeText(ctx, s.emailVerifiedToast, Toast.LENGTH_SHORT).show()
                                    } else {
                                        error = s.incorrectOtp
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                                shape = fieldShape,
                                modifier = Modifier.height(50.dp).testTag("verify_otp_button")
                            ) {
                                Text(s.verify, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; error = null },
                label = { Text(s.passwordLabel) },
                singleLine = true,
                shape = fieldShape,
                visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { showPass = !showPass }) {
                        Text(if (showPass) s.hide else s.show, color = pal.primary, fontSize = 12.sp)
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("password_input")
            )

            // Role-specific fields in Register mode
            if (isRegister && selectedRole == UserRole.USER) {
                Spacer(Modifier.height(16.dp))
                Text(
                    s.selectPlan,
                    color = pal.ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    USER_PLANS.forEach { plan ->
                        val picked = selectedPlan == plan
                        val planLabel = when (plan) {
                            "Basic" -> s.planBasic
                            "Standard" -> s.planStandard
                            "Premium" -> s.planPremium
                            else -> plan
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(fieldShape)
                                .background(if (picked) pal.primary.copy(alpha = 0.14f) else pal.bg)
                                .border(1.dp, if (picked) pal.primary else pal.border, fieldShape)
                                .selectable(
                                    selected = picked,
                                    onClick = { selectedPlan = plan },
                                    role = SemanticsRole.RadioButton
                                )
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            RadioButton(
                                selected = picked,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(selectedColor = pal.primary, unselectedColor = pal.sub)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                planLabel,
                                color = if (picked) pal.primary else pal.ink,
                                fontSize = 12.sp,
                                fontWeight = if (picked) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.ageLabel, color = pal.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${age.toInt()} ${s.yearsUnit}",
                        color = pal.primary,
                        fontSize = 13.sp,
                        fontFamily = if (s.isArabic) null else TechMonoFont,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = age,
                    onValueChange = { age = it },
                    valueRange = 12f..80f,
                    colors = SliderDefaults.colors(
                        thumbColor = pal.primary,
                        activeTrackColor = pal.primary,
                        inactiveTrackColor = pal.border
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            } else if (isRegister && selectedRole == UserRole.ORGANIZATION) {
                // Organization Registration (Plans are HIDDEN)
                Spacer(Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(fieldShape)
                        .background(pal.bg)
                        .border(1.dp, pal.border, fieldShape)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Business, contentDescription = null, tint = pal.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.orgInfoTitle, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    OutlinedTextField(
                        value = orgName,
                        onValueChange = { orgName = it; error = null },
                        label = { Text(s.orgNameLabel) },
                        singleLine = true,
                        shape = fieldShape,
                        modifier = Modifier.fillMaxWidth().testTag("org_name_input")
                    )
                    OutlinedTextField(
                        value = orgDepartment,
                        onValueChange = { orgDepartment = it; error = null },
                        label = { Text(s.orgDepartmentLabel) },
                        singleLine = true,
                        shape = fieldShape,
                        modifier = Modifier.fillMaxWidth().testTag("org_department_input")
                    )
                    OutlinedTextField(
                        value = orgContact,
                        onValueChange = { orgContact = it; error = null },
                        label = { Text(s.orgContactLabel) },
                        singleLine = true,
                        shape = fieldShape,
                        modifier = Modifier.fillMaxWidth().testTag("org_contact_input")
                    )

                    // 12-character Organization Key (XXXX-XXXX-XXXX)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(fieldShape)
                            .background(pal.card)
                            .border(1.dp, pal.primary, fieldShape)
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Key, contentDescription = null, tint = pal.primary, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.orgKeyTestLabel, color = pal.sub, fontSize = 11.sp)
                            }
                            TextButton(onClick = { generatedOrgKey = generateOrgKey() }) {
                                Text(s.newKeyBtn, color = pal.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = generatedOrgKey,
                                color = pal.primary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = TechMonoFont,
                                modifier = Modifier.weight(1f).testTag("org_key_text")
                            )
                            IconButton(onClick = {
                                clipboard.setText(AnnotatedString(generatedOrgKey))
                                Toast.makeText(ctx, "${s.copied} $generatedOrgKey", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = s.copy, tint = pal.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // Number of accounts + typed Role textboxes (Emp# naming)
                    OutlinedTextField(
                        value = accountCountText,
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(2)
                            accountCountText = digits
                            val count = digits.toIntOrNull()
                            if (count != null && count in 1..20) {
                                syncRoleListCount(count)
                            }
                        },
                        label = { Text(s.accountCountLabel) },
                        singleLine = true,
                        shape = fieldShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("org_account_count_input")
                    )

                    Text(
                        s.assignRolesHeader(memberRoles.size),
                        color = pal.ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    memberRoles.forEachIndexed { idx, roleVal ->
                        OutlinedTextField(
                            value = roleVal,
                            onValueChange = { memberRoles[idx] = it },
                            label = { Text(s.empRoleLabel(idx + 1)) },
                            singleLine = true,
                            shape = fieldShape,
                            modifier = Modifier.fillMaxWidth().testTag("org_role_input_$idx")
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(fieldShape)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = agreedToTerms,
                    onCheckedChange = { agreedToTerms = it; error = null },
                    colors = CheckboxDefaults.colors(checkedColor = pal.primary, uncheckedColor = pal.sub)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    s.agreePrefix,
                    color = pal.sub,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { agreedToTerms = !agreedToTerms; error = null }
                )
                Text(
                    s.termsAndConditions,
                    color = pal.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { showTerms = true }
                )
            }

            if (error != null) {
                Spacer(Modifier.height(6.dp))
                Text(error!!, color = Danger, fontSize = 12.sp, modifier = Modifier.fillMaxWidth())
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = {
                    if (!agreedToTerms) {
                        error = s.agreeTermsError
                        return@Button
                    }
                    if (isRegister) {
                        if (!emailVerified) {
                            error = s.verifyOtpFirstError
                            return@Button
                        }
                        if (selectedRole == UserRole.USER) {
                            val (ok, err) = store.registerUser(identifier, email, password, selectedPlan, age.toInt(), ar = s.isArabic)
                            if (ok) {
                                store.login(identifier, password, UserRole.USER, ar = s.isArabic)
                                onAuthenticated()
                            } else {
                                error = err
                            }
                        } else {
                            val count = accountCountText.toIntOrNull()?.coerceIn(1, 20)
                            if (count == null) {
                                error = s.invalidAccountCountError
                                return@Button
                            }
                            syncRoleListCount(count)
                            val (createdMembers, err) = store.registerOrganization(
                                ownerUsername = identifier,
                                ownerEmail = email,
                                ownerPassword = password,
                                orgName = orgName,
                                orgDepartment = orgDepartment,
                                orgContact = orgContact,
                                memberRoles = memberRoles.toList(),
                                orgKey = generatedOrgKey,
                                ar = s.isArabic
                            )
                            if (createdMembers != null) {
                                store.login(identifier, password, UserRole.ORGANIZATION, ar = s.isArabic)
                                orgProvisionSummary = generatedOrgKey to createdMembers
                            } else {
                                error = err
                            }
                        }
                    } else {
                        when (val res = store.login(identifier, password, selectedRole, ar = s.isArabic)) {
                            is LoginResult.Success -> onAuthenticated()
                            is LoginResult.Error -> error = res.message
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                shape = fieldShape,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("login_submit_button")
            ) {
                Text(
                    when {
                        isRegister && selectedRole == UserRole.ORGANIZATION -> s.createOrgAccount
                        isRegister -> s.createUserAccount
                        selectedRole == UserRole.ORGANIZATION -> s.loginAsOrg
                        else -> s.loginAsUser
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = onContinueAsGuest,
                border = BorderStroke(1.dp, pal.border),
                shape = fieldShape,
                colors = ButtonDefaults.outlinedButtonColors(containerColor = pal.bg),
                modifier = Modifier.fillMaxWidth().height(46.dp).testTag("continue_guest_button")
            ) {
                Text(
                    s.continueAsGuest,
                    color = pal.ink,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }

            Spacer(Modifier.height(6.dp))

            TextButton(onClick = { isRegister = !isRegister; error = null }) {
                Text(
                    if (isRegister) s.alreadyHaveAccount else s.newHereCreateAccount,
                    color = pal.primary,
                    fontSize = 13.sp
                )
            }

            Text(
                text = s.developerCredits,
                color = pal.primary,
                fontSize = 12.sp,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .clickable { showCredits = true }
                    .padding(4.dp)
            )
        }
    }

    orgProvisionSummary?.let { (key, members) ->
        AlertDialog(
            onDismissRequest = {
                orgProvisionSummary = null
                onAuthenticated()
            },
            containerColor = pal.card,
            shape = RoundedCornerShape(8.dp),
            title = { Text(s.orgCreatedTitle, color = pal.ink, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.orgCreatedKeyLabel, color = pal.sub, fontSize = 12.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(pal.bg)
                            .border(1.dp, pal.primary, RoundedCornerShape(6.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            key,
                            color = pal.primary,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = TechMonoFont,
                            fontSize = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(key))
                            Toast.makeText(ctx, "${s.copied} $key", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = s.copy, tint = pal.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(s.provisionedEmployeesLabel, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    LazyColumn(modifier = Modifier.heightIn(max = 180.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(members, key = { it.username }) { m ->
                            Text(
                                "${m.username} (${m.customRoleTitle}) | ${m.password}",
                                color = pal.sub,
                                fontSize = 12.sp,
                                fontFamily = TechMonoFont
                            )
                        }
                    }
                    Text(s.orgProvisionHint, color = pal.sub, fontSize = 11.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    orgProvisionSummary = null
                    onAuthenticated()
                }) {
                    Text(s.continueBtn, color = pal.primary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showSettings) {
        SettingsDialog(
            username = "Guest",
            userRole = UserRole.USER,
            isLoggedIn = false,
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
            onOpenOrganizationPanel = {},
            onSwitchUser = {},
            onSignIn = { showSettings = false },
            onOpenTerms = { showTerms = true },
            onOpenCredits = { showCredits = true },
            onLogout = { showSettings = false },
            onClose = { showSettings = false }
        )
    }

    if (showTerms) TermsDialog(pal) { showTerms = false }
    if (showCredits) CreditsDialog(pal) { showCredits = false }
}