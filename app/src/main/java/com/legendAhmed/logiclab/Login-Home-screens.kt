@file:Suppress("DEPRECATION")

package com.legendAhmed.logiclab

import android.net.Uri
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role as SemanticsRole
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.legendAhmed.logiclab.ui.theme.AppPalette
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.OnlineGreen
import com.legendAhmed.logiclab.ui.theme.Pal

private val HOME_TABS = listOf("Projects", "Learn", "Teams")
private val USER_PLANS = listOf("Basic", "Standard", "Premium")
private val ROLE_OPTIONS = listOf(UserRole.USER to "User", UserRole.ORGANIZATION to "Organization")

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
    onTheme: () -> Unit,
    onToggleGrid: (Boolean) -> Unit,
    onSelectPalette: (AppPalette) -> Unit,
    onSelectStorageMode: (StorageMode) -> Unit,
    onPickExternalFolder: () -> Unit,
    onSwitchUser: (String) -> Unit,
    onSwitchToLogin: () -> Unit,
    onLogout: () -> Unit
) {
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var version by remember { mutableStateOf(0) }
    val activeUserName = store.currentUser() ?: "User"

    LaunchedEffect(activeUserName) {
        store.ensureWelcomeNotification()
        version++
    }

    val names = remember(version, activeUserName, storageMode, externalFolderName) { store.names() }
    val userAcct = remember(version, activeUserName) { store.currentUserAccount() }
    val username = userAcct?.username ?: activeUserName
    val userRole = userAcct?.role ?: UserRole.USER
    val customRoleTitle = userAcct?.customRoleTitle ?: ""
    val perms = remember(version, activeUserName) { store.effectivePermissions() }
    val unreadNotifs = remember(version, activeUserName) { store.unreadNotificationCount(username) }
    val notifications = remember(version, activeUserName) { store.notificationsForUser(username) }

    var chooser by remember { mutableStateOf(false) }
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
        if (text.isNullOrBlank() || (!text.contains("N|") && !text.contains("M|"))) {
            Toast.makeText(ctx, "Invalid circuit file", Toast.LENGTH_SHORT).show()
            return@rememberLauncherForActivityResult
        }
        val rawName = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.') ?: "Imported"
        importedData = text
        importedDefaultName = rawName.take(28).ifBlank { "Imported" }
        templateKey = null
        showImportDialog = false
        nameStep = true
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(pal.brand)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Logic Lab", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (storageMode == StorageMode.EXTERNAL) "External: $externalFolderName"
                            else "Build and test digital circuits",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.5.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .clickable { showNotifications = true }
                            .testTag("notifications_bell_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        if (unreadNotifs > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Danger),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (unreadNotifs > 9) "9+" else unreadNotifs.toString(),
                                    color = Color.White,
                                    fontSize = 9.sp,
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
                        modifier = Modifier.widthIn(max = 185.dp),
                        onClick = { showSettings = true }
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HOME_TABS.forEachIndexed { i, t ->
                        Text(
                            t,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (app.tab == i) pal.primary else Color.White,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (app.tab == i) Color.White else Color.White.copy(alpha = 0.2f))
                                .clickable { app.tab = i }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("home_tab_${t.lowercase()}")
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .clickable { onTheme() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (pal.dark) "☀" else "☾", color = Color.White, fontSize = 17.sp)
                    }
                }
            }

            if (app.tab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 130.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(names, key = { it }) { n ->
                        val data = remember(n, version, activeUserName, storageMode) { store.read(n) }
                        val isPublic = remember(n, version, activeUserName) { store.isProjectPublic(n, username) }
                        val (nodeCount, wireCount, modeName) = remember(data) {
                            val lines = data.lines()
                            Triple(
                                lines.count { it.startsWith("N|") },
                                lines.count { it.startsWith("W|") },
                                if (lines.any { it == "M|FULL" }) "Full" else "Normal"
                            )
                        }
                        val shape = RoundedCornerShape(20.dp)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(pal.card)
                                .border(1.dp, pal.grid, shape)
                                .clickable { open(n, data) }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(pal.brand),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(n.first().uppercase(), color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(n, color = pal.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("$nodeCount elements, $wireCount wires, $modeName", color = pal.sub, fontSize = 11.5.sp)
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (isPublic) OnlineGreen.copy(alpha = 0.14f) else pal.bg)
                                        .border(1.dp, if (isPublic) OnlineGreen else pal.grid, RoundedCornerShape(50))
                                        .clickable {
                                            store.setProjectPublic(n, !isPublic)
                                            version++
                                            Toast.makeText(
                                                ctx,
                                                if (!isPublic) "'$n' is now Public (visible to teams)" else "'$n' is now Private",
                                                Toast.LENGTH_SHORT
                                            ).show()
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
                                        if (isPublic) "Public" else "Private",
                                        color = if (isPublic) OnlineGreen else pal.sub,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                if (perms.canDeleteProject) "Delete" else "Locked",
                                color = if (perms.canDeleteProject) pal.sub else Danger.copy(alpha = 0.7f),
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .clickable {
                                        if (perms.canDeleteProject) {
                                            deletedSnapshot = DeletedProjectSnapshot(n, data, isPublic)
                                            store.delete(n)
                                            version++
                                        } else {
                                            Toast.makeText(ctx, "Permission disabled by Organization: Delete project", Toast.LENGTH_SHORT).show()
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(lessons, key = { it.key }) { l ->
                        val shape = RoundedCornerShape(20.dp)
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(pal.card)
                                .border(1.dp, pal.grid, shape)
                                .padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(l.name, color = pal.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(
                                    if (l.mode == Mode.FULL) "FULL" else "NORMAL",
                                    color = pal.primary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(l.idea, color = pal.sub, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                            Text(
                                l.table,
                                color = pal.ink,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier
                                    .padding(top = 10.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(pal.bg)
                                    .padding(10.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Pill("Try it", true, pal) {
                                if (l.mode == Mode.FULL && !perms.canUseFullMode) {
                                    Toast.makeText(ctx, "Permission disabled by Organization: Full mode", Toast.LENGTH_SHORT).show()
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
                    onOpenTeamProject = { proj ->
                        if (proj.ownerUsername.equals(username, ignoreCase = true)) {
                            open(proj.projectName, proj.data)
                        } else {
                            Toast.makeText(
                                ctx,
                                "Viewing ${proj.ownerUsername}'s public project: ${proj.projectName}. Tap Save to keep a copy.",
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
                        .clip(RoundedCornerShape(16.dp))
                        .background(pal.ink)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Deleted '${snap.name}'",
                        color = pal.bg,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            store.save(snap.name, snap.data)
                            store.setProjectPublic(snap.name, snap.isPublic)
                            store.recordOrgUserActivity(
                                actorUsername = username,
                                title = "Restored Project",
                                detail = "Restored deleted circuit '${snap.name}'.",
                                type = NotificationType.SYSTEM
                            )
                            deletedSnapshot = null
                            version++
                            Toast.makeText(ctx, "Restored '${snap.name}'", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("undo_delete_project_button")
                    ) {
                        Icon(Icons.Default.Undo, contentDescription = null, tint = pal.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("UNDO", color = pal.primary, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                    IconButton(
                        onClick = { deletedSnapshot = null },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = pal.bg.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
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
                    .clip(RoundedCornerShape(50))
                    .background(pal.brand)
                    .clickable {
                        if (perms.canCreateProject) {
                            chooser = true
                        } else {
                            Toast.makeText(ctx, "Permission disabled by Organization: Create project", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .padding(horizontal = 22.dp, vertical = 14.dp)
                    .testTag("new_project_button"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!perms.canCreateProject) {
                    Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    "+ New project",
                    color = Color.White,
                    fontSize = 15.sp,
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
                    Toast.makeText(ctx, "Permission disabled by Organization: Import", Toast.LENGTH_SHORT).show()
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
                    "No circuit found for key $key."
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
        val initial = if (importedData != null) importedDefaultName else (tpl?.name ?: "")
        NameDialog("Project name", initial, pal, {
            nameStep = false
            importedData = null
        }) { n ->
            nameStep = false
            chooser = false
            val name = n.ifBlank { "Untitled ${names.size + 1}" }
            circuit.clearAll()
            val pendingImport = importedData
            if (pendingImport != null) {
                circuit.load(pendingImport)
                importedData = null
            } else {
                circuit.mode1 = pickedMode
                templateKey?.let { buildDemo(circuit, it) }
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
    }

    if (showSettings) {
        SettingsDialog(
            username = username,
            userRole = userRole,
            isLoggedIn = true,
            dark = pal.dark,
            showGrid = showGrid,
            selectedPalette = selectedPalette,
            storageMode = storageMode,
            externalFolderName = externalFolderName,
            pal = pal,
            onToggleDark = { onTheme() },
            onToggleGrid = onToggleGrid,
            onSelectPalette = onSelectPalette,
            onSelectStorageMode = { mode ->
                onSelectStorageMode(mode)
                version++
            },
            onPickExternalFolder = onPickExternalFolder,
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
                Toast.makeText(ctx, "Copied organization key", Toast.LENGTH_SHORT).show()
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
    onTheme: () -> Unit,
    onToggleGrid: (Boolean) -> Unit,
    onSelectPalette: (AppPalette) -> Unit,
    onSelectStorageMode: (StorageMode) -> Unit,
    onPickExternalFolder: () -> Unit,
    onBackToSplash: () -> Unit,
    onAuthenticated: () -> Unit
) {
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
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        val shape = RoundedCornerShape(26.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(pal.card)
                .border(1.dp, pal.grid, shape)
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBackToSplash) {
                    Text("‹ Guide", color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(pal.bg)
                            .border(1.dp, pal.grid, CircleShape)
                            .clickable(onClick = onTheme),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (pal.dark) "☀" else "☾", color = pal.ink, fontSize = 16.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(pal.bg)
                            .border(1.dp, pal.grid, CircleShape)
                            .clickable { showSettings = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = pal.ink,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Box(
                Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(pal.brand),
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
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            }
            Spacer(Modifier.height(10.dp))
            Text("Logic Lab", color = pal.ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(
                if (isRegister) "Create your workspace account" else "Sign in with Username or Email",
                color = pal.sub,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(16.dp))

            // Role Radio Buttons: User vs Organization (shown in BOTH Login and Register)
            Text(
                "Account Role",
                color = pal.ink,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ROLE_OPTIONS.forEach { (role, label) ->
                    val picked = selectedRole == role
                    val cardShape = RoundedCornerShape(14.dp)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(cardShape)
                            .background(if (picked) pal.primary.copy(alpha = 0.14f) else pal.bg)
                            .border(1.5.dp, if (picked) pal.primary else pal.grid, cardShape)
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
                                if (role == UserRole.ORGANIZATION) "Owner & team" else "Standard / Emp#",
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
                            !isRegister -> "Username or Email"
                            selectedRole == UserRole.ORGANIZATION -> "Owner Username"
                            else -> "Username"
                        }
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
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
                        label = { Text("Email Address") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = pal.primary) },
                        trailingIcon = {
                            if (emailVerified) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Verified", tint = OnlineGreen)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).testTag("register_email_input")
                    )
                    Button(
                        onClick = {
                            if (!isValidEmail(email)) {
                                error = "Enter a valid email address first (e.g. name@domain.com)."
                            } else {
                                val code = generateOtpCode()
                                sentOtp = code
                                emailVerified = false
                                otpInput = ""
                                error = null
                                Toast.makeText(ctx, "OTP Code sent to ${email.trim()}: $code", Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = pal.secondary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(52.dp).testTag("send_otp_button")
                    ) {
                        Text(if (sentOtp == null) "Send OTP" else "Resend", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                AnimatedVisibility(visible = sentOtp != null && !emailVerified) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(pal.primary.copy(alpha = 0.1f))
                            .border(1.dp, pal.primary, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Test OTP for ${email.trim()}: ${sentOtp ?: ""}",
                            color = pal.primary,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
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
                                label = { Text("Enter 6-digit OTP") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("otp_code_input")
                            )
                            Button(
                                onClick = {
                                    if (otpInput == sentOtp) {
                                        emailVerified = true
                                        error = null
                                        Toast.makeText(ctx, "Email verified!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        error = "Incorrect OTP code. Check the banner above."
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(50.dp).testTag("verify_otp_button")
                            ) {
                                Text("Verify", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; error = null },
                label = { Text("Password") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { showPass = !showPass }) {
                        Text(if (showPass) "Hide" else "Show", color = pal.primary, fontSize = 12.sp)
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("password_input")
            )

            // Role-specific fields in Register mode
            if (isRegister && selectedRole == UserRole.USER) {
                Spacer(Modifier.height(16.dp))
                Text(
                    "Select Plan",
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
                        val cardShape = RoundedCornerShape(12.dp)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(cardShape)
                                .background(if (picked) pal.primary.copy(alpha = 0.14f) else pal.bg)
                                .border(1.dp, if (picked) pal.primary else pal.grid, cardShape)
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
                                plan,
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
                    Text("Age", color = pal.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${age.toInt()} years",
                        color = pal.primary,
                        fontSize = 13.sp,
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
                        inactiveTrackColor = pal.grid
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            } else if (isRegister && selectedRole == UserRole.ORGANIZATION) {
                // Organization Registration (Plans are HIDDEN)
                Spacer(Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(pal.bg)
                        .border(1.dp, pal.grid, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Business, contentDescription = null, tint = pal.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Organization Information", color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    OutlinedTextField(
                        value = orgName,
                        onValueChange = { orgName = it; error = null },
                        label = { Text("Organization Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("org_name_input")
                    )
                    OutlinedTextField(
                        value = orgDepartment,
                        onValueChange = { orgDepartment = it; error = null },
                        label = { Text("Department / Field") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("org_department_input")
                    )
                    OutlinedTextField(
                        value = orgContact,
                        onValueChange = { orgContact = it; error = null },
                        label = { Text("Contact / Location") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("org_contact_input")
                    )

                    // 12-character Organization Key (XXXX-XXXX-XXXX)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(pal.card)
                            .border(1.dp, pal.primary, RoundedCornerShape(12.dp))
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
                                Text("Organization Key (Test)", color = pal.sub, fontSize = 11.sp)
                            }
                            TextButton(onClick = { generatedOrgKey = generateOrgKey() }) {
                                Text("New Key", color = pal.secondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.weight(1f).testTag("org_key_text")
                            )
                            IconButton(onClick = {
                                clipboard.setText(AnnotatedString(generatedOrgKey))
                                Toast.makeText(ctx, "Copied $generatedOrgKey", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy Key", tint = pal.primary, modifier = Modifier.size(18.dp))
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
                        label = { Text("Number of Accounts (1–20)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("org_account_count_input")
                    )

                    Text(
                        "Assign Roles for Default Emp# Accounts (${memberRoles.size})",
                        color = pal.ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    memberRoles.forEachIndexed { idx, roleVal ->
                        OutlinedTextField(
                            value = roleVal,
                            onValueChange = { memberRoles[idx] = it },
                            label = { Text("Emp#${idx + 1} Role") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("org_role_input_$idx")
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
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
                    "I agree to the ",
                    color = pal.sub,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { agreedToTerms = !agreedToTerms; error = null }
                )
                Text(
                    "Terms & Conditions",
                    color = pal.secondary,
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
                        error = "Please agree to the Terms & Conditions first."
                        return@Button
                    }
                    if (isRegister) {
                        if (!emailVerified) {
                            error = "Please send and verify the 6-digit email OTP first."
                            return@Button
                        }
                        if (selectedRole == UserRole.USER) {
                            val (ok, err) = store.registerUser(identifier, email, password, selectedPlan, age.toInt())
                            if (ok) {
                                store.login(identifier, password, UserRole.USER)
                                onAuthenticated()
                            } else {
                                error = err
                            }
                        } else {
                            val count = accountCountText.toIntOrNull()?.coerceIn(1, 20)
                            if (count == null) {
                                error = "Enter a valid number of organization accounts (1–20)."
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
                                orgKey = generatedOrgKey
                            )
                            if (createdMembers != null) {
                                store.login(identifier, password, UserRole.ORGANIZATION)
                                orgProvisionSummary = generatedOrgKey to createdMembers
                            } else {
                                error = err
                            }
                        }
                    } else {
                        when (val res = store.login(identifier, password, selectedRole)) {
                            is LoginResult.Success -> onAuthenticated()
                            is LoginResult.Error -> error = res.message
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("login_submit_button")
            ) {
                Text(
                    if (isRegister) "Create ${if (selectedRole == UserRole.ORGANIZATION) "Organization" else "User"} Account"
                    else "Login as ${if (selectedRole == UserRole.ORGANIZATION) "Organization" else "User"}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(Modifier.height(6.dp))

            TextButton(onClick = { isRegister = !isRegister; error = null }) {
                Text(
                    if (isRegister) "Already have an account? Login" else "New here? Create an account",
                    color = pal.secondary,
                    fontSize = 13.sp
                )
            }

            Text(
                text = "Developer Credits",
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
            title = { Text("Organization Created!", color = pal.ink, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Your 12-character Organization Key:", color = pal.sub, fontSize = 12.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(pal.bg)
                            .border(1.dp, pal.primary, RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            key,
                            color = pal.primary,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(key))
                            Toast.makeText(ctx, "Copied $key", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Key", tint = pal.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text("Provisioned Employee Accounts:", color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    LazyColumn(modifier = Modifier.heightIn(max = 180.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(members, key = { it.username }) { m ->
                            Text(
                                "${m.username} (${m.customRoleTitle}) • Pass: ${m.password}",
                                color = pal.sub,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Text("You can edit all usernames, passwords, ages & permissions anytime in Settings.", color = pal.sub, fontSize = 11.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    orgProvisionSummary = null
                    onAuthenticated()
                }) {
                    Text("Continue", color = pal.primary, fontWeight = FontWeight.Bold)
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
            selectedPalette = selectedPalette,
            storageMode = storageMode,
            externalFolderName = externalFolderName,
            pal = pal,
            onToggleDark = { onTheme() },
            onToggleGrid = onToggleGrid,
            onSelectPalette = onSelectPalette,
            onSelectStorageMode = onSelectStorageMode,
            onPickExternalFolder = onPickExternalFolder,
            onOpenOrganizationPanel = {},
            onSwitchUser = {},
            onOpenTerms = { showTerms = true },
            onOpenCredits = { showCredits = true },
            onLogout = { showSettings = false },
            onClose = { showSettings = false }
        )
    }

    if (showTerms) TermsDialog(pal) { showTerms = false }
    if (showCredits) CreditsDialog(pal) { showCredits = false }
}