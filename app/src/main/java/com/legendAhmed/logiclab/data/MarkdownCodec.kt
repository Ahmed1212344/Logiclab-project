package com.legendAhmed.logiclab.data

import com.legendAhmed.logiclab.core.model.Dim
import com.legendAhmed.logiclab.core.model.Kind
import com.legendAhmed.logiclab.core.model.Mode
import com.legendAhmed.logiclab.core.model.Node
import com.legendAhmed.logiclab.core.model.formatValue
import com.legendAhmed.logiclab.core.model.unitsOf
import com.legendAhmed.logiclab.core.simulation.Circuit
import com.legendAhmed.logiclab.core.simulation.buildTruthTable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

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
        Kind.D_FF -> "Rising-edge D Flip-Flop storing D on ↑CLK with async active-HIGH CLR"
        Kind.T_FF -> "Rising-edge T Flip-Flop toggling Q when T=1 on ↑CLK with async active-HIGH CLR"
        Kind.JK_FF -> "Rising-edge JK Flip-Flop (Hold, Set, Reset, Toggle) with async active-HIGH CLR"
        Kind.BC -> "RAM Binary Cell: SEL + R/W (1=Read, 0=Write) controls 1-bit storage"
        Kind.DEC24 -> "2×4 active-HIGH Decoder with Enable (EN) selecting one word line W0..W3"
        Kind.ROM24 -> "2×4 fixed fuse-matrix ROM outputting A3..A0"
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
