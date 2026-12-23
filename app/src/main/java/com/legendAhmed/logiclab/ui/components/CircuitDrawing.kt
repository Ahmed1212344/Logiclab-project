package com.legendAhmed.logiclab.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.core.model.Dim
import com.legendAhmed.logiclab.core.model.Kind
import com.legendAhmed.logiclab.core.model.Mode
import com.legendAhmed.logiclab.core.model.Node
import com.legendAhmed.logiclab.core.model.ROM24_TABLE
import com.legendAhmed.logiclab.core.model.Role
import com.legendAhmed.logiclab.core.model.formatValue
import com.legendAhmed.logiclab.core.simulation.Circuit
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.LampOn
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont
import com.legendAhmed.logiclab.ui.theme.UiFont
import kotlin.math.abs
import kotlin.math.max

/* ============================ Canvas & Circuit Drawing ============================ */

private val WIRE_STROKE = Stroke(width = 3.0f, cap = StrokeCap.Butt)
private val WIRE_DASHED_STROKE = Stroke(
    width = 3.0f,
    cap = StrokeCap.Butt,
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
)
private val STROKE_NOTCH = Stroke(1.4f)
private val STROKE_BADGE = Stroke(1.2f)
private val STROKE_NC = Stroke(1.4f)
private val STROKE_OUT_PIN = Stroke(1.6f)
private val CORNER_4 = CornerRadius(4f)
private val CORNER_3 = CornerRadius(3f)
private val CORNER_2 = CornerRadius(2f)
private val scratchPath = Path()

fun bez(a: Offset, da: Pair<Int, Int>, b: Offset, db: Pair<Int, Int>): List<Offset> {
    val dist = max(40f, max(abs(b.x - a.x), abs(b.y - a.y)) / 2f)
    return listOf(
        a,
        Offset(a.x + da.first * dist, a.y + da.second * dist),
        Offset(b.x + db.first * dist, b.y + db.second * dist),
        b
    )
}

fun bezAt(c: List<Offset>, t: Float): Offset {
    val u = 1f - t
    return c[0] * (u * u * u) + c[1] * (3f * u * u * t) + c[2] * (3f * u * t * t) + c[3] * (t * t * t)
}

fun DrawScope.drawWire(
    a: Offset,
    da: Pair<Int, Int>,
    b: Offset,
    db: Pair<Int, Int>,
    on: Boolean,
    conflict: Boolean,
    pal: Pal,
    dashed: Boolean = false
) {
    val dist = max(40f, max(abs(b.x - a.x), abs(b.y - a.y)) / 2f)
    val c1x = a.x + da.first * dist
    val c1y = a.y + da.second * dist
    val c2x = b.x + db.first * dist
    val c2y = b.y + db.second * dist
    val path = scratchPath.apply {
        reset()
        moveTo(a.x, a.y)
        cubicTo(c1x, c1y, c2x, c2y, b.x, b.y)
    }
    val style = if (dashed) WIRE_DASHED_STROKE else WIRE_STROKE
    val wireColor = when {
        dashed -> pal.primary
        conflict -> pal.signalError
        on -> pal.signalHigh
        else -> pal.low
    }
    drawPath(path, wireColor, style = style)
}

/** Text is drawn inside the zoom transform, so its size is given in world dp. align: -1 left, 0 center, 1 right. */
fun DrawScope.drawLabel(
    tm: TextMeasurer,
    text: String,
    anchor: Offset,
    size: Float,
    color: Color,
    align: Int = 0,
    bold: Boolean = true,
    mono: Boolean = false
) {
    val style = TextStyle(
        color = color,
        fontSize = (size / (density * fontScale)).sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        fontFamily = if (mono) TechMonoFont else UiFont
    )
    val r = tm.measure(text, style)
    val x = when (align) {
        -1 -> anchor.x
        1 -> anchor.x - r.size.width
        else -> anchor.x - r.size.width / 2f
    }
    drawText(r, topLeft = Offset(x, anchor.y - r.size.height / 2f))
}

val SEGMENTS = intArrayOf(63, 6, 91, 79, 102, 109, 125, 7, 127, 111, 119, 124, 57, 94, 121, 113)

fun DrawScope.drawNode(n: Node, c: Circuit, tm: TextMeasurer, pal: Pal, selected: Boolean) {
    val k = n.kind
    val w = Dim.w(k)
    val h = Dim.h(k)
    val rw = Dim.rw(n)
    val rh = Dim.rh(n)
    val ox = n.x + (rw - w) / 2f
    val oy = n.y + (rh - h) / 2f
    val tl = Offset(ox, oy)
    val center = Offset(ox + w / 2f, oy + h / 2f)
    val border = if (selected) pal.primary else pal.ink.copy(alpha = 0.72f)
    val bw = if (selected) 2.6f else 1.5f
    val full = c.mode1 == Mode.FULL

    withTransform({ rotate(n.rot * 90f, pivot = center) }) {
        when {
            k.isIC -> {
                drawRoundRect(pal.card, tl, Size(w, h), CORNER_4)
                drawRoundRect(border, tl, Size(w, h), CORNER_4, style = Stroke(bw))
                drawArc(pal.bg, 0f, 180f, true, Offset(ox + w / 2f - 6f, oy - 6f), Size(12f, 12f))
                drawArc(border, 0f, 180f, false, Offset(ox + w / 2f - 6f, oy - 6f), Size(12f, 12f), style = STROKE_NOTCH)
                drawLabel(tm, k.label, Offset(center.x, center.y - 8f), 13.5f, pal.ink)
                drawLabel(tm, k.chip, Offset(center.x, center.y + 8f), 9.5f, pal.sub, bold = true, mono = true)
                for (i in 0 until 14) {
                    val p = Dim.local(k, i)
                    val power = i == 6 || i == 13
                    val text = when {
                        i == 6 -> "GND"
                        i == 13 -> "VCC"
                        else -> when (n.roles[i]) {
                            Role.IN -> "In"
                            Role.OUT -> "Out"
                            Role.NC -> "-"
                        }
                    }
                    val col = when {
                        power && !full -> pal.low.copy(alpha = 0.45f)
                        !power && n.roles[i] == Role.OUT -> pal.primary
                        else -> pal.sub
                    }
                    if (i < 7) drawLabel(tm, "${i + 1} $text", Offset(ox + 6f, oy + p.y), 7.8f, col, -1, bold = false, mono = true)
                    else drawLabel(tm, "$text ${i + 1}", Offset(ox + w - 6f, oy + p.y), 7.8f, col, 1, bold = false, mono = true)
                }
            }
            k == Kind.LAMP -> {
                drawRoundRect(if (n.lit) LampOn else pal.card, tl, Size(w, h), CORNER_4)
                drawRoundRect(
                    if (n.burnt) Danger else border,
                    tl,
                    Size(w, h),
                    CORNER_4,
                    style = Stroke(if (n.burnt) 2.4f else bw)
                )
                drawLabel(
                    tm,
                    if (n.lit) "1" else "0",
                    Offset(center.x, center.y - 4f),
                    19f,
                    if (n.lit) Color(0xFF111827) else pal.ink,
                    mono = true
                )
                drawLabel(
                    tm,
                    "OUT",
                    Offset(center.x, oy + h - 8f),
                    8f,
                    if (n.lit) Color(0xFF111827).copy(alpha = 0.78f) else pal.sub,
                    mono = true
                )

                if (n.burnt) {
                    val wx = ox + w - 4f
                    val wy = oy + 4f
                    val tri = scratchPath.apply {
                        reset()
                        moveTo(wx, wy - 9f)
                        lineTo(wx - 8f, wy + 6f)
                        lineTo(wx + 8f, wy + 6f)
                        close()
                    }
                    drawPath(tri, Danger)
                    drawPath(tri, Color.White, style = STROKE_BADGE)
                    drawLabel(tm, "!", Offset(wx, wy + 0.5f), 9f, Color.White, mono = true)
                }

                if (full) {
                    drawLabel(tm, "+", Offset(ox + 7f, center.y), 9f, pal.sub, -1, mono = true)
                    drawLabel(tm, "-", Offset(ox + w - 7f, center.y), 9f, pal.sub, 1, mono = true)
                }
            }
            k == Kind.HEX -> {
                drawRoundRect(pal.card, tl, Size(w, h), CORNER_4)
                drawRoundRect(border, tl, Size(w, h), CORNER_4, style = Stroke(bw))
                val mask = SEGMENTS[n.hexVal and 15]
                val l = ox + 16f
                val t = oy + 10f
                val sw = 36f
                val sh = 64f
                val th = 6f
                fun seg(bit: Int, x: Float, y: Float, ww: Float, hh: Float) =
                    drawRoundRect(if (mask and bit != 0) pal.segOn else pal.border, Offset(x, y), Size(ww, hh), CORNER_2)
                seg(1, l + 4f, t, sw - 8f, th)
                seg(2, l + sw - th, t + 4f, th, sh / 2f - 6f)
                seg(4, l + sw - th, t + sh / 2f + 2f, th, sh / 2f - 6f)
                seg(8, l + 4f, t + sh - th, sw - 8f, th)
                seg(16, l, t + sh / 2f + 2f, th, sh / 2f - 6f)
                seg(32, l, t + 4f, th, sh / 2f - 6f)
                seg(64, l + 4f, t + sh / 2f - th / 2f, sw - 8f, th)
            }
            k.isSource -> {
                val fillCol = if (n.on) pal.signalHigh else pal.card
                drawRoundRect(fillCol, tl, Size(w, h), CORNER_4)
                drawRoundRect(if (n.on && !selected) pal.signalHigh else border, tl, Size(w, h), CORNER_4, style = Stroke(bw))
                val fg = if (n.on) Color.White else pal.ink
                drawLabel(tm, if (n.on) "1" else "0", Offset(center.x, center.y - 5f), 20f, fg, mono = true)
                val tag = when (k) {
                    Kind.SWITCH -> "SW"
                    Kind.BUTTON -> "BTN"
                    else -> "CLK"
                }
                drawLabel(tm, tag, Offset(center.x, oy + h - 9f), 8.5f, fg.copy(alpha = 0.8f), mono = true)
            }
            k == Kind.BATTERY -> {
                drawRoundRect(pal.card, tl, Size(w, h), CORNER_4)
                drawRoundRect(border, tl, Size(w, h), CORNER_4, style = Stroke(bw))
                drawLabel(tm, formatValue(n.value) + "V", center, 13f, pal.ink, mono = true)
                drawLabel(tm, "+", Offset(ox + w - 7f, oy + 10f), 10f, pal.sub, 1, mono = true)
                drawLabel(tm, "-", Offset(ox + 7f, oy + 10f), 10f, pal.sub, -1, mono = true)
            }
            k == Kind.GND -> {
                val cx = ox + w / 2f
                val ink = pal.ink
                drawLine(ink, Offset(cx, oy), Offset(cx, oy + 14f), 2.4f)
                drawLine(ink, Offset(cx - 14f, oy + 14f), Offset(cx + 14f, oy + 14f), 2.4f)
                drawLine(ink, Offset(cx - 9f, oy + 22f), Offset(cx + 9f, oy + 22f), 2.4f)
                drawLine(ink, Offset(cx - 4f, oy + 30f), Offset(cx + 4f, oy + 30f), 2.4f)
            }
            k == Kind.RESISTOR -> {
                drawRoundRect(pal.card, tl, Size(w, h), CORNER_3)
                drawRoundRect(border, tl, Size(w, h), CORNER_3, style = Stroke(bw))
                drawLabel(tm, formatValue(n.value) + "Ω", center, 11.5f, pal.ink, mono = true)
            }
            k == Kind.DIODE -> {
                val cy = center.y
                val ink = pal.ink
                drawLine(ink, Offset(ox, cy), Offset(ox + 22f, cy), 2.4f)
                val tri = scratchPath.apply {
                    reset()
                    moveTo(ox + 22f, cy - 11f); lineTo(ox + 22f, cy + 11f); lineTo(ox + 48f, cy); close()
                }
                drawPath(tri, if (n.j1) pal.signalHigh else pal.card)
                drawPath(tri, border, style = Stroke(bw))
                drawLine(ink, Offset(ox + 48f, cy - 11f), Offset(ox + 48f, cy + 11f), 2.4f)
                drawLine(ink, Offset(ox + 48f, cy), Offset(ox + w, cy), 2.4f)
            }
            k == Kind.SPST -> {
                drawRoundRect(if (n.on) pal.signalHigh else pal.card, tl, Size(w, h), CORNER_4)
                drawRoundRect(if (n.on && !selected) pal.signalHigh else border, tl, Size(w, h), CORNER_4, style = Stroke(bw))
                drawLabel(tm, if (n.on) "ON" else "OFF", center, 12.5f, if (n.on) Color.White else pal.ink, mono = true)
            }
            k.isFlipFlop -> {
                drawRoundRect(pal.card, tl, Size(w, h), CORNER_4)
                drawRoundRect(border, tl, Size(w, h), CORNER_4, style = Stroke(bw))
                val clkPin = if (k == Kind.JK_FF) 2 else 1
                val clkY = oy + Dim.local(k, clkPin).y
                val notch = scratchPath.apply {
                    reset()
                    moveTo(ox, clkY - 5f)
                    lineTo(ox + 7f, clkY)
                    lineTo(ox, clkY + 5f)
                }
                drawPath(notch, border, style = STROKE_NOTCH)
                val title = when (k) {
                    Kind.D_FF -> "D"
                    Kind.T_FF -> "T"
                    else -> "JK"
                }
                drawLabel(tm, title, Offset(center.x, oy + 12f), 11f, pal.primary, mono = true)
                drawLabel(tm, n.memState.toString(), Offset(center.x + 2f, center.y + 4f), 15f, if (n.memState == 1) pal.signalHigh else pal.sub, mono = true)
                for (i in 0 until Dim.pinCount(k)) {
                    val p = Dim.local(k, i)
                    val pname = Dim.pinName(k, i)
                    val isOut = Dim.isOutputPin(k, i)
                    val col = if (n.hi[i]) pal.signalHigh else if (isOut) pal.primary else pal.sub
                    val labelX = if (isOut) ox + w - 5f else if (i == clkPin) ox + 9f else ox + 5f
                    drawLabel(tm, pname, Offset(labelX, oy + p.y), 7.5f, col, if (isOut) 1 else -1, bold = isOut, mono = true)
                }
            }
            k == Kind.BC -> {
                val fill = if (n.hi[1]) pal.card else pal.bg
                drawRoundRect(fill, tl, Size(w, h), CORNER_4)
                drawRoundRect(if (n.hi[1] && !selected) pal.primary else border, tl, Size(w, h), CORNER_4, style = Stroke(bw))
                drawLabel(tm, "BC", Offset(center.x, center.y - 8f), 10.5f, pal.ink, mono = true)
                val bitColor = if (n.memState == 1) pal.signalHigh else pal.sub
                drawLabel(tm, n.memState.toString(), Offset(center.x, center.y + 8f), 13f, bitColor, mono = true)
                drawLabel(tm, "SEL", Offset(center.x, oy + 8f), 6.8f, if (n.hi[1]) pal.signalHigh else pal.sub, mono = true)
                drawLabel(tm, "R/W", Offset(center.x, oy + h - 8f), 6.8f, if (n.hi[2]) pal.primary else pal.sub, mono = true)
                drawLabel(tm, "I", Offset(ox + 6f, center.y), 7f, pal.sub, -1, mono = true)
                drawLabel(tm, "O", Offset(ox + w - 6f, center.y), 7f, if (n.hi[3]) pal.signalHigh else pal.sub, 1, mono = true)
            }
            k == Kind.DEC24 -> {
                drawRoundRect(pal.card, tl, Size(w, h), CORNER_4)
                drawRoundRect(border, tl, Size(w, h), CORNER_4, style = Stroke(bw))
                drawLabel(tm, "2×4", Offset(center.x, oy + 11f), 9f, pal.primary, mono = true)
                drawLabel(tm, "DEC", Offset(center.x, oy + h - 10f), 8f, pal.sub, mono = true)
                for (i in 0 until 7) {
                    val p = Dim.local(k, i)
                    val isOut = i >= 3
                    val col = if (n.hi[i]) pal.signalHigh else pal.sub
                    drawLabel(
                        tm,
                        Dim.pinName(k, i),
                        Offset(if (isOut) ox + w - 5f else ox + 5f, oy + p.y),
                        7.2f,
                        col,
                        if (isOut) 1 else -1,
                        bold = n.hi[i],
                        mono = true
                    )
                }
            }
            k == Kind.ROM24 -> {
                drawRoundRect(pal.card, tl, Size(w, h), CORNER_4)
                drawRoundRect(border, tl, Size(w, h), CORNER_4, style = Stroke(bw))
                drawLabel(tm, "ROM 2×4", Offset(center.x, oy + 9f), 8.2f, pal.primary, mono = true)
                val gridLeft = ox + 19f
                val gridRight = ox + w - 19f
                val gridTop = oy + 20f
                val rowStep = 20f
                val colStep = (gridRight - gridLeft) / 3f
                // Horizontal word lines (W0..W3)
                for (r in 0..3) {
                    val ry = gridTop + r * rowStep
                    val rowCol = if (n.hi[r]) pal.signalHigh else pal.border
                    drawLine(rowCol, Offset(ox + 2f, ry), Offset(gridRight + 3f, ry), if (n.hi[r]) 2.0f else 1.1f)
                    drawLabel(tm, "W$r", Offset(ox + 4f, ry - 6f), 6.2f, if (n.hi[r]) pal.signalHigh else pal.sub, -1, mono = true)
                }
                // Vertical OR-gate bit lines (A3..A0)
                for (cIdx in 0..3) {
                    val cxLine = gridLeft + cIdx * colStep
                    val outPin = 4 + cIdx
                    val colLine = if (n.hi[outPin]) pal.signalHigh else pal.border
                    drawLine(colLine, Offset(cxLine, gridTop - 4f), Offset(cxLine, gridTop + 3 * rowStep + 4f), if (n.hi[outPin]) 2.0f else 1.1f)
                    drawLabel(tm, "A${3 - cIdx}", Offset(ox + w - 4f, gridTop + cIdx * rowStep), 6.8f, if (n.hi[outPin]) pal.signalHigh else pal.sub, 1, mono = true)
                }
                // Programmed fuse connection dots
                for (r in 0..3) {
                    val ry = gridTop + r * rowStep
                    for (cIdx in 0..3) {
                        val mask = 1 shl (3 - cIdx)
                        if ((ROM24_TABLE[r] and mask) != 0) {
                            val cxDot = gridLeft + cIdx * colStep
                            drawCircle(if (n.hi[r]) pal.signalHigh else pal.ink, 3.0f, Offset(cxDot, ry))
                        }
                    }
                }
                drawLabel(tm, "FUSE MATRIX", Offset(center.x, oy + h - 8f), 6.0f, pal.sub, mono = true)
            }
            else -> { // NPN / PNP
                drawRoundRect(pal.card, tl, Size(w, h), CORNER_4)
                drawRoundRect(border, tl, Size(w, h), CORNER_4, style = Stroke(bw))
                drawLabel(tm, k.label, center, 13f, pal.ink, mono = true)
                drawLabel(tm, "B", Offset(ox + 7f, oy + h / 2f), 9f, pal.sub, -1, mono = true)
                drawLabel(tm, "C", Offset(ox + w - 7f, oy + 10f), 9f, pal.sub, 1, mono = true)
                drawLabel(tm, "E", Offset(ox + w - 7f, oy + h - 10f), 9f, pal.sub, 1, mono = true)
            }
        }
    }

    // pins
    for (i in 0 until Dim.pinCount(k)) {
        val p = Dim.pin(n, i)
        if (!c.pinEnabled(n, i)) {
            drawCircle(pal.low.copy(alpha = 0.35f), 3f, p)
            continue
        }
        val role = if (k.isIC) n.roles[i] else Role.IN
        val power = k.isIC && (i == 6 || i == 13)
        if (k.isIC && !power && role == Role.NC) {
            drawCircle(pal.card, 5.5f, p)
            drawCircle(pal.low, 4f, p, style = STROKE_NC)
            continue
        }
        drawCircle(pal.card, 5.5f, p)
        drawCircle(if (n.hi[i]) pal.signalHigh else pal.low, 4f, p)
        if ((k.isIC && !power && role == Role.OUT) || Dim.isOutputPin(k, i)) {
            drawCircle(pal.primary, 6.8f, p, style = STROKE_OUT_PIN)
        }
    }

    if (n.label.isNotBlank()) {
        drawLabel(tm, n.label, Offset(ox + rw / 2f, oy - 9f), 11f, pal.sub)
    }
}
