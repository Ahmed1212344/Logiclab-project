package com.legendAhmed.logiclab.ui.components

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.core.localization.LocalAppStrings
import com.legendAhmed.logiclab.core.model.Dim
import com.legendAhmed.logiclab.core.model.Mode
import com.legendAhmed.logiclab.core.model.UserRole
import com.legendAhmed.logiclab.core.simulation.Circuit
import com.legendAhmed.logiclab.core.simulation.buildDemo
import com.legendAhmed.logiclab.ui.theme.OnlineGreen
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont
import kotlin.math.max

private val avatarBitmapCache = LruCache<String, ImageBitmap>(24)

@Composable
fun UserAvatar(
    role: UserRole,
    avatarIcon: String = "",
    avatarPhotoPath: String? = null,
    pal: Pal,
    size: Dp = 40.dp
) {
    val bmp = remember(avatarPhotoPath) {
        avatarPhotoPath?.let { path ->
            avatarBitmapCache.get(path) ?: runCatching {
                BitmapFactory.decodeFile(path)?.asImageBitmap()?.also { avatarBitmapCache.put(path, it) }
            }.getOrNull()
        }
    }
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(pal.bg)
            .border(1.dp, pal.border, shape),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = "Profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (avatarIcon.isNotBlank()) {
            Text(avatarIcon, fontSize = (size.value * 0.48f).sp)
        } else {
            Icon(
                imageVector = if (role == UserRole.ORGANIZATION) Icons.Default.Business else Icons.Default.Person,
                contentDescription = "Profile icon",
                tint = pal.primary,
                modifier = Modifier.size(size * 0.56f)
            )
        }
    }
}

@Composable
fun UserProfileHeader(
    username: String,
    role: UserRole,
    customRoleTitle: String = "",
    avatarIcon: String = "",
    avatarPhotoPath: String? = null,
    pal: Pal,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val s = LocalAppStrings.current
    val roleLabel = when {
        role == UserRole.ORGANIZATION -> s.roleOrgOwner
        customRoleTitle.isNotBlank() && customRoleTitle != "Standard" -> customRoleTitle
        else -> s.roleUser
    }
    val shape = RoundedCornerShape(6.dp)

    Row(
        modifier = modifier
            .clip(shape)
            .background(pal.card)
            .border(1.dp, pal.border, shape)
            .clickable(onClick = onClick)
            .padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp)
            .testTag("user_profile_header"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "أهلاً 👋 $username",
                color = pal.ink,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = roleLabel,
                color = pal.sub,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.size(36.dp)) {
            UserAvatar(
                role = role,
                avatarIcon = avatarIcon,
                avatarPhotoPath = avatarPhotoPath,
                pal = pal,
                size = 36.dp
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-2).dp, y = 2.dp)
                    .size(10.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(pal.card)
                    .padding(1.5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(2.dp))
                        .background(OnlineGreen)
                )
            }
        }
    }
}

@Composable
fun CircuitPreviewCanvas(
    lessonKey: String,
    pal: Pal,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val tm = rememberTextMeasurer()
    val previewCircuit = remember(lessonKey) {
        Circuit().apply { buildDemo(this, lessonKey) }
    }
    val boxShape = RoundedCornerShape(4.dp)
    val bounds = remember(lessonKey) {
        if (previewCircuit.nodes.isEmpty()) {
            floatArrayOf(0f, 0f, 120f, 80f)
        } else {
            val minX = previewCircuit.nodes.minOf { it.x } - 10f
            val minY = previewCircuit.nodes.minOf { it.y - if (it.label.isNotBlank()) 18f else 8f }
            val maxX = previewCircuit.nodes.maxOf { it.x + Dim.rw(it) } + 10f
            val maxY = previewCircuit.nodes.maxOf { it.y + Dim.rh(it) } + 10f
            floatArrayOf(minX, minY, max(40f, maxX - minX), max(40f, maxY - minY))
        }
    }

    Column(
        modifier = modifier
            .clip(boxShape)
            .background(pal.bg)
            .border(1.dp, pal.border, boxShape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(pal.topBar)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                s.schematicLabel,
                color = pal.sub,
                fontSize = 9.5.sp,
                fontFamily = TechMonoFont,
                fontWeight = FontWeight.Bold
            )
            Text(
                if (previewCircuit.mode1 == Mode.FULL) "MNA // FULL" else "74xx // LOGIC",
                color = pal.primary,
                fontSize = 9.5.sp,
                fontFamily = TechMonoFont,
                fontWeight = FontWeight.Bold
            )
        }
        HorizontalDivider(thickness = 1.dp, color = pal.border)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clipToBounds()
            ) {
                val pad = 8f * density
                val bw = bounds[2]
                val bh = bounds[3]
                val availW = max(1f, size.width - pad * 2f)
                val availH = max(1f, size.height - pad * 2f)
                val scale = minOf(availW / bw, availH / bh)
                val ox = (size.width - bw * scale) / 2f - bounds[0] * scale
                val oy = (size.height - bh * scale) / 2f - bounds[1] * scale

                val step = 16f * density
                var gx = step / 2f
                while (gx < size.width) {
                    var gy = step / 2f
                    while (gy < size.height) {
                        drawCircle(pal.grid.copy(alpha = 0.55f), 1.0f * density, Offset(gx, gy))
                        gy += step
                    }
                    gx += step
                }

                withTransform({
                    translate(ox, oy)
                    scale(scale, scale, Offset.Zero)
                }) {
                    previewCircuit.wires.forEach { w ->
                        val a = previewCircuit.byId(w.a)
                        val b = previewCircuit.byId(w.b)
                        if (a != null && b != null) {
                            drawWire(
                                Dim.pin(a, w.ap),
                                Dim.dir(a, w.ap),
                                Dim.pin(b, w.bp),
                                Dim.dir(b, w.bp),
                                w.high,
                                w.conflict,
                                pal
                            )
                        }
                    }
                    previewCircuit.nodes.forEach { n ->
                        drawNode(n, previewCircuit, tm, pal, selected = false)
                    }
                }
            }
        }
    }
}

@Composable
fun Pill(text: String, selected: Boolean, pal: Pal, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(6.dp)
    Text(
        text, fontSize = 13.sp, fontWeight = FontWeight.Bold,
        color = if (selected) Color.White else pal.ink,
        modifier = modifier
            .clip(shape)
            .background(if (selected) pal.primary else pal.card)
            .border(1.dp, if (selected) pal.primary else pal.border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    )
}

@Composable
fun RoundGlyph(glyph: String, pal: Pal, enabled: Boolean = true, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier
            .size(36.dp)
            .clip(shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            glyph,
            color = pal.ink.copy(alpha = if (enabled) 1f else 0.35f),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
