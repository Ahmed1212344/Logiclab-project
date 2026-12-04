package com.legendAhmed.logiclab
// System Imports
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

// Design Imports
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
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
// RunTime & UI Imports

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
// Project Imports

import com.legendAhmed.logiclab.ui.theme.Brand
import com.legendAhmed.logiclab.ui.theme.LogicLabTheme
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.Violet

// Kotline Imports
import kotlinx.coroutines.delay
import kotlin.math.max

/* ============================ Activity ============================ */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = Store(this)
        setContent { App(store) }
    }
}
/**
 * This Tha Main Function That Make Program Work
 **/

@Composable
fun App(store: Store) {
    val sysDark = isSystemInDarkTheme()
    var themePref by remember { mutableStateOf(store.darkPref()) }
    var activeUser by remember { mutableStateOf(store.currentUser()) }
    var showGrid by remember { mutableStateOf(store.showGrid()) }

    fun seedDemosIfEmpty() {
        if (store.names().isEmpty()) {
            listOf("SR latch" to "SR", "Full adder" to "FULLADD", "Half adder" to "HALF").forEach { (n, k) ->
                val c = Circuit()
                buildDemo(c, k)
                store.save(n, c.serialize())
            }
        }
    }


    // If the user toggles Dark Mode from the phone's system settings while the app is open,
    // reset the manual override so the app immediately follows the phone's new theme.
    LaunchedEffect(sysDark) {
        if (themePref != -1) {
            themePref = -1
        }
    }

    val dark = when (themePref) {
        1 -> true
        0 -> false
        else -> sysDark
    }
    val pal = remember(dark) { Pal(dark) }
    val app = remember { AppState() }
    val circuit = remember { Circuit() }
    val history = remember { History() }

    remember { // first launch: seed the project list with the demos
        if (store.names().isEmpty()) {
            listOf("SR latch" to "SR", "Full adder" to "FULLADD", "Half adder" to "HALF").forEach { (n, k) ->
                val c = Circuit()
                buildDemo(c, k)
                store.save(n, c.serialize())
            }
        }
        true
    }

    val toggleTheme = {
        val nextDark = !dark
        themePref = if (nextDark) 1 else 0
        store.setDark(nextDark)
    }

    LogicLabTheme(dark = dark) {
        Box(Modifier.fillMaxSize().background(pal.bg)) {
            if (activeUser == null) {
                LoginScreen(store = store, pal = pal, showGrid = showGrid, onTheme = toggleTheme, onToggleGrid = { showGrid = it; store.setShowGrid(it) },
                    onAuthenticated = {
                        seedDemosIfEmpty()
                        app.screen = "home"
                        activeUser = store.currentUser()
                    }
                )
            } else if (app.screen == "home") {
                HomeScreen(
                    app = app,
                    circuit = circuit,
                    history = history,
                    store = store,
                    pal = pal,
                    showGrid = showGrid,
                    onTheme = toggleTheme,
                    onToggleGrid = { showGrid = it; store.setShowGrid(it) },
                    onLogout = { activeUser = null }
                )
            } else {
                EditorScreen(
                    app = app,
                    circuit = circuit,
                    history = history,
                    store = store,
                    pal = pal,
                    showGrid = showGrid,
                    onTheme = toggleTheme,
                    onToggleGrid = { showGrid = it; store.setShowGrid(it) },
                    onLogout = {
                        if (app.name.isNotBlank()) store.save(app.name, circuit.serialize())
                        store.logout()
                        activeUser = null
                    }
                )
            }
        }
    }
}

/** Full-screen chooser: pick Normal or Full, then an empty canvas or a ready-made template. */
@Composable
fun NewProjectScreen(pal: Pal, onBack: () -> Unit, onPick: (String?, Mode) -> Unit) {
    var mode by remember { mutableStateOf(Mode.NORMAL) }
    val templates = remember(mode) {
        lessons.filter { it.mode == mode }.sortedBy { if (it.key in listOf("HALF", "FULLADD", "SR")) 0 else 1 }
    }
    Column(Modifier.fillMaxSize().background(pal.bg)) {
        Row(
            Modifier.fillMaxWidth().background(Brand).statusBarsPadding().padding(horizontal = 6.dp, vertical = 6.dp),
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
                    Pill("Full", mode == Mode.FULL, pal) { mode = Mode.FULL }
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
                    Modifier.fillMaxWidth().clip(shape).background(pal.card).border(1.5.dp, Violet, shape)
                        .clickable { onPick(null, mode) }.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(Brand), contentAlignment = Alignment.Center) {
                        Text("+", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Empty project", color = pal.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("A blank canvas. Build anything.", color = pal.sub, fontSize = 13.sp)
                    }
                }
            }
            item { Text("Or start from a template", color = pal.sub, fontSize = 13.sp) }
            items(templates) { l ->
                val shape = RoundedCornerShape(20.dp)
                Row(
                    Modifier.fillMaxWidth().clip(shape).background(pal.card).border(1.dp, pal.grid, shape)
                        .clickable { onPick(l.key, mode) }.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(Brand), contentAlignment = Alignment.Center) {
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
/**
 * Editor-screen That Allow to Build Your Ideas
 **/
@Composable
fun EditorScreen(app: AppState, circuit: Circuit, history: History, store: Store, pal: Pal, onTheme: () -> Unit,showGrid: Boolean,onToggleGrid: (Boolean) -> Unit,onLogout: () -> Unit) {
    val ctx = LocalContext.current
    val d = LocalDensity.current.density
    val tm = rememberTextMeasurer()
    var tablePage by remember { mutableStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }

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

    fun toWorld(p: Offset): Offset = (p - pan) / (zoom * d)
    fun commit() = history.push(circuit.serialize())
    fun autosave() { if (app.name.isNotBlank()) store.save(app.name, circuit.serialize()) }
    fun saveNow() {
        if (app.name.isBlank()) askName = true
        else { autosave(); Toast.makeText(ctx, "Saved", Toast.LENGTH_SHORT).show() }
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
        val n = selected ?: return
        commit()
        val oldW = Dim.rw(n)
        val oldH = Dim.rh(n)
        n.rot = (n.rot + 1) % 4
        // Keep the center of the element in the same spot after rotating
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
        commit()
        val c = toWorld(Offset(viewSize.width / 2f, viewSize.height / 2f))
        val j = (circuit.nodes.size % 5) * 14f
        selected = circuit.add(k, c.x - Dim.w(k) / 2f + j, c.y - Dim.h(k) / 2f + j)
        circuit.settle()
        showPalette = false
        tool = "move"
    }

    fun toggleMode() {
        if (circuit.mode1 == Mode.NORMAL) {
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

    LaunchedEffect(running) { // Clock elements toggle while the simulation runs
        if (running) while (true) {
            delay(800)
            val clocks = circuit.nodes.filter { it.kind == Kind.CLOCK }
            if (clocks.isNotEmpty()) { clocks.forEach { it.on = !it.on }; circuit.settle() }
        }
    }

    BackHandler { autosave(); app.screen = "home" }

    Column(Modifier.fillMaxSize()) {
        // top bar
        Row(
            Modifier.fillMaxWidth().background(Brand).statusBarsPadding().padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoundGlyph("‹") { autosave(); app.screen = "home" }
            Text(
                app.name.ifBlank { "Example" }, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                maxLines = 1, modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
            )
            RoundGlyph("↶", history.canUndo) {
                history.undo(circuit.serialize())?.let { circuit.load(it); selected = null }
            }
            RoundGlyph("↷", history.canRedo) {
                history.redo(circuit.serialize())?.let { circuit.load(it); selected = null }
            }
            Text(
                "Save", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable { saveNow() }.padding(horizontal = 10.dp, vertical = 8.dp)
            )
            RoundGlyph(if (pal.dark) "☀" else "☾") { onTheme() }
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { showSettings = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // tools
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("move" to "Move", "pan" to "Pan", "erase" to "Erase", "label" to "Label").forEach { (k, t) ->
                Pill(t, tool == k, pal) { tool = k }
            }
            if (tool == "move" && selected != null) {
                Pill("Rotate ↻", false, pal) { rotateSelected() }
            }
            Pill(if (running) "Pause" else "Run", !running, pal) { running = !running }
            Pill("Table", false, pal) { tablePage = 0 ; table = buildTruthTable(circuit, page = 0) }
            Pill(if (circuit.mode1 == Mode.FULL) "Full" else "Normal", circuit.mode1 == Mode.FULL, pal) { toggleMode() }
        }
        Text(
            when (tool) {
                "move" -> "Move: drag items. Tap a switch to flip it."
                "pan" -> "Pan: drag from a pin to another pin to draw a wire. Tap an IC pin to set In, Out or NC."
                "erase" -> "Erase: tap an item or a wire to remove it."
                else -> "Label: tap an item to rename it or set its value."
            },
            color = pal.sub, fontSize = 11.sp, modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 6.dp)
        )

        // canvas
        Box(Modifier.weight(1f).fillMaxWidth().onSizeChanged { viewSize = it }) {
            Canvas(
                Modifier.fillMaxSize()
                    .clipToBounds() // keeps the circuit from drawing over the top bar
                    .pointerInput(Unit) { // two fingers: pinch to zoom and drag to pan the view
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            do {
                                val ev = awaitPointerEvent()
                                val pressedCount = ev.changes.count { it.pressed }
                                if ( pressedCount >= 2) {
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
                                    }
                                    else if (pressedCount == 0) {
                                        pinching = false
                                    }
                                }
                            } while (ev.changes.any { it.pressed })
                            pinching = false
                        }
                    }
                    .pointerInput(Unit) {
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
                            onTap = { p ->
                                val w = toWorld(p)
                                when (tool) {
                                    "erase" -> {
                                        val n = nodeAt(w)
                                        if (n != null) {
                                            commit(); circuit.remove(n); circuit.settle()
                                            if (selected == n) selected = null
                                        } else {
                                            val wr = wireAt(w)
                                            if (wr != null) { commit(); circuit.wires.remove(wr); circuit.settle() }
                                        }
                                    }
                                    "label" -> { nodeAt(w)?.let { labelTarget = it } }
                                    "pan" -> {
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
                    .pointerInput(Unit) { // Single-finger drag: move node, draw wire, OR pan the canvas
                        detectDragGestures(
                            onDragStart = { p ->
                                if (pinching) return@detectDragGestures
                                val w = toWorld(p)
                                dragNode = null
                                wireFrom = null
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
                                    // Drawing a wire from a pin
                                    wireFrom != null -> {
                                        wireEnd = toWorld(change.position)
                                    }
                                    // Dragging an element in "move" mode
                                    dragNode != null -> {
                                        dragNode?.let {
                                            it.x += amount.x / (zoom * d)
                                            it.y += amount.y / (zoom * d)
                                        }
                                    }
                                    // Dragging on empty space (or in "pan" mode when not touching a pin) -> move screen
                                    else -> {
                                        pan += amount
                                    }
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
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).size(58.dp).clip(CircleShape)
                        .background(Brand).clickable { showPalette = true }.padding(top = 6.dp)
                )
            } else {
                val groups = if (circuit.mode1 == Mode.FULL) listOf("Gates", "Inputs", "Outputs", "Power", "Parts")
                else listOf("Gates", "Inputs", "Outputs")
                Column(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth().heightIn(max = 380.dp)
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)).background(pal.card)
                        .verticalScroll(rememberScrollState()).padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Add element", color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                        Text("Close", color = Violet, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { showPalette = false }.padding(6.dp))
                    }
                    groups.forEach { g ->
                        Text(g, color = pal.sub, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp, bottom = 6.dp))
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Kind.values().filter { it.group == g }.forEach { k ->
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
            if (t.isNotBlank()) { app.name = t; autosave(); Toast.makeText(ctx, "Saved", Toast.LENGTH_SHORT).show() }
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
    if (showSettings) {
        SettingsDialog(
            username = store.currentUser() ?: "User",
            dark = pal.dark,
            showGrid = showGrid,
            pal = pal,
            onToggleDark = { onTheme() },
            onToggleGrid = onToggleGrid,
            onLogout = {
                showSettings = false
                autosave()
                onLogout()
            },
            onClose = { showSettings = false }
        )
    }
}
/**
 * Generate Truth Table For Gates
 **/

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
                            .background(Brand)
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
                        items(t.rows) { r ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                r.forEachIndexed { i, v ->
                                    Text(
                                        v,
                                        color = if (i < t.nIn) pal.ink else Violet,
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
        confirmButton = { TextButton(onClick = onClose) { Text("Close", color = Violet) } }
    )
}
