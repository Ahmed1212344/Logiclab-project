@file:Suppress("DEPRECATION")

package com.legendAhmed.logiclab

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image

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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SliderDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import android.widget.ImageView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.ui.theme.Blue
import com.legendAhmed.logiclab.ui.theme.Brand
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.Violet
import androidx.compose.ui.semantics.Role as SemanticsRole
/**
 * This Function Used to Show Main screen After Login
 */

@Composable
fun HomeScreen(app: AppState, circuit: Circuit, history: History, store: Store, pal: Pal, onTheme: () -> Unit,showGrid: Boolean,onToggleGrid: (Boolean) -> Unit,onLogout: () -> Unit) {
    var version by remember { mutableStateOf(0) }
    val names = remember(version) { store.names() }
    var chooser by remember { mutableStateOf(false) }
    var nameStep by remember { mutableStateOf(false) }
    var templateKey by remember { mutableStateOf<String?>(null) }
    var pickedMode by remember { mutableStateOf(Mode.NORMAL) }
    var showSettings by remember { mutableStateOf(false) }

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
                        Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)).clickable(onClick = {showSettings = true}),
                        contentAlignment = Alignment.Center
                    ) { Text(if (pal.dark) "☀" else "☾", color = Color.White, fontSize = 18.sp) }
                    Box(
                        Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)).clickable { showSettings = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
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
    if (showSettings) {
        SettingsDialog(
            username = store.currentUser() ?: "User",
            dark = pal.dark,
            showGrid = showGrid,
            pal = pal,
            onToggleDark = { onTheme() },
            onToggleGrid = onToggleGrid,
            onLogout = {
                showSettings = false
                store.logout()
                onLogout()
            },
            onClose = { showSettings = false }
        )
    }
}

@Composable
fun LoginScreen(store: Store, pal: Pal, showGrid: Boolean, onTheme: () -> Unit, onToggleGrid: (Boolean) -> Unit, onAuthenticated: () -> Unit) {
    var isRegister by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var selectedPlan by remember { mutableStateOf("Basic") }
    var age by remember { mutableStateOf(20f) }
    var agreedToTerms by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showSettings by remember { mutableStateOf(false) }

    val plans = listOf("Basic", "Standard", "Premium")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pal.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        val shape = RoundedCornerShape(26.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(pal.card)
                .border(1.dp, pal.grid, shape)
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top-right action icons (Theme + Settings) aligned cleanly in a Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(pal.bg)
                        .border(1.dp, pal.grid, CircleShape)
                        .clickable(onClick = onTheme),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (pal.dark) "☀" else "☾", color = pal.ink, fontSize = 16.sp)
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(pal.bg)
                        .border(1.dp, pal.grid, CircleShape)
                        .clickable { showSettings = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = pal.ink,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // App Badge & Title
            Box(
                Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brand),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { context ->
                        ImageView(context).apply {
                            setImageResource(R.mipmap.ic_launcher)
                            scaleType = ImageView.ScaleType.CENTER_CROP
                        }
                    },
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            }
            Spacer(Modifier.height(10.dp))
            Text("Logic Lab", color = pal.ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(
                if (isRegister) "Create your student workspace" else "Sign in to your workspace",
                color = pal.sub,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(18.dp))

            // Username Field
            OutlinedTextField(
                value = username,
                onValueChange = { username = it; error = null },
                label = { Text("Username") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            // Password Field
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; error = null },
                label = { Text("Password") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { showPass = !showPass }) {
                        Text(if (showPass) "Hide" else "Show", color = Violet, fontSize = 12.sp)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            // Extra Registration Controls (Plan Radio Cards + Age Slider)
            if (isRegister) {
                Spacer(Modifier.height(16.dp))
                Text(
                    "Select Plan",
                    color = pal.ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    plans.forEach { plan ->
                        val picked = selectedPlan == plan
                        val cardShape = RoundedCornerShape(12.dp)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(cardShape)
                                .background(if (picked) Violet.copy(alpha = 0.14f) else pal.bg)
                                .border(1.dp, if (picked) Violet else pal.grid, cardShape)
                                .selectable(
                                    selected = picked,
                                    onClick = { selectedPlan = plan },
                                    role = SemanticsRole.RadioButton
                                )
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            RadioButton(
                                selected = picked,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(selectedColor = Violet, unselectedColor = pal.sub)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                plan,
                                color = if (picked) Violet else pal.ink,
                                fontSize = 12.sp,
                                fontWeight = if (picked) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Age", color = pal.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${age.toInt()} years",
                        color = Violet,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = age,
                    onValueChange = { age = it },
                    valueRange = 12f..80f,
                    colors = SliderDefaults.colors(
                        thumbColor = Violet,
                        activeTrackColor = Violet,
                        inactiveTrackColor = pal.grid
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(8.dp))

            // Terms & Conditions Checkbox (Shown in both Login and Register)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { agreedToTerms = !agreedToTerms; error = null }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = agreedToTerms,
                    onCheckedChange = { agreedToTerms = it; error = null },
                    colors = CheckboxDefaults.colors(checkedColor = Violet, uncheckedColor = pal.sub)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "I agree to the Terms of Use & Privacy Policy",
                    color = pal.sub,
                    fontSize = 12.sp
                )
            }

            if (error != null) {
                Spacer(Modifier.height(6.dp))
                Text(error!!, color = Danger, fontSize = 12.sp, modifier = Modifier.fillMaxWidth())
            }

            Spacer(Modifier.height(16.dp))

            // Submit Button
            Button(
                onClick = {
                    if (!agreedToTerms) {
                        error = "Please agree to the Terms of Use first."
                        return@Button
                    }
                    if (isRegister) {
                        if (store.registerUser(username, password, selectedPlan, age.toInt())) {
                            store.login(username, password)
                            onAuthenticated()
                        } else {
                            error = "Username already exists or fields are empty."
                        }
                    } else {
                        if (store.login(username, password)) {
                            onAuthenticated()
                        } else {
                            error = "Invalid username or password."
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Violet),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(
                    if (isRegister) "Create Account" else "Login",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(Modifier.height(8.dp))

            // Switch between Login and Register
            TextButton(onClick = { isRegister = !isRegister; error = null }) {
                Text(
                    if (isRegister) "Already have an account? Login" else "New here? Create an account",
                    color = Blue,
                    fontSize = 13.sp
                )
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            username = "Guest",
            dark = pal.dark,
            showGrid = showGrid,
            pal = pal,
            onToggleDark = { onTheme() },
            onToggleGrid = onToggleGrid,
            onLogout = { showSettings = false },
            onClose = { showSettings = false }
        )
    }
}