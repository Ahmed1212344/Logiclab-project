package com.legendAhmed.logiclab.core.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset

/** NORMAL: gates, inputs, outputs only (VCC / GND pins disabled).
 *  FULL: adds Battery, GND, resistors, diodes, transistors; ICs must be powered. */
enum class Mode { NORMAL, FULL }

/** Role of a signal pin on a gate IC. */
enum class Role(val ch: Char) {
    IN('I'), OUT('O'), NC('N');

    fun next(): Role = when (this) {
        IN -> OUT
        OUT -> NC
        NC -> IN
    }
}

enum class Kind(val label: String, val group: String, val chip: String = "") {
    // Gates: real 14-pin ICs
    AND("AND", "Gates", "7408"),
    OR("OR", "Gates", "7432"),
    NAND("NAND", "Gates", "7400"),
    NOR("NOR", "Gates", "7402"),
    XOR("XOR", "Gates", "7486"),
    XNOR("XNOR", "Gates", "74266"),
    NOT("NOT", "Gates", "7404"),
    BUF("BUF", "Gates", "7407"),

    // Inputs
    SWITCH("Switch", "Inputs"),
    BUTTON("Button", "Inputs"),
    CLOCK("Clock", "Inputs"),

    // Outputs
    LAMP("Lamp", "Outputs"),
    HEX("Hex", "Outputs"),

    // Dedicated sequential & memory blocks
    D_FF("D-FF", "Blocks"),
    T_FF("T-FF", "Blocks"),
    JK_FF("JK-FF", "Blocks"),
    BC("BC", "Blocks"),
    DEC24("DEC 2×4", "Blocks"),
    ROM24("ROM 2×4", "Blocks"),

    // Full mode only
    BATTERY("Battery", "Power"),
    GND("GND", "Power"),
    RESISTOR("Resistor", "Parts"),
    DIODE("Diode", "Parts"),
    NPN("NPN", "Parts"),
    PNP("PNP", "Parts"),
    SPST("Switch 2p", "Parts");

    val isIC: Boolean get() = group == "Gates"
    val isBlock: Boolean get() = group == "Blocks"
    val isFlipFlop: Boolean get() = this == D_FF || this == T_FF || this == JK_FF
    val isStatefulBlock: Boolean get() = isFlipFlop || this == BC
    val isSource: Boolean get() = this == SWITCH || this == BUTTON || this == CLOCK
    val fullOnly: Boolean get() = group == "Power" || group == "Parts"
}

/**
 * Pre-programmed 4-word × 4-bit ROM lookup table (A3..A0):
 * 00 -> 0110, 01 -> 1101, 10 -> 0101, 11 -> 0010.
 */
val ROM24_TABLE = intArrayOf(0b0110, 0b1101, 0b0101, 0b0010)

fun defaultValue(k: Kind): Float = when (k) {
    Kind.BATTERY -> 5f
    Kind.RESISTOR -> 330f
    else -> 0f
}

/** Default pin roles of a gate IC (14 entries; indices 6 and 13 are the power pins). */
fun defaultRoles(k: Kind): List<Role> {
    val sig = if (k == Kind.NOT || k == Kind.BUF) {
        listOf(Role.IN, Role.OUT, Role.IN, Role.OUT, Role.IN, Role.OUT)
    } else {
        listOf(Role.IN, Role.IN, Role.OUT, Role.IN, Role.IN, Role.OUT)
    }
    return sig + Role.NC + sig + Role.NC
}

/** One gate inside an IC: the input pin indices followed by the output pin index. */
class GateUnit(val ins: List<Int>, val out: Int)

/** Scans pins 1..13 in order: every OUT pin closes a gate made of the IN pins before it. */
fun unitsOf(n: Node): List<GateUnit> {
    val res = ArrayList<GateUnit>()
    var cur = ArrayList<Int>()
    for (i in 0 until 14) {
        if (i == 6 || i == 13) continue
        when (n.roles[i]) {
            Role.IN -> cur.add(i)
            Role.OUT -> {
                res.add(GateUnit(cur, i))
                cur = ArrayList()
            }
            Role.NC -> {}
        }
    }
    return res
}

fun gateFn(k: Kind, ins: List<Boolean>): Boolean {
    if (ins.isEmpty()) return false
    return when (k) {
        Kind.AND -> ins.all { it }
        Kind.OR -> ins.any { it }
        Kind.NAND -> !ins.all { it }
        Kind.NOR -> !ins.any { it }
        Kind.XOR -> ins.count { it } % 2 == 1
        Kind.XNOR -> ins.count { it } % 2 == 0
        Kind.NOT -> !ins.any { it }
        Kind.BUF -> ins.any { it }
        else -> false
    }
}

inline fun evalGate(k: Kind, ins: List<Int>, crossinline isHigh: (Int) -> Boolean): Boolean {
    if (ins.isEmpty()) return false
    return when (k) {
        Kind.AND -> ins.all { isHigh(it) }
        Kind.OR -> ins.any { isHigh(it) }
        Kind.NAND -> !ins.all { isHigh(it) }
        Kind.NOR -> !ins.any { isHigh(it) }
        Kind.XOR -> (ins.count { isHigh(it) } and 1) == 1
        Kind.XNOR -> (ins.count { isHigh(it) } and 1) == 0
        Kind.NOT -> !ins.any { isHigh(it) }
        Kind.BUF -> ins.any { isHigh(it) }
        else -> false
    }
}

class Node(val id: Int, val kind: Kind, x: Float, y: Float, label: String = "") {
    var x by mutableStateOf(x)
    var y by mutableStateOf(y)
    var rot by mutableStateOf(0)                           // 0=0°, 1=90°, 2=180°, 3=270°
    var label by mutableStateOf(label)
    var on by mutableStateOf(false)                       // Switch / Button / Clock / 2-pin switch
    var value by mutableStateOf(defaultValue(kind))       // ohms (resistor) or volts (battery)
    val roles = mutableStateListOf<Role>().also { if (kind.isIC) it.addAll(defaultRoles(kind)) }

    // Results written by the simulator (the canvas redraws when Circuit.tick changes)
    var hi = BooleanArray(Dim.pinCount(kind))
    val memo = BooleanArray(14)      // remembered IC outputs (this is what makes latches work)
    var memState by mutableStateOf(0) // stored bit for D_FF / T_FF / JK_FF / BC blocks
    var prevClk = false              // previous clock level for rising-edge detection
    var clkBootstrapped = false      // true after initial power-on clock level is sampled
    var j1 = false                   // diode / LED / base-emitter junction conducting
    var lit = false
    var burnt = false
    var hexVal = 0
}

class Wire(val a: Int, val ap: Int, val b: Int, val bp: Int) {
    var high = false
    var conflict = false
}

data class CopiedNodeTemplate(
    val kind: Kind,
    val dx: Float,
    val dy: Float,
    val rot: Int,
    val label: String,
    val on: Boolean,
    val value: Float,
    val roles: List<Role>,
    val memState: Int = 0
)

data class CopiedWireTemplate(
    val aIndex: Int,
    val ap: Int,
    val bIndex: Int,
    val bp: Int
)

data class CopiedGroup(
    val nodes: List<CopiedNodeTemplate>,
    val wires: List<CopiedWireTemplate>
)

/* ============================================================
 *  Geometry (world units = dp at zoom 1)
 * ============================================================ */
object Dim {
    fun w(k: Kind): Float = when {
        k.isIC -> 100f
        k == Kind.D_FF || k == Kind.T_FF || k == Kind.JK_FF -> 64f
        k == Kind.BC || k == Kind.DEC24 -> 68f
        k == Kind.ROM24 -> 84f
        k == Kind.HEX -> 64f
        k == Kind.BATTERY -> 64f
        k == Kind.GND -> 40f
        k == Kind.RESISTOR -> 76f
        k == Kind.DIODE || k == Kind.SPST -> 72f
        k == Kind.NPN || k == Kind.PNP -> 60f
        else -> 52f
    }

    fun h(k: Kind): Float = when {
        k.isIC -> 132f
        k == Kind.D_FF || k == Kind.T_FF -> 80f
        k == Kind.JK_FF -> 88f
        k == Kind.BC -> 68f
        k == Kind.DEC24 -> 96f
        k == Kind.ROM24 -> 104f
        k == Kind.HEX -> 84f
        k == Kind.BATTERY -> 44f
        k == Kind.GND -> 40f
        k == Kind.RESISTOR -> 28f
        k == Kind.DIODE || k == Kind.SPST -> 32f
        k == Kind.NPN || k == Kind.PNP -> 68f
        else -> 52f
    }

    fun pinCount(k: Kind): Int = when {
        k.isIC -> 14
        k == Kind.D_FF || k == Kind.T_FF -> 5
        k == Kind.JK_FF -> 6
        k == Kind.BC -> 4
        k == Kind.DEC24 -> 7
        k == Kind.ROM24 -> 8
        k == Kind.HEX -> 4
        k == Kind.LAMP || k == Kind.BATTERY || k == Kind.RESISTOR || k == Kind.DIODE || k == Kind.SPST -> 2
        k == Kind.NPN || k == Kind.PNP -> 3
        else -> 1
    }

    fun isOutputPin(k: Kind, i: Int): Boolean = when (k) {
        Kind.D_FF, Kind.T_FF -> i == 3 || i == 4
        Kind.JK_FF -> i == 4 || i == 5
        Kind.BC -> i == 3
        Kind.DEC24 -> i >= 3
        Kind.ROM24 -> i >= 4
        else -> false
    }

    fun rw(n: Node): Float = if (n.rot % 2 == 1) h(n.kind) else w(n.kind)
    fun rh(n: Node): Float = if (n.rot % 2 == 1) w(n.kind) else h(n.kind)

    /** Base side before rotation: (-1, 0) left, (1, 0) right, (0, -1) top, (0, 1) bottom */
    private fun baseDir(k: Kind, i: Int): Pair<Int, Int> = when {
        k.isIC -> if (i < 7) (-1 to 0) else (1 to 0)
        k == Kind.D_FF || k == Kind.T_FF -> if (i < 3) (-1 to 0) else (1 to 0)
        k == Kind.JK_FF -> if (i < 4) (-1 to 0) else (1 to 0)
        k == Kind.BC -> when (i) {
            0 -> (-1 to 0)
            1 -> (0 to -1)
            2 -> (0 to 1)
            else -> (1 to 0)
        }
        k == Kind.DEC24 -> if (i < 3) (-1 to 0) else (1 to 0)
        k == Kind.ROM24 -> if (i < 4) (-1 to 0) else (1 to 0)
        k.isSource -> (1 to 0)
        k == Kind.LAMP -> if (i == 0) (-1 to 0) else (1 to 0)
        k == Kind.HEX -> (-1 to 0)
        k == Kind.BATTERY -> if (i == 0) (1 to 0) else (-1 to 0)
        k == Kind.GND -> (0 to -1)
        else -> if (i == 0) (-1 to 0) else (1 to 0)
    }

    /** Returns rotated wire tangent direction (dx, dy) in {-1, 0, 1}. */
    fun dir(n: Node, i: Int): Pair<Int, Int> {
        val (dx, dy) = baseDir(n.kind, i)
        return when (n.rot % 4) {
            1 -> (-dy to dx)
            2 -> (-dx to -dy)
            3 -> (dy to -dx)
            else -> (dx to dy)
        }
    }

    /** DIP-14 layout: pins 1..7 down the left side, pins 8..14 up the right side. */
    fun local(k: Kind, i: Int): Offset {
        val w = w(k)
        val h = h(k)
        return when {
            k.isIC -> if (i < 7) Offset(0f, 18f + i * 16f) else Offset(w, 18f + (13 - i) * 16f)
            k == Kind.D_FF || k == Kind.T_FF -> when (i) {
                0 -> Offset(0f, 18f)
                1 -> Offset(0f, 40f)
                2 -> Offset(0f, 62f)
                3 -> Offset(w, 24f)
                else -> Offset(w, 56f)
            }
            k == Kind.JK_FF -> when (i) {
                0 -> Offset(0f, 16f)
                1 -> Offset(0f, 36f)
                2 -> Offset(0f, 56f)
                3 -> Offset(0f, 74f)
                4 -> Offset(w, 26f)
                else -> Offset(w, 62f)
            }
            k == Kind.BC -> when (i) {
                0 -> Offset(0f, h / 2f)
                1 -> Offset(w / 2f, 0f)
                2 -> Offset(w / 2f, h)
                else -> Offset(w, h / 2f)
            }
            k == Kind.DEC24 -> when (i) {
                0 -> Offset(0f, 20f)
                1 -> Offset(0f, 44f)
                2 -> Offset(0f, 72f)
                else -> Offset(w, 18f + (i - 3) * 20f)
            }
            k == Kind.ROM24 -> if (i < 4) {
                Offset(0f, 20f + i * 20f)
            } else {
                Offset(w, 20f + (i - 4) * 20f)
            }
            k.isSource -> Offset(w, h / 2f)
            k == Kind.LAMP -> if (i == 0) Offset(0f, h / 2f) else Offset(w, h / 2f)
            k == Kind.HEX -> Offset(0f, h * (i + 1) / 5f)
            k == Kind.BATTERY -> if (i == 0) Offset(w, h / 2f) else Offset(0f, h / 2f)
            k == Kind.GND -> Offset(w / 2f, 0f)
            k == Kind.NPN || k == Kind.PNP -> when (i) {
                0 -> Offset(0f, h / 2f)
                1 -> Offset(w, 10f)
                else -> Offset(w, h - 10f)
            }
            else -> if (i == 0) Offset(0f, h / 2f) else Offset(w, h / 2f)
        }
    }

    /** World pin position accounting for 90° clockwise rotation around the node's bounding box. */
    fun pin(n: Node, i: Int): Offset {
        val w = w(n.kind)
        val h = h(n.kind)
        val p = local(n.kind, i)
        val rp = when (n.rot % 4) {
            1 -> Offset(h - p.y, p.x)
            2 -> Offset(w - p.x, h - p.y)
            3 -> Offset(p.y, w - p.x)
            else -> p
        }
        return rp + Offset(n.x, n.y)
    }

    fun pinName(k: Kind, i: Int): String = when {
        k.isIC -> (i + 1).toString()
        k == Kind.D_FF -> listOf("D", "CLK", "CLR", "Q", "Q'").getOrElse(i) { "" }
        k == Kind.T_FF -> listOf("T", "CLK", "CLR", "Q", "Q'").getOrElse(i) { "" }
        k == Kind.JK_FF -> listOf("J", "K", "CLK", "CLR", "Q", "Q'").getOrElse(i) { "" }
        k == Kind.BC -> listOf("IN", "SEL", "R/W", "OUT").getOrElse(i) { "" }
        k == Kind.DEC24 -> listOf("A1", "A0", "EN", "W0", "W1", "W2", "W3").getOrElse(i) { "" }
        k == Kind.ROM24 -> listOf("W0", "W1", "W2", "W3", "A3", "A2", "A1", "A0").getOrElse(i) { "" }
        k == Kind.LAMP || k == Kind.BATTERY -> if (i == 0) "+" else "-"
        k == Kind.DIODE -> if (i == 0) "A" else "K"
        k == Kind.NPN || k == Kind.PNP -> when (i) {
            0 -> "B"
            1 -> "C"
            else -> "E"
        }
        else -> ""
    }
}

class History {
    private val undoStack = ArrayDeque<String>()
    private val redoStack = ArrayDeque<String>()
    var canUndo by mutableStateOf(false)
    var canRedo by mutableStateOf(false)

    private fun sync() {
        canUndo = undoStack.isNotEmpty()
        canRedo = redoStack.isNotEmpty()
    }

    fun push(before: String) {
        undoStack.addLast(before)
        if (undoStack.size > 60) undoStack.removeFirst()
        redoStack.clear()
        sync()
    }

    fun undo(current: String): String? {
        if (undoStack.isEmpty()) return null
        redoStack.addLast(current)
        return undoStack.removeLast().also { sync() }
    }

    fun redo(current: String): String? {
        if (redoStack.isEmpty()) return null
        undoStack.addLast(current)
        return redoStack.removeLast().also { sync() }
    }

    fun clear() {
        undoStack.clear()
        redoStack.clear()
        sync()
    }

    fun exportStacks(): Pair<List<String>, List<String>> =
        undoStack.toList() to redoStack.toList()

    fun restoreStacks(undo: List<String>, redo: List<String>) {
        undoStack.clear()
        redoStack.clear()
        undo.takeLast(60).forEach { undoStack.addLast(it) }
        redo.takeLast(60).forEach { redoStack.addLast(it) }
        sync()
    }
}

private fun encodeB64(text: String): String =
    java.util.Base64.getEncoder().encodeToString(text.toByteArray(Charsets.UTF_8))

private fun decodeB64(raw: String): String =
    String(java.util.Base64.getDecoder().decode(raw), Charsets.UTF_8)

fun serializeCopiedGroup(group: CopiedGroup): String = buildString {
    group.nodes.forEach { n ->
        val rolesStr = n.roles.joinToString("") { it.ch.toString() }
        append("CN|")
            .append(n.kind.name).append('|')
            .append(n.dx).append('|')
            .append(n.dy).append('|')
            .append(n.rot).append('|')
            .append(encodeB64(n.label)).append('|')
            .append(if (n.on) 1 else 0).append('|')
            .append(n.value).append('|')
            .append(rolesStr).append('|')
            .append(n.memState)
            .append('\n')
    }
    group.wires.forEach { w ->
        append("CW|")
            .append(w.aIndex).append('|')
            .append(w.ap).append('|')
            .append(w.bIndex).append('|')
            .append(w.bp)
            .append('\n')
    }
}

fun parseCopiedGroup(raw: String?): CopiedGroup? {
    if (raw.isNullOrBlank()) return null
    return runCatching {
        val nodes = ArrayList<CopiedNodeTemplate>()
        val wires = ArrayList<CopiedWireTemplate>()
        raw.lineSequence().forEach { line ->
            if (line.isBlank()) return@forEach
            val p = line.split('|')
            when (p[0]) {
                "CN" -> if (p.size >= 9) {
                    val kind = Kind.valueOf(p[1])
                    val rolesStr = p[8]
                    val roles = if (kind.isIC && rolesStr.length == 14) {
                        rolesStr.map { ch ->
                            when (ch) {
                                'I' -> Role.IN
                                'O' -> Role.OUT
                                else -> Role.NC
                            }
                        }
                    } else emptyList()
                    nodes.add(
                        CopiedNodeTemplate(
                            kind = kind,
                            dx = p[2].toFloat(),
                            dy = p[3].toFloat(),
                            rot = p[4].toInt() and 3,
                            label = decodeB64(p[5]),
                            on = p[6] == "1",
                            value = p[7].toFloat(),
                            roles = roles,
                            memState = p.getOrNull(9)?.toIntOrNull() ?: 0
                        )
                    )
                }
                "CW" -> if (p.size >= 5) {
                    wires.add(
                        CopiedWireTemplate(
                            aIndex = p[1].toInt(),
                            ap = p[2].toInt(),
                            bIndex = p[3].toInt(),
                            bp = p[4].toInt()
                        )
                    )
                }
            }
        }
        if (nodes.isEmpty()) null else CopiedGroup(nodes, wires)
    }.getOrNull()
}

/* ============================================================
 *  Values like 4.7k / 1M
 * ============================================================ */
fun formatValue(v: Float): String {
    fun t(x: Float): String = if (x == x.toInt().toFloat()) x.toInt().toString() else "%.1f".format(x)
    return when {
        v >= 1_000_000f -> t(v / 1_000_000f) + "M"
        v >= 1000f -> t(v / 1000f) + "k"
        else -> t(v)
    }
}

fun parseValue(s: String): Float? {
    val t = s.trim().lowercase().removeSuffix("v").removeSuffix("ohm").removeSuffix("Ω".lowercase())
    val mult = when {
        t.endsWith("m") -> 1_000_000f
        t.endsWith("k") -> 1000f
        else -> 1f
    }
    val num = t.trimEnd('k', 'm').toFloatOrNull() ?: return null
    return num * mult
}
