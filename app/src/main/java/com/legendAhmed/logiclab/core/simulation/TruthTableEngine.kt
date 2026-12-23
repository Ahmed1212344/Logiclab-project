package com.legendAhmed.logiclab.core.simulation

import androidx.compose.runtime.Immutable
import com.legendAhmed.logiclab.core.localization.AppStrings
import com.legendAhmed.logiclab.core.localization.EnStrings
import com.legendAhmed.logiclab.core.model.Kind
import java.math.BigInteger
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@Immutable
class TTResult(
    val error: String?,
    val heads: List<String>,
    val nIn: Int,
    val rows: List<List<String>>,
    val totalRows: BigInteger = BigInteger.ZERO
)

fun formatBigCount(value: BigInteger): String {
    val raw = value.toString()
    return if (raw.length <= 12) {
        DecimalFormat("#,###", DecimalFormatSymbols(Locale.US)).format(value)
    } else {
        val lead = raw.first()
        val frac = raw.drop(1).take(2).padEnd(2, '0')
        "$lead.${frac}e${raw.length - 1}"
    }
}

/**
 * Generates paged 2^n truth-table rows on demand using BigInteger without any input-count ceiling.
 */
fun buildTruthTable(
    c: Circuit,
    page: BigInteger = BigInteger.ZERO,
    pageSize: Int = 64,
    s: AppStrings = EnStrings
): TTResult {
    val ins = c.nodes.filter { it.kind.isSource || it.kind == Kind.SPST }
    val outs = c.nodes.filter { it.kind == Kind.LAMP || it.kind == Kind.HEX }
    if (ins.isEmpty() || outs.isEmpty()) {
        return TTResult(s.truthTableNeedIo, emptyList(), 0, emptyList())
    }

    val safePageSize = pageSize.coerceAtLeast(1)
    val totalRows = BigInteger.ONE.shiftLeft(ins.size)
    val pageSizeBig = BigInteger.valueOf(safePageSize.toLong())
    val startMask = page.max(BigInteger.ZERO).multiply(pageSizeBig).min(totalRows)
    val endMask = startMask.add(pageSizeBig).min(totalRows)
    val rowCount = endMask.subtract(startMask).toInt().coerceAtLeast(0)

    val inNames = ins.mapIndexed { i, n ->
        n.label.ifBlank { if (i < 26) ('A' + i).toString() else "X${i + 1}" }
    }
    val outNames = outs.mapIndexed { i, n -> n.label.ifBlank { "Y${i + 1}" } }
    val saved = ins.map { it.on }
    val savedBlocks = c.nodes.filter { it.kind.isStatefulBlock }.map { Triple(it, it.memState, it.prevClk) }
    val rows = ArrayList<List<String>>(rowCount)

    for (offset in 0 until rowCount) {
        val mask = startMask.add(BigInteger.valueOf(offset.toLong()))
        ins.forEachIndexed { i, n -> n.on = mask.testBit(ins.size - 1 - i) }
        c.settle()
        val row = ins.map { if (it.on) "1" else "0" } +
            outs.map {
                if (it.kind == Kind.HEX) it.hexVal.toString(16).uppercase()
                else if (it.lit) "1" else "0"
            }
        rows.add(row)
    }

    ins.forEachIndexed { i, n -> n.on = saved[i] }
    savedBlocks.forEach { (node, st, prev) ->
        node.memState = st
        node.prevClk = prev
    }
    c.settle()
    return TTResult(null, inNames + outNames, ins.size, rows, totalRows)
}

fun buildTruthTable(
    c: Circuit,
    page: Int,
    pageSize: Int = 64,
    s: AppStrings = EnStrings
): TTResult = buildTruthTable(c, BigInteger.valueOf(page.toLong()), pageSize, s)
