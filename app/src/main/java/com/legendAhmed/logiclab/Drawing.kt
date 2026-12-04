package com.legendAhmed.logiclab

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.LampOn
import com.legendAhmed.logiclab.ui.theme.Pal
import kotlin.math.abs
import kotlin.math.max


/* ============================ Drawing ============================ */
/**
 * This Helper Function for draw
 **/

private val WIRE_STROKE = Stroke(width = 3.2f, cap = StrokeCap.Round)
private val WIRE_DASHED_STROKE = Stroke(
    width = 3.2f,
    cap = StrokeCap.Round,
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
)
private val STROKE_NOTCH = Stroke(1.4f)
private val STROKE_BADGE = Stroke(1.2f)
private val STROKE_NC = Stroke(1.4f)
private val STROKE_OUT_PIN = Stroke(1.6f)
private val CORNER_12 = CornerRadius(12f)
private val CORNER_10 = CornerRadius(10f)
private val CORNER_8 = CornerRadius(8f)
private val CORNER_6 = CornerRadius(6f)
private val CORNER_3 = CornerRadius(3f)
private val scratchPath = Path()

internal fun bez(a: Offset, da: Pair<Int, Int>, b: Offset, db: Pair<Int, Int>): List<Offset> {
    val dist = max(40f, max(abs(b.x - a.x), abs(b.y - a.y)) / 2f)
    return listOf(
        a,
        Offset(a.x + da.first * dist, a.y + da.second * dist),
        Offset(b.x + db.first * dist, b.y + db.second * dist),
        b
    )
}
/**
 * This Helper Function for draw
 **/
internal fun bezAt(c: List<Offset>, t: Float): Offset {
    val u = 1f - t
    return c[0] * (u * u * u) + c[1] * (3f * u * u * t) + c[2] * (3f * u * t * t) + c[3] * (t * t * t)
}
/**
 * This Helper Function for draw
 **/
internal fun DrawScope.drawWire(
    a: Offset, da: Pair<Int, Int>, b: Offset, db: Pair<Int, Int>,
    on: Boolean, pal: Pal, dashed: Boolean = false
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
    if (on) drawPath(path, Brush.linearGradient(pal.wireGradientColors, start = a, end = b + Offset(0.5f, 0f)), style = style)
    else drawPath(path, if (dashed) pal.primary else pal.low, style = style)
}

/** Text is drawn inside the zoom transform, so its size is given in world dp. align: -1 left, 0 center, 1 right. */
internal fun DrawScope.drawLabel(
    tm: TextMeasurer, text: String, anchor: Offset, size: Float, color: Color,
    align: Int = 0, bold: Boolean = true
) {
    val style = TextStyle(
        color = color, fontSize = (size / (density * fontScale)).sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
    )
    val r = tm.measure(text, style)
    val x = when (align) {
        -1 -> anchor.x
        1 -> anchor.x - r.size.width
        else -> anchor.x - r.size.width / 2f
    }
    drawText(r, topLeft = Offset(x, anchor.y - r.size.height / 2f))
}

internal val SEGMENTS = intArrayOf(63, 6, 91, 79, 102, 109, 125, 7, 127, 111, 119, 124, 57, 94, 121, 113)
/**
 * This Helper Function for draw
 **/
internal fun DrawScope.drawNode(n: Node, c: Circuit, tm: TextMeasurer, pal: Pal, selected: Boolean) {
    val k = n.kind
    val w = Dim.w(k)
    val h = Dim.h(k)
    val rw = Dim.rw(n)
    val rh = Dim.rh(n)
    // Shift local drawing origin so rotating around the center aligns with (n.x, n.y, rw, rh)
    val ox = n.x + (rw - w) / 2f
    val oy = n.y + (rh - h) / 2f
    val tl = Offset(ox, oy)
    val center = Offset(ox + w / 2f, oy + h / 2f)
    val border = if (selected) pal.primary else pal.ink.copy(alpha = 0.7f)
    val bw = if (selected) 3f else 1.6f
    val full = c.mode1 == Mode.FULL

    withTransform({ rotate(n.rot * 90f, pivot = center) }) {
        when {
            k.isIC -> {
                drawRoundRect(pal.card, tl, Size(w, h), CORNER_8)
                drawRoundRect(border, tl, Size(w, h), CORNER_8, style = Stroke(bw))
                drawArc(pal.bg, 0f, 180f, true, Offset(ox + w / 2f - 6f, oy - 6f), Size(12f, 12f))
                drawArc(border, 0f, 180f, false, Offset(ox + w / 2f - 6f, oy - 6f), Size(12f, 12f), style = STROKE_NOTCH)
                drawLabel(tm, k.label, Offset(center.x, center.y - 8f), 14f, pal.ink)
                drawLabel(tm, k.chip, Offset(center.x, center.y + 8f), 9f, pal.sub, bold = false)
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
                        power && !full -> pal.low.copy(alpha = 0.5f)
                        !power && n.roles[i] == Role.OUT -> pal.primary
                        else -> pal.sub
                    }
                    if (i < 7) drawLabel(tm, "${i + 1} $text", Offset(ox + 6f, oy + p.y), 8f, col, -1)
                    else drawLabel(tm, "$text ${i + 1}", Offset(ox + w - 6f, oy + p.y), 8f, col, 1)
                }
            }
            k == Kind.LAMP -> {
                if (n.lit) drawCircle(LampOn.copy(alpha = 0.3f), w * 0.75f, center)
                drawCircle(if (n.lit) LampOn else pal.card, w / 2f, center)
                drawCircle(if (n.burnt) Danger else border, w / 2f, center, style = Stroke(if (n.burnt) 2.6f else bw))

                // Always show "1" when lit (even when over-volted)
                drawLabel(tm, if (n.lit) "1" else "0", center, 20f, if (n.lit) Color(0xFF1B1C3A) else pal.ink)

                // Draw warning badge on top-right if voltage/current exceeds standard lamp rating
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
                    drawLabel(tm, "!", Offset(wx, wy + 0.5f), 9f, Color.White)
                }

                if (full) {
                    drawLabel(tm, "+", Offset(ox + 7f, center.y), 9f, pal.sub, -1)
                    drawLabel(tm, "-", Offset(ox + w - 7f, center.y), 9f, pal.sub, 1)
                }
            }
            k == Kind.HEX -> {
                drawRoundRect(pal.card, tl, Size(w, h), CORNER_12)
                drawRoundRect(border, tl, Size(w, h), CORNER_12, style = Stroke(bw))
                val mask = SEGMENTS[n.hexVal and 15]
                val l = ox + 16f
                val t = oy + 10f
                val sw = 36f
                val sh = 64f
                val th = 6f
                fun seg(bit: Int, x: Float, y: Float, ww: Float, hh: Float) =
                    drawRoundRect(if (mask and bit != 0) pal.segOn else pal.grid, Offset(x, y), Size(ww, hh), CORNER_3)
                seg(1, l + 4f, t, sw - 8f, th)
                seg(2, l + sw - th, t + 4f, th, sh / 2f - 6f)
                seg(4, l + sw - th, t + sh / 2f + 2f, th, sh / 2f - 6f)
                seg(8, l + 4f, t + sh - th, sw - 8f, th)
                seg(16, l, t + sh / 2f + 2f, th, sh / 2f - 6f)
                seg(32, l, t + 4f, th, sh / 2f - 6f)
                seg(64, l + 4f, t + sh / 2f - th / 2f, sw - 8f, th)
            }
            k.isSource -> {
                if (n.on) drawRoundRect(pal.brand, tl, Size(w, h), CORNER_12) else drawRoundRect(pal.card, tl, Size(w, h), CORNER_12)
                drawRoundRect(border, tl, Size(w, h), CORNER_12, style = Stroke(bw))
                val fg = if (n.on) Color.White else pal.ink
                drawLabel(tm, if (n.on) "1" else "0", Offset(center.x, center.y - 5f), 22f, fg)
                val tag = when (k) {
                    Kind.SWITCH -> "SW"
                    Kind.BUTTON -> "BTN"
                    else -> "CLK"
                }
                drawLabel(tm, tag, Offset(center.x, oy + h - 9f), 9f, fg.copy(alpha = 0.75f))
            }
            k == Kind.BATTERY -> {
                drawRoundRect(pal.card, tl, Size(w, h), CORNER_12)
                drawRoundRect(border, tl, Size(w, h), CORNER_12, style = Stroke(bw))
                drawLabel(tm, formatValue(n.value) + "V", center, 14f, pal.ink)
                drawLabel(tm, "+", Offset(ox + w - 7f, oy + 10f), 10f, pal.sub, 1)
                drawLabel(tm, "-", Offset(ox + 7f, oy + 10f), 10f, pal.sub, -1)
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
                drawRoundRect(pal.card, tl, Size(w, h), CORNER_6)
                drawRoundRect(border, tl, Size(w, h), CORNER_6, style = Stroke(bw))
                drawLabel(tm, formatValue(n.value) + "Ω", center, 12f, pal.ink)
            }
            k == Kind.DIODE -> {
                val cy = center.y
                val ink = pal.ink
                drawLine(ink, Offset(ox, cy), Offset(ox + 22f, cy), 2.4f)
                val tri = scratchPath.apply {
                    reset()
                    moveTo(ox + 22f, cy - 11f); lineTo(ox + 22f, cy + 11f); lineTo(ox + 48f, cy); close()
                }
                drawPath(tri, if (n.j1) pal.primary else pal.card)
                drawPath(tri, border, style = Stroke(bw))
                drawLine(ink, Offset(ox + 48f, cy - 11f), Offset(ox + 48f, cy + 11f), 2.4f)
                drawLine(ink, Offset(ox + 48f, cy), Offset(ox + w, cy), 2.4f)
            }
            k == Kind.SPST -> {
                if (n.on) drawRoundRect(pal.brand, tl, Size(w, h), CORNER_10) else drawRoundRect(pal.card, tl, Size(w, h), CORNER_10)
                drawRoundRect(border, tl, Size(w, h), CORNER_10, style = Stroke(bw))
                drawLabel(tm, if (n.on) "ON" else "OFF", center, 13f, if (n.on) Color.White else pal.ink)
            }
            else -> { // NPN / PNP
                drawRoundRect(pal.card, tl, Size(w, h), CORNER_12)
                drawRoundRect(border, tl, Size(w, h), CORNER_12, style = Stroke(bw))
                drawLabel(tm, k.label, center, 13f, pal.ink)
                drawLabel(tm, "B", Offset(ox + 7f, oy + h / 2f), 9f, pal.sub, -1)
                drawLabel(tm, "C", Offset(ox + w - 7f, oy + 10f), 9f, pal.sub, 1)
                drawLabel(tm, "E", Offset(ox + w - 7f, oy + h - 10f), 9f, pal.sub, 1)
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
        drawCircle(if (n.hi[i]) pal.secondary else pal.low, 4f, p)
        if (k.isIC && !power && role == Role.OUT) drawCircle(pal.primary, 6.8f, p, style = STROKE_OUT_PIN)
    }

    if (n.label.isNotBlank()) {
        drawLabel(tm, n.label, Offset(ox + rw / 2f, oy - 9f), 11f, pal.sub)
    }
}
