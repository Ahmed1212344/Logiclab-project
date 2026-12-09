@file:Suppress("DEPRECATION")

package com.legendAhmed.logiclab.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import kotlin.math.max
import kotlinx.coroutines.delay

private val NORMAL_PALETTE_GROUPS = listOf("Gates", "Inputs", "Outputs")
private val FULL_PALETTE_GROUPS = listOf("Gates", "Inputs", "Outputs", "Power", "Parts")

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
    isGuest: Boolean = false,
    fileSaveAuthorized: Boolean = false,
    hasExternalFolderPerm: Boolean = false,
    notifPermissionGranted: Boolean = true,
    cameraPermissionGranted: Boolean = false,
    micPermissionGranted: Boolean = false,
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
    val d = LocalDensity.current.density
    val tm = rememberTextMeasurer()

    var permVersion by remember { mutableStateOf(0) }
    val activeUserName = store.currentUser() ?: if (isGuest) "guest" else "User"
    val userAcct = remember(permVersion, activeUserName, isGuest) { if (isGuest) null else store.currentUserAccount() }
    val username = userAcct?.username ?: if (isGuest) "Guest" else activeUserName
    val userRole = userAcct?.role ?: UserRole.USER
    val perms = remember(permVersion, activeUserName, isGuest) { if (isGuest) UserPermissions() else store.effectivePermissions() }

    var tablePage by remember { mutableStateOf(BigInteger.ZERO) }
    var showSettings by remember { mutableStateOf(false) }
    var showAvatarPicker by remember { mutableStateOf(false) }
    var showOrgPanel by remember { mutableStateOf(false) }
    var showSwitchUser by remember { mutableStateOf(false) }
    var showTerms by remember { mutableStateOf(false) }
    var showCredits by remember { mutableStateOf(false) }

    var showShareMenu by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var exportKey by remember { mutableStateOf<String?>(null) }

    var tool by remember { mutableStateOf("move") }        // move | wire | erase | label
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
    fun autosave() {
        if (app.name.isNotBlank() && store.canCurrentAccountSave() && store.canSaveForCurrentMode()) {
            store.save(app.name, circuit.serialize())
        }
    }

    fun saveNow() {
        if (!perms.canSaveProject || !perms.canEditCircuit) {
            Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
            return
        }
        if (app.name.isBlank()) {
            askName = true
        } else {
            onRequireFileSaveAuth {
                if (store.save(app.name, circuit.serialize())) {
                    store.recordOrgUserActivity(username, "Saved Project", "Saved circuit '${app.name}'.", NotificationType.SYSTEM)
                    Toast.makeText(ctx, s.saved, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
                }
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
        if (!store.canCurrentAccountSave()) {
            Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
            return@rememberLauncherForActivityResult
        }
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

        // tools ("pan" replaced by "wire"; custom IC pin role cycling removed)
        val editorTools = remember(s) {
            listOf("move" to s.toolMove, "wire" to s.toolWire, "erase" to s.toolErase, "label" to s.toolLabel)
        }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            editorTools.forEach { (k, t) ->
                Pill(t, tool == k, pal, modifier = Modifier.testTag("editor_tool_$k")) { tool = k }
            }
            if (tool == "move" && selected != null && perms.canEditCircuit) {
                Pill(s.rotateBtn, false, pal) { rotateSelected() }
            }
            Pill(if (running) s.pauseBtn else s.runBtn, !running, pal) { running = !running }
            Pill(s.tableBtn, false, pal, modifier = Modifier.testTag("editor_truth_table_button")) {
                tablePage = BigInteger.ZERO
                table = buildTruthTable(circuit, page = BigInteger.ZERO, s = s)
            }
            Pill(if (circuit.mode1 == Mode.FULL) s.modeFull else s.modeNormal, circuit.mode1 == Mode.FULL, pal) { toggleMode() }
        }
        Text(
            if (!perms.canEditCircuit) s.hintReadOnly
            else when (tool) {
                "move" -> s.hintMove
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
                                            "wire" -> {
                                                // Wire tool wires pins via drag without mutating factory IC pin directions
                                                selected = nodeAt(w)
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
                                        } else if (tool == "wire") {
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
            if (!perms.canSaveProject || !perms.canEditCircuit) {
                Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
                return@NameDialog
            }
            if (t.isNotBlank()) {
                onRequireFileSaveAuth {
                    if (store.save(t, circuit.serialize())) {
                        app.name = t
                        store.recordOrgUserActivity(username, "Saved Project", "Saved circuit '$t'.", NotificationType.SYSTEM)
                        Toast.makeText(ctx, s.saved, Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
                    }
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
                if (!perms.canSaveProject || !perms.canEditCircuit) {
                    Toast.makeText(ctx, s.permDisabledSave, Toast.LENGTH_SHORT).show()
                    return@ExportProjectDialog
                }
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
