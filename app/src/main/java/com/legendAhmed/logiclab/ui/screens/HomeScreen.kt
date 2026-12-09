@file:Suppress("DEPRECATION")

package com.legendAhmed.logiclab.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.core.localization.AppLanguage
import com.legendAhmed.logiclab.core.localization.LocalAppStrings
import com.legendAhmed.logiclab.core.localization.localizedIdea
import com.legendAhmed.logiclab.core.localization.localizedLabel
import com.legendAhmed.logiclab.core.localization.localizedName
import com.legendAhmed.logiclab.core.model.AppState
import com.legendAhmed.logiclab.core.model.History
import com.legendAhmed.logiclab.core.model.LessonCategory
import com.legendAhmed.logiclab.core.model.Mode
import com.legendAhmed.logiclab.core.model.NotificationType
import com.legendAhmed.logiclab.core.model.StorageMode
import com.legendAhmed.logiclab.core.model.UserPermissions
import com.legendAhmed.logiclab.core.model.UserRole
import com.legendAhmed.logiclab.core.simulation.Circuit
import com.legendAhmed.logiclab.core.simulation.buildDemo
import com.legendAhmed.logiclab.core.simulation.lessons
import com.legendAhmed.logiclab.data.Store
import com.legendAhmed.logiclab.data.isValidCircuitDocument
import com.legendAhmed.logiclab.ui.components.CircuitPreviewCanvas
import com.legendAhmed.logiclab.ui.components.Pill
import com.legendAhmed.logiclab.ui.components.UserProfileHeader
import com.legendAhmed.logiclab.ui.dialogs.CreditsDialog
import com.legendAhmed.logiclab.ui.dialogs.ImportProjectDialog
import com.legendAhmed.logiclab.ui.dialogs.NameDialog
import com.legendAhmed.logiclab.ui.dialogs.NotificationsDialog
import com.legendAhmed.logiclab.ui.dialogs.OrganizationOwnerDialog
import com.legendAhmed.logiclab.ui.dialogs.ProfileIconPickerDialog
import com.legendAhmed.logiclab.ui.dialogs.SettingsDialog
import com.legendAhmed.logiclab.ui.dialogs.SwitchUserDialog
import com.legendAhmed.logiclab.ui.dialogs.TermsDialog
import com.legendAhmed.logiclab.ui.theme.AppPalette
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.OnlineGreen
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont

private data class DeletedProjectSnapshot(
    val name: String,
    val data: String,
    val isPublic: Boolean
)

/**
 * Main workspace hub showing saved projects, categorized Learn templates, teams, and user settings.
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
    onPermissionsChanged: () -> Unit = {},
    onRequireFileSaveAuth: (onAuthorized: () -> Unit) -> Unit = { it() },
    onSwitchUser: (String) -> Unit,
    onSwitchToLogin: () -> Unit,
    onRequireLogin: () -> Unit = onSwitchToLogin,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit = {}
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
    var selectedLearnCategory by remember { mutableStateOf(LessonCategory.ALL) }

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
                val filteredLessons = remember(selectedLearnCategory) {
                    if (selectedLearnCategory == LessonCategory.ALL) lessons
                    else lessons.filter { it.category == selectedLearnCategory }
                }
                Column(Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LessonCategory.entries.forEach { cat ->
                            Pill(
                                text = cat.localizedLabel(s),
                                selected = selectedLearnCategory == cat,
                                pal = pal,
                                modifier = Modifier.testTag("learn_category_${cat.name.lowercase()}")
                            ) {
                                selectedLearnCategory = cat
                            }
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredLessons, key = { it.key }) { l ->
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
                            if (!perms.canSaveProject || !perms.canEditCircuit) {
                                Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
                                return@TextButton
                            }
                            val doRestore = {
                                if (store.save(snap.name, snap.data)) {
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
                                } else {
                                    Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
                                }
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
            val openWorkspace: (Boolean) -> Unit = { allowSave ->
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
                if (allowSave && store.save(name, circuit.serialize())) {
                    app.name = name
                    store.recordOrgUserActivity(
                        actorUsername = username,
                        title = "Created Project",
                        detail = "Created circuit '$name'.",
                        type = NotificationType.SYSTEM
                    )
                    version++
                } else {
                    app.name = ""
                    if (allowSave) {
                        Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
                    }
                }
                app.screen = "editor"
            }
            if (!perms.canSaveProject || !perms.canEditCircuit) {
                Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
                openWorkspace(false)
            } else if (store.canSaveForCurrentMode()) {
                openWorkspace(true)
            } else {
                nameStep = false
                onRequireFileSaveAuth { openWorkspace(true) }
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
            onDeleteAccount = {
                showSettings = false
                onDeleteAccount()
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
