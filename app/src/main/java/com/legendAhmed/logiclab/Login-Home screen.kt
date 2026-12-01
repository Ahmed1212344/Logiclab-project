package com.legendAhmed.logiclab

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.ui.theme.Brand
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.Violet

/**
 * This Function Used to Show Main screen After Login
 */

@Composable
fun HomeScreen(app: AppState, circuit: Circuit, history: History, store: Store, pal: Pal, onTheme: () -> Unit) {
    var version by remember { mutableStateOf(0) }
    val names = remember(version) { store.names() }
    var chooser by remember { mutableStateOf(false) }
    var nameStep by remember { mutableStateOf(false) }
    var templateKey by remember { mutableStateOf<String?>(null) }
    var pickedMode by remember { mutableStateOf(Mode.NORMAL) }

    fun open(name: String, data: String) {
        circuit.load(data)
        history.clear()
        app.name = name
        app.screen = "editor"
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(Brand).statusBarsPadding().padding(20.dp, 12.dp, 20.dp, 18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Logic Lab", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Text("Build and test digital circuits", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    }
                    Box(
                        Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)).clickable(onClick = onTheme),
                        contentAlignment = Alignment.Center
                    ) { Text(if (pal.dark) "☀" else "☾", color = Color.White, fontSize = 18.sp) }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Projects", "Learn").forEachIndexed { i, t ->
                        Text(
                            t, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                            color = if (app.tab == i) Violet else Color.White,
                            modifier = Modifier.clip(RoundedCornerShape(50))
                                .background(if (app.tab == i) Color.White else Color.White.copy(alpha = 0.2f))
                                .clickable { app.tab = i }
                                .padding(horizontal = 20.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            if (app.tab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 110.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(names) { n ->
                        val data = remember(n, version) { store.read(n) }
                        val lines = data.lines()
                        val nodeCount = lines.count { it.startsWith("N|") }
                        val wireCount = lines.count { it.startsWith("W|") }
                        val modeName = if (lines.any { it == "M|FULL" }) "Full" else "Normal"
                        val shape = RoundedCornerShape(20.dp)
                        Row(
                            Modifier.fillMaxWidth().clip(shape).background(pal.card).border(1.dp, pal.grid, shape)
                                .clickable { open(n, data) }.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(Brand), contentAlignment = Alignment.Center) {
                                Text(n.first().uppercase(), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(n, color = pal.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                Text("$nodeCount elements, $wireCount wires, $modeName", color = pal.sub, fontSize = 12.sp)
                            }
                            Text(
                                "Delete", color = pal.sub, fontSize = 12.sp,
                                modifier = Modifier.clickable { store.delete(n); version++ }.padding(8.dp)
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(lessons) { l ->
                        val shape = RoundedCornerShape(20.dp)
                        Column(Modifier.fillMaxWidth().clip(shape).background(pal.card).border(1.dp, pal.grid, shape).padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(l.name, color = pal.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(
                                    if (l.mode == Mode.FULL) "FULL" else "NORMAL", color = Violet, fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(l.idea, color = pal.sub, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                            Text(
                                l.table, color = pal.ink, fontSize = 12.sp, fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(top = 10.dp).clip(RoundedCornerShape(12.dp))
                                    .background(pal.bg).padding(10.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Pill("Try it", true, pal) {
                                val c = Circuit()
                                buildDemo(c, l.key)
                                open("", c.serialize())
                            }
                        }
                    }
                }
            }
        }

        if (app.tab == 0) {
            Text(
                "+ New project", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(20.dp)
                    .clip(RoundedCornerShape(50)).background(Brand).clickable { chooser = true }
                    .padding(horizontal = 22.dp, vertical = 14.dp)
            )
        }
    }

    BackHandler(enabled = chooser) { chooser = false }
    if (chooser) {
        NewProjectScreen(pal, onBack = { chooser = false }) { key, mode ->
            templateKey = key
            pickedMode = mode
            nameStep = true
        }
    }
    if (nameStep) {
        val tpl = lessons.firstOrNull { it.key == templateKey }
        NameDialog("Project name", tpl?.name ?: "", pal, { nameStep = false }) { n ->
            nameStep = false
            chooser = false
            val name = n.ifBlank { "Untitled ${names.size + 1}" }
            circuit.clearAll()
            circuit.mode1 = pickedMode
            templateKey?.let { buildDemo(circuit, it) }
            history.clear()
            app.name = name
            app.screen = "editor"
            store.save(name, circuit.serialize())
            version++
        }
    }
}
