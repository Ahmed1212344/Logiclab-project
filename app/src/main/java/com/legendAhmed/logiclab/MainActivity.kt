package com.legendAhmed.logiclab

import android.net.Uri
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.ui.theme.AppPalette
import com.legendAhmed.logiclab.ui.theme.LogicLabTheme
import com.legendAhmed.logiclab.ui.theme.Pal
import kotlinx.coroutines.delay
import kotlin.math.max

private val EDITOR_TOOLS = listOf("move" to "Move", "pan" to "Pan", "erase" to "Erase", "label" to "Label")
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
    val sysDark = isSystemInDarkTheme()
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
    var showSplash by remember(store) { mutableStateOf(activeUser == null) }
    var showGrid by remember(store) { mutableStateOf(if (storeReady) store.showGrid() else true) }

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
        storeReady = true
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) {
            store.setExternalTreeUri(uri)
            store.setStorageMode(StorageMode.EXTERNAL)
            storageMode = StorageMode.EXTERNAL
            externalFolderName = store.externalFolderLabel()
            Toast.makeText(ctx, "External folder: $externalFolderName", Toast.LENGTH_SHORT).show()
        }
    }

    var lastSysDark by remember { mutableStateOf(sysDark) }
    LaunchedEffect(sysDark) {
        if (sysDark != lastSysDark) {
            lastSysDark = sysDark
            themePref = -1
        }
    }

    fun reloadAccountAppearance() {
        themePref = store.darkPref()
        selectedPalette = AppPalette.fromId(store.paletteId())
        showGrid = store.showGrid()
    }

    val dark = when (themePref) {
        1 -> true
        0 -> false
        else -> sysDark
    }
    val pal = remember(dark, selectedPalette) { Pal(dark, selectedPalette) }
    val app = remember { AppState() }
    val circuit = remember { Circuit() }
    val history = remember { History() }

    val toggleTheme = {
        val nextDark = !dark
        themePref = if (nextDark) 1 else 0
        store.setDark(nextDark)
    }

    val changePalette: (AppPalette) -> Unit = { p ->
        selectedPalette = p
        store.setPaletteId(p.id)
    }

    val changeStorageMode: (StorageMode) -> Unit = { mode ->
        if (mode == StorageMode.EXTERNAL && store.externalTreeUri() == null) {
            Toast.makeText(ctx, "Choose an external folder for projects", Toast.LENGTH_SHORT).show()
            folderPickerLauncher.launch(null)
        } else {
            store.setStorageMode(mode)
            storageMode = mode
        }
    }

    val switchToUserAccount: (String) -> Unit = { targetUsername ->
        if (store.switchUser(targetUsername)) {
            if (app.screen != "home" && app.name.isNotBlank()) {
                store.save(app.name, circuit.serialize())
            }
            history.clear()
            circuit.clearAll()
            seedDemosIfEmpty()
            app.name = ""
            app.screen = "home"
            activeUser = store.currentUser()
            reloadAccountAppearance()
            Toast.makeText(ctx, "Switched to $targetUsername", Toast.LENGTH_SHORT).show()
        }
    }

    LogicLabTheme(dark = dark, palette = selectedPalette) {
        Box(Modifier.fillMaxSize().background(pal.bg)) {
            if (!storeReady) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = pal.primary)
                }
            } else if (activeUser == null && showSplash) {
                SplashScreen(pal = pal, onExplore = { showSplash = false })
            } else if (activeUser == null) {
                LoginScreen(
                    store = store,
                    pal = pal,
                    selectedPalette = selectedPalette,
                    storageMode = storageMode,
                    externalFolderName = externalFolderName,
                    showGrid = showGrid,
                    onTheme = toggleTheme,
                    onToggleGrid = { showGrid = it; store.setShowGrid(it) },
                    onSelectPalette = changePalette,
                    onSelectStorageMode = changeStorageMode,
                    onPickExternalFolder = { folderPickerLauncher.launch(null) },
                    onBackToSplash = { showSplash = true },
                    onAuthenticated = {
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
                    onTheme = toggleTheme,
                    onToggleGrid = { showGrid = it; store.setShowGrid(it) },
                    onSelectPalette = changePalette,
                    onSelectStorageMode = changeStorageMode,
                    onPickExternalFolder = { folderPickerLauncher.launch(null) },
                    onSwitchUser = switchToUserAccount,
                    onSwitchToLogin = {
                        store.logout()
                        activeUser = null
                        showSplash = false
                        reloadAccountAppearance()
                    },
                    onLogout = {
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
                    onTheme = toggleTheme,
                    onToggleGrid = { showGrid = it; store.setShowGrid(it) },
                    onSelectPalette = changePalette,
                    onSelectStorageMode = changeStorageMode,
                    onPickExternalFolder = { folderPickerLauncher.launch(null) },
                    onSwitchUser = switchToUserAccount,
                    onSwitchToLogin = {
                        if (app.name.isNotBlank()) store.save(app.name, circuit.serialize())
                        store.logout()
                        activeUser = null
                        showSplash = false
                        reloadAccountAppearance()
                    },
                    onLogout = {
                        if (app.name.isNotBlank()) store.save(app.name, circuit.serialize())
                        store.logout()
                        activeUser = null
                        reloadAccountAppearance()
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
    val ctx = LocalContext.current
    var mode by remember { mutableStateOf(Mode.NORMAL) }
    val templates = remember(mode) {
        lessons.filter { it.mode == mode }.sortedBy { if (it.key == "HALF" || it.key == "FULLADD" || it.key == "SR") 0 else 1 }
    }

    BackHandler { onBack() }

    Column(Modifier.fillMaxSize().background(pal.bg)) {
        Row(
            Modifier.fillMaxWidth().background(pal.brand).statusBarsPadding().padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoundGlyph("‹") { onBack() }
            Text("New project", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Mode", color = pal.sub, fontSize = 13.sp) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("Normal", mode == Mode.NORMAL, pal) { mode = Mode.NORMAL }
                    Pill(if (canUseFullMode) "Full" else "Full (Locked)", mode == Mode.FULL, pal) {
                        if (canUseFullMode) mode = Mode.FULL
                        else Toast.makeText(ctx, "Permission disabled by Organization: Full mode", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            item {
                Text(
                    if (mode == Mode.NORMAL) "Gates, inputs and outputs. The VCC and GND pins of the ICs are disabled."
                    else "Adds Battery, GND, resistors, diodes and transistors. ICs must be powered through pins 14 and 7.",
                    color = pal.sub, fontSize = 12.sp
                )
            }
            item { Text("Start from scratch", color = pal.sub, fontSize = 13.sp) }
            item {
                val shape = RoundedCornerShape(20.dp)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(pal.card)
                        .border(1.5.dp, pal.primary, shape)
                        .clickable { onPick(null, mode) }
                        .padding(16.dp)
                        .testTag("empty_project_card"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(pal.brand), contentAlignment = Alignment.Center) {
                        Text("+", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Empty project", color = pal.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("A blank canvas. Build anything.", color = pal.sub, fontSize = 13.sp)
                    }
                }
            }
            // Directly below + Empty project -> + Import project
            item {
                val shape = RoundedCornerShape(20.dp)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(pal.card)
                        .border(1.5.dp, pal.secondary, shape)
                        .clickable { onImportClick() }
                        .padding(16.dp)
                        .testTag("import_project_card"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(pal.brand), contentAlignment = Alignment.Center) {
                        if (canImport) {
                            Icon(Icons.Default.UploadFile, contentDescription = "Import project", tint = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Icon(Icons.Default.Lock, contentDescription = "Import locked", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("+ Import project", color = pal.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("Load from 8-char user key (XXXX-XXXX) or local file.", color = pal.sub, fontSize = 13.sp)
                    }
                }
            }
            item { Text("Or start from a template", color = pal.sub, fontSize = 13.sp) }
            items(templates, key = { it.key }) { l ->
                val shape = RoundedCornerShape(20.dp)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(pal.card)
                        .border(1.dp, pal.grid, shape)
                        .clickable { onPick(l.key, mode) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(pal.brand), contentAlignment = Alignment.Center) {
                        Text(l.key.take(4), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(l.name, color = pal.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(l.idea, color = pal.sub, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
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
    val d = LocalDensity.current.density
    val tm = rememberTextMeasurer()

    var permVersion by remember { mutableStateOf(0) }
    val activeUserName = store.currentUser() ?: "User"
    val userAcct = remember(permVersion, activeUserName) { store.currentUserAccount() }
    val username = userAcct?.username ?: activeUserName
    val userRole = userAcct?.role ?: UserRole.USER
    val perms = remember(permVersion, activeUserName) { store.effectivePermissions() }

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
    fun autosave() { if (app.name.isNotBlank()) store.save(app.name, circuit.serialize()) }
    fun saveNow() {
        if (app.name.isBlank()) askName = true
        else {
            autosave()
            store.recordOrgUserActivity(username, "Saved Project", "Saved circuit '${app.name}'.", NotificationType.SYSTEM)
            Toast.makeText(ctx, "Saved", Toast.LENGTH_SHORT).show()
        }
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
        commit()
        circuit.load(text)
        selected = null
        autosave()
        store.recordOrgUserActivity(username, "Imported File", "Imported local circuit file into '${app.name.ifBlank { "editor" }}'.", NotificationType.SYSTEM)
        showImportDialog = false
        Toast.makeText(ctx, "Imported circuit", Toast.LENGTH_SHORT).show()
    }

    val localExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val ok = runCatching {
            ctx.contentResolver.openOutputStream(uri, "wt")?.bufferedWriter()?.use {
                it.write(circuit.serialize())
            }
        }.isSuccess
        if (ok) {
            store.recordOrgUserActivity(username, "Exported File", "Exported '${app.name.ifBlank { "circuit" }}' to device.", NotificationType.SYSTEM)
        }
        Toast.makeText(ctx, if (ok) "Exported circuit file" else "Export failed", Toast.LENGTH_SHORT).show()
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
            Toast.makeText(ctx, "Read-only: Editing disabled by Organization", Toast.LENGTH_SHORT).show()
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
            Toast.makeText(ctx, "Read-only: Editing disabled by Organization", Toast.LENGTH_SHORT).show()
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
            Toast.makeText(ctx, "Read-only: Editing disabled by Organization", Toast.LENGTH_SHORT).show()
            return
        }
        if (circuit.mode1 == Mode.NORMAL) {
            if (!perms.canUseFullMode) {
                Toast.makeText(ctx, "Permission disabled by Organization: Full mode", Toast.LENGTH_SHORT).show()
                return
            }
            commit(); circuit.setMode(Mode.FULL)
        } else if (circuit.hasFullParts()) {
            Toast.makeText(ctx, "Remove Battery, GND and parts first", Toast.LENGTH_SHORT).show()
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

    Column(Modifier.fillMaxSize()) {
        // top bar
        Row(
            Modifier.fillMaxWidth().background(pal.brand).statusBarsPadding().padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoundGlyph("‹") { autosave(); app.screen = "home" }
            Text(
                app.name.ifBlank { "Example" },
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
            )
            RoundGlyph("↶", history.canUndo && perms.canEditCircuit) {
                history.undo(circuit.serialize())?.let { circuit.load(it); selected = null }
            }
            RoundGlyph("↷", history.canRedo && perms.canEditCircuit) {
                history.redo(circuit.serialize())?.let { circuit.load(it); selected = null }
            }
            Text(
                "Save",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { saveNow() }
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .testTag("editor_save_button")
            )
            // Share button directly after Save with scrollable menu (Import / Export)
            Box {
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable { showShareMenu = true }
                        .testTag("editor_share_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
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
                            text = { Text("Import", color = pal.ink, fontWeight = FontWeight.SemiBold) },
                            leadingIcon = {
                                Icon(Icons.Default.UploadFile, contentDescription = null, tint = pal.primary)
                            },
                            onClick = {
                                showShareMenu = false
                                if (!perms.canImport) {
                                    Toast.makeText(ctx, "Permission disabled by Organization: Import", Toast.LENGTH_SHORT).show()
                                } else if (!perms.canEditCircuit) {
                                    Toast.makeText(ctx, "Read-only: Editing disabled by Organization", Toast.LENGTH_SHORT).show()
                                } else {
                                    showImportDialog = true
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Export", color = pal.ink, fontWeight = FontWeight.SemiBold) },
                            leadingIcon = {
                                Icon(Icons.Default.Download, contentDescription = null, tint = pal.secondary)
                            },
                            onClick = {
                                showShareMenu = false
                                if (!perms.canShareExport) {
                                    Toast.makeText(ctx, "Permission disabled by Organization: Export", Toast.LENGTH_SHORT).show()
                                } else {
                                    exportKey = store.exportWithKey(circuit.serialize())
                                }
                            }
                        )
                    }
                }
            }
            RoundGlyph(if (pal.dark) "☀" else "☾") { onTheme() }
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .clickable { showSettings = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        // tools
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EDITOR_TOOLS.forEach { (k, t) ->
                Pill(t, tool == k, pal) { tool = k }
            }
            if (tool == "move" && selected != null && perms.canEditCircuit) {
                Pill("Rotate ↻", false, pal) { rotateSelected() }
            }
            Pill(if (running) "Pause" else "Run", !running, pal) { running = !running }
            Pill("Table", false, pal) { tablePage = 0; table = buildTruthTable(circuit, page = 0) }
            Pill(if (circuit.mode1 == Mode.FULL) "Full" else "Normal", circuit.mode1 == Mode.FULL, pal) { toggleMode() }
        }
        Text(
            if (!perms.canEditCircuit) "Read-only mode (editing disabled by Organization). Tap switches to test simulation."
            else when (tool) {
                "move" -> "Move: drag items, tap switches, or hold an item to Copy / empty space to Paste."
                "pan" -> "Pan: drag from a pin to another pin to draw a wire. Tap an IC pin to set In, Out or NC."
                "erase" -> "Erase: tap an item or a wire to remove it."
                else -> "Label: tap an item to rename it or set its value."
            },
            color = pal.sub, fontSize = 11.sp, modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 6.dp)
        )

        // canvas
        Box(Modifier.weight(1f).fillMaxWidth().onSizeChanged { viewSize = it }) {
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
                    .pointerInput(perms.canEditCircuit) {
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
                                    Toast.makeText(ctx, "Read-only: Editing disabled by Organization", Toast.LENGTH_SHORT).show()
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
                                        Toast.makeText(ctx, "Hold an item first to copy it", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            onTap = { p ->
                                contextMenuAnchor = null
                                val w = toWorld(p)
                                when (tool) {
                                    "erase" -> {
                                        if (!perms.canEditCircuit) {
                                            Toast.makeText(ctx, "Read-only: Editing disabled by Organization", Toast.LENGTH_SHORT).show()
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
                                            Toast.makeText(ctx, "Read-only: Editing disabled by Organization", Toast.LENGTH_SHORT).show()
                                            return@detectTapGestures
                                        }
                                        nodeAt(w)?.let { labelTarget = it }
                                    }
                                    "pan" -> {
                                        if (!perms.canEditCircuit) {
                                            Toast.makeText(ctx, "Read-only: Editing disabled by Organization", Toast.LENGTH_SHORT).show()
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
                val s = zoom * density
                val step = 24f * s
                if (showGrid && step > 9f) {
                    var gx = ((pan.x % step) + step) % step
                    while (gx < size.width) {
                        var gy = ((pan.y % step) + step) % step
                        while (gy < size.height) { drawCircle(pal.grid, 1.6f * density, Offset(gx, gy)); gy += step }
                        gx += step
                    }
                }
                withTransform({ translate(pan.x, pan.y); scale(s, s, Offset.Zero) }) {
                    circuit.wires.forEach { w ->
                        val a = circuit.byId(w.a)
                        val b = circuit.byId(w.b)
                        if (a != null && b != null) {
                            drawWire(Dim.pin(a, w.ap), Dim.dir(a, w.ap), Dim.pin(b, w.bp), Dim.dir(b, w.bp), w.high, pal)
                        }
                    }
                    wireFrom?.let { f -> drawWire(Dim.pin(f.first, f.second), Dim.dir(f.first, f.second), wireEnd, 0 to 0, false, pal, true) }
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
                                text = { Text("Copy ${target.kind.label}", color = pal.ink, fontWeight = FontWeight.Bold) },
                                leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null, tint = pal.primary) },
                                onClick = {
                                    copiedNode = target
                                    contextMenuAnchor = null
                                    Toast.makeText(ctx, "Copied ${target.kind.label}", Toast.LENGTH_SHORT).show()
                                }
                            )
                        } else {
                            val template = copiedNode
                            if (template != null) {
                                DropdownMenuItem(
                                    text = { Text("Paste ${template.kind.label}", color = pal.ink, fontWeight = FontWeight.Bold) },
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

            // zoom controls
            Row(
                Modifier.align(Alignment.BottomStart).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                Pill("−", false, pal) { zoomBy(1f / 1.25f) }
                Pill("+", false, pal) { zoomBy(1.25f) }
                Pill("Fit", false, pal) { fitView() }
                Text("${(zoom * 100).toInt()}%", color = pal.sub, fontSize = 12.sp)
            }

            if (!showPalette) {
                Text(
                    "+", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(pal.brand)
                        .clickable {
                            if (perms.canEditCircuit) showPalette = true
                            else Toast.makeText(ctx, "Read-only: Editing disabled by Organization", Toast.LENGTH_SHORT).show()
                        }
                        .padding(top = 6.dp)
                )
            } else {
                val groupedKinds = remember(circuit.mode1) {
                    val groups = if (circuit.mode1 == Mode.FULL) FULL_PALETTE_GROUPS else NORMAL_PALETTE_GROUPS
                    groups.map { g -> g to Kind.entries.filter { it.group == g } }
                }
                Column(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                        .background(pal.card)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Add element", color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                        Text("Close", color = pal.primary, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { showPalette = false }.padding(6.dp))
                    }
                    groupedKinds.forEach { (g, itemsInGroup) ->
                        Text(g, color = pal.sub, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp, bottom = 6.dp))
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsInGroup.forEach { k ->
                                Pill(if (k.isIC) "${k.label} ${k.chip}" else k.label, false, pal) { addNode(k) }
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
        NameDialog("Project name", "", pal, { askName = false }) { t ->
            askName = false
            if (t.isNotBlank()) {
                app.name = t
                autosave()
                store.recordOrgUserActivity(username, "Saved Project", "Saved circuit '$t'.", NotificationType.SYSTEM)
                Toast.makeText(ctx, "Saved", Toast.LENGTH_SHORT).show()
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
                table = buildTruthTable(circuit, page = newPage, pageSize = 64)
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
                    "No circuit found for key $key."
                } else {
                    commit()
                    circuit.load(data)
                    selected = null
                    autosave()
                    showImportDialog = false
                    Toast.makeText(ctx, "Imported circuit ($key)", Toast.LENGTH_SHORT).show()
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
                Toast.makeText(ctx, "Copied key $k", Toast.LENGTH_SHORT).show()
            },
            onExportToLocal = {
                val safeName = app.name.ifBlank { "circuit" }.replace(Regex("[^A-Za-z0-9._-]"), "_")
                localExportLauncher.launch("$safeName.logiclab")
            },
            onDismiss = { exportKey = null }
        )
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
            onSelectStorageMode = onSelectStorageMode,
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
                Toast.makeText(ctx, "Copied organization key", Toast.LENGTH_SHORT).show()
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
    val pageSize = 64
    val totalPages = max(1, (t.totalRows + pageSize - 1) / pageSize)

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Truth table", color = pal.ink, modifier = Modifier.weight(1f))
                if (t.error == null && totalPages > 1) {
                    Text("Page ${page + 1} / $totalPages", color = pal.sub, fontSize = 12.sp)
                }
            }
        },
        text = {
            if (t.error != null) {
                Text(t.error, color = pal.sub)
            } else {
                Column {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(pal.brand)
                            .padding(vertical = 8.dp)
                    ) {
                        t.heads.forEach { h ->
                            Text(
                                h,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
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
                                        fontFamily = FontFamily.Monospace,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1f)
                                    )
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
                            Pill("‹ Prev", page > 0, pal) {
                                if (page > 0) onPageChange(page - 1)
                            }
                            Text(
                                "Rows ${page * pageSize + 1}–${minOf((page + 1) * pageSize, t.totalRows)} of ${t.totalRows}",
                                color = pal.sub,
                                fontSize = 11.sp
                            )
                            Pill("Next ›", page < totalPages - 1, pal) {
                                if (page < totalPages - 1) onPageChange(page + 1)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("Close", color = pal.primary) } }
    )
}
