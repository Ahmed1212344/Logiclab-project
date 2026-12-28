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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.legendAhmed.logiclab.ui.viewmodel.DeletedProjectSnapshot
import com.legendAhmed.logiclab.ui.viewmodel.HomeViewModel
import com.legendAhmed.logiclab.ui.viewmodel.PendingFileAction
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
    homeTab: Int = app.tab,
    isGuest: Boolean = false,
    initialChooserOpen: Boolean = false,
    fileSaveAuthorized: Boolean = false,
    hasExternalFolderPerm: Boolean = false,
    notifPermissionGranted: Boolean = true,
    cameraPermissionGranted: Boolean = false,
    micPermissionGranted: Boolean = false,
    authorizedFileAction: PendingFileAction? = null,
    onConsumeAuthorizedFileAction: () -> Unit = {},
    onConsumedInitialChooser: () -> Unit = {},
    onSelectHomeTab: (Int) -> Unit = { app.tab = it },
    onOpenProjectInEditor: (name: String, data: String) -> Unit = { n, d ->
        circuit.load(d)
        history.clear()
        app.name = n
        app.screen = "editor"
    },
    onEnterEditorAfterCreate: (name: String) -> Unit = { n ->
        app.name = n
        app.screen = "editor"
    },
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
    onRequireFileSaveAuth: (PendingFileAction) -> Unit = {},
    onSwitchUser: (String) -> Unit,
    onSwitchToLogin: () -> Unit,
    onRequireLogin: () -> Unit = onSwitchToLogin,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit = {},
    onOpenDevConsole: () -> Unit = {},
    onCheckForUpdates: () -> Unit = {},
    onOpenWhatsNew: () -> Unit = {},
    onGoogleSignOut: () -> Unit = {},
    homeViewModel: HomeViewModel = viewModel()
) {
    val s = LocalAppStrings.current
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val vmState by homeViewModel.uiState.collectAsStateWithLifecycle()

    val version = vmState.version
    val activeUserName = store.currentUser() ?: if (isGuest) "guest" else "User"
    val accountSync = com.legendAhmed.logiclab.ui.LocalAccountSync.current
    val syncVersion by store.syncVersion.collectAsStateWithLifecycle()

    LaunchedEffect(syncVersion) {
        if (syncVersion > 0) {
            homeViewModel.bumpVersion()
        }
    }

    LaunchedEffect(activeUserName, isGuest) {
        if (!isGuest) {
            store.ensureWelcomeNotification()
        }
        homeViewModel.bumpVersion()
    }

    val names = remember(version, activeUserName, storageMode, externalFolderName) { store.names() }
    val userAcct = remember(version, activeUserName, isGuest) { if (isGuest) null else store.currentUserAccount() }
    val username = userAcct?.username ?: if (isGuest) "Guest" else activeUserName
    val googleDisplayName = remember(activeUserName, isGuest) {
        if (isGuest) "" else com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.displayName.orEmpty()
    }
    val displayName = userAcct?.displayName(googleDisplayName) ?: username
    val userRole = userAcct?.role ?: UserRole.USER
    val customRoleTitle = userAcct?.customRoleTitle ?: ""
    val remotePolicy = com.legendAhmed.logiclab.core.model.LocalEffectivePolicy.current
    val basePerms = remember(version, activeUserName, isGuest) { if (isGuest) UserPermissions() else store.effectivePermissions() }
    val perms = remember(basePerms, remotePolicy, isGuest) {
        basePerms.copy(
            canCreateProject = basePerms.canCreateProject && remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.PROJECTS_CREATE),
            canDeleteProject = basePerms.canDeleteProject && remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.PROJECTS_DELETE),
            canEditCircuit = basePerms.canEditCircuit && remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.EDITOR_MODIFY),
            canSaveProject = basePerms.canSaveProject && remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.PROJECTS_EDIT),
            canUseFullMode = !isGuest && basePerms.canUseFullMode && remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.FULL_MODE),
            canShareExport = !isGuest && basePerms.canShareExport && remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.SHARE_EXPORT_KEY),
            canImport = !isGuest && basePerms.canImport && (
                remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.SHARE_IMPORT_KEY) ||
                    remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.STORAGE_LOCAL_EXPORT)
                )
        )
    }
    val guestLimitReached = isGuest && names.size >= com.legendAhmed.logiclab.core.model.GUEST_MAX_PROJECTS
    fun showGuestLimitToast() {
        val maxP = com.legendAhmed.logiclab.core.model.GUEST_MAX_PROJECTS
        Toast.makeText(
            ctx,
            if (s.isArabic) "وصلت إلى حد الضيف ($maxP مشاريع). سجّل الدخول لفتح الحساب الكامل."
            else "Guest limit reached ($maxP projects). Sign in for unlimited projects.",
            Toast.LENGTH_LONG
        ).show()
    }
    fun requireFlag(flag: com.legendAhmed.logiclab.core.model.AppFeatureFlag, action: () -> Unit) {
        if (remotePolicy.isEnabled(flag)) action()
        else Toast.makeText(ctx, com.legendAhmed.logiclab.core.model.featureDisabledToast(flag, s.isArabic), Toast.LENGTH_SHORT).show()
    }
    val unreadNotifs = remember(version, activeUserName, isGuest) { if (isGuest) 0 else store.unreadNotificationCount(username) }
    val notifications = remember(version, activeUserName, isGuest) { if (isGuest) emptyList() else store.notificationsForUser(username) }

    val chooser = vmState.chooser
    LaunchedEffect(initialChooserOpen) {
        if (initialChooserOpen) {
            homeViewModel.setChooserOpen(true)
            onConsumedInitialChooser()
        }
    }
    val nameStep = vmState.nameStep
    val templateKey = vmState.templateKey
    val pickedMode = vmState.pickedMode
    val importedData = vmState.importedData
    val importedDefaultName = vmState.importedDefaultName
    val selectedLearnCategory = vmState.selectedLearnCategory
    val searchQuery = vmState.searchQuery
    val copySourceProject = vmState.copySourceProject
    val renameSourceProject = vmState.renameSourceProject

    val showSettings = vmState.showSettings
    val showAvatarPicker = vmState.showAvatarPicker
    val showNotifications = vmState.showNotifications
    val showOrgPanel = vmState.showOrgPanel
    val showSwitchUser = vmState.showSwitchUser
    val showTerms = vmState.showTerms
    val showCredits = vmState.showCredits
    val showImportDialog = vmState.showImportDialog
    val deletedSnapshot = vmState.deletedSnapshot

    fun suggestCopyName(baseName: String): String {
        val candidate = "$baseName Copy"
        if (names.none { it.equals(candidate, ignoreCase = true) }) return candidate
        var index = 2
        while (true) {
            val numbered = "$baseName Copy $index"
            if (names.none { it.equals(numbered, ignoreCase = true) }) return numbered
            index++
        }
    }

    fun open(name: String, data: String) {
        onOpenProjectInEditor(name, data)
    }

    fun executeCreateProject(targetName: String, allowSave: Boolean) {
        val pendingImport = vmState.importedData
        val pendingTemplate = vmState.templateKey
        val pendingMode = vmState.pickedMode
        circuit.clearAll()
        if (pendingImport != null) {
            circuit.load(pendingImport)
        } else {
            circuit.mode1 = pendingMode
            pendingTemplate?.let { buildDemo(circuit, it) }
        }
        history.clear()
        val finalName = if (allowSave && guestLimitReached && !names.contains(targetName)) {
            showGuestLimitToast()
            ""
        } else if (allowSave && store.save(targetName, circuit.serialize())) {
            store.recordOrgUserActivity(
                actorUsername = username,
                title = "Created Project",
                detail = "Created circuit '$targetName'.",
                type = NotificationType.SYSTEM
            )
            targetName
        } else {
            if (allowSave) {
                Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
            }
            ""
        }
        homeViewModel.finishPendingCreate()
        onEnterEditorAfterCreate(finalName)
    }

    fun executeCopyProject(origName: String, origData: String, newName: String) {
        if (!perms.canSaveProject || !perms.canEditCircuit) {
            Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
            homeViewModel.clearCopyProject()
        } else if (guestLimitReached && !names.contains(newName)) {
            showGuestLimitToast()
            homeViewModel.clearCopyProject()
        } else if (store.save(newName, origData)) {
            store.recordOrgUserActivity(
                actorUsername = username,
                title = "Copied Project",
                detail = "Duplicated '$origName' as '$newName'.",
                type = NotificationType.SYSTEM
            )
            homeViewModel.bumpVersion()
            homeViewModel.clearCopyProject()
            Toast.makeText(ctx, s.copiedProjectToast(newName), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
            homeViewModel.clearCopyProject()
        }
    }

    fun executeRenameProject(origName: String, origData: String, isPublic: Boolean, newName: String) {
        if (!perms.canSaveProject || !perms.canEditCircuit) {
            Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
            homeViewModel.clearRenameProject()
        } else if (newName == origName) {
            homeViewModel.clearRenameProject()
        } else if (store.rename(origName, newName, origData, if (isGuest) false else isPublic)) {
            if (!isGuest) {
                store.recordOrgUserActivity(
                    actorUsername = username,
                    title = "Renamed Project",
                    detail = "Renamed '$origName' to '$newName'.",
                    type = NotificationType.SYSTEM
                )
            }
            homeViewModel.bumpVersion()
            homeViewModel.clearRenameProject()
            Toast.makeText(ctx, s.renamedProjectToast(newName), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
            homeViewModel.clearRenameProject()
        }
    }

    fun executeRestoreDeleted(snap: DeletedProjectSnapshot) {
        if (guestLimitReached && !names.contains(snap.name)) {
            showGuestLimitToast()
            return
        }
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
            homeViewModel.setDeletedSnapshot(null)
            homeViewModel.bumpVersion()
            Toast.makeText(ctx, s.restoredToast(snap.name), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(authorizedFileAction) {
        when (authorizedFileAction) {
            PendingFileAction.HOME_CREATE_PROJECT -> {
                onConsumeAuthorizedFileAction()
                val targetName = vmState.pendingCreateName.ifBlank { "${s.untitledPrefix} ${names.size + 1}" }
                executeCreateProject(targetName, allowSave = true)
            }
            PendingFileAction.HOME_COPY_PROJECT -> {
                onConsumeAuthorizedFileAction()
                val src = vmState.copySourceProject
                val newName = vmState.pendingCopyNewName
                if (src != null && newName.isNotBlank()) {
                    executeCopyProject(src.first, src.second, newName)
                }
            }
            PendingFileAction.HOME_RENAME_PROJECT -> {
                onConsumeAuthorizedFileAction()
                val src = vmState.renameSourceProject
                val newName = vmState.pendingRenameNewName
                if (src != null && newName.isNotBlank()) {
                    executeRenameProject(src.first, src.second, src.third, newName)
                }
            }
            PendingFileAction.HOME_RESTORE_DELETED -> {
                onConsumeAuthorizedFileAction()
                vmState.deletedSnapshot?.let { executeRestoreDeleted(it) }
            }
            else -> {}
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
        val rawName = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.') ?: "Imported"
        homeViewModel.startNewFromImport(text!!, rawName.take(28).ifBlank { "Imported" })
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
                                    .clickable {
                                        requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.ACCOUNTS_NOTIFICATIONS) {
                                            homeViewModel.setShowNotifications(true)
                                        }
                                    }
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
                                username = displayName,
                                role = userRole,
                                customRoleTitle = customRoleTitle,
                                avatarIcon = userAcct?.avatarIcon ?: "",
                                avatarPhotoPath = userAcct?.avatarPhotoPath,
                                pal = pal,
                                modifier = Modifier.widthIn(max = 205.dp),
                                onClick = { homeViewModel.setShowSettings(true) }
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
                                        .clickable { homeViewModel.setShowSettings(true) }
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
                            val selected = homeTab == i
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
                                        when (i) {
                                            1 -> requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.LEARN_TAB) { onSelectHomeTab(i) }
                                            2 -> requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.TEAMS_TAB) {
                                                if (isGuest) {
                                                    Toast.makeText(ctx, s.signInTeamsToast, Toast.LENGTH_SHORT).show()
                                                    onRequireLogin()
                                                } else {
                                                    onSelectHomeTab(i)
                                                }
                                            }
                                            else -> onSelectHomeTab(i)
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
                                .clickable { requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.APPEARANCE_LANGUAGE, onQuickToggleLanguage) }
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
                                .clickable { requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.APPEARANCE_THEME, onTheme) },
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
                    if ((homeTab == 0 || homeTab == 1) && remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.PROJECTS_SEARCH)) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { homeViewModel.setSearchQuery(it) },
                            placeholder = {
                                Text(s.searchProjectsAndTemplatesHint, color = pal.sub, fontSize = 13.sp)
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = pal.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { homeViewModel.setSearchQuery("") },
                                        modifier = Modifier.testTag("home_search_clear_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = s.clearSearchDesc,
                                            tint = pal.sub,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = controlShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = pal.card,
                                unfocusedContainerColor = pal.card,
                                focusedBorderColor = pal.primary,
                                unfocusedBorderColor = pal.border,
                                focusedTextColor = pal.ink,
                                unfocusedTextColor = pal.ink,
                                cursorColor = pal.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_search_input")
                        )
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = pal.border)
            }

            if (homeTab == 0) {
                val trimmedQuery = searchQuery.trim()
                val filteredNames = remember(names, trimmedQuery, version, activeUserName, storageMode, s) {
                    if (trimmedQuery.isEmpty()) names
                    else names.filter { n ->
                        if (n.contains(trimmedQuery, ignoreCase = true)) true
                        else {
                            val data = store.read(n)
                            val modeName = if (data.lines().any { it == "M|FULL" }) s.modeFull else s.modeNormal
                            modeName.contains(trimmedQuery, ignoreCase = true)
                        }
                    }
                }
                if (filteredNames.isEmpty() && trimmedQuery.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = pal.sub,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(s.noSearchResults(trimmedQuery), color = pal.sub, fontSize = 13.5.sp)
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { homeViewModel.setSearchQuery("") },
                            border = BorderStroke(1.dp, pal.primary),
                            shape = controlShape
                        ) {
                            Text(s.clearSearchBtn, color = pal.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 130.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isGuest) {
                            item(key = "guest_limit_banner") {
                                val maxP = com.legendAhmed.logiclab.core.model.GUEST_MAX_PROJECTS
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(controlShape)
                                        .background(pal.primary.copy(alpha = 0.08f))
                                        .border(1.dp, pal.primary.copy(alpha = 0.45f), controlShape)
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                        .testTag("guest_mode_banner"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = if (s.isArabic) "وضع الضيف (${names.size}/$maxP مشاريع)"
                                            else "Guest Mode (${names.size}/$maxP projects)",
                                            color = pal.primary,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (s.isArabic) "الوضع العادي فقط • بدون فرق أو تصدير"
                                            else "Normal mode only · No Teams or Export",
                                            color = pal.sub,
                                            fontSize = 11.sp
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = onRequireLogin,
                                        border = BorderStroke(1.dp, pal.primary),
                                        shape = controlShape,
                                        modifier = Modifier.height(48.dp).testTag("guest_banner_upgrade_button")
                                    ) {
                                        Text(
                                            if (s.isArabic) "تسجيل الدخول" else "Sign In",
                                            color = pal.primary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        items(filteredNames, key = { it }) { n ->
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
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(controlShape)
                                .background(pal.card)
                                .border(1.dp, pal.border, controlShape)
                                .clickable {
                                    requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.PROJECTS_EDIT) {
                                        open(n, data)
                                    }
                                }
                                .padding(start = 12.dp, end = 6.dp, top = 12.dp, bottom = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(end = 6.dp),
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
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val visShape = RoundedCornerShape(4.dp)
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clickable {
                                            requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.TEAMS_PUBLIC_PROJECTS) {
                                                if (isGuest) {
                                                    Toast.makeText(ctx, s.signInPublishToast, Toast.LENGTH_SHORT).show()
                                                    onRequireLogin()
                                                } else {
                                                    store.setProjectPublic(n, !isPublic)
                                                    homeViewModel.bumpVersion()
                                                    Toast.makeText(
                                                        ctx,
                                                        if (!isPublic) s.markedPublicToast(n) else s.markedPrivateToast(n),
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                        }
                                        .testTag("visibility_toggle_$n"),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(visShape)
                                            .background(if (isPublic) OnlineGreen.copy(alpha = 0.14f) else pal.bg)
                                            .border(1.dp, if (isPublic) OnlineGreen else pal.border, visShape)
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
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
                                Spacer(Modifier.weight(1f))
                                IconButton(
                                    onClick = {
                                        requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.PROJECTS_RENAME) {
                                            if (!perms.canSaveProject || !perms.canEditCircuit) {
                                                Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
                                            } else {
                                                homeViewModel.startRenameProject(n, data, isPublic)
                                            }
                                        }
                                    },
                                    modifier = Modifier.testTag("rename_project_$n")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = s.renameProjectDesc,
                                        tint = pal.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.PROJECTS_COPY) {
                                            if (!perms.canCreateProject) {
                                                Toast.makeText(ctx, s.permDisabledCreate, Toast.LENGTH_SHORT).show()
                                            } else if (!perms.canSaveProject || !perms.canEditCircuit) {
                                                Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
                                            } else if (isFullMode && !perms.canUseFullMode) {
                                                Toast.makeText(ctx, s.permDisabledFull, Toast.LENGTH_SHORT).show()
                                            } else {
                                                homeViewModel.startCopyProject(n, data)
                                            }
                                        }
                                    },
                                    modifier = Modifier.testTag("copy_project_$n")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = s.copyProjectDesc,
                                        tint = pal.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .widthIn(min = 48.dp)
                                        .heightIn(min = 48.dp)
                                        .clip(controlShape)
                                        .clickable {
                                            if (perms.canDeleteProject) {
                                                homeViewModel.setDeletedSnapshot(DeletedProjectSnapshot(n, data, isPublic))
                                                store.delete(n)
                                                homeViewModel.bumpVersion()
                                            } else {
                                                Toast.makeText(ctx, s.permDisabledDelete, Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        .padding(horizontal = 8.dp)
                                        .testTag("delete_project_$n"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        if (perms.canDeleteProject) s.delete else s.locked,
                                        color = if (perms.canDeleteProject) pal.sub else Danger.copy(alpha = 0.7f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
                }
            } else if (homeTab == 1) {
                val trimmedQuery = searchQuery.trim()
                val filteredLessons = remember(selectedLearnCategory, trimmedQuery, s) {
                    lessons.filter { lesson ->
                        val matchesCat = selectedLearnCategory == LessonCategory.ALL || lesson.category == selectedLearnCategory
                        if (!matchesCat) false
                        else if (trimmedQuery.isEmpty()) true
                        else lesson.name.contains(trimmedQuery, ignoreCase = true) ||
                            lesson.localizedName(s).contains(trimmedQuery, ignoreCase = true) ||
                            lesson.idea.contains(trimmedQuery, ignoreCase = true) ||
                            lesson.localizedIdea(s).contains(trimmedQuery, ignoreCase = true) ||
                            lesson.key.contains(trimmedQuery, ignoreCase = true)
                    }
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
                                homeViewModel.setLearnCategory(cat)
                            }
                        }
                    }
                    if (filteredLessons.isEmpty() && trimmedQuery.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = pal.sub,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(s.noSearchResults(trimmedQuery), color = pal.sub, fontSize = 13.5.sp)
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { homeViewModel.setSearchQuery("") },
                                border = BorderStroke(1.dp, pal.primary),
                                shape = controlShape
                            ) {
                                Text(s.clearSearchBtn, color = pal.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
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
                                        if (remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.LEARN_PREVIEWS)) {
                                            CircuitPreviewCanvas(
                                                lessonKey = l.key,
                                                pal = pal,
                                                modifier = Modifier
                                                    .weight(1.25f)
                                                    .testTag("lesson_preview_${l.key}")
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Pill(s.loadCircuit, true, pal) {
                                    requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.LEARN_LOAD_TEMPLATE) {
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
                    }
                }
            } else {
                TeamsTabContent(
                    store = store,
                    username = username,
                    pal = pal,
                    onTeamChanged = { homeViewModel.bumpVersion() },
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
            if (homeTab == 0) {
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
                            requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.PROJECTS_UNDO_DELETE) {
                                if (!perms.canSaveProject || !perms.canEditCircuit) {
                                    Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
                                } else if (store.canSaveForCurrentMode()) {
                                    executeRestoreDeleted(snap)
                                } else {
                                    onRequireFileSaveAuth(PendingFileAction.HOME_RESTORE_DELETED)
                                }
                            }
                        },
                        modifier = Modifier.testTag("undo_delete_project_button")
                    ) {
                        Icon(Icons.Default.Undo, contentDescription = null, tint = pal.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.undoUpper, color = pal.primary, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                    IconButton(
                        onClick = { homeViewModel.setDeletedSnapshot(null) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = s.close, tint = pal.sub, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        if (homeTab == 0) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(20.dp)
                    .clip(controlShape)
                    .background(pal.primary)
                    .clickable {
                        when {
                            !perms.canCreateProject -> Toast.makeText(ctx, s.permDisabledCreate, Toast.LENGTH_SHORT).show()
                            guestLimitReached -> showGuestLimitToast()
                            else -> homeViewModel.setChooserOpen(true)
                        }
                    }
                    .padding(horizontal = 18.dp, vertical = 13.dp)
                    .testTag("new_project_button"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!perms.canCreateProject || guestLimitReached) {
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

    BackHandler(enabled = chooser) { homeViewModel.setChooserOpen(false) }
    if (chooser) {
        NewProjectScreen(
            pal = pal,
            canUseFullMode = perms.canUseFullMode,
            canImport = perms.canImport,
            onBack = { homeViewModel.setChooserOpen(false) },
            onImportClick = {
                if (perms.canImport) {
                    homeViewModel.setShowImportDialog(true)
                } else {
                    Toast.makeText(ctx, s.permDisabledImport, Toast.LENGTH_SHORT).show()
                }
            },
            onPick = { key, mode ->
                homeViewModel.startNewFromTemplate(key, mode)
            }
        )
    }

    if (showImportDialog) {
        ImportProjectDialog(
            pal = pal,
            onImportByKey = { key ->
                if (!remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.SHARE_IMPORT_KEY)) {
                    com.legendAhmed.logiclab.core.model.featureDisabledToast(
                        com.legendAhmed.logiclab.core.model.AppFeatureFlag.SHARE_IMPORT_KEY,
                        s.isArabic
                    )
                } else {
                    val cloudResult = accountSync?.fetchShareCode(key)
                    val payload = cloudResult?.getOrNull()
                    if (payload != null) {
                        store.saveSharedKeyLocally(payload.shareKey, payload.data)
                        homeViewModel.startNewFromImport(payload.data, payload.projectName)
                        null
                    } else {
                        val data = store.importByKey(key)
                        if (data != null) {
                            homeViewModel.startNewFromImport(data, "Shared $key")
                            null
                        } else if (cloudResult?.isFailure == true) {
                            val errCode = accountSync.formatErrorShort(cloudResult.exceptionOrNull())
                            if (s.isArabic) "تعذر جلب الرمز $key من السحابة ($errCode)."
                            else "Could not fetch code $key from cloud ($errCode)."
                        } else if (accountSync == null) {
                            if (s.isArabic) "سجّل الدخول بحساب Google لاستيراد الرموز من أجهزة أخرى."
                            else "Sign in with Google to import codes shared from other devices."
                        } else {
                            s.noCircuitForKey(key)
                        }
                    }
                }
            },
            onImportFromLocal = {
                requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.STORAGE_LOCAL_EXPORT) {
                    localImportLauncher.launch(arrayOf("*/*"))
                }
            },
            onDismiss = { homeViewModel.setShowImportDialog(false) }
        )
    }

    if (nameStep) {
        val tpl = lessons.firstOrNull { it.key == templateKey }
        val initial = if (importedData != null) importedDefaultName else (tpl?.localizedName(s) ?: "")
        NameDialog(s.projectNameTitle, initial, pal, {
            homeViewModel.dismissNameStep()
        }) { n ->
            val name = n.ifBlank { "${s.untitledPrefix} ${names.size + 1}" }
            if (!perms.canSaveProject || !perms.canEditCircuit) {
                Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
                executeCreateProject(name, allowSave = false)
            } else if (store.canSaveForCurrentMode()) {
                executeCreateProject(name, allowSave = true)
            } else {
                homeViewModel.preparePendingCreate(name, closeDialogsNow = true)
                onRequireFileSaveAuth(PendingFileAction.HOME_CREATE_PROJECT)
            }
        }
    }

    if (copySourceProject != null && vmState.pendingCopyNewName.isBlank()) {
        val (origName, origData) = copySourceProject
        val defaultCopyName = remember(origName, names) { suggestCopyName(origName) }
        NameDialog(s.copyProjectDialogTitle, defaultCopyName, pal, {
            homeViewModel.clearCopyProject()
        }) { entered ->
            val newName = entered.trim().ifBlank { defaultCopyName }
            if (names.any { it.equals(newName, ignoreCase = true) }) {
                Toast.makeText(ctx, s.projectAlreadyExistsToast(newName), Toast.LENGTH_SHORT).show()
                return@NameDialog
            }
            if (store.canSaveForCurrentMode()) {
                executeCopyProject(origName, origData, newName)
            } else {
                homeViewModel.preparePendingCopy(newName, hideDialog = true)
                onRequireFileSaveAuth(PendingFileAction.HOME_COPY_PROJECT)
            }
        }
    }

    if (renameSourceProject != null && vmState.pendingRenameNewName.isBlank()) {
        val (origName, origData, isPublic) = renameSourceProject
        NameDialog(s.renameProjectDialogTitle, origName, pal, {
            homeViewModel.clearRenameProject()
        }) { entered ->
            val newName = entered.trim()
            if (newName.isBlank() || newName == origName) {
                homeViewModel.clearRenameProject()
                return@NameDialog
            }
            if (names.any { !it.equals(origName, ignoreCase = true) && it.equals(newName, ignoreCase = true) }) {
                Toast.makeText(ctx, s.projectAlreadyExistsToast(newName), Toast.LENGTH_SHORT).show()
                return@NameDialog
            }
            if (store.canSaveForCurrentMode()) {
                executeRenameProject(origName, origData, isPublic, newName)
            } else {
                homeViewModel.preparePendingRename(newName)
                onRequireFileSaveAuth(PendingFileAction.HOME_RENAME_PROJECT)
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            username = username,
            userRole = userRole,
            isLoggedIn = !isGuest,
            nickname = userAcct?.nickname.orEmpty(),
            googleDisplayName = googleDisplayName,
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
                homeViewModel.bumpVersion()
            },
            onPickExternalFolder = onPickExternalFolder,
            onAuthorizeFileAccess = onAuthorizeFileAccess,
            onRevokeFileAccess = {
                onRevokeFileAccess()
                homeViewModel.bumpVersion()
            },
            onRequestNotificationPermission = onRequestNotificationPermission,
            onRequestCameraPermission = onRequestCameraPermission,
            onRequestMicrophonePermission = onRequestMicrophonePermission,
            onSaveNickname = { newNick ->
                store.updateNickname(username, newNick)
                homeViewModel.bumpVersion()
            },
            onOpenAvatarPicker = {
                homeViewModel.setShowSettings(false)
                homeViewModel.setShowAvatarPicker(true)
            },
            onOpenOrganizationPanel = {
                homeViewModel.setShowSettings(false)
                homeViewModel.setShowOrgPanel(true)
            },
            onSwitchUser = {
                homeViewModel.setShowSettings(false)
                homeViewModel.setShowSwitchUser(true)
            },
            onSignIn = {
                homeViewModel.setShowSettings(false)
                onRequireLogin()
            },
            onOpenTerms = { homeViewModel.setShowTerms(true) },
            onOpenCredits = { homeViewModel.setShowCredits(true) },
            onLogout = {
                homeViewModel.setShowSettings(false)
                store.logout()
                onLogout()
            },
            onDeleteAccount = {
                homeViewModel.setShowSettings(false)
                onDeleteAccount()
            },
            onOpenDevConsole = onOpenDevConsole,
            onCheckForUpdates = onCheckForUpdates,
            onOpenWhatsNew = onOpenWhatsNew,
            onGoogleSignOut = onGoogleSignOut,
            onClose = { homeViewModel.setShowSettings(false) }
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
                homeViewModel.bumpVersion()
            },
            onPickPhoto = { uri ->
                store.updateProfileAvatar(username, photoUri = uri)
                homeViewModel.bumpVersion()
            },
            onResetPhoto = {
                store.updateProfileAvatar(username, clearPhoto = true)
                homeViewModel.bumpVersion()
            },
            onClose = { homeViewModel.setShowAvatarPicker(false) }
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
                homeViewModel.bumpVersion()
            },
            onClearAll = {
                store.clearNotifications(username)
                homeViewModel.bumpVersion()
            },
            onClose = {
                store.markAllNotificationsRead(username)
                homeViewModel.bumpVersion()
                homeViewModel.setShowNotifications(false)
            }
        )
    }

    if (showSwitchUser) {
        SwitchUserDialog(
            store = store,
            currentUsername = username,
            pal = pal,
            onSwitchAccount = { target ->
                homeViewModel.setShowSwitchUser(false)
                onSwitchUser(target)
                homeViewModel.bumpVersion()
            },
            onSignInAnother = {
                homeViewModel.setShowSwitchUser(false)
                onSwitchToLogin()
            },
            onClose = { homeViewModel.setShowSwitchUser(false) }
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
            onMembersUpdated = { homeViewModel.bumpVersion() },
            onClose = { homeViewModel.setShowOrgPanel(false) }
        )
    }

    if (showTerms) TermsDialog(pal) { homeViewModel.setShowTerms(false) }
    if (showCredits) CreditsDialog(pal) { homeViewModel.setShowCredits(false) }
}
