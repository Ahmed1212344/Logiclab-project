package com.legendAhmed.logiclab.core.simulation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import com.legendAhmed.logiclab.core.model.CopiedGroup
import com.legendAhmed.logiclab.core.model.CopiedNodeTemplate
import com.legendAhmed.logiclab.core.model.CopiedWireTemplate
import com.legendAhmed.logiclab.core.model.Dim
import com.legendAhmed.logiclab.core.model.GateUnit
import com.legendAhmed.logiclab.core.model.Kind
import com.legendAhmed.logiclab.core.model.Mode
import com.legendAhmed.logiclab.core.model.Node
import com.legendAhmed.logiclab.core.model.ROM24_TABLE
import com.legendAhmed.logiclab.core.model.Role
import com.legendAhmed.logiclab.core.model.Wire
import com.legendAhmed.logiclab.core.model.defaultValue
import com.legendAhmed.logiclab.core.model.evalGate
import com.legendAhmed.logiclab.core.model.unitsOf
import com.legendAhmed.logiclab.data.extractLogicLabBlock
import com.legendAhmed.logiclab.data.formatCircuitMarkdown
import kotlin.math.abs
import kotlin.math.max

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
        n.memState = template.memState
        if (template.kind.isIC && template.roles.size == 14) {
            for (i in 0 until 14) n.roles[i] = template.roles[i]
        }
        nodes.add(n)
        nodeMap[n.id] = n
        settle()
        return n
    }

    fun captureSelection(ids: Set<Int>): CopiedGroup? {
        if (ids.isEmpty()) return null
        val selectedNodes = nodes.filter { it.id in ids }
        if (selectedNodes.isEmpty()) return null
        val minX = selectedNodes.minOf { it.x }
        val maxX = selectedNodes.maxOf { it.x + Dim.rw(it) }
        val minY = selectedNodes.minOf { it.y }
        val maxY = selectedNodes.maxOf { it.y + Dim.rh(it) }
        val cx = (minX + maxX) / 2f
        val cy = (minY + maxY) / 2f
        val indexById = HashMap<Int, Int>(selectedNodes.size)
        val nodeTemplates = selectedNodes.mapIndexed { idx, nd ->
            indexById[nd.id] = idx
            CopiedNodeTemplate(
                kind = nd.kind,
                dx = nd.x - cx,
                dy = nd.y - cy,
                rot = nd.rot,
                label = nd.label,
                on = nd.on,
                value = nd.value,
                roles = if (nd.kind.isIC) nd.roles.toList() else emptyList(),
                memState = nd.memState
            )
        }
        val wireTemplates = wires.mapNotNull { w ->
            val ai = indexById[w.a] ?: return@mapNotNull null
            val bi = indexById[w.b] ?: return@mapNotNull null
            CopiedWireTemplate(ai, w.ap, bi, w.bp)
        }
        return CopiedGroup(nodeTemplates, wireTemplates)
    }

    fun pasteGroup(group: CopiedGroup, centerWorld: Offset): List<Node> {
        if (group.nodes.isEmpty()) return emptyList()
        val created = ArrayList<Node>(group.nodes.size)
        for (tpl in group.nodes) {
            val n = Node(
                id = nextId++,
                kind = tpl.kind,
                x = centerWorld.x + tpl.dx,
                y = centerWorld.y + tpl.dy,
                label = tpl.label
            )
            n.rot = tpl.rot
            n.on = tpl.on
            n.value = tpl.value
            n.memState = tpl.memState
            if (tpl.kind.isIC && tpl.roles.size == 14) {
                for (i in 0 until 14) n.roles[i] = tpl.roles[i]
            }
            nodes.add(n)
            nodeMap[n.id] = n
            created.add(n)
        }
        for (wt in group.wires) {
            val a = created.getOrNull(wt.aIndex)
            val b = created.getOrNull(wt.bIndex)
            if (a != null && b != null) {
                connect(a, wt.ap, b, wt.bp)
            }
        }
        settle()
        return created
    }

    fun byId(id: Int): Node? = nodeMap[id]

    fun remove(n: Node) {
        wires.removeAll { it.a == n.id || it.b == n.id }
        nodes.remove(n)
        nodeMap.remove(n.id)
    }

    fun removeAll(ids: Set<Int>) {
        if (ids.isEmpty()) return
        wires.removeAll { it.a in ids || it.b in ids }
        nodes.removeAll { it.id in ids }
        ids.forEach { nodeMap.remove(it) }
    }

    fun clearAll() {
        wires.clear()
        nodes.clear()
        nodeMap.clear()
        nextId = 1
    }

    fun hasFullParts(): Boolean = nodes.any { it.kind.fullOnly }

    /** NORMAL disables VCC/GND pins, FULL enables them. */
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
        val ffs = nodes.filter { it.kind.isFlipFlop }
        val bcs = nodes.filter { it.kind == Kind.BC }
        val decs = nodes.filter { it.kind == Kind.DEC24 }
        val roms = nodes.filter { it.kind == Kind.ROM24 }

        val high = HashSet<Int>()
        fun isHigh(node: Node, pin: Int): Boolean = high.contains(nets.find(key(node.id, pin)))

        fun rebuildHighSet() {
            high.clear()
            for (n in nodes) {
                when {
                    n.kind.isSource && n.on -> high.add(nets.find(key(n.id, 0)))
                    n.kind.isIC -> {
                        val us = units[n]!!
                        for (u in us) if (n.memo[u.out]) high.add(nets.find(key(n.id, u.out)))
                    }
                    n.kind == Kind.D_FF || n.kind == Kind.T_FF -> {
                        if (n.memState == 1) high.add(nets.find(key(n.id, 3)))
                        else high.add(nets.find(key(n.id, 4)))
                    }
                    n.kind == Kind.JK_FF -> {
                        if (n.memState == 1) high.add(nets.find(key(n.id, 4)))
                        else high.add(nets.find(key(n.id, 5)))
                    }
                    n.kind == Kind.BC -> {
                        if (n.memo[3]) high.add(nets.find(key(n.id, 3)))
                    }
                    n.kind == Kind.DEC24 -> {
                        for (p in 3..6) if (n.memo[p]) high.add(nets.find(key(n.id, p)))
                    }
                    n.kind == Kind.ROM24 -> {
                        for (p in 4..7) if (n.memo[p]) high.add(nets.find(key(n.id, p)))
                    }
                }
            }
        }

        fun settleCombinationalAndClears(): Boolean {
            var clearedAny = false
            rebuildHighSet()
            for (iter in 0 until 100) {
                var changed = false
                for (n in ics) {
                    val us = units[n]!!
                    for (u in us) {
                        val v = evalGate(n.kind, u.ins) { isHigh(n, it) }
                        if (v != n.memo[u.out]) {
                            n.memo[u.out] = v
                            changed = true
                            rebuildHighSet()
                        }
                    }
                }
                for (d in decs) {
                    val en = isHigh(d, 2)
                    val sel = (if (isHigh(d, 0)) 2 else 0) or (if (isHigh(d, 1)) 1 else 0)
                    for (w in 0..3) {
                        val v = en && (w == sel)
                        if (v != d.memo[3 + w]) {
                            d.memo[3 + w] = v
                            changed = true
                            rebuildHighSet()
                        }
                    }
                }
                for (r in roms) {
                    for (b in 0..3) {
                        var v = false
                        val bitMask = 1 shl (3 - b)
                        for (w in 0..3) {
                            if (isHigh(r, w) && (ROM24_TABLE[w] and bitMask) != 0) {
                                v = true
                                break
                            }
                        }
                        if (v != r.memo[4 + b]) {
                            r.memo[4 + b] = v
                            changed = true
                            rebuildHighSet()
                        }
                    }
                }
                for (bc in bcs) {
                    val sel = isHigh(bc, 1)
                    val rw = isHigh(bc, 2) // 1 = Read, 0 = Write
                    if (sel && !rw) {
                        val nextBit = if (isHigh(bc, 0)) 1 else 0
                        if (nextBit != bc.memState) {
                            bc.memState = nextBit
                            changed = true
                        }
                    }
                    val outVal = sel && rw && bc.memState == 1
                    if (outVal != bc.memo[3]) {
                        bc.memo[3] = outVal
                        changed = true
                        rebuildHighSet()
                    }
                }
                for (ff in ffs) {
                    val clrPin = if (ff.kind == Kind.JK_FF) 3 else 2
                    if (isHigh(ff, clrPin) && ff.memState != 0) {
                        ff.memState = 0
                        clearedAny = true
                        changed = true
                        rebuildHighSet()
                    }
                }
                if (!changed) break
            }
            return clearedAny
        }

        settleCombinationalAndClears()

        // Multi-round rising-edge evaluation: snapshots inputs across all FFs that see an edge
        // simultaneously (accurate synchronous shift registers & counters) while also propagating
        // subsequent edges down ripple-counter chains and async MOD-N resets in one settle().
        if (ffs.isNotEmpty()) {
            // Sync initial clock levels on newly added/loaded FFs before detecting edges
            // so steady-state Q'=1 signals do not trigger spurious power-on ripple toggles.
            for (ff in ffs) {
                if (!ff.clkBootstrapped) {
                    val clkPin = if (ff.kind == Kind.JK_FF) 2 else 1
                    ff.prevClk = isHigh(ff, clkPin)
                    ff.clkBootstrapped = true
                }
            }
            val prevMap = HashMap<Int, Boolean>(ffs.size)
            for (ff in ffs) prevMap[ff.id] = ff.prevClk

            val maxRounds = ffs.size + 4
            for (round in 0 until maxRounds) {
                val updates = ArrayList<Pair<Node, Int>>()
                var anyEdge = false
                for (ff in ffs) {
                    val clkPin = if (ff.kind == Kind.JK_FF) 2 else 1
                    val clrPin = if (ff.kind == Kind.JK_FF) 3 else 2
                    val clkHigh = isHigh(ff, clkPin)
                    val wasHigh = prevMap[ff.id] ?: false
                    val rising = !wasHigh && clkHigh
                    prevMap[ff.id] = clkHigh
                    if (rising) {
                        anyEdge = true
                        val nextBit = if (isHigh(ff, clrPin)) {
                            0
                        } else when (ff.kind) {
                            Kind.D_FF -> if (isHigh(ff, 0)) 1 else 0
                            Kind.T_FF -> if (isHigh(ff, 0)) 1 - ff.memState else ff.memState
                            Kind.JK_FF -> {
                                val j = isHigh(ff, 0)
                                val k = isHigh(ff, 1)
                                when {
                                    j && k -> 1 - ff.memState
                                    j -> 1
                                    k -> 0
                                    else -> ff.memState
                                }
                            }
                            else -> ff.memState
                        }
                        updates.add(ff to nextBit)
                    }
                }
                if (!anyEdge) break
                for ((ff, nextBit) in updates) ff.memState = nextBit
                val clearedAny = settleCombinationalAndClears()
                if (clearedAny) {
                    // Resync clock history so async CLR transitions cannot trigger spurious ripple edges.
                    for (ff in ffs) {
                        val clkPin = if (ff.kind == Kind.JK_FF) 2 else 1
                        prevMap[ff.id] = isHigh(ff, clkPin)
                    }
                }
            }

            for (ff in ffs) {
                val clkPin = if (ff.kind == Kind.JK_FF) 2 else 1
                ff.prevClk = isHigh(ff, clkPin)
            }
        }

        for (n in nodes) {
            for (i in n.hi.indices) n.hi[i] = isHigh(n, i)
            n.lit = n.kind == Kind.LAMP && n.hi[0]
            n.burnt = false
            if (n.kind == Kind.HEX) n.hexVal = hexOf(n)
        }
        val drivenHigh = HashSet<Int>()
        val drivenLow = HashSet<Int>()
        fun recordDriver(node: Node, pin: Int, isOn: Boolean) {
            val r = nets.find(key(node.id, pin))
            if (isOn) drivenHigh.add(r) else drivenLow.add(r)
        }
        for (n in nodes) {
            when {
                n.kind.isSource -> recordDriver(n, 0, n.on)
                n.kind.isIC -> {
                    val us = units[n]!!
                    for (u in us) recordDriver(n, u.out, n.memo[u.out])
                }
                n.kind == Kind.D_FF || n.kind == Kind.T_FF -> {
                    recordDriver(n, 3, n.memState == 1)
                    recordDriver(n, 4, n.memState == 0)
                }
                n.kind == Kind.JK_FF -> {
                    recordDriver(n, 4, n.memState == 1)
                    recordDriver(n, 5, n.memState == 0)
                }
                n.kind == Kind.BC -> {
                    // Only drive when selected for read; otherwise Hi-Z for column OR bus.
                    if (isHigh(n, 1) && isHigh(n, 2)) recordDriver(n, 3, n.memo[3])
                }
                n.kind == Kind.DEC24 -> for (p in 3..6) recordDriver(n, p, n.memo[p])
                n.kind == Kind.ROM24 -> for (p in 4..7) recordDriver(n, p, n.memo[p])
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
            if (n.kind.isStatefulBlock && n.memState != 0) {
                appendLine("B|${n.id}|${n.memState}")
            }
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
                "B" -> {
                    if (p.size >= 3) {
                        val id = p[1].toIntOrNull()
                        val st = p[2].toIntOrNull()
                        if (id != null && st != null) {
                            nodeMap[id]?.let { it.memState = st and 1 }
                        }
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
