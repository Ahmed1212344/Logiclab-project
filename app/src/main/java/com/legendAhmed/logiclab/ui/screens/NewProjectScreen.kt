package com.legendAhmed.logiclab.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.core.localization.LocalAppStrings
import com.legendAhmed.logiclab.core.localization.localizedIdea
import com.legendAhmed.logiclab.core.localization.localizedName
import com.legendAhmed.logiclab.core.model.Mode
import com.legendAhmed.logiclab.core.simulation.lessons
import com.legendAhmed.logiclab.ui.components.Pill
import com.legendAhmed.logiclab.ui.components.RoundGlyph
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont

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
    val s = LocalAppStrings.current
    val ctx = LocalContext.current
    var mode by remember { mutableStateOf(Mode.NORMAL) }
    val templates = remember(mode) {
        lessons.filter { it.mode == mode }.sortedBy { if (it.key == "HALF" || it.key == "FULLADD" || it.key == "SR") 0 else 1 }
    }

    BackHandler { onBack() }

    Column(Modifier.fillMaxSize().background(pal.bg)) {
        val cardShape = RoundedCornerShape(6.dp)
        Column(Modifier.fillMaxWidth().background(pal.topBar).statusBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundGlyph(if (s.isArabic) "›" else "‹", pal = pal) { onBack() }
                Text(s.newProjectTitle, color = pal.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider(thickness = 1.dp, color = pal.border)
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { Text(s.modeLabel, color = pal.sub, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(s.modeNormal, mode == Mode.NORMAL, pal) { mode = Mode.NORMAL }
                    Pill(if (canUseFullMode) s.modeFull else s.modeFullLocked, mode == Mode.FULL, pal) {
                        if (canUseFullMode) mode = Mode.FULL
                        else Toast.makeText(ctx, s.permDisabledFull, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            item {
                Text(
                    if (mode == Mode.NORMAL) s.normalModeDesc else s.fullModeDesc,
                    color = pal.sub, fontSize = 12.sp
                )
            }
            item { Text(s.startFromScratch, color = pal.sub, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(pal.card)
                        .border(1.dp, pal.primary, cardShape)
                        .clickable { onPick(null, mode) }
                        .padding(14.dp)
                        .testTag("empty_project_card"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(4.dp)).background(pal.primary), contentAlignment = Alignment.Center) {
                        Text("+", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(s.emptyProjectTitle, color = pal.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(s.emptyProjectDesc, color = pal.sub, fontSize = 12.5.sp)
                    }
                }
            }
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(pal.card)
                        .border(1.dp, pal.border, cardShape)
                        .clickable { onImportClick() }
                        .padding(14.dp)
                        .testTag("import_project_card"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(4.dp)).background(pal.primary), contentAlignment = Alignment.Center) {
                        if (canImport) {
                            Icon(Icons.Default.UploadFile, contentDescription = s.importAction, tint = Color.White, modifier = Modifier.size(22.dp))
                        } else {
                            Icon(Icons.Default.Lock, contentDescription = s.locked, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(s.importProjectTitle, color = pal.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(s.importProjectDesc, color = pal.sub, fontSize = 12.5.sp)
                    }
                }
            }
            item { Text(s.templatesLabel, color = pal.sub, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            items(templates, key = { it.key }) { l ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(pal.card)
                        .border(1.dp, pal.border, cardShape)
                        .clickable { onPick(l.key, mode) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(pal.bg)
                            .border(1.dp, pal.border, RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(l.key.take(4), color = pal.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = TechMonoFont)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(l.localizedName(s), color = pal.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(l.localizedIdea(s), color = pal.sub, fontSize = 12.5.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
