@file:Suppress("DEPRECATION")

package com.legendAhmed.logiclab.ui.screens

import android.content.res.Configuration
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.legendAhmed.logiclab.ui.viewmodel.EditorViewModel
import com.legendAhmed.logiclab.ui.viewmodel.PendingFileAction
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.core.localization.AppLanguage
import com.legendAhmed.logiclab.core.localization.LocalAppStrings
import com.legendAhmed.logiclab.core.localization.localizedLabel
import com.legendAhmed.logiclab.core.localization.paletteGroupLabel
import com.legendAhmed.logiclab.core.model.AppState
import com.legendAhmed.logiclab.core.model.CopiedGroup
import com.legendAhmed.logiclab.core.model.Dim
import com.legendAhmed.logiclab.core.model.History
import com.legendAhmed.logiclab.core.model.Kind
import com.legendAhmed.logiclab.core.model.Mode
import com.legendAhmed.logiclab.core.model.Node
import com.legendAhmed.logiclab.core.model.NotificationType
import com.legendAhmed.logiclab.core.model.StorageMode
import com.legendAhmed.logiclab.core.model.UserPermissions
import com.legendAhmed.logiclab.core.model.UserRole
import com.legendAhmed.logiclab.core.model.Wire
import com.legendAhmed.logiclab.core.simulation.Circuit
import com.legendAhmed.logiclab.core.simulation.TTResult
import com.legendAhmed.logiclab.core.simulation.buildTruthTable
import com.legendAhmed.logiclab.data.Store
import com.legendAhmed.logiclab.data.isValidCircuitDocument
import com.legendAhmed.logiclab.ui.components.Pill
import com.legendAhmed.logiclab.ui.components.RoundGlyph
import com.legendAhmed.logiclab.ui.components.bez
import com.legendAhmed.logiclab.ui.components.bezAt
import com.legendAhmed.logiclab.ui.components.drawNode
import com.legendAhmed.logiclab.ui.components.drawWire
import com.legendAhmed.logiclab.ui.dialogs.CreditsDialog
import com.legendAhmed.logiclab.ui.dialogs.ExportProjectDialog
import com.legendAhmed.logiclab.ui.dialogs.ImportProjectDialog
import com.legendAhmed.logiclab.ui.dialogs.NameDialog
import com.legendAhmed.logiclab.ui.dialogs.NodeDialog
import com.legendAhmed.logiclab.ui.dialogs.OrganizationOwnerDialog
import com.legendAhmed.logiclab.ui.dialogs.ProfileIconPickerDialog
import com.legendAhmed.logiclab.ui.dialogs.SettingsDialog
import com.legendAhmed.logiclab.ui.dialogs.SwitchUserDialog
import com.legendAhmed.logiclab.ui.dialogs.TermsDialog
import com.legendAhmed.logiclab.ui.dialogs.TruthTableDialog
import com.legendAhmed.logiclab.ui.theme.AppPalette
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont
import java.math.BigInteger
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val NORMAL_PALETTE_GROUPS = listOf("Gates", "Blocks", "Inputs", "Outputs")
private val FULL_PALETTE_GROUPS = listOf("Gates", "Blocks", "Inputs", "Outputs", "Power", "Parts")

/* ============================ Schematic Editor ============================ */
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
    projectName: String = app.name,
    circuitSessionId: Long = 0L,
    recoveredCopiedGroupJson: String? = null,
    isGuest: Boolean = false,
    fileSaveAuthorized: Boolean = false,
    hasExternalFolderPerm: Boolean = false,
    notifPermissionGranted: Boolean = true,
    cameraPermissionGranted: Boolean = false,
    micPermissionGranted: Boolean = false,
    authorizedFileAction: PendingFileAction? = null,
    onConsumeAuthorizedFileAction: () -> Unit = {},
    onConsumedRecoveredCopiedGroup: () -> Unit = {},
    onProjectNameChanged: (String) -> Unit = { app.name = it },
    onExitEditor: (saveIfAllowed: Boolean) -> Unit = { app.screen = "home" },
    onPersistRecoverySnapshot: (copiedGroupJson: String?) -> Unit = {},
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
    editorViewModel: EditorViewModel = viewModel()
) {
    val s = LocalAppStrings.current
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val d = LocalDensity.current.density
    val tm = rememberTextMeasurer()
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val lifecycleOwner = LocalLifecycleOwner.current
    val vmState by editorViewModel.uiState.collectAsStateWithLifecycle()
    val isHeaderVisible = vmState.isHeaderVisible(isLandscape)

    LaunchedEffect(recoveredCopiedGroupJson) {
        if (!recoveredCopiedGroupJson.isNullOrBlank()) {
            editorViewModel.restoreCopiedGroupJsonIfEmpty(recoveredCopiedGroupJson)
            onConsumedRecoveredCopiedGroup()
        }
    }

    val permVersion = vmState.permVersion
    val activeUserName = store.currentUser() ?: if (isGuest) "guest" else "User"
    val accountSync = com.legendAhmed.logiclab.ui.LocalAccountSync.current
    val syncVersion by store.syncVersion.collectAsStateWithLifecycle()
    val editorScope = androidx.compose.runtime.rememberCoroutineScope()
    var exportIsCloudSynced by remember { mutableStateOf(true) }
    var exportCloudError by remember { mutableStateOf<String?>(null) }
    var isExportingKey by remember { mutableStateOf(false) }

    LaunchedEffect(syncVersion) {
        if (syncVersion > 0) {
            editorViewModel.bumpPermVersion()
        }
    }
    val userAcct = remember(permVersion, activeUserName, isGuest) { if (isGuest) null else store.currentUserAccount() }
    val username = userAcct?.username ?: if (isGuest) "Guest" else activeUserName
    val googleDisplayName = remember(activeUserName, isGuest) {
        if (isGuest) "" else com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.displayName.orEmpty()
    }
    val userRole = userAcct?.role ?: UserRole.USER
    val remotePolicy = com.legendAhmed.logiclab.core.model.LocalEffectivePolicy.current
    val basePerms = remember(permVersion, activeUserName, isGuest) { if (isGuest) UserPermissions() else store.effectivePermissions() }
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
    fun requireFlag(flag: com.legendAhmed.logiclab.core.model.AppFeatureFlag, action: () -> Unit) {
        if (remotePolicy.isEnabled(flag)) action()
        else Toast.makeText(ctx, com.legendAhmed.logiclab.core.model.featureDisabledToast(flag, s.isArabic), Toast.LENGTH_SHORT).show()
    }

    val tablePage = vmState.tablePage
    val showSettings = vmState.showSettings
    val showAvatarPicker = vmState.showAvatarPicker
    val showOrgPanel = vmState.showOrgPanel
    val showSwitchUser = vmState.showSwitchUser
    val showTerms = vmState.showTerms
    val showCredits = vmState.showCredits

    val showShareMenu = vmState.showShareMenu
    val showImportDialog = vmState.showImportDialog
    val exportKey = vmState.exportKey

    val tool = vmState.tool        // move | select | wire | erase | label
    val running = vmState.running
    val showPalette = vmState.showPalette
    val selectedIds = vmState.selectedIds
    val selectedNode = remember(selectedIds, circuit.tick, circuit.nodes.size) {
        if (selectedIds.size == 1) circuit.byId(selectedIds.first()) else null
    }
    val pan = if (vmState.hasViewportInitialized) vmState.pan else Offset(24f * d, 24f * d)
    val zoom = vmState.zoom
    var viewSize by remember { mutableStateOf(IntSize.Zero) }
    var wireFrom by remember { mutableStateOf<Pair<Node, Int>?>(null) }
    var wireEnd by remember { mutableStateOf(Offset.Zero) }
    var dragNode by remember { mutableStateOf<Node?>(null) }
    var dragGroupActive by remember { mutableStateOf(false) }
    var marqueeStartWorld by remember { mutableStateOf<Offset?>(null) }
    var marqueeEndWorld by remember { mutableStateOf<Offset?>(null) }
    var pinching by remember { mutableStateOf(false) }
    val labelTarget = remember(vmState.labelTargetNodeId, circuit.tick, circuit.nodes.size) {
        vmState.labelTargetNodeId?.let { circuit.byId(it) }
    }
    val table = remember(vmState.tableOpen, vmState.tablePageStr, s) {
        if (vmState.tableOpen) {
            buildTruthTable(circuit, page = vmState.tablePage, pageSize = 64, s = s)
        } else null
    }
    val askName = vmState.askName

    // Canvas Multi-Select / Long-Press Copy & Paste state
    val copiedGroup = vmState.copiedGroup
    val pasteCascadeCount = vmState.pasteCascadeCount
    var contextMenuAnchor by remember { mutableStateOf<Offset?>(null) }
    var contextTargetNode by remember { mutableStateOf<Node?>(null) }
    var contextWorldPos by remember { mutableStateOf(Offset.Zero) }

    val latestProjectName by rememberUpdatedState(projectName)
    val latestUsername by rememberUpdatedState(username)
    val latestStrings by rememberUpdatedState(s)

    fun setSingleSelection(n: Node?) {
        editorViewModel.setSelectedIds(if (n != null) setOf(n.id) else emptySet())
    }

    fun toWorld(p: Offset): Offset {
        val cur = editorViewModel.uiState.value
        val curPan = if (cur.hasViewportInitialized) cur.pan else Offset(24f * d, 24f * d)
        return (p - curPan) / (cur.zoom * d)
    }

    fun commit() {
        history.push(circuit.serialize())
        onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
    }

    fun autosave() {
        val name = latestProjectName
        if (name.isNotBlank() && store.canCurrentAccountSave() && store.canSaveForCurrentMode()) {
            store.save(name, circuit.serialize())
        }
        onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
    }

    fun performSaveCurrent() {
        val name = latestProjectName
        if (store.save(name, circuit.serialize())) {
            store.recordOrgUserActivity(latestUsername, "Saved Project", "Saved circuit '$name'.", NotificationType.SYSTEM)
            onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
            Toast.makeText(ctx, latestStrings.saved, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(ctx, latestStrings.permDisabledSave, Toast.LENGTH_SHORT).show()
        }
    }

    fun saveNow() {
        if (!perms.canSaveProject || !perms.canEditCircuit) {
            Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
            return
        }
        if (projectName.isBlank()) {
            editorViewModel.setAskName(true)
        } else if (store.canSaveForCurrentMode()) {
            performSaveCurrent()
        } else {
            onRequireFileSaveAuth(PendingFileAction.EDITOR_SAVE_CURRENT)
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
        editorViewModel.setSelectedIds(emptySet())
        autosave()
        store.recordOrgUserActivity(username, "Imported File", "Imported local circuit file into '${projectName.ifBlank { "editor" }}'.", NotificationType.SYSTEM)
        editorViewModel.setShowImportDialog(false)
        Toast.makeText(ctx, s.importedCircuitToast, Toast.LENGTH_SHORT).show()
    }

    val localExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        if (!store.canCurrentAccountSave()) {
            Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
            return@rememberLauncherForActivityResult
        }
        val mdText = circuit.serializeMarkdown(projectName.ifBlank { s.untitledCircuit }, username)
        val ok = store.writeTextToUri(uri, mdText)
        if (ok) {
            store.recordOrgUserActivity(username, "Exported File", "Exported '${projectName.ifBlank { "circuit" }}.md' to device.", NotificationType.SYSTEM)
        }
        Toast.makeText(ctx, if (ok) s.exportedFileToast else s.exportFailedToast, Toast.LENGTH_SHORT).show()
    }

    LaunchedEffect(authorizedFileAction) {
        when (authorizedFileAction) {
            PendingFileAction.EDITOR_SAVE_CURRENT -> {
                onConsumeAuthorizedFileAction()
                if (latestProjectName.isNotBlank()) {
                    performSaveCurrent()
                }
            }
            PendingFileAction.EDITOR_SAVE_NAMED -> {
                onConsumeAuthorizedFileAction()
                val target = editorViewModel.uiState.value.pendingSaveName.trim()
                editorViewModel.setPendingSaveName("")
                if (target.isNotBlank()) {
                    if (store.save(target, circuit.serialize())) {
                        onProjectNameChanged(target)
                        store.recordOrgUserActivity(latestUsername, "Saved Project", "Saved circuit '$target'.", NotificationType.SYSTEM)
                        onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
                        Toast.makeText(ctx, latestStrings.saved, Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(ctx, latestStrings.permDisabledSave, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            PendingFileAction.EDITOR_EXPORT_LOCAL_MD -> {
                onConsumeAuthorizedFileAction()
                val safeName = latestProjectName.ifBlank { "circuit" }.replace(Regex("[^A-Za-z0-9._-]"), "_")
                localExportLauncher.launch("$safeName.md")
            }
            else -> {}
        }
    }

    fun nodeAt(w: Offset): Node? = circuit.nodes.lastOrNull {
        w.x in it.x..(it.x + Dim.rw(it)) && w.y in it.y..(it.y + Dim.rh(it))
    }

    fun pinAt(w: Offset): Pair<Node, Int>? {
        var best: Pair<Node, Int>? = null
        val curZoom = editorViewModel.uiState.value.zoom
        var bd = 16f / curZoom
        for (n in circuit.nodes) {
            for (i in 0 until Dim.pinCount(n.kind)) {
                if (!circuit.pinEnabled(n, i)) continue
                val dist = (Dim.pin(n, i) - w).getDistance()
                if (dist < bd) { bd = dist; best = n to i }
            }
        }
        return best
    }

    fun wireAt(w: Offset): Wire? {
        val curZoom = editorViewModel.uiState.value.zoom
        return circuit.wires.firstOrNull { wr ->
            val a = circuit.byId(wr.a)
            val b = circuit.byId(wr.b)
            if (a == null || b == null) false
            else {
                val c = bez(Dim.pin(a, wr.ap), Dim.dir(a, wr.ap), Dim.pin(b, wr.bp), Dim.dir(b, wr.bp))
                (0..30).any { i -> (bezAt(c, i / 30f) - w).getDistance() < 10f / curZoom }
            }
        }
    }

    fun finishWire() {
        val from = wireFrom ?: return
        val to = pinAt(wireEnd) ?: return
        val snap = circuit.serialize()
        if (circuit.connect(from.first, from.second, to.first, to.second)) {
            history.push(snap)
            circuit.settle()
            onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
        }
    }

    fun rotateSelected() {
        if (!perms.canEditCircuit) {
            Toast.makeText(ctx, s.readOnlyEditingDisabled, Toast.LENGTH_SHORT).show()
            return
        }
        val n = selectedNode ?: return
        commit()
        val oldW = Dim.rw(n)
        val oldH = Dim.rh(n)
        n.rot = (n.rot + 1) % 4
        n.x += (oldW - Dim.rw(n)) / 2f
        n.y += (oldH - Dim.rh(n)) / 2f
        onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
    }

    fun copySelectionToClipboard(idsToCopy: Set<Int>) {
        val group = circuit.captureSelection(idsToCopy) ?: return
        editorViewModel.setCopiedGroup(group, cascadeCount = 0)
        onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
        val toastText = if (group.nodes.size == 1 && group.wires.isEmpty()) {
            s.copiedItemToast(group.nodes.first().kind.localizedLabel(s))
        } else {
            s.copiedGroupToast(group.nodes.size, group.wires.size)
        }
        Toast.makeText(ctx, toastText, Toast.LENGTH_SHORT).show()
    }

    fun pasteClipboardAt(worldPos: Offset) {
        if (!perms.canEditCircuit) {
            Toast.makeText(ctx, s.readOnlyEditingDisabled, Toast.LENGTH_SHORT).show()
            return
        }
        val group = editorViewModel.uiState.value.copiedGroup ?: return
        if (group.nodes.any { it.kind.fullOnly } && circuit.mode1 != Mode.FULL) {
            if (!perms.canUseFullMode) {
                Toast.makeText(ctx, s.permDisabledFull, Toast.LENGTH_SHORT).show()
                return
            }
        }
        commit()
        val created = circuit.pasteGroup(group, worldPos)
        editorViewModel.setSelectedIds(created.map { it.id }.toSet())
        onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
    }

    fun zoomBy(f: Float) {
        val cur = editorViewModel.uiState.value
        val curPan = if (cur.hasViewportInitialized) cur.pan else Offset(24f * d, 24f * d)
        val nz = (cur.zoom * f).coerceIn(0.25f, 4f)
        val center = Offset(viewSize.width / 2f, viewSize.height / 2f)
        val nextPan = center - (center - curPan) * (nz / cur.zoom)
        editorViewModel.updateViewport(nextPan, nz)
    }

    fun fitView() {
        if (circuit.nodes.isEmpty() || viewSize.width == 0) {
            editorViewModel.updateViewport(Offset(24f * d, 24f * d), 1f, fitted = true)
            return
        }
        val minX = circuit.nodes.minOf { it.x }
        val minY = circuit.nodes.minOf { it.y }
        val maxX = circuit.nodes.maxOf { it.x + Dim.w(it.kind) }
        val maxY = circuit.nodes.maxOf { it.y + Dim.h(it.kind) }
        val vw = viewSize.width / d
        val vh = viewSize.height / d
        val bw = max(maxX - minX, 1f)
        val bh = max(maxY - minY, 1f)
        val z = minOf((vw - 48f) / bw, (vh - 96f) / bh).coerceIn(0.25f, 1.5f)
        val nextPan = Offset(((vw - bw * z) / 2f - minX * z) * d, ((vh - bh * z) / 2f - minY * z) * d)
        editorViewModel.updateViewport(nextPan, z, fitted = true)
    }

    fun addNode(k: Kind) {
        if (!perms.canEditCircuit) {
            Toast.makeText(ctx, s.readOnlyEditingDisabled, Toast.LENGTH_SHORT).show()
            editorViewModel.setShowPalette(false)
            return
        }
        commit()
        val c = toWorld(Offset(viewSize.width / 2f, viewSize.height / 2f))
        val j = (circuit.nodes.size % 5) * 14f
        setSingleSelection(circuit.add(k, c.x - Dim.w(k) / 2f + j, c.y - Dim.h(k) / 2f + j))
        circuit.settle()
        onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
        editorViewModel.setShowPalette(false)
        editorViewModel.setTool("move")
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
            onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
        } else if (circuit.hasFullParts()) {
            Toast.makeText(ctx, s.removeFullPartsFirst, Toast.LENGTH_SHORT).show()
        } else {
            commit(); circuit.setMode(Mode.NORMAL)
            onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
        }
    }

    LaunchedEffect(circuitSessionId, viewSize, d) {
        editorViewModel.ensureSessionBound(circuitSessionId)
        editorViewModel.ensureDefaultPan(d)
        if (!editorViewModel.uiState.value.fitted && viewSize.width > 0) {
            fitView()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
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

    BackHandler { onExitEditor(true) }

    Column(Modifier.fillMaxSize().background(pal.bg)) {
        val barBtnShape = RoundedCornerShape(6.dp)
        // Top header bar (starts hidden in landscape and can be toggled anytime via the tool-strip arrow)
        Box(Modifier.fillMaxWidth()) {
            androidx.compose.animation.AnimatedVisibility(
                visible = isHeaderVisible,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(Modifier.fillMaxWidth().background(pal.topBar).statusBarsPadding()) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoundGlyph(if (s.isArabic) "›" else "‹", pal = pal) { onExitEditor(true) }
                        Text(
                            projectName.ifBlank { s.untitledCircuit },
                            color = pal.ink,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                        )
                        RoundGlyph("↶", pal, history.canUndo && perms.canEditCircuit && remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.EDITOR_TOOLS)) {
                            requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.EDITOR_TOOLS) {
                                history.undo(circuit.serialize())?.let {
                                    circuit.load(it)
                                    editorViewModel.setSelectedIds(emptySet())
                                    onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
                                }
                            }
                        }
                        RoundGlyph("↷", pal, history.canRedo && perms.canEditCircuit && remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.EDITOR_TOOLS)) {
                            requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.EDITOR_TOOLS) {
                                history.redo(circuit.serialize())?.let {
                                    circuit.load(it)
                                    editorViewModel.setSelectedIds(emptySet())
                                    onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
                                }
                            }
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
                Box {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(barBtnShape)
                            .background(pal.card)
                            .border(1.dp, pal.border, barBtnShape)
                            .clickable { editorViewModel.setShowShareMenu(true) }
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
                        onDismissRequest = { editorViewModel.setShowShareMenu(false) },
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
                                    editorViewModel.setShowShareMenu(false)
                                    if (!perms.canImport) {
                                        Toast.makeText(ctx, s.permDisabledImport, Toast.LENGTH_SHORT).show()
                                    } else if (!perms.canEditCircuit) {
                                        Toast.makeText(ctx, s.readOnlyEditingDisabled, Toast.LENGTH_SHORT).show()
                                    } else {
                                        editorViewModel.setShowImportDialog(true)
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(s.exportAction, color = pal.ink, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = {
                                    Icon(Icons.Default.Download, contentDescription = null, tint = pal.primary)
                                },
                                onClick = {
                                    editorViewModel.setShowShareMenu(false)
                                    if (!perms.canShareExport) {
                                        Toast.makeText(ctx, s.permDisabledExport, Toast.LENGTH_SHORT).show()
                                    } else if (!isExportingKey) {
                                        val serialized = circuit.serialize()
                                        if (accountSync != null) {
                                            isExportingKey = true
                                            Toast.makeText(
                                                ctx,
                                                if (s.isArabic) "جارٍ إنشاء رمز المشاركة..." else "Generating cloud share code...",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            editorScope.launch {
                                                try {
                                                    val cloudRes = accountSync.createShareCode(
                                                        projectName.ifBlank { "Shared Circuit" },
                                                        serialized
                                                    )
                                                    val cloudKey = cloudRes.getOrNull()
                                                    if (cloudKey != null) {
                                                        store.saveSharedKeyLocally(cloudKey, serialized)
                                                        exportIsCloudSynced = true
                                                        exportCloudError = null
                                                        editorViewModel.setExportKey(cloudKey)
                                                    } else {
                                                        val errCode = accountSync.formatErrorShort(cloudRes.exceptionOrNull())
                                                        val localKey = store.exportWithKey(serialized)
                                                        exportIsCloudSynced = false
                                                        exportCloudError = errCode
                                                        editorViewModel.setExportKey(localKey)
                                                        Toast.makeText(
                                                            ctx,
                                                            if (s.isArabic) "تم الحفظ محلياً فقط ($errCode)."
                                                            else "Saved locally only ($errCode).",
                                                            Toast.LENGTH_LONG
                                                        ).show()
                                                    }
                                                } finally {
                                                    isExportingKey = false
                                                }
                                            }
                                        } else {
                                            exportIsCloudSynced = false
                                            exportCloudError = null
                                            editorViewModel.setExportKey(store.exportWithKey(serialized))
                                        }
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
                        .clickable { requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.APPEARANCE_LANGUAGE, onQuickToggleLanguage) }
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
                Spacer(Modifier.width(6.dp))
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(barBtnShape)
                        .background(pal.card)
                        .border(1.dp, pal.border, barBtnShape)
                        .clickable { editorViewModel.setShowSettings(true) },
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
            }
        }

        // tools (Move | Select | Wire | Erase | Label)
        val editorTools = remember(s) {
            listOf(
                "move" to s.toolMove,
                "select" to s.toolSelect,
                "wire" to s.toolWire,
                "erase" to s.toolErase,
                "label" to s.toolLabel
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .then(if (!isHeaderVisible) Modifier.statusBarsPadding() else Modifier)
                .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isHeaderVisible) {
                RoundGlyph(
                    glyph = if (s.isArabic) "›" else "‹",
                    pal = pal,
                    modifier = Modifier.testTag("editor_compact_back_button")
                ) { onExitEditor(true) }
            }
            Row(
                Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                editorTools.forEach { (k, t) ->
                    Pill(t, tool == k, pal, modifier = Modifier.testTag("editor_tool_$k")) {
                        if (k == "label") {
                            requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.EDITOR_LABELS) {
                                editorViewModel.setTool(k)
                            }
                        } else {
                            editorViewModel.setTool(k)
                        }
                    }
                }
                if ((tool == "move" || tool == "select") && selectedNode != null && perms.canEditCircuit) {
                    Pill(s.rotateBtn, false, pal) {
                        requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.EDITOR_TOOLS) { rotateSelected() }
                    }
                }
                Pill(if (running) s.pauseBtn else s.runBtn, !running, pal) {
                    requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.EDITOR_SIMULATE) {
                        editorViewModel.toggleRunning()
                    }
                }
                Pill(s.tableBtn, false, pal, modifier = Modifier.testTag("editor_truth_table_button")) {
                    requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.EDITOR_TRUTH_TABLE) {
                        editorViewModel.setTruthTable(open = true, page = BigInteger.ZERO)
                    }
                }
                Pill(if (circuit.mode1 == Mode.FULL) s.modeFull else s.modeNormal, circuit.mode1 == Mode.FULL, pal) {
                    if (circuit.mode1 != Mode.FULL) {
                        requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.FULL_MODE) { toggleMode() }
                    } else {
                        toggleMode()
                    }
                }
            }
            val headerToggleShape = RoundedCornerShape(6.dp)
            Box(
                modifier = Modifier
                    .size(width = 40.dp, height = 36.dp)
                    .clip(headerToggleShape)
                    .background(if (!isHeaderVisible) pal.primary else pal.card)
                    .border(1.dp, if (!isHeaderVisible) pal.primary else pal.border, headerToggleShape)
                    .clickable { editorViewModel.toggleHeaderVisibility(isLandscape) }
                    .testTag("editor_header_toggle_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isHeaderVisible) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isHeaderVisible) s.hideTopHeaderDesc else s.showTopHeaderDesc,
                    tint = if (!isHeaderVisible) Color.White else pal.ink,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(
            if (!perms.canEditCircuit) s.hintReadOnly
            else when (tool) {
                "move" -> s.hintMove
                "select" -> s.hintSelect
                "wire" -> s.hintWire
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
                                            dragGroupActive = false
                                            marqueeStartWorld = null
                                            marqueeEndWorld = null
                                            val zc = ev.calculateZoom()
                                            val pc = ev.calculatePan()
                                            val cen = ev.calculateCentroid(useCurrent = true)
                                            if (zc != 1f || pc != Offset.Zero) {
                                                val cur = editorViewModel.uiState.value
                                                val curPan = if (cur.hasViewportInitialized) cur.pan else Offset(24f * d, 24f * d)
                                                val nz = (cur.zoom * zc).coerceIn(0.25f, 4f)
                                                val nextPan = cen - (cen - curPan) * (nz / cur.zoom) + pc
                                                editorViewModel.updateViewport(nextPan, nz)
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
                                        if (editorViewModel.uiState.value.tool == "move") {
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
                                        dragGroupActive = false
                                        marqueeStartWorld = null
                                        marqueeEndWorld = null
                                        wireFrom = null
                                        val w = toWorld(p)
                                        val n = nodeAt(w)
                                        val liveState = editorViewModel.uiState.value
                                        if (n != null) {
                                            if (n.id !in liveState.selectedIds) {
                                                setSingleSelection(n)
                                            }
                                            contextTargetNode = n
                                            contextWorldPos = w
                                            contextMenuAnchor = p
                                        } else {
                                            if (liveState.copiedGroup != null) {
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
                                        val liveState = editorViewModel.uiState.value
                                        when (liveState.tool) {
                                            "select" -> {
                                                val n = nodeAt(w)
                                                if (n != null) {
                                                    val curSel = liveState.selectedIds
                                                    editorViewModel.setSelectedIds(if (n.id in curSel) curSel - n.id else curSel + n.id)
                                                } else {
                                                    editorViewModel.setSelectedIds(emptySet())
                                                }
                                            }
                                            "erase" -> {
                                                if (!perms.canEditCircuit) {
                                                    Toast.makeText(ctx, s.readOnlyEditingDisabled, Toast.LENGTH_SHORT).show()
                                                    return@detectTapGestures
                                                }
                                                val n = nodeAt(w)
                                                if (n != null) {
                                                    commit(); circuit.remove(n); circuit.settle()
                                                    editorViewModel.setSelectedIds(liveState.selectedIds - n.id)
                                                    onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
                                                } else {
                                                    val wr = wireAt(w)
                                                    if (wr != null) {
                                                        commit(); circuit.wires.remove(wr); circuit.settle()
                                                        onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
                                                    }
                                                }
                                            }
                                            "label" -> {
                                                if (!perms.canEditCircuit) {
                                                    Toast.makeText(ctx, s.readOnlyEditingDisabled, Toast.LENGTH_SHORT).show()
                                                    return@detectTapGestures
                                                }
                                                nodeAt(w)?.let { editorViewModel.setLabelTargetNodeId(it.id) }
                                            }
                                            "wire" -> {
                                                setSingleSelection(nodeAt(w))
                                            }
                                            else -> {
                                                val n = nodeAt(w)
                                                setSingleSelection(n)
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
                                        dragGroupActive = false
                                        marqueeStartWorld = null
                                        marqueeEndWorld = null
                                        wireFrom = null
                                        if (!perms.canEditCircuit) return@detectDragGestures
                                        val liveState = editorViewModel.uiState.value
                                        when (liveState.tool) {
                                            "select" -> {
                                                val hit = nodeAt(w)
                                                if (hit != null && hit.id in liveState.selectedIds) {
                                                    dragGroupActive = true
                                                    commit()
                                                } else {
                                                    marqueeStartWorld = w
                                                    marqueeEndWorld = w
                                                }
                                            }
                                            "move" -> {
                                                val hit = nodeAt(w)
                                                if (hit != null) {
                                                    commit()
                                                    if (hit.id in liveState.selectedIds && liveState.selectedIds.size > 1) {
                                                        dragGroupActive = true
                                                    } else {
                                                        dragNode = hit
                                                        setSingleSelection(hit)
                                                    }
                                                }
                                            }
                                            "wire" -> {
                                                val pin = pinAt(w)
                                                if (pin != null) { wireFrom = pin; wireEnd = w }
                                            }
                                        }
                                    },
                                    onDrag = { change, amount ->
                                        if (pinching) return@detectDragGestures
                                        change.consume()
                                        val liveState = editorViewModel.uiState.value
                                        when {
                                            wireFrom != null -> wireEnd = toWorld(change.position)
                                            marqueeStartWorld != null -> {
                                                val cur = toWorld(change.position)
                                                marqueeEndWorld = cur
                                                val start = marqueeStartWorld!!
                                                val minX = min(start.x, cur.x)
                                                val maxX = max(start.x, cur.x)
                                                val minY = min(start.y, cur.y)
                                                val maxY = max(start.y, cur.y)
                                                editorViewModel.setSelectedIds(
                                                    circuit.nodes.filter { nd ->
                                                        val nx2 = nd.x + Dim.rw(nd)
                                                        val ny2 = nd.y + Dim.rh(nd)
                                                        nd.x <= maxX && nx2 >= minX && nd.y <= maxY && ny2 >= minY
                                                    }.map { it.id }.toSet()
                                                )
                                            }
                                            dragGroupActive -> {
                                                val dx = amount.x / (liveState.zoom * d)
                                                val dy = amount.y / (liveState.zoom * d)
                                                val curSel = liveState.selectedIds
                                                for (nd in circuit.nodes) {
                                                    if (nd.id in curSel) {
                                                        nd.x += dx
                                                        nd.y += dy
                                                    }
                                                }
                                            }
                                            dragNode != null -> {
                                                dragNode?.let {
                                                    it.x += amount.x / (liveState.zoom * d)
                                                    it.y += amount.y / (liveState.zoom * d)
                                                }
                                            }
                                            else -> {
                                                val curPan = if (liveState.hasViewportInitialized) liveState.pan else Offset(24f * d, 24f * d)
                                                editorViewModel.setPan(curPan + amount)
                                            }
                                        }
                                    },
                                    onDragEnd = {
                                        finishWire()
                                        if (dragGroupActive || dragNode != null) {
                                            onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
                                        }
                                        wireFrom = null
                                        dragNode = null
                                        dragGroupActive = false
                                        marqueeStartWorld = null
                                        marqueeEndWorld = null
                                    },
                                    onDragCancel = {
                                        wireFrom = null
                                        dragNode = null
                                        dragGroupActive = false
                                        marqueeStartWorld = null
                                        marqueeEndWorld = null
                                    }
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
                            circuit.nodes.forEach { drawNode(it, circuit, tm, pal, it.id in selectedIds) }
                            val ms = marqueeStartWorld
                            val me = marqueeEndWorld
                            if (ms != null && me != null) {
                                val left = min(ms.x, me.x)
                                val top = min(ms.y, me.y)
                                val width = max(1f, abs(me.x - ms.x))
                                val height = max(1f, abs(me.y - ms.y))
                                drawRect(
                                    color = pal.primary.copy(alpha = 0.14f),
                                    topLeft = Offset(left, top),
                                    size = Size(width, height)
                                )
                                drawRect(
                                    color = pal.primary,
                                    topLeft = Offset(left, top),
                                    size = Size(width, height),
                                    style = Stroke(
                                        width = 1.8f / zoom,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f / zoom, 4f / zoom))
                                    )
                                )
                            }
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
                                    val copyIds = if (selectedIds.size > 1 && target.id in selectedIds) selectedIds else setOf(target.id)
                                    val labelText = if (copyIds.size > 1) {
                                        s.copySelectionMenu(copyIds.size)
                                    } else {
                                        s.copyItem(target.kind.localizedLabel(s))
                                    }
                                    DropdownMenuItem(
                                        text = { Text(labelText, color = pal.ink, fontWeight = FontWeight.Bold) },
                                        leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null, tint = pal.primary) },
                                        onClick = {
                                            copySelectionToClipboard(copyIds)
                                            contextMenuAnchor = null
                                        }
                                    )
                                } else {
                                    val group = copiedGroup
                                    if (group != null) {
                                        val pasteText = if (group.nodes.size == 1 && group.wires.isEmpty()) {
                                            s.pasteItem(group.nodes.first().kind.localizedLabel(s))
                                        } else {
                                            s.pasteGroupMenu(group.nodes.size, group.wires.size)
                                        }
                                        DropdownMenuItem(
                                            text = { Text(pasteText, color = pal.ink, fontWeight = FontWeight.Bold) },
                                            leadingIcon = { Icon(Icons.Default.ContentPaste, contentDescription = null, tint = pal.primary) },
                                            onClick = {
                                                pasteClipboardAt(contextWorldPos)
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

            // Floating multi-select & clipboard bar
            val showSelectionBar = selectedIds.size > 1 || (tool == "select" && (selectedIds.isNotEmpty() || copiedGroup != null))
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp, start = 12.dp, end = 12.dp)
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = showSelectionBar,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                val barShape = RoundedCornerShape(6.dp)
                Row(
                    modifier = Modifier
                        .clip(barShape)
                        .background(pal.card)
                        .border(1.dp, pal.primary, barShape)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("editor_selection_bar"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (selectedIds.isNotEmpty()) {
                        Text(
                            text = s.selectedCountLabel(selectedIds.size),
                            color = pal.ink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = TechMonoFont,
                            modifier = Modifier.testTag("editor_selection_count_text")
                        )
                        if (perms.canEditCircuit) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(pal.primary)
                                    .clickable { copySelectionToClipboard(selectedIds) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("editor_selection_copy_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Text(s.copySelectionBtn, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    copiedGroup?.let { group ->
                        if (perms.canEditCircuit) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(pal.bg)
                                    .border(1.dp, pal.primary, RoundedCornerShape(4.dp))
                                    .clickable {
                                        val centerWorld = toWorld(Offset(viewSize.width / 2f, viewSize.height / 2f)) +
                                            Offset(pasteCascadeCount * 18f, pasteCascadeCount * 18f)
                                        pasteClipboardAt(centerWorld)
                                        editorViewModel.incrementPasteCascade()
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("editor_selection_paste_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.ContentPaste, contentDescription = null, tint = pal.primary, modifier = Modifier.size(14.dp))
                                Text(
                                    "${s.pasteSelectionBtn} (${group.nodes.size})",
                                    color = pal.primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    if (selectedIds.isNotEmpty() && perms.canEditCircuit) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(pal.bg)
                                .border(1.dp, pal.border, RoundedCornerShape(4.dp))
                                .clickable {
                                    commit()
                                    circuit.removeAll(selectedIds)
                                    circuit.settle()
                                    editorViewModel.setSelectedIds(emptySet())
                                    onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("editor_selection_delete_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = s.delete, tint = pal.signalError, modifier = Modifier.size(14.dp))
                        }
                    }
                    if (selectedIds.isNotEmpty()) {
                        IconButton(
                            onClick = { editorViewModel.setSelectedIds(emptySet()) },
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("editor_selection_clear_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = s.clearSelectionDesc, tint = pal.sub, modifier = Modifier.size(16.dp))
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
                            if (perms.canEditCircuit) editorViewModel.setShowPalette(true)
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
                        Text(s.close, color = pal.primary, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { editorViewModel.setShowPalette(false) }.padding(6.dp))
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
        NodeDialog(n, pal, { editorViewModel.setLabelTargetNodeId(null) }) { lab, v ->
            commit()
            n.label = lab
            if (v != null) n.value = v
            editorViewModel.setLabelTargetNodeId(null)
            circuit.settle()
            onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
        }
    }
    if (askName) {
        NameDialog(s.projectNameTitle, "", pal, { editorViewModel.setAskName(false) }) { t ->
            editorViewModel.setAskName(false)
            if (!perms.canSaveProject || !perms.canEditCircuit) {
                Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
                return@NameDialog
            }
            if (t.isNotBlank()) {
                val existingNames = store.names()
                val maxP = com.legendAhmed.logiclab.core.model.GUEST_MAX_PROJECTS
                if (isGuest && !existingNames.contains(t) && existingNames.size >= maxP) {
                    Toast.makeText(
                        ctx,
                        if (s.isArabic) "وصلت إلى حد الضيف ($maxP مشاريع). سجّل الدخول لحفظ المزيد."
                        else "Guest limit reached ($maxP projects). Sign in to save more.",
                        Toast.LENGTH_LONG
                    ).show()
                } else if (store.canSaveForCurrentMode()) {
                    if (store.save(t, circuit.serialize())) {
                        onProjectNameChanged(t)
                        store.recordOrgUserActivity(username, "Saved Project", "Saved circuit '$t'.", NotificationType.SYSTEM)
                        onPersistRecoverySnapshot(editorViewModel.serializedCopiedGroupOrNull())
                        Toast.makeText(ctx, s.saved, Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    editorViewModel.setPendingSaveName(t)
                    onRequireFileSaveAuth(PendingFileAction.EDITOR_SAVE_NAMED)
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
                editorViewModel.setTruthTable(open = true, page = newPage)
            },
            onClose = { editorViewModel.setTruthTable(open = false) }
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
                    val data = payload?.data ?: store.importByKey(key)
                    if (payload != null) {
                        store.saveSharedKeyLocally(payload.shareKey, payload.data)
                    }
                    if (data == null) {
                        if (cloudResult?.isFailure == true) {
                            val errCode = accountSync.formatErrorShort(cloudResult.exceptionOrNull())
                            if (s.isArabic) "تعذر جلب الرمز $key من السحابة ($errCode)."
                            else "Could not fetch code $key from cloud ($errCode)."
                        } else if (accountSync == null) {
                            if (s.isArabic) "سجّل الدخول بحساب Google لاستيراد الرموز من أجهزة أخرى."
                            else "Sign in with Google to import codes shared from other devices."
                        } else {
                            s.noCircuitForKey(key)
                        }
                    } else {
                        commit()
                        circuit.load(data)
                        editorViewModel.setSelectedIds(emptySet())
                        autosave()
                        editorViewModel.setShowImportDialog(false)
                        Toast.makeText(ctx, "${s.importedCircuitToast} ($key)", Toast.LENGTH_SHORT).show()
                        null
                    }
                }
            },
            onImportFromLocal = {
                requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.STORAGE_LOCAL_EXPORT) {
                    localImportLauncher.launch(arrayOf("*/*"))
                }
            },
            onDismiss = { editorViewModel.setShowImportDialog(false) }
        )
    }

    exportKey?.let { key ->
        ExportProjectDialog(
            pal = pal,
            generatedKey = key,
            isCloudSynced = exportIsCloudSynced,
            cloudError = exportCloudError,
            onCopyKey = { k ->
                clipboard.setText(AnnotatedString(k))
                Toast.makeText(ctx, "${s.copied}: $k", Toast.LENGTH_SHORT).show()
            },
            onExportToLocal = {
                requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.STORAGE_LOCAL_EXPORT) {
                    if (!perms.canSaveProject || !perms.canEditCircuit) {
                        Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
                    } else if (store.canSaveForCurrentMode()) {
                        val safeName = projectName.ifBlank { "circuit" }.replace(Regex("[^A-Za-z0-9._-]"), "_")
                        localExportLauncher.launch("$safeName.md")
                    } else {
                        onRequireFileSaveAuth(PendingFileAction.EDITOR_EXPORT_LOCAL_MD)
                    }
                }
            },
            onDismiss = { editorViewModel.setExportKey(null) }
        )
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
            onSelectStorageMode = onSelectStorageMode,
            onPickExternalFolder = onPickExternalFolder,
            onAuthorizeFileAccess = onAuthorizeFileAccess,
            onRevokeFileAccess = onRevokeFileAccess,
            onRequestNotificationPermission = onRequestNotificationPermission,
            onRequestCameraPermission = onRequestCameraPermission,
            onRequestMicrophonePermission = onRequestMicrophonePermission,
            onSaveNickname = { newNick ->
                store.updateNickname(username, newNick)
                editorViewModel.bumpPermVersion()
            },
            onOpenAvatarPicker = {
                editorViewModel.setShowSettings(false)
                editorViewModel.setShowAvatarPicker(true)
            },
            onOpenOrganizationPanel = {
                editorViewModel.setShowSettings(false)
                editorViewModel.setShowOrgPanel(true)
            },
            onSwitchUser = {
                editorViewModel.setShowSettings(false)
                editorViewModel.setShowSwitchUser(true)
            },
            onSignIn = {
                editorViewModel.setShowSettings(false)
                autosave()
                onRequireLogin()
            },
            onOpenTerms = { editorViewModel.setShowTerms(true) },
            onOpenCredits = { editorViewModel.setShowCredits(true) },
            onLogout = {
                editorViewModel.setShowSettings(false)
                autosave()
                onLogout()
            },
            onDeleteAccount = {
                editorViewModel.setShowSettings(false)
                onDeleteAccount()
            },
            onOpenDevConsole = onOpenDevConsole,
            onCheckForUpdates = onCheckForUpdates,
            onOpenWhatsNew = onOpenWhatsNew,
            onGoogleSignOut = onGoogleSignOut,
            onClose = { editorViewModel.setShowSettings(false) }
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
                editorViewModel.bumpPermVersion()
            },
            onPickPhoto = { uri ->
                store.updateProfileAvatar(username, photoUri = uri)
                editorViewModel.bumpPermVersion()
            },
            onResetPhoto = {
                store.updateProfileAvatar(username, clearPhoto = true)
                editorViewModel.bumpPermVersion()
            },
            onClose = { editorViewModel.setShowAvatarPicker(false) }
        )
    }

    if (showSwitchUser) {
        SwitchUserDialog(
            store = store,
            currentUsername = username,
            pal = pal,
            onSwitchAccount = { target ->
                editorViewModel.setShowSwitchUser(false)
                onSwitchUser(target)
            },
            onSignInAnother = {
                editorViewModel.setShowSwitchUser(false)
                onSwitchToLogin()
            },
            onClose = { editorViewModel.setShowSwitchUser(false) }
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
            onMembersUpdated = { editorViewModel.bumpPermVersion() },
            onClose = { editorViewModel.setShowOrgPanel(false) }
        )
    }

    if (showTerms) TermsDialog(pal) { editorViewModel.setShowTerms(false) }
    if (showCredits) CreditsDialog(pal) { editorViewModel.setShowCredits(false) }
}
