package com.legendAhmed.logiclab

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.max
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject



/* ============================================================
 *  Types
 * ============================================================ */

enum class UserRole { USER, ORGANIZATION }

enum class StorageMode { APP, EXTERNAL }

@Immutable
data class UserPermissions(
    val canCreateProject: Boolean = true,
    val canDeleteProject: Boolean = true,
    val canEditCircuit: Boolean = true,
    val canUseFullMode: Boolean = true,
    val canShareExport: Boolean = true,
    val canImport: Boolean = true
)

@Immutable
data class OrganizationProfile(
    val id: String,
    val name: String,
    val department: String,
    val contact: String,
    val licenseKey: String,
    val ownerUsername: String
)

enum class NotificationType { UPDATE, ANNOUNCEMENT, INVITE, TEAM, SYSTEM }

@Immutable
data class AppNotification(
    val id: String,
    val recipientUsername: String,
    val title: String,
    val body: String,
    val type: NotificationType,
    val timestamp: Long,
    val read: Boolean = false
)

@Immutable
data class TeamRoleDef(
    val name: String,
    val colorHex: Long
)

fun defaultTeamRoles(): List<TeamRoleDef> = listOf(
    TeamRoleDef("Standard", 0xFF64748BL),
    TeamRoleDef("Admin", 0xFF7C3AEDL)
)

@Immutable
data class Team(
    val id: String,
    val name: String,
    val description: String,
    val leaderUsername: String,
    val inviteKey: String,
    val members: List<String>,
    val customRoles: List<TeamRoleDef> = defaultTeamRoles(),
    val memberRoles: Map<String, String> = emptyMap(),
    val bannedUsers: List<String> = emptyList()
) {
    fun roleNameFor(username: String): String {
        if (username.equals(leaderUsername, ignoreCase = true)) return "Leader"
        return memberRoles.entries.firstOrNull { it.key.equals(username, ignoreCase = true) }?.value
            ?: "Standard"
    }

    fun roleColorFor(roleName: String): Long {
        if (roleName.equals("Leader", ignoreCase = true)) return 0xFFF59E0BL
        return customRoles.firstOrNull { it.name.equals(roleName, ignoreCase = true) }?.colorHex
            ?: if (roleName.equals("Admin", ignoreCase = true)) 0xFF7C3AEDL else 0xFF64748BL
    }
}

enum class ChatMediaType { TEXT, IMAGE, VOICE }

enum class SecurityRecommendation { FILE_ACCESS, NOTIFICATIONS, CAMERA, MICROPHONE }

@Immutable
data class TeamMessage(
    val id: String,
    val senderUsername: String,
    val text: String,
    val timestamp: Long,
    val mediaType: ChatMediaType = ChatMediaType.TEXT,
    val mediaPath: String? = null,
    val durationSec: Int = 0
)

@Immutable
data class TeamPublicProject(
    val ownerUsername: String,
    val projectName: String,
    val data: String
)

@Immutable
data class OrgActivityLog(
    val id: String,
    val orgId: String,
    val actorUsername: String,
    val title: String,
    val detail: String,
    val type: NotificationType,
    val timestamp: Long
)

@Immutable
data class UserAccount(
    val username: String,
    val email: String = "",
    val password: String,
    val role: UserRole = UserRole.USER,
    val plan: String = "Basic",
    val age: Int = 18,
    val organizationId: String? = null,
    val customRoleTitle: String = "",
    val avatarIcon: String = "",
    val avatarPhotoPath: String? = null,
    val permissions: UserPermissions = UserPermissions()
)

sealed class LoginResult {
    data object Success : LoginResult()
    data class Error(val message: String) : LoginResult()
}

/** NORMAL: gates, inputs, outputs only (VCC / GND pins disabled).
 *  FULL: adds Battery, GND, resistors, diodes, transistors; ICs must be powered. */
enum class Mode { NORMAL, FULL }

/** Role of a signal pin on a gate IC. Tap a pin in the Pan tool to cycle it. */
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

    // Full mode only
    BATTERY("Battery", "Power"),
    GND("GND", "Power"),
    RESISTOR("Resistor", "Parts"),
    DIODE("Diode", "Parts"),
    NPN("NPN", "Parts"),
    PNP("PNP", "Parts"),
    SPST("Switch 2p", "Parts");

    val isIC: Boolean get() = group == "Gates"
    val isSource: Boolean get() = this == SWITCH || this == BUTTON || this == CLOCK
    val fullOnly: Boolean get() = group == "Power" || group == "Parts"
}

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
            Role.OUT -> { res.add(GateUnit(cur, i)); cur = ArrayList() }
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

private inline fun evalGate(k: Kind, ins: List<Int>, crossinline isHigh: (Int) -> Boolean): Boolean {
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
    var j1 = false                   // diode / LED / base-emitter junction conducting
    var lit = false
    var burnt = false
    var hexVal = 0
}

class Wire(val a: Int, val ap: Int, val b: Int, val bp: Int) {
    var high = false
    var conflict = false
}

/* ============================================================
 *  Geometry (world units = dp at zoom 1)
 * ============================================================ */
object Dim {
    fun w(k: Kind): Float = when {
        k.isIC -> 100f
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
        k == Kind.HEX -> 4
        k == Kind.LAMP || k == Kind.BATTERY || k == Kind.RESISTOR || k == Kind.DIODE || k == Kind.SPST -> 2
        k == Kind.NPN || k == Kind.PNP -> 3
        else -> 1
    }
    fun rw(n: Node): Float = if (n.rot % 2 == 1) h(n.kind) else w(n.kind)
    fun rh(n: Node): Float = if (n.rot % 2 == 1) w(n.kind) else h(n.kind)

    /** Base side before rotation: (-1, 0) left, (1, 0) right, (0, -1) top */
    /** -1 pin on the left, +1 on the right, 0 on top (GND). Used for the wire curve direction. */
    private fun baseDir(k: Kind, i: Int): Pair<Int, Int> = when {
        k.isIC -> if (i < 7) (-1 to 0) else (1 to 0)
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

/* ============================================================
 *  Circuit + simulation
 * ============================================================ */
private const val NONE = -2

private class Nets {
    private val parent = HashMap<Int, Int>()
    fun find(x: Int): Int {
        var r = x
        while (true) {
            val p = parent[r]
            if (p == null || p == r) break
            r = p
        }
        var cur = x
        while (cur != r) {
            val p = parent[cur] ?: break
            parent[cur] = r
            cur = p
        }
        return r
    }

    fun union(a: Int, b: Int) {
        val ra = find(a)
        val rb = find(b)
        if (ra != rb) parent[ra] = rb
    }
}

private fun solve(a: Array<DoubleArray>, b: DoubleArray): DoubleArray? {
    val n = b.size
    for (i in 0 until n) {
        var p = i
        for (r in i + 1 until n) if (abs(a[r][i]) > abs(a[p][i])) p = r
        if (abs(a[p][i]) < 1e-18) return null
        if (p != i) {
            val t = a[i]; a[i] = a[p]; a[p] = t
            val tb = b[i]; b[i] = b[p]; b[p] = tb
        }
        for (r in i + 1 until n) {
            val f = a[r][i] / a[i][i]
            if (f != 0.0) {
                for (c in i until n) a[r][c] -= f * a[i][c]
                b[r] -= f * b[i]
            }
        }
    }
    val x = DoubleArray(n)
    for (i in n - 1 downTo 0) {
        var s = b[i]
        for (c in i + 1 until n) s -= a[i][c] * x[c]
        x[i] = s / a[i][i]
    }
    return x
}

class Circuit {
    val nodes = mutableStateListOf<Node>()
    val wires = mutableStateListOf<Wire>()
    private val nodeMap = HashMap<Int, Node>()
    var mode1 by mutableStateOf(Mode.NORMAL)
    var tick by mutableStateOf(0)
    private var nextId = 1

    private fun key(id: Int, pin: Int) = id * 32 + pin

    fun add(kind: Kind, x: Float, y: Float, label: String = ""): Node =
        Node(nextId++, kind, x, y, label).also {
            nodes.add(it)
            nodeMap[it.id] = it
        }

    fun pasteFrom(template: Node, centerWorld: Offset): Node {
        val w = Dim.rw(template)
        val h = Dim.rh(template)
        val n = Node(
            id = nextId++,
            kind = template.kind,
            x = centerWorld.x - w / 2f,
            y = centerWorld.y - h / 2f,
            label = template.label
        )
        n.rot = template.rot
        n.on = template.on
        n.value = template.value
        if (template.kind.isIC && template.roles.size == 14) {
            for (i in 0 until 14) n.roles[i] = template.roles[i]
        }
        nodes.add(n)
        nodeMap[n.id] = n
        settle()
        return n
    }

    fun byId(id: Int): Node? = nodeMap[id]

    fun remove(n: Node) {
        wires.removeAll { it.a == n.id || it.b == n.id }
        nodes.remove(n)
        nodeMap.remove(n.id)
    }

    fun clearAll() {
        wires.clear()
        nodes.clear()
        nodeMap.clear()
        nextId = 1
    }

    fun hasFullParts(): Boolean = nodes.any { it.kind.fullOnly }

    /** NORMAL disables VCC/GND pins forever, FULL enables them. */
    fun pinEnabled(n: Node, i: Int): Boolean = when {
        n.kind.fullOnly -> mode1 == Mode.FULL
        n.kind.isIC -> (i != 6 && i != 13) || mode1 == Mode.FULL
        n.kind == Kind.LAMP -> i == 0 || mode1 == Mode.FULL
        else -> true
    }

    fun setMode(m: Mode) {
        mode1 = m
        wires.removeAll { w ->
            val a = byId(w.a)
            val b = byId(w.b)
            a == null || b == null || !pinEnabled(a, w.ap) || !pinEnabled(b, w.bp)
        }
        settle()
    }

    fun connect(a: Node, ap: Int, b: Node, bp: Int): Boolean {
        if (a.id == b.id && ap == bp) return false
        if (!pinEnabled(a, ap) || !pinEnabled(b, bp)) return false
        val dup = wires.any {
            (it.a == a.id && it.ap == ap && it.b == b.id && it.bp == bp) ||
                    (it.a == b.id && it.ap == bp && it.b == a.id && it.bp == ap)
        }
        if (dup) return false
        wires.add(Wire(a.id, ap, b.id, bp))
        return true
    }

    fun settle() {
        if (mode1 == Mode.NORMAL) settleDigital() else settleAnalog()
        tick++
    }

    /* ---------------- NORMAL: logic levels only ---------------- */
    private fun settleDigital() {
        val nets = Nets()
        for (w in wires) nets.union(key(w.a, w.ap), key(w.b, w.bp))
        val ics = nodes.filter { it.kind.isIC }
        val units = ics.associateWith { unitsOf(it) }

        val high = HashSet<Int>()
        fun rebuildHighSet() {
            high.clear()
            for (n in nodes) {
                if (n.kind.isSource && n.on) high.add(nets.find(key(n.id, 0)))
                if (n.kind.isIC) {
                    val us = units[n]!!
                    for (u in us) if (n.memo[u.out]) high.add(nets.find(key(n.id, u.out)))
                }
            }
        }
        rebuildHighSet()

        // Gates are updated one after another, so feedback circuits (latches) settle and hold state.
        for (iter in 0 until 100) {
            var changed = false
            for (n in ics) {
                val us = units[n]!!
                for (u in us) {
                    val v = evalGate(n.kind, u.ins) { high.contains(nets.find(key(n.id, it))) }
                    if (v != n.memo[u.out]) {
                        n.memo[u.out] = v
                        changed = true
                        rebuildHighSet()
                    }
                }
            }
            if (!changed) break
        }

        for (n in nodes) {
            for (i in n.hi.indices) n.hi[i] = high.contains(nets.find(key(n.id, i)))
            n.lit = n.kind == Kind.LAMP && n.hi[0]
            n.burnt = false
            if (n.kind == Kind.HEX) n.hexVal = hexOf(n)
        }
        val drivenHigh = HashSet<Int>()
        val drivenLow = HashSet<Int>()
        for (n in nodes) {
            if (n.kind.isSource) {
                val r = nets.find(key(n.id, 0))
                if (n.on) drivenHigh.add(r) else drivenLow.add(r)
            } else if (n.kind.isIC) {
                val us = units[n]!!
                for (u in us) {
                    val r = nets.find(key(n.id, u.out))
                    if (n.memo[u.out]) drivenHigh.add(r) else drivenLow.add(r)
                }
            }
        }
        for (w in wires) {
            val r = nets.find(key(w.a, w.ap))
            w.high = high.contains(r)
            w.conflict = drivenHigh.contains(r) && drivenLow.contains(r)
        }
    }

    private fun hexOf(n: Node): Int =
        (if (n.hi[0]) 1 else 0) or (if (n.hi[1]) 2 else 0) or (if (n.hi[2]) 4 else 0) or (if (n.hi[3]) 8 else 0)

    /* ---------------- FULL: nodal analysis of the real circuit ---------------- */
    private fun settleAnalog() {
        val nets = Nets()
        val wired = HashSet<Int>()
        for (w in wires) {
            nets.union(key(w.a, w.ap), key(w.b, w.bp))
            wired.add(key(w.a, w.ap))
            wired.add(key(w.b, w.bp))
        }
        // reference (0 V) net: a wired GND, otherwise the minus of a battery
        var refRoot = -1
        val gndNode = nodes.firstOrNull { it.kind == Kind.GND && wired.contains(key(it.id, 0)) }
        if (gndNode != null) {
            refRoot = nets.find(key(gndNode.id, 0))
        } else {
            val bat = nodes.firstOrNull { it.kind == Kind.BATTERY && wired.contains(key(it.id, 1)) }
            if (bat != null) refRoot = nets.find(key(bat.id, 1))
        }
        val idx = HashMap<Int, Int>()
        for (k in wired) {
            val r = nets.find(k)
            if (r != refRoot && !idx.containsKey(r)) idx[r] = idx.size
        }
        val size = idx.size
        val pnet = HashMap<Int, IntArray>(nodes.size)
        val icUnits = HashMap<Int, List<GateUnit>>()
        for (nd in nodes) {
            pnet[nd.id] = IntArray(Dim.pinCount(nd.kind)) { i ->
                val k = key(nd.id, i)
                if (!wired.contains(k)) NONE else {
                    val r = nets.find(k)
                    if (r == refRoot) -1 else idx[r]!!
                }
            }
            if (nd.kind.isIC) icUnits[nd.id] = unitsOf(nd)
        }

        var x = DoubleArray(size)
        fun volt(i: Int): Double = if (i < 0) 0.0 else x[i]
        val powered = HashMap<Int, Boolean>()
        val a = Array(size) { DoubleArray(size) }
        val b = DoubleArray(size)

        fun upd(nd: Node, p: Int, q: Int, vf: Double): Boolean {
            val on = p != NONE && q != NONE && volt(p) - volt(q) > vf
            val ch = on != nd.j1
            nd.j1 = on
            return ch
        }

        for (iter in 0 until 150) {
            for (i in 0 until size) {
                a[i].fill(0.0)
                a[i][i] = 1e-9
            }
            b.fill(0.0)

            fun g(p: Int, q: Int, gg: Double) {
                if (p == NONE || q == NONE) return
                if (p >= 0) a[p][p] += gg
                if (q >= 0) a[q][q] += gg
                if (p >= 0 && q >= 0) { a[p][q] -= gg; a[q][p] -= gg }
            }

            fun cur(p: Int, q: Int, amps: Double) {
                if (p == NONE || q == NONE) return
                if (p >= 0) b[p] += amps
                if (q >= 0) b[q] -= amps
            }

            fun diode(p: Int, q: Int, on: Boolean, vf: Double, gg: Double) {
                if (on) { g(p, q, gg); cur(p, q, gg * vf) } else g(p, q, 1e-9)
            }

            for (nd in nodes) {
                val p = pnet[nd.id]!!
                when (nd.kind) {
                    Kind.BATTERY -> { g(p[0], p[1], 20.0); cur(p[0], p[1], 20.0 * nd.value) }
                    Kind.RESISTOR -> g(p[0], p[1], 1.0 / max(nd.value.toDouble(), 0.001))
                    Kind.SPST -> g(p[0], p[1], if (nd.on) 1000.0 else 1e-9)
                    Kind.DIODE -> diode(p[0], p[1], nd.j1, 0.7, 2.0)
                    Kind.LAMP -> diode(p[0], p[1], nd.j1, 1.9, 0.1)
                    Kind.NPN -> { diode(p[0], p[2], nd.j1, 0.7, 0.1); g(p[1], p[2], if (nd.j1) 0.2 else 1e-9) }
                    Kind.PNP -> { diode(p[2], p[0], nd.j1, 0.7, 0.1); g(p[2], p[1], if (nd.j1) 0.2 else 1e-9) }
                    Kind.SWITCH, Kind.BUTTON, Kind.CLOCK -> { g(p[0], -1, 0.1); if (nd.on) cur(p[0], -1, 0.5) }
                    else -> if (nd.kind.isIC) {
                        val vcc = volt(p[13])
                        val gnd = volt(p[6])
                        val pw = p[13] != NONE && p[6] != NONE && vcc - gnd > 3.0
                        powered[nd.id] = pw
                        if (pw) for (u in icUnits[nd.id]!!) {
                            g(p[u.out], p[6], 0.02)
                            if (nd.memo[u.out]) cur(p[u.out], p[6], 0.02 * (vcc - gnd))
                        }
                    }
                }
            }

            val sol = solve(a, b) ?: break
            x = sol

            var changed = false
            for (nd in nodes) {
                val p = pnet[nd.id]!!
                when (nd.kind) {
                    Kind.DIODE -> changed = upd(nd, p[0], p[1], 0.7) || changed
                    Kind.LAMP -> changed = upd(nd, p[0], p[1], 1.9) || changed
                    Kind.NPN -> changed = upd(nd, p[0], p[2], 0.7) || changed
                    Kind.PNP -> changed = upd(nd, p[2], p[0], 0.7) || changed
                    else -> if (nd.kind.isIC) {
                        val pw = p[13] != NONE && p[6] != NONE && volt(p[13]) - volt(p[6]) > 3.0
                        if (pw != (powered[nd.id] ?: false)) { powered[nd.id] = pw; changed = true }
                    }
                }
            }
            if (changed) continue

            // logic: update one gate per solve so that feedback circuits settle in order
            var logic = false
            outer@ for (nd in nodes) {
                if (!nd.kind.isIC) continue
                val p = pnet[nd.id]!!
                val pw = powered[nd.id] ?: false
                val gnd = volt(p[6])
                val thr = gnd + 0.5 * (volt(p[13]) - gnd)
                for (u in icUnits[nd.id]!!) {
                    val v = pw && evalGate(nd.kind, u.ins) { volt(p[it]) > thr }
                    if (v != nd.memo[u.out]) { nd.memo[u.out] = v; logic = true; break@outer }
                }
            }
            if (!logic) break
        }

        for (nd in nodes) {
            val p = pnet[nd.id]!!
            for (i in nd.hi.indices) nd.hi[i] = p[i] != NONE && volt(p[i]) > 2.0
            nd.lit = false
            nd.burnt = false
            if (nd.kind == Kind.LAMP && nd.j1) {
                val vDrop = volt(p[0]) - volt(p[1])
                val amps = 0.1 * (vDrop - 1.9)
                nd.lit = amps > 0.001
                // Standard safe LED current is ~20mA (e.g., 5V with 330Ω ≈ 9.4mA).
                // Exceeding ~25mA (or >2.15V directly across the lamp) triggers the overvoltage warning.
                nd.burnt = amps > 0.025
            }
            if (nd.kind == Kind.HEX) nd.hexVal = hexOf(nd)
        }
        for (w in wires) {
            val na = byId(w.a)
            val nb = byId(w.b)
            w.high = volt(pnet[w.a]!![w.ap]) > 2.0
            w.conflict = (na?.burnt == true) || (nb?.burnt == true)
        }
    }

    /* ---------------- save / load ---------------- */
    fun serialize(): String = buildString {
        appendLine("M|${mode1.name}")
        nodes.forEach { n ->
            val roles = if (n.kind.isIC) n.roles.joinToString("") { r -> r.ch.toString() } else "-"
            val lab = n.label.replace("|", " ").replace("\r", " ").replace("\n", " ")
            appendLine("N|${n.id}|${n.kind.name}|${n.x}|${n.y}|${if (n.on) 1 else 0}|${n.value}|$roles|${n.rot}|$lab")
        }
        wires.forEach { appendLine("W|${it.a}|${it.ap}|${it.b}|${it.bp}") }
    }

    fun serializeMarkdown(projectName: String, author: String = "User"): String =
        formatCircuitMarkdown(projectName, serialize(), author)

    fun load(text: String) {
        clearAll()
        mode1 = Mode.NORMAL
        var maxId = 0
        val sourceText = extractLogicLabBlock(text) ?: text
        sourceText.replace("\r\n", "\n").lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            val p = line.split("|")
            when (p.firstOrNull()) {
                "M" -> {
                    if (p.size >= 2) {
                        mode1 = runCatching { Mode.valueOf(p[1].trim()) }.getOrDefault(Mode.NORMAL)
                    }
                }
                "N" -> {
                    if (p.size >= 8) {
                        val k = runCatching { Kind.valueOf(p[2]) }.getOrNull()
                        val id = p[1].toIntOrNull()
                        if (k != null && id != null) {
                            val hasRot = p.size >= 9 && p[8].toIntOrNull() != null
                            val lab = if (hasRot) p.drop(9).joinToString(" ") else p.drop(8).joinToString(" ")
                            val n = Node(id, k, p[3].toFloatOrNull() ?: 0f, p[4].toFloatOrNull() ?: 0f, lab)
                            n.on = p[5] == "1"
                            n.value = p[6].toFloatOrNull() ?: defaultValue(k)
                            if (hasRot) n.rot = (p[8].toIntOrNull() ?: 0) and 3
                            if (k.isIC && p[7].length == 14) {
                                p[7].forEachIndexed { i, ch ->
                                    n.roles[i] = when (ch) {
                                        'I' -> Role.IN
                                        'O' -> Role.OUT
                                        else -> Role.NC
                                    }
                                }
                            }
                            nodes.add(n)
                            nodeMap[id] = n
                            maxId = max(maxId, id)
                        }
                    }
                }
                "W" -> {
                    if (p.size >= 5) {
                        val a = p[1].toIntOrNull()
                        val ap = p[2].toIntOrNull()
                        val b = p[3].toIntOrNull()
                        val bp = p[4].toIntOrNull()
                        if (a != null && ap != null && b != null && bp != null) wires.add(Wire(a, ap, b, bp))
                    }
                }
                else -> {}
            }
        }
        nextId = maxId + 1
        wires.removeAll { w ->
            val a = byId(w.a)
            val b = byId(w.b)
            a == null || b == null || w.ap !in 0 until Dim.pinCount(a.kind) || w.bp !in 0 until Dim.pinCount(b.kind)
        }
        settle()
    }
}

/* ============================================================
 *  Undo / redo, storage, app state
 * ============================================================ */
class History {
    private val undoStack = ArrayDeque<String>()
    private val redoStack = ArrayDeque<String>()
    var canUndo by mutableStateOf(false)
    var canRedo by mutableStateOf(false)

    private fun sync() { canUndo = undoStack.isNotEmpty(); canRedo = redoStack.isNotEmpty() }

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

    fun clear() { undoStack.clear(); redoStack.clear(); sync() }
}

private val Context.logicLabDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "logic_lab_v3_ds",
    produceMigrations = { context ->
        listOf(SharedPreferencesMigration(context, "logic_lab_v3"))
    }
)

class Store(private val ctx: Context) {
    private val dataStore = ctx.applicationContext.logicLabDataStore
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val snapshot = ConcurrentHashMap<String, Any>()
    private val writeChannel = Channel<MutablePreferences.() -> Unit>(Channel.UNLIMITED)
    private val readyDeferred = CompletableDeferred<Unit>()

    val isReady: Boolean get() = readyDeferred.isCompleted

    suspend fun awaitReady() {
        readyDeferred.await()
    }

    init {
        ioScope.launch {
            try {
                val initial = dataStore.data.first()
                initial.asMap().forEach { (key, value) ->
                    snapshot.putIfAbsent(key.name, value)
                }
            } finally {
                readyDeferred.complete(Unit)
            }
            for (firstOp in writeChannel) {
                val batch = ArrayList<MutablePreferences.() -> Unit>(4)
                batch.add(firstOp)
                while (true) {
                    val next = writeChannel.tryReceive().getOrNull() ?: break
                    batch.add(next)
                }
                runCatching {
                    dataStore.edit { prefs ->
                        batch.forEach { op -> op(prefs) }
                    }
                }
            }
        }
    }

    private fun dsString(key: String, default: String? = null): String? =
        snapshot[key] as? String ?: default

    private fun dsInt(key: String, default: Int = 0): Int =
        (snapshot[key] as? Number)?.toInt() ?: default

    private fun dsBoolean(key: String, default: Boolean = false): Boolean =
        snapshot[key] as? Boolean ?: default

    private fun putString(key: String, value: String) {
        snapshot[key] = value
        val prefKey = stringPreferencesKey(key)
        writeChannel.trySend { this[prefKey] = value }
    }

    private fun removeString(key: String) {
        snapshot.remove(key)
        val prefKey = stringPreferencesKey(key)
        writeChannel.trySend { remove(prefKey) }
    }

    private fun putInt(key: String, value: Int) {
        snapshot[key] = value
        val prefKey = intPreferencesKey(key)
        writeChannel.trySend { this[prefKey] = value }
    }

    private fun putBoolean(key: String, value: Boolean) {
        snapshot[key] = value
        val prefKey = booleanPreferencesKey(key)
        writeChannel.trySend { this[prefKey] = value }
    }

    private fun enqueueEdit(block: MutablePreferences.() -> Unit) {
        writeChannel.trySend(block)
    }

    private var cachedOrgs: List<OrganizationProfile>? = null
    private var cachedUsers: List<UserAccount>? = null
    private var cachedNotifications: List<AppNotification>? = null
    private var cachedTeams: List<Team>? = null
    private val orgActivityCache = HashMap<String, List<OrgActivityLog>>()

    // --- 1. Multi-User Accounts, Organizations & Owner Permissions ---
    private fun parsePermissions(obj: JSONObject?): UserPermissions {
        if (obj == null) return UserPermissions()
        return UserPermissions(
            canCreateProject = obj.optBoolean("create", true),
            canDeleteProject = obj.optBoolean("delete", true),
            canEditCircuit = obj.optBoolean("edit", true),
            canUseFullMode = obj.optBoolean("full", true),
            canShareExport = obj.optBoolean("export", true),
            canImport = obj.optBoolean("import", true)
        )
    }

    private fun serializePermissions(p: UserPermissions): JSONObject = JSONObject().apply {
        put("create", p.canCreateProject)
        put("delete", p.canDeleteProject)
        put("edit", p.canEditCircuit)
        put("full", p.canUseFullMode)
        put("export", p.canShareExport)
        put("import", p.canImport)
    }

    fun getOrganizations(): List<OrganizationProfile> {
        cachedOrgs?.let { return it }
        val raw = dsString("orgs_json", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            OrganizationProfile(
                id = obj.getString("id"),
                name = obj.getString("name"),
                department = obj.optString("dept", ""),
                contact = obj.optString("contact", ""),
                licenseKey = obj.optString("key", ""),
                ownerUsername = obj.optString("owner", "")
            )
        }.also { cachedOrgs = it }
    }

    private fun saveOrganizations(orgs: List<OrganizationProfile>) {
        val snapshot = orgs.toList()
        cachedOrgs = snapshot
        val arr = JSONArray()
        snapshot.forEach { org ->
            arr.put(JSONObject().apply {
                put("id", org.id)
                put("name", org.name)
                put("dept", org.department)
                put("contact", org.contact)
                put("key", org.licenseKey)
                put("owner", org.ownerUsername)
            })
        }
        putString("orgs_json", arr.toString())
    }

    fun organizationById(orgId: String?): OrganizationProfile? {
        if (orgId.isNullOrBlank()) return null
        return getOrganizations().firstOrNull { it.id == orgId }
    }

    fun organizationMembers(orgId: String): List<UserAccount> =
        getUsers().filter { it.organizationId == orgId && it.role == UserRole.USER }

    fun getUsers(): List<UserAccount> {
        cachedUsers?.let { return it }
        val raw = dsString("users_json", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            val roleStr = obj.optString("role", "USER")
            val role = when (roleStr) {
                "ORGANIZATION", "ADMIN" -> UserRole.ORGANIZATION
                else -> UserRole.USER
            }
            UserAccount(
                username = obj.getString("u"),
                email = obj.optString("email", ""),
                password = obj.getString("p"),
                role = role,
                plan = obj.optString("plan", "Basic"),
                age = obj.optInt("age", 18),
                organizationId = obj.optString("orgId", "").ifBlank { null },
                customRoleTitle = obj.optString("roleTitle", ""),
                avatarIcon = obj.optString("avatarIcon", ""),
                avatarPhotoPath = obj.optString("avatarPhoto", "").ifBlank { null },
                permissions = parsePermissions(obj.optJSONObject("perms"))
            )
        }.also { cachedUsers = it }
    }

    private fun saveUsers(users: List<UserAccount>) {
        val snapshot = users.toList()
        cachedUsers = snapshot
        val arr = JSONArray()
        snapshot.forEach { user ->
            arr.put(JSONObject().apply {
                put("u", user.username)
                put("email", user.email)
                put("p", user.password)
                put("role", user.role.name)
                put("plan", user.plan)
                put("age", user.age)
                put("orgId", user.organizationId ?: "")
                put("roleTitle", user.customRoleTitle)
                put("avatarIcon", user.avatarIcon)
                put("avatarPhoto", user.avatarPhotoPath ?: "")
                put("perms", serializePermissions(user.permissions))
            })
        }
        putString("users_json", arr.toString())
    }

    fun nextDefaultEmpUsername(existingUsers: List<UserAccount> = getUsers()): String {
        var idx = 1
        while (existingUsers.any { it.username.equals("Emp#$idx", ignoreCase = true) }) {
            idx++
        }
        return "Emp#$idx"
    }

    fun registerUser(
        username: String,
        email: String,
        password: String,
        plan: String = "Basic",
        age: Int = 18,
        ar: Boolean = false
    ): Pair<Boolean, String?> {
        val clean = username.trim()
        val cleanEmail = email.trim()
        if (clean.isBlank() || password.isBlank()) {
            return false to if (ar) "اسم المستخدم وكلمة المرور مطلوبان." else "Username and password are required."
        }
        if (!isValidEmail(cleanEmail)) {
            return false to if (ar) "يرجى إدخال بريد إلكتروني صحيح." else "Please enter a valid email address."
        }
        val current = getUsers().toMutableList()
        if (current.any { it.username.equals(clean, ignoreCase = true) }) {
            return false to if (ar) "اسم المستخدم موجود بالفعل." else "Username already exists."
        }
        if (current.any { it.email.isNotBlank() && it.email.equals(cleanEmail, ignoreCase = true) }) {
            return false to if (ar) "يوجد حساب مسجل بهذا البريد الإلكتروني بالفعل." else "An account with this email already exists."
        }
        current.add(
            UserAccount(
                username = clean,
                email = cleanEmail,
                password = password,
                role = UserRole.USER,
                plan = plan,
                age = age,
                organizationId = null,
                customRoleTitle = "Standard",
                permissions = UserPermissions()
            )
        )
        saveUsers(current)
        return true to null
    }

    fun registerOrganization(
        ownerUsername: String,
        ownerEmail: String,
        ownerPassword: String,
        orgName: String,
        orgDepartment: String,
        orgContact: String,
        memberRoles: List<String>,
        orgKey: String,
        ar: Boolean = false
    ): Pair<List<UserAccount>?, String?> {
        val cleanOwner = ownerUsername.trim()
        val cleanEmail = ownerEmail.trim()
        val cleanOrg = orgName.trim()
        val cleanDept = orgDepartment.trim()
        val cleanContact = orgContact.trim()

        if (cleanOwner.isBlank() || ownerPassword.isBlank()) {
            return null to if (ar) "اسم مستخدم المالك وكلمة المرور مطلوبان." else "Owner username and password are required."
        }
        if (!isValidEmail(cleanEmail)) {
            return null to if (ar) "يرجى إدخال بريد إلكتروني صحيح." else "Please enter a valid email address."
        }
        if (cleanOrg.isBlank() || cleanDept.isBlank() || cleanContact.isBlank()) {
            return null to if (ar) "يرجى ملء جميع بيانات المؤسسة." else "Please fill in all organization details."
        }
        val current = getUsers().toMutableList()
        if (current.any { it.username.equals(cleanOwner, ignoreCase = true) }) {
            return null to if (ar) "اسم مستخدم المالك موجود بالفعل." else "Owner username already exists."
        }
        if (current.any { it.email.isNotBlank() && it.email.equals(cleanEmail, ignoreCase = true) }) {
            return null to if (ar) "يوجد حساب مسجل بهذا البريد الإلكتروني بالفعل." else "An account with this email already exists."
        }

        val orgId = "org_${System.currentTimeMillis()}"
        val orgs = getOrganizations().toMutableList()
        orgs.add(
            OrganizationProfile(
                id = orgId,
                name = cleanOrg,
                department = cleanDept,
                contact = cleanContact,
                licenseKey = orgKey,
                ownerUsername = cleanOwner
            )
        )
        saveOrganizations(orgs)

        val ownerAccount = UserAccount(
            username = cleanOwner,
            email = cleanEmail,
            password = ownerPassword,
            role = UserRole.ORGANIZATION,
            plan = "Organization",
            age = 25,
            organizationId = orgId,
            customRoleTitle = "Owner",
            permissions = UserPermissions()
        )
        current.add(ownerAccount)

        val slug = cleanOrg.lowercase().filter { it.isLetterOrDigit() }.ifBlank { "org" }.take(10)
        val createdMembers = ArrayList<UserAccount>()
        memberRoles.forEach { roleInput ->
            val empName = nextDefaultEmpUsername(current)
            val empNum = empName.removePrefix("Emp#")
            val member = UserAccount(
                username = empName,
                email = "emp$empNum@$slug.org",
                password = "emp${empNum}123",
                role = UserRole.USER,
                plan = "Organization",
                age = 22,
                organizationId = orgId,
                customRoleTitle = roleInput.trim().ifBlank { "Member" },
                permissions = UserPermissions()
            )
            current.add(member)
            createdMembers.add(member)
        }
        saveUsers(current)
        return createdMembers to null
    }

    fun addOrganizationMember(
        orgId: String,
        username: String,
        email: String,
        password: String,
        age: Int,
        customRoleTitle: String,
        permissions: UserPermissions,
        ar: Boolean = false
    ): Pair<Boolean, String?> {
        val clean = username.trim()
        val cleanEmail = email.trim()
        if (clean.isBlank() || password.isBlank()) {
            return false to if (ar) "لا يمكن أن يكون اسم المستخدم أو كلمة المرور فارغاً." else "Username and password cannot be empty."
        }
        if (cleanEmail.isNotBlank() && !isValidEmail(cleanEmail)) {
            return false to if (ar) "صيغة البريد الإلكتروني غير صالحة." else "Invalid email format."
        }
        val current = getUsers().toMutableList()
        if (current.any { it.username.equals(clean, ignoreCase = true) }) {
            return false to if (ar) "اسم المستخدم موجود بالفعل." else "Username already exists."
        }
        if (cleanEmail.isNotBlank() && current.any { it.email.equals(cleanEmail, ignoreCase = true) }) {
            return false to if (ar) "البريد الإلكتروني مستخدم لحساب آخر." else "Email already used by another account."
        }
        current.add(
            UserAccount(
                username = clean,
                email = cleanEmail,
                password = password,
                role = UserRole.USER,
                plan = "Organization",
                age = age.coerceIn(12, 100),
                organizationId = orgId,
                customRoleTitle = customRoleTitle.trim().ifBlank { "Member" },
                permissions = permissions
            )
        )
        saveUsers(current)
        return true to null
    }

    fun updateOrganizationMember(
        oldUsername: String,
        newUsername: String,
        email: String,
        password: String,
        age: Int,
        customRoleTitle: String,
        permissions: UserPermissions,
        ar: Boolean = false
    ): Pair<Boolean, String?> {
        val cleanNew = newUsername.trim()
        val cleanEmail = email.trim()
        if (cleanNew.isBlank() || password.isBlank()) {
            return false to if (ar) "لا يمكن أن يكون اسم المستخدم أو كلمة المرور فارغاً." else "Username and password cannot be empty."
        }
        if (cleanEmail.isNotBlank() && !isValidEmail(cleanEmail)) {
            return false to if (ar) "صيغة البريد الإلكتروني غير صالحة." else "Invalid email format."
        }
        val current = getUsers()
        val target = current.firstOrNull { it.username.equals(oldUsername, ignoreCase = true) }
            ?: return false to if (ar) "لم يتم العثور على الحساب." else "Account not found."
        if (!oldUsername.equals(cleanNew, ignoreCase = true) &&
            current.any { it.username.equals(cleanNew, ignoreCase = true) }
        ) {
            return false to if (ar) "اسم المستخدم '$cleanNew' مستخدم بالفعل." else "Username '$cleanNew' is already taken."
        }
        if (cleanEmail.isNotBlank() && current.any {
                !it.username.equals(oldUsername, ignoreCase = true) && it.email.equals(cleanEmail, ignoreCase = true)
            }
        ) {
            return false to if (ar) "البريد '$cleanEmail' مستخدم بالفعل." else "Email '$cleanEmail' is already used."
        }

        val updatedUsers = current.map { u ->
            if (u.username.equals(oldUsername, ignoreCase = true)) {
                u.copy(
                    username = cleanNew,
                    email = cleanEmail,
                    password = password,
                    age = age.coerceIn(12, 100),
                    customRoleTitle = customRoleTitle.trim().ifBlank { u.customRoleTitle },
                    permissions = permissions
                )
            } else u
        }
        saveUsers(updatedUsers)

        // Migrate saved projects if username changed
        if (target.username != cleanNew) {
            val oldPrefix = "u_${target.username}_"
            val newPrefix = "u_${cleanNew}_"
            val oldNames = (dsString("${oldPrefix}names", "") ?: "").split("\n").filter { it.isNotBlank() }
            val projCopies = oldNames.map { proj ->
                Triple(
                    proj,
                    dsString("${oldPrefix}p_$proj", "") ?: "",
                    if (snapshot.containsKey("${oldPrefix}pub_$proj")) dsBoolean("${oldPrefix}pub_$proj", false) else null
                )
            }
            val shouldUpdateActive = currentUser()?.equals(target.username, ignoreCase = true) == true
            if (oldNames.isNotEmpty()) {
                val joinedNames = oldNames.joinToString("\n")
                snapshot["${newPrefix}names"] = joinedNames
                snapshot.remove("${oldPrefix}names")
                projCopies.forEach { (proj, data, isPub) ->
                    snapshot["${newPrefix}p_$proj"] = data
                    snapshot.remove("${oldPrefix}p_$proj")
                    if (isPub != null) {
                        snapshot["${newPrefix}pub_$proj"] = isPub
                        snapshot.remove("${oldPrefix}pub_$proj")
                    }
                }
            }
            if (shouldUpdateActive) {
                snapshot["active_user"] = cleanNew
            }
            enqueueEdit {
                if (oldNames.isNotEmpty()) {
                    this[stringPreferencesKey("${newPrefix}names")] = oldNames.joinToString("\n")
                    remove(stringPreferencesKey("${oldPrefix}names"))
                    projCopies.forEach { (proj, data, isPub) ->
                        this[stringPreferencesKey("${newPrefix}p_$proj")] = data
                        remove(stringPreferencesKey("${oldPrefix}p_$proj"))
                        if (isPub != null) {
                            this[booleanPreferencesKey("${newPrefix}pub_$proj")] = isPub
                            remove(booleanPreferencesKey("${oldPrefix}pub_$proj"))
                        }
                    }
                }
                if (shouldUpdateActive) {
                    this[stringPreferencesKey("active_user")] = cleanNew
                }
            }
        }
        return true to null
    }

    fun deleteOrganizationMember(username: String): Boolean {
        val current = getUsers()
        val target = current.firstOrNull { it.username.equals(username, ignoreCase = true) } ?: return false
        if (target.role == UserRole.ORGANIZATION) return false
        saveUsers(current.filterNot { it.username.equals(username, ignoreCase = true) })
        if (currentUser()?.equals(username, ignoreCase = true) == true) {
            logout()
        }
        return true
    }

    fun login(
        identifier: String,
        password: String,
        selectedRole: UserRole = UserRole.USER,
        ar: Boolean = false
    ): LoginResult {
        val clean = identifier.trim()
        val match = getUsers().firstOrNull {
            (it.username.equals(clean, ignoreCase = true) ||
                (it.email.isNotBlank() && it.email.equals(clean, ignoreCase = true))) &&
                it.password == password
        } ?: return LoginResult.Error(
            if (ar) "اسم المستخدم/البريد أو كلمة المرور غير صحيحة." else "Invalid username/email or password."
        )

        if (match.role != selectedRole) {
            val expected = if (match.role == UserRole.ORGANIZATION) {
                if (ar) "مؤسسة" else "Organization"
            } else {
                if (ar) "مستخدم" else "User"
            }
            return LoginResult.Error(
                if (ar) "هذا الحساب مسجل كـ $expected. اختر دور $expected."
                else "This account is registered under $expected. Select $expected role."
            )
        }
        putString("active_user", match.username)
        recordOrgUserActivity(
            actorUsername = match.username,
            title = "Signed In",
            detail = "${match.username} signed into Logic Lab.",
            type = NotificationType.SYSTEM
        )
        return LoginResult.Success
    }

    fun switchUser(username: String): Boolean {
        val match = getUsers().firstOrNull { it.username.equals(username, ignoreCase = true) } ?: return false
        putString("active_user", match.username)
        recordOrgUserActivity(
            actorUsername = match.username,
            title = "Switched Session",
            detail = "Switched active account to ${match.username}.",
            type = NotificationType.SYSTEM
        )
        return true
    }

    fun logout() {
        removeString("active_user")
    }

    fun currentUser(): String? = dsString("active_user", null)

    fun currentUserAccount(): UserAccount? {
        val name = currentUser() ?: return null
        return getUsers().firstOrNull { it.username.equals(name, ignoreCase = true) }
    }

    fun effectivePermissions(): UserPermissions {
        val acct = currentUserAccount() ?: return UserPermissions()
        return if (acct.role == UserRole.ORGANIZATION) UserPermissions() else acct.permissions
    }

    // --- 2. Storage Mode & File Access Security ---
    fun isFileSaveAuthorized(): Boolean = dsBoolean("${prefix()}file_save_auth", false)

    fun setFileSaveAuthorized(granted: Boolean) {
        putBoolean("${prefix()}file_save_auth", granted)
    }

    fun isPermRecSkipped(rec: SecurityRecommendation): Boolean =
        dsBoolean("${prefix()}skip_rec_${rec.name.lowercase()}", false)

    fun setPermRecSkipped(rec: SecurityRecommendation, skipped: Boolean = true) {
        putBoolean("${prefix()}skip_rec_${rec.name.lowercase()}", skipped)
    }

    fun hasValidExternalFolderPermission(): Boolean {
        val raw = externalTreeUri() ?: return false
        val target = runCatching { Uri.parse(raw) }.getOrNull() ?: return false
        return runCatching {
            ctx.contentResolver.persistedUriPermissions.any {
                it.uri == target && it.isReadPermission && it.isWritePermission
            }
        }.getOrDefault(false)
    }

    fun canSaveForCurrentMode(): Boolean =
        if (storageMode() == StorageMode.EXTERNAL) {
            isFileSaveAuthorized() && hasValidExternalFolderPermission()
        } else {
            isFileSaveAuthorized()
        }

    fun revokeFileAccessPermissions() {
        val raw = externalTreeUri()
        if (raw != null) {
            runCatching {
                val uri = Uri.parse(raw)
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                ctx.contentResolver.releasePersistableUriPermission(uri, flags)
            }
        }
        removeString("external_tree_uri")
        setStorageMode(StorageMode.APP)
        setFileSaveAuthorized(false)
    }

    fun hasNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return runCatching {
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)
    }

    fun hasCameraPermission(): Boolean = runCatching {
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    fun hasMicrophonePermission(): Boolean = runCatching {
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    private fun postSystemNotificationIfAllowed(title: String, body: String) {
        if (!hasNotificationPermission()) return
        runCatching {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    "logiclab_alerts",
                    "Logic Lab Alerts",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Team updates, organization announcements, and circuit save notices."
                }
                nm.createNotificationChannel(channel)
            }
            val notif = NotificationCompat.Builder(ctx, "logiclab_alerts")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .build()
            nm.notify((System.currentTimeMillis() and 0x7FFFFFFF).toInt(), notif)
        }
    }

    fun storageMode(): StorageMode {
        val raw = dsString("storage_mode", StorageMode.APP.name)
        return runCatching { StorageMode.valueOf(raw ?: StorageMode.APP.name) }.getOrDefault(StorageMode.APP)
    }

    fun setStorageMode(mode: StorageMode) {
        putString("storage_mode", mode.name)
    }

    fun externalTreeUri(): String? = dsString("external_tree_uri", null)

    fun setExternalTreeUri(uri: Uri?) {
        if (uri == null) {
            removeString("external_tree_uri")
            return
        }
        runCatching {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            ctx.contentResolver.takePersistableUriPermission(uri, flags)
        }
        putString("external_tree_uri", uri.toString())
        setFileSaveAuthorized(true)
    }

    fun externalFolderLabel(): String {
        val raw = externalTreeUri() ?: return "Not selected"
        val uri = runCatching { Uri.parse(raw) }.getOrNull() ?: return "Selected folder"
        val docId = runCatching { DocumentsContract.getTreeDocumentId(uri) }.getOrNull() ?: uri.lastPathSegment
        return docId?.substringAfterLast(':')?.ifBlank { docId } ?: "Selected folder"
    }

    private fun prefix(): String = "u_${currentUser() ?: "guest"}_"

    private fun externalEntries(): List<Pair<String, Uri>> {
        val raw = externalTreeUri() ?: return emptyList()
        val treeUri = runCatching { Uri.parse(raw) }.getOrNull() ?: return emptyList()
        val treeDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull() ?: return emptyList()
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocId)
        val byName = LinkedHashMap<String, Pair<String, Uri>>()
        val proj = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE
        )
        runCatching {
            ctx.contentResolver.query(childrenUri, proj, null, null, null)?.use { cursor ->
                val idCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                while (cursor.moveToNext()) {
                    val docId = cursor.getString(idCol) ?: continue
                    val displayName = cursor.getString(nameCol) ?: continue
                    val mime = if (mimeCol >= 0) cursor.getString(mimeCol) else ""
                    if (mime == DocumentsContract.Document.MIME_TYPE_DIR) continue
                    val isMd = displayName.endsWith(".md", ignoreCase = true)
                    val isLegacy = displayName.endsWith(".logiclab", ignoreCase = true) ||
                        displayName.endsWith(".txt", ignoreCase = true)
                    if (isMd || isLegacy) {
                        val projName = displayName.substringBeforeLast('.')
                        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                        if (isMd || !byName.containsKey(projName)) {
                            byName[projName] = displayName to docUri
                        }
                    }
                }
            }
        }
        return byName.entries.map { (name, pair) -> name to pair.second }
    }

    private fun dsNames(): List<String> =
        (dsString("${prefix()}names", "") ?: "").split("\n").filter { it.isNotBlank() }

    private fun dsRead(name: String): String =
        dsString("${prefix()}p_$name", "") ?: ""

    private fun dsSave(name: String, data: String) {
        val pfx = prefix()
        val list = dsNames().toMutableList()
        if (name !in list) list.add(0, name)
        val joined = list.joinToString("\n")
        val namesKey = "${pfx}names"
        val dataKey = "${pfx}p_$name"
        snapshot[namesKey] = joined
        snapshot[dataKey] = data
        enqueueEdit {
            this[stringPreferencesKey(namesKey)] = joined
            this[stringPreferencesKey(dataKey)] = data
        }
    }

    private fun dsDelete(name: String) {
        val pfx = prefix()
        val joined = dsNames().filter { it != name }.joinToString("\n")
        val namesKey = "${pfx}names"
        val dataKey = "${pfx}p_$name"
        snapshot[namesKey] = joined
        snapshot.remove(dataKey)
        enqueueEdit {
            this[stringPreferencesKey(namesKey)] = joined
            remove(stringPreferencesKey(dataKey))
        }
    }

    fun names(): List<String> {
        if (storageMode() == StorageMode.EXTERNAL && hasValidExternalFolderPermission()) {
            val ext = externalEntries().map { it.first }
            val combined = (ext + dsNames()).distinct()
            return combined
        }
        return dsNames()
    }

    fun read(name: String): String {
        if (storageMode() == StorageMode.EXTERNAL && hasValidExternalFolderPermission()) {
            val match = externalEntries().firstOrNull { it.first == name }
            if (match != null) {
                val text = runCatching {
                    ctx.contentResolver.openInputStream(match.second)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                if (!text.isNullOrEmpty()) return text
            }
        }
        return dsRead(name)
    }

    fun writeTextToUri(uri: Uri, content: String): Boolean {
        val modes = listOf("wt", "w", "rwt")
        for (mode in modes) {
            val ok = runCatching {
                ctx.contentResolver.openOutputStream(uri, mode)?.bufferedWriter()?.use {
                    it.write(content)
                    it.flush()
                } != null
            }.getOrDefault(false)
            if (ok) return true
        }
        return false
    }

    fun save(name: String, data: String) {
        // Always keep in-app copy in sync and write styled .md sheet when External mode is authorized
        dsSave(name, data)
        if (storageMode() == StorageMode.EXTERNAL && hasValidExternalFolderPermission()) {
            val raw = externalTreeUri() ?: return
            val treeUri = runCatching { Uri.parse(raw) }.getOrNull() ?: return
            val existing = externalEntries().firstOrNull { it.first == name }?.second
            val safeFileName = name.replace(Regex("[\\\\/:*?\"<>|]"), "_").ifBlank { "circuit" }
            val targetUri = existing ?: runCatching {
                val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
                val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, treeDocId)
                DocumentsContract.createDocument(ctx.contentResolver, parentUri, "text/markdown", "$safeFileName.md")
            }.getOrNull()
            if (targetUri != null) {
                val mdContent = formatCircuitMarkdown(name, data, currentUser() ?: "Guest")
                writeTextToUri(targetUri, mdContent)
            }
        }
    }

    fun delete(name: String) {
        dsDelete(name)
        if (storageMode() == StorageMode.EXTERNAL && externalTreeUri() != null) {
            externalEntries().firstOrNull { it.first == name }?.second?.let { uri ->
                runCatching { DocumentsContract.deleteDocument(ctx.contentResolver, uri) }
            }
        }
        currentUser()?.let { user ->
            recordOrgUserActivity(user, "Deleted Project", "Deleted circuit '$name'.", NotificationType.SYSTEM)
        }
    }

    // --- 3. 8-Character Share Key Export / Import (XXXX-XXXX) ---
    fun exportWithKey(data: String): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val json = JSONObject(dsString("shared_circuits_json", "{}") ?: "{}")
        var key: String
        do {
            val raw = buildString {
                repeat(8) { append(alphabet.random()) }
            }
            key = "${raw.substring(0, 4)}-${raw.substring(4, 8)}"
        } while (json.has(key))
        json.put(key, data)
        putString("shared_circuits_json", json.toString())
        currentUser()?.let { user ->
            recordOrgUserActivity(user, "Exported Circuit", "Generated share key $key.", NotificationType.INVITE)
        }
        return key
    }

    fun importByKey(rawKey: String): String? {
        val clean = rawKey.uppercase().filter { it.isLetterOrDigit() }
        if (clean.length != 8) return null
        val formatted = "${clean.substring(0, 4)}-${clean.substring(4, 8)}"
        val json = JSONObject(dsString("shared_circuits_json", "{}") ?: "{}")
        val data = if (json.has(formatted)) json.getString(formatted) else null
        if (data != null) {
            currentUser()?.let { user ->
                recordOrgUserActivity(user, "Imported Circuit", "Imported circuit via key $formatted.", NotificationType.SYSTEM)
            }
        }
        return data
    }

    // --- 4. Profile Avatar & Per-Account Appearance ---
    fun updateProfileAvatar(
        username: String,
        icon: String? = null,
        photoUri: Uri? = null,
        clearPhoto: Boolean = false
    ) {
        var newPhotoPath: String? = null
        if (photoUri != null) {
            runCatching {
                val dir = java.io.File(ctx.filesDir, "avatars").apply { mkdirs() }
                val dest = java.io.File(dir, "av_${System.currentTimeMillis()}.jpg")
                ctx.contentResolver.openInputStream(photoUri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                }
                if (dest.exists() && dest.length() > 0L) {
                    newPhotoPath = dest.absolutePath
                }
            }
        }
        val updated = getUsers().map { u ->
            if (u.username.equals(username, ignoreCase = true)) {
                u.copy(
                    avatarIcon = icon ?: u.avatarIcon,
                    avatarPhotoPath = when {
                        clearPhoto -> null
                        newPhotoPath != null -> newPhotoPath
                        else -> u.avatarPhotoPath
                    }
                )
            } else u
        }
        saveUsers(updated)
        recordOrgUserActivity(
            actorUsername = username,
            title = "Updated Profile Icon",
            detail = if (photoUri != null) "$username set a custom profile photo." else "$username changed profile icon.",
            type = NotificationType.SYSTEM
        )
    }

    fun darkPref(): Int = dsInt("${prefix()}dark", -1)
    fun setDark(v: Boolean) { putInt("${prefix()}dark", if (v) 1 else 0) }

    fun paletteId(): String = dsString("${prefix()}palette_id", "violet") ?: "violet"
    fun setPaletteId(id: String) { putString("${prefix()}palette_id", id) }

    fun showGrid(): Boolean = dsBoolean("${prefix()}show_grid", true)
    fun setShowGrid(v: Boolean) { putBoolean("${prefix()}show_grid", v) }

    fun languagePref(): String = dsString("${prefix()}lang", "en") ?: "en"
    fun setLanguagePref(code: String) { putString("${prefix()}lang", if (code == "ar") "ar" else "en") }

    fun followSystemPref(): Boolean = dsBoolean("${prefix()}follow_sys", false)
    fun setFollowSystemPref(v: Boolean) { putBoolean("${prefix()}follow_sys", v) }

    // --- 5. Project Visibility (Private / Public) ---
    fun isProjectPublic(projectName: String, ownerUsername: String = currentUser() ?: "guest"): Boolean =
        dsBoolean("u_${ownerUsername}_pub_$projectName", false)

    fun setProjectPublic(projectName: String, isPublic: Boolean) {
        putBoolean("${prefix()}pub_$projectName", isPublic)
        currentUser()?.let { user ->
            recordOrgUserActivity(
                actorUsername = user,
                title = "Visibility Updated",
                detail = "Marked '$projectName' as ${if (isPublic) "Public" else "Private"}.",
                type = NotificationType.SYSTEM
            )
        }
    }

    fun publicProjectsOf(username: String): List<TeamPublicProject> {
        val userPrefix = "u_${username}_"
        val userNames = (dsString("${userPrefix}names", "") ?: "").split("\n").filter { it.isNotBlank() }
        return userNames.mapNotNull { projName ->
            if (dsBoolean("${userPrefix}pub_$projName", false)) {
                val data = dsString("${userPrefix}p_$projName", "") ?: ""
                if (data.isNotBlank()) TeamPublicProject(username, projName, data) else null
            } else null
        }
    }

    // --- 6. In-App Notifications ---
    private fun allNotifications(): List<AppNotification> {
        cachedNotifications?.let { return it }
        val raw = dsString("notifications_json", "[]") ?: "[]"
        val arr = JSONArray(raw)
        val list = ArrayList<AppNotification>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val type = runCatching { NotificationType.valueOf(obj.optString("type", "SYSTEM")) }
                .getOrDefault(NotificationType.SYSTEM)
            list.add(
                AppNotification(
                    id = obj.getString("id"),
                    recipientUsername = obj.optString("to", "*"),
                    title = obj.getString("title"),
                    body = obj.getString("body"),
                    type = type,
                    timestamp = obj.optLong("ts", System.currentTimeMillis()),
                    read = obj.optBoolean("read", false)
                )
            )
        }
        return list.also { cachedNotifications = it }
    }

    private fun saveNotifications(list: List<AppNotification>) {
        val trimmed = list.take(80)
        cachedNotifications = trimmed
        val arr = JSONArray()
        trimmed.forEach { n ->
            arr.put(JSONObject().apply {
                put("id", n.id)
                put("to", n.recipientUsername)
                put("title", n.title)
                put("body", n.body)
                put("type", n.type.name)
                put("ts", n.timestamp)
                put("read", n.read)
            })
        }
        putString("notifications_json", arr.toString())
    }

    fun ensureWelcomeNotification() {
        if (!dsBoolean("welcome_notif_seeded", false)) {
            putBoolean("welcome_notif_seeded", true)
            pushNotification(
                recipientUsername = "*",
                title = "Logic Lab Workspace Ready",
                body = "Teams, chat, public/private project visibility, undo delete, and per-account appearance settings are enabled.",
                type = NotificationType.UPDATE
            )
        }
    }

    fun pushNotification(
        recipientUsername: String,
        title: String,
        body: String,
        type: NotificationType,
        mirrorToOrgOwner: Boolean = true
    ) {
        val list = allNotifications().toMutableList()
        val now = System.currentTimeMillis()
        list.add(
            0,
            AppNotification(
                id = "n_${now}_${(100..999).random()}",
                recipientUsername = recipientUsername,
                title = title,
                body = body,
                type = type,
                timestamp = now,
                read = false
            )
        )
        // Mirror notifications targeted at organization-created users to the Organization owner
        if (mirrorToOrgOwner && recipientUsername != "*") {
            val actor = getUsers().firstOrNull { it.username.equals(recipientUsername, ignoreCase = true) }
            val org = organizationById(actor?.organizationId)
            if (actor != null && org != null && !org.ownerUsername.equals(actor.username, ignoreCase = true)) {
                list.add(
                    0,
                    AppNotification(
                        id = "n_${now}_${(100..999).random()}_org",
                        recipientUsername = org.ownerUsername,
                        title = "[${actor.username}] $title",
                        body = body,
                        type = type,
                        timestamp = now,
                        read = false
                    )
                )
                appendOrgActivityEntry(org.id, actor.username, title, body, type, now)
            }
        }
        saveNotifications(list)
        if (recipientUsername != "*") {
            postSystemNotificationIfAllowed(title, body)
        }
    }

    private fun appendOrgActivityEntry(
        orgId: String,
        actorUsername: String,
        title: String,
        detail: String,
        type: NotificationType,
        timestamp: Long = System.currentTimeMillis()
    ) {
        val existing = orgActivities(orgId).toMutableList()
        existing.add(
            0,
            OrgActivityLog(
                id = "act_${timestamp}_${(100..999).random()}",
                orgId = orgId,
                actorUsername = actorUsername,
                title = title,
                detail = detail,
                type = type,
                timestamp = timestamp
            )
        )
        val trimmed = existing.take(150)
        orgActivityCache[orgId] = trimmed
        val arr = JSONArray()
        trimmed.forEach { a ->
            arr.put(JSONObject().apply {
                put("id", a.id)
                put("orgId", a.orgId)
                put("actor", a.actorUsername)
                put("title", a.title)
                put("detail", a.detail)
                put("type", a.type.name)
                put("ts", a.timestamp)
            })
        }
        putString("org_activity_$orgId", arr.toString())
    }

    fun recordOrgUserActivity(
        actorUsername: String,
        title: String,
        detail: String,
        type: NotificationType = NotificationType.SYSTEM
    ) {
        if (actorUsername.isBlank()) return
        val actor = getUsers().firstOrNull { it.username.equals(actorUsername, ignoreCase = true) } ?: return
        val org = organizationById(actor.organizationId) ?: return
        if (org.ownerUsername.equals(actor.username, ignoreCase = true)) return
        val now = System.currentTimeMillis()
        appendOrgActivityEntry(org.id, actor.username, title, detail, type, now)
        pushNotification(
            recipientUsername = org.ownerUsername,
            title = "[${actor.username}] $title",
            body = detail,
            type = type,
            mirrorToOrgOwner = false
        )
    }

    fun orgActivities(orgId: String): List<OrgActivityLog> {
        orgActivityCache[orgId]?.let { return it }
        val raw = dsString("org_activity_$orgId", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            val type = runCatching { NotificationType.valueOf(obj.optString("type", "SYSTEM")) }
                .getOrDefault(NotificationType.SYSTEM)
            OrgActivityLog(
                id = obj.getString("id"),
                orgId = obj.optString("orgId", orgId),
                actorUsername = obj.optString("actor", ""),
                title = obj.getString("title"),
                detail = obj.getString("detail"),
                type = type,
                timestamp = obj.optLong("ts", System.currentTimeMillis())
            )
        }.also { orgActivityCache[orgId] = it }
    }

    fun clearOrgActivities(orgId: String) {
        orgActivityCache[orgId] = emptyList()
        removeString("org_activity_$orgId")
    }

    fun notificationsForUser(username: String): List<AppNotification> =
        allNotifications().filter {
            it.recipientUsername == "*" || it.recipientUsername.equals(username, ignoreCase = true)
        }

    fun unreadNotificationCount(username: String): Int =
        allNotifications().count {
            !it.read && (it.recipientUsername == "*" || it.recipientUsername.equals(username, ignoreCase = true))
        }

    fun markAllNotificationsRead(username: String) {
        val updated = allNotifications().map {
            if (!it.read && (it.recipientUsername == "*" || it.recipientUsername.equals(username, ignoreCase = true))) {
                it.copy(read = true)
            } else it
        }
        saveNotifications(updated)
    }

    fun clearNotifications(username: String) {
        val remaining = allNotifications().filterNot {
            it.recipientUsername == "*" || it.recipientUsername.equals(username, ignoreCase = true)
        }
        saveNotifications(remaining)
    }

    // --- 7. Teams, Roles, Moderation & Chat ---
    fun getTeams(): List<Team> {
        cachedTeams?.let { return it }
        val raw = dsString("teams_json", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            val membersArr = obj.optJSONArray("members") ?: JSONArray()
            val members = List(membersArr.length()) { idx -> membersArr.getString(idx) }

            val rolesArr = obj.optJSONArray("roles")
            val customRoles = if (rolesArr != null && rolesArr.length() > 0) {
                List(rolesArr.length()) { idx ->
                    val r = rolesArr.getJSONObject(idx)
                    TeamRoleDef(
                        name = r.getString("name"),
                        colorHex = r.optLong("color", 0xFF64748BL)
                    )
                }
            } else {
                defaultTeamRoles()
            }

            val mRolesObj = obj.optJSONObject("memberRoles")
            val memberRoles = LinkedHashMap<String, String>()
            if (mRolesObj != null) {
                val keys = mRolesObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    memberRoles[k] = mRolesObj.getString(k)
                }
            }

            val bannedArr = obj.optJSONArray("banned") ?: JSONArray()
            val banned = List(bannedArr.length()) { idx -> bannedArr.getString(idx) }

            Team(
                id = obj.getString("id"),
                name = obj.getString("name"),
                description = obj.optString("desc", ""),
                leaderUsername = obj.getString("leader"),
                inviteKey = obj.getString("key"),
                members = members,
                customRoles = customRoles,
                memberRoles = memberRoles,
                bannedUsers = banned
            )
        }.also { cachedTeams = it }
    }

    private fun saveTeams(teams: List<Team>) {
        val snapshot = teams.toList()
        cachedTeams = snapshot
        val arr = JSONArray()
        snapshot.forEach { t ->
            arr.put(JSONObject().apply {
                put("id", t.id)
                put("name", t.name)
                put("desc", t.description)
                put("leader", t.leaderUsername)
                put("key", t.inviteKey)
                put("members", JSONArray().apply { t.members.forEach { put(it) } })
                put("roles", JSONArray().apply {
                    t.customRoles.forEach { r ->
                        put(JSONObject().apply {
                            put("name", r.name)
                            put("color", r.colorHex)
                        })
                    }
                })
                put("memberRoles", JSONObject().apply {
                    t.memberRoles.forEach { (k, v) -> put(k, v) }
                })
                put("banned", JSONArray().apply { t.bannedUsers.forEach { put(it) } })
            })
        }
        putString("teams_json", arr.toString())
    }

    fun teamsForUser(username: String): List<Team> =
        getTeams().filter { t -> t.members.any { it.equals(username, ignoreCase = true) } }

    fun searchTeams(query: String): List<Team> {
        val q = query.trim().lowercase()
        val all = getTeams()
        if (q.isBlank()) return all
        return all.filter {
            it.name.lowercase().contains(q) ||
                it.description.lowercase().contains(q) ||
                it.leaderUsername.lowercase().contains(q)
        }
    }

    fun createTeam(
        name: String,
        description: String,
        customKey: String,
        leaderUsername: String,
        ar: Boolean = false
    ): Pair<Team?, String?> {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return null to if (ar) "اسم الفريق مطلوب." else "Team name is required."
        val teams = getTeams().toMutableList()
        val rawKey = customKey.trim().uppercase().filter { it.isLetterOrDigit() }
        val finalKey = if (rawKey.isBlank()) {
            var k: String
            do {
                k = generateTeamKey()
            } while (teams.any { it.inviteKey.equals(k, ignoreCase = true) })
            k
        } else {
            if (rawKey.length < 3) {
                return null to if (ar) "المفتاح المخصص يجب أن يكون 3 أحرف على الأقل." else "Custom key must be at least 3 characters."
            }
            if (teams.any { it.inviteKey.equals(rawKey, ignoreCase = true) }) {
                return null to if (ar) "مفتاح الدعوة '$rawKey' مستخدم بالفعل لفريق آخر." else "Invite key '$rawKey' is already used by another team."
            }
            rawKey
        }
        val team = Team(
            id = "team_${System.currentTimeMillis()}",
            name = cleanName,
            description = description.trim(),
            leaderUsername = leaderUsername,
            inviteKey = finalKey,
            members = listOf(leaderUsername),
            customRoles = defaultTeamRoles(),
            memberRoles = emptyMap(),
            bannedUsers = emptyList()
        )
        teams.add(0, team)
        saveTeams(teams)
        pushNotification(
            recipientUsername = leaderUsername,
            title = "Team Created: $cleanName",
            body = "Share invite key $finalKey so teammates can join and collaborate.",
            type = NotificationType.INVITE
        )
        return team to null
    }

    fun joinTeamByKey(rawKey: String, username: String, ar: Boolean = false): Pair<Team?, String?> {
        val cleanKey = rawKey.trim().uppercase()
        if (cleanKey.isBlank()) return null to if (ar) "أدخل مفتاح دعوة الفريق." else "Enter a team invite key."
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.inviteKey.equals(cleanKey, ignoreCase = true) }
        if (idx < 0) return null to if (ar) "لم يتم العثور على فريق بالمفتاح '$cleanKey'." else "No team found with invite key '$cleanKey'."
        val target = teams[idx]
        if (target.bannedUsers.any { it.equals(username, ignoreCase = true) }) {
            return null to if (ar) "تم حظرك من الانضمام إلى فريق '${target.name}'." else "You are banned from joining team '${target.name}'."
        }
        if (target.members.any { it.equals(username, ignoreCase = true) }) {
            return target to null
        }
        val newMemberRoles = target.memberRoles.toMutableMap().apply {
            this[username] = "Standard"
        }
        val updated = target.copy(
            members = target.members + username,
            memberRoles = newMemberRoles
        )
        teams[idx] = updated
        saveTeams(teams)
        pushNotification(
            recipientUsername = target.leaderUsername,
            title = "New Team Member",
            body = "$username joined team '${target.name}'.",
            type = NotificationType.TEAM
        )
        recordOrgUserActivity(
            actorUsername = username,
            title = "Joined Team '${target.name}'",
            detail = "$username joined team '${target.name}' (Leader: ${target.leaderUsername}).",
            type = NotificationType.TEAM
        )
        return updated to null
    }

    fun updateTeamKey(teamId: String, customKey: String, ar: Boolean = false): Pair<Team?, String?> {
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.id == teamId }
        if (idx < 0) return null to if (ar) "الفريق غير موجود." else "Team not found."
        val raw = customKey.trim().uppercase().filter { it.isLetterOrDigit() }
        val finalKey = if (raw.isBlank()) {
            var k: String
            do {
                k = generateTeamKey()
            } while (teams.any { it.id != teamId && it.inviteKey.equals(k, ignoreCase = true) })
            k
        } else {
            if (raw.length < 3) {
                return null to if (ar) "المفتاح المخصص يجب أن يكون 3 أحرف على الأقل." else "Custom key must be at least 3 characters."
            }
            if (teams.any { it.id != teamId && it.inviteKey.equals(raw, ignoreCase = true) }) {
                return null to if (ar) "مفتاح الدعوة '$raw' مستخدم بالفعل." else "Invite key '$raw' is already in use."
            }
            raw
        }
        val updated = teams[idx].copy(inviteKey = finalKey)
        teams[idx] = updated
        saveTeams(teams)
        updated.members.forEach { member ->
            pushNotification(
                recipientUsername = member,
                title = "New Team Invite Key",
                body = "Team '${updated.name}' invite key updated to $finalKey.",
                type = NotificationType.INVITE
            )
        }
        return updated to null
    }

    fun setTeamMemberRole(teamId: String, targetUsername: String, roleName: String): Team? {
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.id == teamId }
        if (idx < 0) return null
        val t = teams[idx]
        if (targetUsername.equals(t.leaderUsername, ignoreCase = true)) return t
        val canonicalMember = t.members.firstOrNull { it.equals(targetUsername, ignoreCase = true) } ?: return t
        val updatedRoles = t.memberRoles.filterKeys { !it.equals(targetUsername, ignoreCase = true) }.toMutableMap()
        updatedRoles[canonicalMember] = roleName
        val updated = t.copy(memberRoles = updatedRoles)
        teams[idx] = updated
        saveTeams(teams)
        pushNotification(
            recipientUsername = canonicalMember,
            title = "Team Role Updated",
            body = "Your role in '${t.name}' is now $roleName.",
            type = NotificationType.TEAM
        )
        recordOrgUserActivity(
            actorUsername = t.leaderUsername,
            title = "Updated Team Role",
            detail = "Set $canonicalMember's role in '${t.name}' to $roleName.",
            type = NotificationType.TEAM
        )
        return updated
    }

    fun saveCustomTeamRole(teamId: String, roleName: String, colorHex: Long, ar: Boolean = false): Pair<Team?, String?> {
        val clean = roleName.trim()
        if (clean.isBlank()) return null to if (ar) "لا يمكن أن يكون اسم الدور فارغاً." else "Role name cannot be empty."
        if (clean.equals("Leader", ignoreCase = true)) {
            return null to if (ar) "دور 'Leader' محجوز لمنشئ الفريق." else "'Leader' is reserved for the team creator."
        }
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.id == teamId }
        if (idx < 0) return null to if (ar) "الفريق غير موجود." else "Team not found."
        val t = teams[idx]
        val list = t.customRoles.toMutableList()
        val existingIdx = list.indexOfFirst { it.name.equals(clean, ignoreCase = true) }
        if (existingIdx >= 0) {
            list[existingIdx] = list[existingIdx].copy(colorHex = colorHex)
        } else {
            list.add(TeamRoleDef(clean, colorHex))
        }
        val updated = t.copy(customRoles = list)
        teams[idx] = updated
        saveTeams(teams)
        return updated to null
    }

    fun deleteCustomTeamRole(teamId: String, roleName: String): Team? {
        if (roleName.equals("Standard", ignoreCase = true) || roleName.equals("Admin", ignoreCase = true)) {
            return null
        }
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.id == teamId }
        if (idx < 0) return null
        val t = teams[idx]
        val remainingRoles = t.customRoles.filterNot { it.name.equals(roleName, ignoreCase = true) }
        val updatedMemberRoles = t.memberRoles.mapValues { (_, r) ->
            if (r.equals(roleName, ignoreCase = true)) "Standard" else r
        }
        val updated = t.copy(customRoles = remainingRoles, memberRoles = updatedMemberRoles)
        teams[idx] = updated
        saveTeams(teams)
        return updated
    }

    fun leaveTeam(teamId: String, username: String): Boolean {
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.id == teamId }
        if (idx < 0) return false
        val t = teams[idx]
        val remainingMembers = t.members.filterNot { it.equals(username, ignoreCase = true) }
        val updatedRoles = t.memberRoles.filterKeys { !it.equals(username, ignoreCase = true) }.toMutableMap()

        if (t.leaderUsername.equals(username, ignoreCase = true)) {
            if (remainingMembers.isEmpty()) {
                teams.removeAt(idx)
                saveTeams(teams)
            } else {
                val nextLeader = remainingMembers.firstOrNull {
                    t.roleNameFor(it).equals("Admin", ignoreCase = true)
                } ?: remainingMembers.first()
                updatedRoles.remove(nextLeader)
                teams[idx] = t.copy(
                    leaderUsername = nextLeader,
                    members = remainingMembers,
                    memberRoles = updatedRoles
                )
                saveTeams(teams)
                pushNotification(
                    recipientUsername = nextLeader,
                    title = "You Are Now Team Leader",
                    body = "$username left '${t.name}'. Leadership was transferred to you.",
                    type = NotificationType.TEAM
                )
            }
        } else {
            teams[idx] = t.copy(members = remainingMembers, memberRoles = updatedRoles)
            saveTeams(teams)
            pushNotification(
                recipientUsername = t.leaderUsername,
                title = "Member Left Team",
                body = "$username left team '${t.name}'.",
                type = NotificationType.TEAM
            )
        }
        recordOrgUserActivity(
            actorUsername = username,
            title = "Left Team '${t.name}'",
            detail = "$username left team '${t.name}'.",
            type = NotificationType.TEAM
        )
        return true
    }

    fun kickTeamMember(teamId: String, targetUsername: String): Team? {
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.id == teamId }
        if (idx < 0) return null
        val t = teams[idx]
        if (targetUsername.equals(t.leaderUsername, ignoreCase = true)) return t
        val updated = t.copy(
            members = t.members.filterNot { it.equals(targetUsername, ignoreCase = true) },
            memberRoles = t.memberRoles.filterKeys { !it.equals(targetUsername, ignoreCase = true) }
        )
        teams[idx] = updated
        saveTeams(teams)
        pushNotification(
            recipientUsername = targetUsername,
            title = "Kicked from Team '${t.name}'",
            body = "The team leader removed you from '${t.name}'.",
            type = NotificationType.TEAM
        )
        recordOrgUserActivity(
            actorUsername = t.leaderUsername,
            title = "Kicked Team Member",
            detail = "Kicked $targetUsername from '${t.name}'.",
            type = NotificationType.TEAM
        )
        return updated
    }

    fun banTeamMember(teamId: String, targetUsername: String): Team? {
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.id == teamId }
        if (idx < 0) return null
        val t = teams[idx]
        if (targetUsername.equals(t.leaderUsername, ignoreCase = true)) return t
        val banned = if (t.bannedUsers.any { it.equals(targetUsername, ignoreCase = true) }) {
            t.bannedUsers
        } else {
            t.bannedUsers + targetUsername
        }
        val updated = t.copy(
            members = t.members.filterNot { it.equals(targetUsername, ignoreCase = true) },
            memberRoles = t.memberRoles.filterKeys { !it.equals(targetUsername, ignoreCase = true) },
            bannedUsers = banned
        )
        teams[idx] = updated
        saveTeams(teams)
        pushNotification(
            recipientUsername = targetUsername,
            title = "Banned from Team '${t.name}'",
            body = "The team leader banned you from '${t.name}'.",
            type = NotificationType.TEAM
        )
        recordOrgUserActivity(
            actorUsername = t.leaderUsername,
            title = "Banned Team Member",
            detail = "Banned $targetUsername from '${t.name}'.",
            type = NotificationType.TEAM
        )
        return updated
    }

    fun unbanTeamMember(teamId: String, targetUsername: String): Team? {
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.id == teamId }
        if (idx < 0) return null
        val t = teams[idx]
        val updated = t.copy(
            bannedUsers = t.bannedUsers.filterNot { it.equals(targetUsername, ignoreCase = true) }
        )
        teams[idx] = updated
        saveTeams(teams)
        pushNotification(
            recipientUsername = targetUsername,
            title = "Unbanned from Team '${t.name}'",
            body = "You were unbanned from '${t.name}' and can rejoin using invite key ${t.inviteKey}.",
            type = NotificationType.TEAM
        )
        return updated
    }

    fun teamPublicProjects(team: Team): List<TeamPublicProject> =
        team.members.flatMap { member -> publicProjectsOf(member) }

    private fun chatMediaDir(): java.io.File =
        java.io.File(ctx.filesDir, "chat_media").apply { mkdirs() }

    fun createChatImageFile(): java.io.File =
        java.io.File(chatMediaDir(), "cam_${System.currentTimeMillis()}.jpg")

    fun createChatAudioFile(): java.io.File =
        java.io.File(chatMediaDir(), "voice_${System.currentTimeMillis()}.m4a")

    fun saveChatImageFromUri(uri: Uri): String? = runCatching {
        val dest = java.io.File(chatMediaDir(), "img_${System.currentTimeMillis()}.jpg")
        ctx.contentResolver.openInputStream(uri)?.use { input ->
            dest.outputStream().use { output -> input.copyTo(output) }
        }
        if (dest.exists() && dest.length() > 0L) dest.absolutePath else null
    }.getOrNull()

    fun teamMessages(teamId: String): List<TeamMessage> {
        val raw = dsString("team_chat_$teamId", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            val mediaType = runCatching {
                ChatMediaType.valueOf(obj.optString("type", ChatMediaType.TEXT.name))
            }.getOrDefault(ChatMediaType.TEXT)
            TeamMessage(
                id = obj.getString("id"),
                senderUsername = obj.getString("sender"),
                text = obj.optString("text", ""),
                timestamp = obj.optLong("ts", System.currentTimeMillis()),
                mediaType = mediaType,
                mediaPath = obj.optString("mediaPath", "").ifBlank { null },
                durationSec = obj.optInt("durationSec", 0)
            )
        }
    }

    fun sendTeamMessage(
        teamId: String,
        senderUsername: String,
        text: String,
        mediaType: ChatMediaType = ChatMediaType.TEXT,
        mediaPath: String? = null,
        durationSec: Int = 0
    ) {
        val clean = text.trim()
        if (mediaType == ChatMediaType.TEXT && clean.isBlank()) return
        if (mediaType != ChatMediaType.TEXT && mediaPath.isNullOrBlank()) return
        val existing = teamMessages(teamId).toMutableList()
        existing.add(
            TeamMessage(
                id = "m_${System.currentTimeMillis()}_${(100..999).random()}",
                senderUsername = senderUsername,
                text = clean,
                timestamp = System.currentTimeMillis(),
                mediaType = mediaType,
                mediaPath = mediaPath,
                durationSec = durationSec
            )
        )
        val arr = JSONArray()
        existing.takeLast(120).forEach { m ->
            arr.put(JSONObject().apply {
                put("id", m.id)
                put("sender", m.senderUsername)
                put("text", m.text)
                put("ts", m.timestamp)
                put("type", m.mediaType.name)
                put("mediaPath", m.mediaPath ?: "")
                put("durationSec", m.durationSec)
            })
        }
        putString("team_chat_$teamId", arr.toString())
        val teamName = getTeams().firstOrNull { it.id == teamId }?.name ?: "Team"
        val activitySummary = when (mediaType) {
            ChatMediaType.IMAGE -> "$senderUsername sent an image."
            ChatMediaType.VOICE -> "$senderUsername sent a voice note (${durationSec}s)."
            ChatMediaType.TEXT -> "$senderUsername: \"${clean.take(80)}\""
        }
        recordOrgUserActivity(
            actorUsername = senderUsername,
            title = "Team Chat in '$teamName'",
            detail = activitySummary,
            type = NotificationType.TEAM
        )
    }
}

fun extractLogicLabBlock(text: String): String? {
    val norm = text.replace("\r\n", "\n")
    val startFence = norm.indexOf("```logiclab")
    if (startFence < 0) return null
    val afterStart = norm.indexOf('\n', startFence)
    if (afterStart < 0) return null
    val endFence = norm.indexOf("```", afterStart + 1)
    val body = if (endFence > afterStart) norm.substring(afterStart + 1, endFence) else norm.substring(afterStart + 1)
    val trimmed = body.trim()
    return trimmed.takeIf { it.isNotEmpty() }
}

fun isValidCircuitDocument(text: String?): Boolean {
    if (text.isNullOrBlank()) return false
    val candidate = extractLogicLabBlock(text) ?: text
    return candidate.replace("\r\n", "\n").lineSequence().any { raw ->
        val t = raw.trim()
        t.startsWith("M|") || t.startsWith("N|")
    }
}

fun formatCircuitMarkdown(projectName: String, rawNetlist: String, author: String = "User"): String {
    val c = Circuit().apply {
        load(rawNetlist)
        settle()
    }
    val cleanTitle = projectName.ifBlank { "Untitled" }.replace("\r", " ").replace("\n", " ").trim()
    val cleanAuthor = author.ifBlank { "Guest" }.replace("\r", " ").replace("\n", " ").trim()
    val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm 'UTC'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    val dateStr = fmt.format(Date())

    fun fit(s: String, width: Int): String =
        if (s.length >= width) s.take(width) else s + " ".repeat(width - s.length)

    fun esc(s: String): String =
        s.replace("\r", " ").replace("\n", " ").replace("|", "\\|").replace("`", "'").trim().ifBlank { "-" }

    fun nodeDisplayName(node: Node): String {
        val base = node.label.trim()
        return if (base.isNotBlank()) "U${node.id} ($base)" else "U${node.id} (${node.kind.label})"
    }

    fun pinDesc(node: Node?, pinIdx: Int): String {
        if (node == null) return "NC"
        val ref = "U${node.id}"
        return when {
            node.kind.isIC -> when (pinIdx) {
                6 -> "$ref.7(GND)"
                13 -> "$ref.14(VCC)"
                else -> "$ref.${pinIdx + 1}"
            }
            node.kind.isSource -> "$ref.${node.label.ifBlank { node.kind.label }}"
            node.kind == Kind.BATTERY -> "$ref.${if (pinIdx == 0) "+" else "-"}"
            node.kind == Kind.LAMP -> "$ref.${if (pinIdx == 0) "+" else "-"}"
            else -> {
                val pName = Dim.pinName(node.kind, pinIdx)
                if (pName.isNotBlank()) "$ref.$pName" else "$ref.P${pinIdx + 1}"
            }
        }
    }

    fun pinHumanExplain(node: Node?, pinIdx: Int): String {
        if (node == null) return "Unconnected"
        val owner = nodeDisplayName(node)
        return when {
            node.kind.isIC -> {
                when (pinIdx) {
                    6 -> "$owner Pin 7 (GND 0V)"
                    13 -> "$owner Pin 14 (VCC +5V)"
                    else -> {
                        val units = unitsOf(node)
                        val unitIdx = units.indexOfFirst { u -> pinIdx in u.ins || pinIdx == u.out }
                        val roleLabel = when {
                            unitIdx >= 0 && units[unitIdx].out == pinIdx -> "Gate ${unitIdx + 1} Output"
                            unitIdx >= 0 -> {
                                val pos = units[unitIdx].ins.indexOf(pinIdx)
                                "Gate ${unitIdx + 1} Input ${if (pos == 0) "A" else "B"}"
                            }
                            else -> "Pin ${pinIdx + 1}"
                        }
                        "$owner Pin ${pinIdx + 1} ($roleLabel)"
                    }
                }
            }
            node.kind.isSource -> "$owner Output"
            node.kind == Kind.BATTERY -> "$owner ${if (pinIdx == 0) "+5V Positive" else "0V Negative"}"
            node.kind == Kind.LAMP -> "$owner ${if (pinIdx == 0) "Anode (+)" else "Cathode (-)"}"
            node.kind == Kind.RESISTOR -> "$owner Terminal ${pinIdx + 1}"
            else -> {
                val pName = Dim.pinName(node.kind, pinIdx)
                if (pName.isNotBlank()) "$owner $pName" else "$owner Pin ${pinIdx + 1}"
            }
        }
    }

    fun componentRoleExplanation(n: Node): String = when (n.kind) {
        Kind.SWITCH -> "Manual toggle switch; outputs HIGH (1) when ON or LOW (0) when OFF"
        Kind.BUTTON -> "Momentary push button; outputs HIGH (1) while pressed"
        Kind.CLOCK -> "Periodic clock pulse generator toggling between LOW (0) and HIGH (1)"
        Kind.GND -> "Constant 0V / Logic LOW (0) ground reference"
        Kind.BATTERY -> "DC voltage source (${formatValue(n.value)}V) powering Full-mode circuits"
        Kind.RESISTOR -> "Current-limiting resistor (${formatValue(n.value)} Ohm) protecting LEDs/loads"
        Kind.DIODE -> "PN junction diode conducting forward current above ~0.7V"
        Kind.NPN -> "NPN bipolar transistor (Base-Emitter > 0.7V switches Collector-Emitter)"
        Kind.PNP -> "PNP bipolar transistor conducting when Base is pulled ~0.7V below Emitter"
        Kind.SPST -> "Single-pole switch controlling current/signal flow"
        Kind.LAMP -> "Output indicator LED/Lamp; lights when driven safely above threshold"
        Kind.HEX -> "7-segment hexadecimal display decoding 4-bit inputs (0-F)"
        Kind.AND -> "7408 Quad 2-Input AND IC (output HIGH only when both inputs are HIGH)"
        Kind.OR -> "7432 Quad 2-Input OR IC (output HIGH when at least one input is HIGH)"
        Kind.NAND -> "7400 Quad 2-Input NAND IC (output LOW only when both inputs are HIGH)"
        Kind.NOR -> "7402 Quad 2-Input NOR IC (output HIGH only when both inputs are LOW)"
        Kind.XOR -> "7486 Quad 2-Input XOR IC (output HIGH when the two inputs differ)"
        Kind.XNOR -> "74266 Quad 2-Input XNOR IC (output HIGH when both inputs match)"
        Kind.NOT -> "7404 Hex Inverter IC (6 independent NOT gates inverting each input)"
        Kind.BUF -> "7407 Hex Buffer IC (6 non-inverting drivers passing input to output)"
    }

    fun isIcWiredForPower(ic: Node): Boolean {
        val hasVcc = c.wires.any { (it.a == ic.id && it.ap == 13) || (it.b == ic.id && it.bp == 13) }
        val hasGnd = c.wires.any { (it.a == ic.id && it.ap == 6) || (it.b == ic.id && it.bp == 6) }
        return hasVcc && hasGnd
    }

    val inputs = c.nodes.filter { it.kind.isSource || it.kind == Kind.SPST }
    val icsAndGates = c.nodes.filter { it.kind.isIC }
    val passivesAndPower = c.nodes.filter {
        it.kind == Kind.RESISTOR || it.kind == Kind.BATTERY || it.kind == Kind.GND ||
            it.kind == Kind.DIODE || it.kind == Kind.NPN || it.kind == Kind.PNP
    }
    val outputs = c.nodes.filter { it.kind == Kind.LAMP || it.kind == Kind.HEX }
    val litLamps = outputs.count { it.kind == Kind.LAMP && it.lit }
    val burntLamps = outputs.filter { it.kind == Kind.LAMP && it.burnt }
    val unpoweredIcs = if (c.mode1 == Mode.FULL) icsAndGates.filter { !isIcWiredForPower(it) } else emptyList()
    val conflictWires = c.wires.filter { it.conflict }
    val canonicalNetlist = (if (rawNetlist.isNotBlank()) rawNetlist else c.serialize())
        .replace("\r\n", "\n")
        .trimEnd()

    return buildString {
        appendLine("<!-- LOGICLAB_CAD_REV:2 -->")
        appendLine("# LOGICLAB SCHEMATIC // $cleanTitle")
        appendLine()
        appendLine("```text")
        appendLine("+--------------------------------------------------------------+")
        appendLine("| PROJECT  : ${fit(cleanTitle, 24)} MODE     : ${fit(c.mode1.name, 11)} |")
        appendLine("| AUTHOR   : ${fit(cleanAuthor, 24)} ELEMENTS : ${fit(c.nodes.size.toString(), 11)} |")
        appendLine("| SAVED    : ${fit(dateStr, 24)} NETS     : ${fit(c.wires.size.toString(), 11)} |")
        appendLine("| FORMAT   : ${fit("CAD-MD/1.0 (.md)", 24)} ENGINE   : ${fit("74xx/MNA", 11)} |")
        appendLine("+--------------------------------------------------------------+")
        appendLine("```")
        appendLine()
        appendLine("## CIRCUIT OVERVIEW & EXPLANATION")
        appendLine(
            if (c.mode1 == Mode.FULL) {
                "- **Simulation Mode (`FULL`)**: Physical 74xx DIP-14 TTL + DC electrical simulation. Each IC requires `+5V` on Pin 14 (`VCC`) and `0V` on Pin 7 (`GND`), and LEDs/lamps should be wired in series with a `330 Ohm` resistor to prevent overload."
            } else {
                "- **Simulation Mode (`NORMAL`)**: Ideal digital logic simulation. Signals are evaluated cleanly as `HIGH (1)` or `LOW (0)` without requiring external power supply rails."
            }
        )
        appendLine(
            "- **Design Summary**: Contains **${inputs.size}** input(s), **${icsAndGates.size}** logic IC(s), **${passivesAndPower.size}** power/passive part(s), and **${outputs.size}** output indicator(s) connected by **${c.wires.size}** wire(s)."
        )
        if (icsAndGates.isNotEmpty()) {
            appendLine("- **Logic Elements Used**:")
            icsAndGates.distinctBy { it.kind }.forEach { node ->
                appendLine("  - **${node.kind.chip.ifBlank { node.kind.label }}**: ${componentRoleExplanation(node)}.")
            }
        }
        val diagnostics = mutableListOf<String>()
        if (outputs.any { it.kind == Kind.LAMP }) {
            val totalLamps = outputs.count { it.kind == Kind.LAMP }
            diagnostics += "$litLamps of $totalLamps output lamp(s) currently LIT"
        }
        outputs.filter { it.kind == Kind.HEX }.forEach { hx ->
            diagnostics += "${nodeDisplayName(hx)} displays `0x${hx.hexVal.toString(16).uppercase()}`"
        }
        unpoweredIcs.forEach { ic ->
            diagnostics += "WARNING: ${nodeDisplayName(ic)} is UNPOWERED in FULL mode (connect Pin 14 to +5V VCC and Pin 7 to 0V GND)"
        }
        burntLamps.forEach { lamp ->
            diagnostics += "WARNING: ${nodeDisplayName(lamp)} is OVERLOADED (wire a 330 Ohm resistor in series to limit LED current)"
        }
        if (conflictWires.isNotEmpty()) {
            diagnostics += "WARNING: ${conflictWires.size} wire(s) show a signal/overload conflict"
        }
        if (c.nodes.isEmpty()) {
            diagnostics += "Empty schematic canvas (no components placed yet)"
        } else if (unpoweredIcs.isEmpty() && burntLamps.isEmpty() && conflictWires.isEmpty()) {
            diagnostics += "Electrical Check: OK (no unpowered ICs, overloads, or wire conflicts)"
        }
        appendLine("- **Live Status & Diagnostics**: ${diagnostics.joinToString("; ")}.")
        appendLine()
        appendLine("## BILL OF MATERIALS")
        appendLine("Each row documents a component on the schematic, its package/value, current logic or electrical state, and functional role.")
        appendLine()
        appendLine("| # | ID | TYPE | PKG / VAL | POS (X,Y) | ROT | LABEL | STATE | EXPLANATION |")
        appendLine("|---:|:--:|:-----|:----------|----------:|:---:|:------|:------|:------------|")
        if (c.nodes.isEmpty()) {
            appendLine("| - | - | EMPTY | - | - | - | - | - | No components placed |")
        } else {
            c.nodes.forEachIndexed { idx, n ->
                val pkgOrVal = when {
                    n.kind.isIC -> n.kind.chip
                    n.kind == Kind.BATTERY -> "${formatValue(n.value)}V"
                    n.kind == Kind.RESISTOR -> "${formatValue(n.value)}Ohm"
                    else -> n.kind.group.uppercase()
                }
                val stateStr = when {
                    n.kind.isSource || n.kind == Kind.SPST -> if (n.on) "HIGH(1)" else "LOW(0)"
                    n.kind == Kind.LAMP -> if (n.burnt) "OVERLOAD" else if (n.lit) "LIT(1)" else "OFF(0)"
                    n.kind == Kind.HEX -> "0x${n.hexVal.toString(16).uppercase()}"
                    n.kind.isIC -> if (c.mode1 == Mode.FULL && !isIcWiredForPower(n)) "NO_PWR" else "${unitsOf(n).size}G"
                    else -> "-"
                }
                appendLine(
                    "| ${idx + 1} | `U${n.id}` | ${n.kind.name} | `$pkgOrVal` | `${n.x.toInt()}, ${n.y.toInt()}` | ${n.rot * 90}deg | ${esc(n.label)} | `$stateStr` | ${esc(componentRoleExplanation(n))} |"
                )
            }
        }
        appendLine()
        appendLine("## NETLIST CONNECTIONS")
        appendLine("Each row traces a physical/logical wire from source pin to target pin (`HIGH` = active ~5V / logic 1, `LOW` = 0V / logic 0, `CONFLICT` = fault).")
        appendLine()
        appendLine("| WIRE | SOURCE PIN | -> | TARGET PIN | SIGNAL | PATH EXPLANATION |")
        appendLine("|-----:|:-----------|:--:|:-----------|:------:|:-----------------|")
        if (c.wires.isEmpty()) {
            appendLine("| - | - | -> | - | UNWIRED | No wires connected yet |")
        } else {
            c.wires.forEachIndexed { idx, w ->
                val a = c.byId(w.a)
                val b = c.byId(w.b)
                val sig = when {
                    w.conflict -> "CONFLICT"
                    w.high -> "HIGH"
                    else -> "LOW"
                }
                val pathDesc = "${pinHumanExplain(a, w.ap)} -> ${pinHumanExplain(b, w.bp)}"
                appendLine("| ${idx + 1} | `${pinDesc(a, w.ap)}` | -> | `${pinDesc(b, w.bp)}` | `$sig` | ${esc(pathDesc)} |")
            }
        }

        val inCount = c.nodes.count { it.kind.isSource || it.kind == Kind.SPST }
        val outCount = c.nodes.count { it.kind == Kind.LAMP || it.kind == Kind.HEX }
        if (inCount in 1..6 && outCount > 0) {
            val tt = buildTruthTable(c, page = 0, pageSize = 64)
            if (tt.error == null && tt.rows.isNotEmpty()) {
                appendLine()
                appendLine("## TRUTH TABLE SNAPSHOT")
                appendLine("Simulated input-to-output mapping across **${tt.rows.size}** combinations (`1` = HIGH / LIT, `0` = LOW / OFF, `X` = unpowered or fault).")
                appendLine()
                appendLine("| ${tt.heads.joinToString(" | ") { esc(it) }} |")
                appendLine("| ${tt.heads.joinToString(" | ") { ":---:" }} |")
                tt.rows.forEach { r ->
                    appendLine("| ${r.joinToString(" | ") { esc(it) }} |")
                }
            }
        }

        appendLine()
        appendLine("> **Pin & Signal Legend**: `HIGH (1)` = Active / +5V | `LOW (0)` = Inactive / 0V | `VCC` = Pin 14 (+5V) | `GND` = Pin 7 (0V) | `NC` = Not Connected.")
        appendLine()
        appendLine("<details>")
        appendLine("<summary>RAW CAD NETLIST DATA (USED BY LOGIC LAB TO RELOAD THIS FILE)</summary>")
        appendLine()
        appendLine("```logiclab")
        append(canonicalNetlist)
        appendLine()
        appendLine("```")
        appendLine()
        appendLine("</details>")
    }
}

fun formatShareKeyInput(input: String): String {
    val clean = input.uppercase().filter { it.isLetterOrDigit() }.take(8)
    return if (clean.length > 4) "${clean.substring(0, 4)}-${clean.substring(4)}" else clean
}

fun isValidEmail(email: String): Boolean {
    val t = email.trim()
    val at = t.indexOf('@')
    if (at <= 0 || at >= t.length - 3) return false
    val domain = t.substring(at + 1)
    val dot = domain.lastIndexOf('.')
    return dot > 0 && dot < domain.length - 1 && !t.contains(' ')
}

fun generateOtpCode(): String = (100000..999999).random().toString()

fun generateOrgKey(): String {
    val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    val raw = buildString { repeat(12) { append(alphabet.random()) } }
    return "${raw.substring(0, 4)}-${raw.substring(4, 8)}-${raw.substring(8, 12)}"
}

fun generateTeamKey(): String {
    val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    return buildString { repeat(4) { append(alphabet.random()) } }
}

class AppState {
    var screen by mutableStateOf("home")
    var name by mutableStateOf("")
    var tab by mutableStateOf(0)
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

/* ============================================================
 *  Demos and lessons (templates)
 * ============================================================ */
class Lesson(val name: String, val idea: String, val table: String, val key: String, val mode: Mode = Mode.NORMAL)

val lessons = listOf(
    Lesson("AND", "Output is 1 only when every input is 1.", "A B | Y\n0 0 | 0\n0 1 | 0\n1 0 | 0\n1 1 | 1", "AND"),
    Lesson("OR", "Output is 1 when at least one input is 1.", "A B | Y\n0 0 | 0\n0 1 | 1\n1 0 | 1\n1 1 | 1", "OR"),
    Lesson("NOT", "Flips the input: 0 becomes 1 and 1 becomes 0.", "A | Y\n0 | 1\n1 | 0", "NOT"),
    Lesson("XOR", "Output is 1 when the two inputs are different.", "A B | Y\n0 0 | 0\n0 1 | 1\n1 0 | 1\n1 1 | 0", "XOR"),
    Lesson("NAND", "An AND followed by a NOT. A universal gate.", "A B | Y\n0 0 | 1\n0 1 | 1\n1 0 | 1\n1 1 | 0", "NAND"),
    Lesson("NOR", "An OR followed by a NOT. Also universal.", "A B | Y\n0 0 | 1\n0 1 | 0\n1 0 | 0\n1 1 | 0", "NOR"),
    Lesson("XNOR", "Output is 1 when the two inputs are equal.", "A B | Y\n0 0 | 1\n0 1 | 0\n1 0 | 0\n1 1 | 1", "XNOR"),
    Lesson("Half adder", "Adds two bits. XOR gives the sum, AND gives the carry.", "A B | S C\n0 0 | 0 0\n0 1 | 1 0\n1 0 | 1 0\n1 1 | 0 1", "HALF"),
    Lesson(
        "Full adder", "Adds two bits plus a carry-in, using one XOR IC, one AND IC and one OR IC.",
        "A B Ci | S Co\n0 0 0 | 0 0\n0 0 1 | 1 0\n0 1 0 | 1 0\n0 1 1 | 0 1\n1 0 0 | 1 0\n1 0 1 | 0 1\n1 1 0 | 0 1\n1 1 1 | 1 1", "FULLADD"
    ),
    Lesson(
        "SR latch", "Two NOR gates of one 7402 remember a bit. Pulse S to set Q, pulse R to reset it.",
        "S R | Q\n0 0 | hold\n1 0 | 1\n0 1 | 0\n1 1 | invalid", "SR"
    ),
    Lesson(
        "LED + resistor", "A battery, a resistor and an LED in a closed loop. The resistor limits the current.",
        "Battery+ -> R -> LED+\nLED- -> GND\nBattery- -> GND", "LEDRES", Mode.FULL
    ),
    Lesson(
        "Transistor switch", "A small base current turns the NPN on, so the LED lights. Flip the switch to test it.",
        "Switch -> Rb -> B\nBattery+ -> R -> LED -> C\nE -> GND", "NPNSW", Mode.FULL
    ),
    Lesson(
        "Powered AND IC", "In Full mode an IC needs power: Battery+ to pin 14 (VCC) and GND to pin 7.",
        "VCC (14) = Battery+\nGND (7) = GND\nA, B = pins 1, 2\nY = pin 3", "POWAND", Mode.FULL
    ),Lesson(
            "Powered AND IC With SWP2", "In Full-mode an IC using 2-pin switches with 330Ω pull-down resistors to GND.",
    "5V -> SPST -> IC In\nIC In -> 330Ω -> GND\nVCC (14) = 5V, GND (7) = GND", "POWANDSWP2", Mode.FULL
    )
)

/** Pin numbers for ICs are 1-based (as printed on a real chip); other parts use 0-based pin indexes. */
private fun Circuit.wire(a: Node, ap: Int, b: Node, bp: Int) {
    connect(a, if (a.kind.isIC) ap - 1 else ap, b, if (b.kind.isIC) bp - 1 else bp)
}

fun buildDemo(c: Circuit, key: String) {
    c.clearAll()
    c.mode1 = lessons.firstOrNull { it.key == key }?.mode ?: Mode.NORMAL
    when (key) {
        "HALF" -> {
            val a = c.add(Kind.SWITCH, 10f, 60f, "A")
            val b = c.add(Kind.SWITCH, 10f, 200f, "B")
            val x = c.add(Kind.XOR, 120f, 0f)
            val n = c.add(Kind.AND, 120f, 150f)
            val s = c.add(Kind.LAMP, 270f, 50f, "Sum")
            val co = c.add(Kind.LAMP, 270f, 200f, "Carry")
            c.wire(a, 0, x, 1); c.wire(b, 0, x, 2)
            c.wire(a, 0, n, 1); c.wire(b, 0, n, 2)
            c.wire(x, 3, s, 0); c.wire(n, 3, co, 0)
        }
        "FULLADD" -> {
            val a = c.add(Kind.SWITCH, 10f, 20f, "A")
            val b = c.add(Kind.SWITCH, 10f, 110f, "B")
            val ci = c.add(Kind.SWITCH, 10f, 210f, "Cin")
            val xr = c.add(Kind.XOR, 110f, 0f)
            val an = c.add(Kind.AND, 110f, 160f)
            val orr = c.add(Kind.OR, 260f, 90f)
            val s = c.add(Kind.LAMP, 380f, 20f, "Sum")
            val co = c.add(Kind.LAMP, 380f, 130f, "Cout")
            c.wire(a, 0, xr, 1); c.wire(b, 0, xr, 2)
            c.wire(xr, 3, xr, 4); c.wire(ci, 0, xr, 5)
            c.wire(xr, 6, s, 0)
            c.wire(a, 0, an, 1); c.wire(b, 0, an, 2)
            c.wire(xr, 3, an, 4); c.wire(ci, 0, an, 5)
            c.wire(an, 3, orr, 1); c.wire(an, 6, orr, 2)
            c.wire(orr, 3, co, 0)
        }
        "SR" -> {
            val r = c.add(Kind.SWITCH, 10f, 20f, "R")
            val s = c.add(Kind.SWITCH, 10f, 170f, "S")
            val ic = c.add(Kind.NOR, 120f, 20f)
            val q = c.add(Kind.LAMP, 270f, 20f, "Q")
            val qb = c.add(Kind.LAMP, 270f, 170f, "Q'")
            c.wire(r, 0, ic, 1); c.wire(ic, 6, ic, 2)
            c.wire(s, 0, ic, 4); c.wire(ic, 3, ic, 5)
            c.wire(ic, 3, q, 0); c.wire(ic, 6, qb, 0)
        }
        "NOT", "BUF" -> {
            val a = c.add(Kind.SWITCH, 10f, 60f, "A")
            val g = c.add(Kind.valueOf(key), 130f, 30f)
            val l = c.add(Kind.LAMP, 290f, 70f, "Y")
            c.wire(a, 0, g, 1); c.wire(g, 2, l, 0)
        }
        "LEDRES" -> {
            val bat = c.add(Kind.BATTERY, 10f, 60f, "5V")
            val r = c.add(Kind.RESISTOR, 110f, 40f, "R")
            val led = c.add(Kind.LAMP, 230f, 28f, "LED")
            val gnd = c.add(Kind.GND, 120f, 140f)
            c.wire(bat, 0, r, 0); c.wire(r, 1, led, 0)
            c.wire(led, 1, gnd, 0); c.wire(bat, 1, gnd, 0)
        }
        "NPNSW" -> {
            val bat = c.add(Kind.BATTERY, 10f, 200f, "5V")
            val gnd = c.add(Kind.GND, 130f, 250f)
            val sw = c.add(Kind.SWITCH, 10f, 90f, "IN")
            val rb = c.add(Kind.RESISTOR, 96f, 100f, "Rb"); rb.value = 10000f
            val tr = c.add(Kind.NPN, 190f, 80f)
            val rl = c.add(Kind.RESISTOR, 270f, 0f, "R"); rl.value = 330f
            val led = c.add(Kind.LAMP, 290f, 60f, "LED")
            c.wire(sw, 0, rb, 0); c.wire(rb, 1, tr, 0)
            c.wire(bat, 0, rl, 0); c.wire(rl, 1, led, 0)
            c.wire(led, 1, tr, 1); c.wire(tr, 2, gnd, 0)
            c.wire(bat, 1, gnd, 0)
        }
        "POWAND" -> {
            val bat = c.add(Kind.BATTERY, 10f, 190f, "5V")
            val gnd = c.add(Kind.GND, 100f, 270f)
            val a = c.add(Kind.SWITCH, 10f, 20f, "A")
            val b = c.add(Kind.SWITCH, 10f, 100f, "B")
            val ic = c.add(Kind.AND, 130f, 0f)
            val rl = c.add(Kind.RESISTOR, 260f, 60f, "R"); rl.value = 330f
            val led = c.add(Kind.LAMP, 350f, 48f, "Y")
            c.wire(a, 0, ic, 1); c.wire(b, 0, ic, 2)
            c.wire(bat, 0, ic, 14); c.wire(ic, 7, gnd, 0); c.wire(bat, 1, gnd, 0)
            c.wire(ic, 3, rl, 0); c.wire(rl, 1, led, 0); c.wire(led, 1, gnd, 0)
        }
        "POWANDSWP2" -> {
        val bat = c.add(Kind.BATTERY, 10f, 240f, "5V")
        val gnd = c.add(Kind.GND, 150f, 310f)
        val a = c.add(Kind.SPST, 10f, 20f, "A")
        val b = c.add(Kind.SPST, 10f, 110f, "B")
        val ra = c.add(Kind.RESISTOR, 105f, 22f, "Ra"); ra.value = 330f
        val rb = c.add(Kind.RESISTOR, 105f, 112f, "Rb"); rb.value = 330f
        val ic = c.add(Kind.AND, 210f, 30f)
        val rl = c.add(Kind.RESISTOR, 340f, 90f, "R"); rl.value = 330f
        val led = c.add(Kind.LAMP, 435f, 78f, "Y")
        c.wire(bat, 0, ic, 14)   // Battery + -> IC Pin 14 (VCC)
        c.wire(ic, 7, gnd, 0)    // IC Pin 7 (GND) -> GND
        c.wire(bat, 1, gnd, 0)   // Battery - -> GND

        // 2. Wire Switch A: 5V -> Switch A -> IC Pin 1, plus Pull-down Ra -> GND
        c.wire(bat, 0, a, 0)     // Battery + -> SPST A left pin
        c.wire(a, 1, ic, 1)      // SPST A right pin -> IC Pin 1 (In)
        c.wire(a, 1, ra, 0)      // SPST A right pin -> Pull-down Ra left
        c.wire(ra, 1, gnd, 0)    // Pull-down Ra right -> GND

        // 3. Wire Switch B: 5V -> Switch B -> IC Pin 2, plus Pull-down Rb -> GND
        c.wire(bat, 0, b, 0)     // Battery + -> SPST B left pin
        c.wire(b, 1, ic, 2)      // SPST B right pin -> IC Pin 2 (In)
        c.wire(b, 1, rb, 0)      // SPST B right pin -> Pull-down Rb left
        c.wire(rb, 1, gnd, 0)    // Pull-down Rb right -> GND

        // 4. Wire Output: IC Pin 3 -> 330Ω -> LED -> GND
        c.wire(ic, 3, rl, 0)
        c.wire(rl, 1, led, 0)
        c.wire(led, 1, gnd, 0)
    }
        else -> { // AND OR NAND NOR XOR XNOR
            val k = Kind.valueOf(key)
            val a = c.add(Kind.SWITCH, 10f, 30f, "A")
            val b = c.add(Kind.SWITCH, 10f, 170f, "B")
            val g = c.add(k, 130f, 30f)
            val l = c.add(Kind.LAMP, 290f, 80f, "Y")
            c.wire(a, 0, g, 1); c.wire(b, 0, g, 2); c.wire(g, 3, l, 0)
        }
    }
    c.settle()
}

/* ============================================================
 *  Truth table
 * ============================================================ */
@Immutable
class TTResult(val error: String?, val heads: List<String>, val nIn: Int, val rows: List<List<String>>, val totalRows: Int = 0)
fun buildTruthTable(
    c: Circuit,
    page: Int = 0,
    pageSize: Int = 64,
    s: AppStrings = EnStrings
): TTResult {
    val ins = c.nodes.filter { it.kind.isSource || it.kind == Kind.SPST }
    val outs = c.nodes.filter { it.kind == Kind.LAMP || it.kind == Kind.HEX }
    if (ins.isEmpty() || outs.isEmpty())
        return TTResult(s.truthTableNeedIo, emptyList(), 0, emptyList())
    if (ins.size > 11)
        return TTResult(s.truthTableMaxInputs(ins.size), emptyList(), 0, emptyList())

    val totalRows = 1 shl ins.size
    val startMask = (page * pageSize).coerceIn(0, totalRows)
    val endMask = (startMask + pageSize).coerceIn(startMask, totalRows)

    val inNames = ins.mapIndexed { i, n -> n.label.ifBlank { ('A' + i).toString() } }
    val outNames = outs.mapIndexed { i, n -> n.label.ifBlank { "Y${i + 1}" } }
    val saved = ins.map { it.on }
    val rows = ArrayList<List<String>>(endMask - startMask)

    for (mask in startMask until endMask) {
        ins.forEachIndexed { i, n -> n.on = ((mask shr (ins.size - 1 - i)) and 1) == 1 }
        c.settle()
        val row = ins.map { if (it.on) "1" else "0" } +
                outs.map {
                    if (it.kind == Kind.HEX) it.hexVal.toString(16).uppercase()
                    else if (it.lit) "1" else "0"
                }
        rows.add(row)
    }

    ins.forEachIndexed { i, n -> n.on = saved[i] }
    c.settle()
    return TTResult(null, inNames + outNames, ins.size, rows, totalRows)
}
