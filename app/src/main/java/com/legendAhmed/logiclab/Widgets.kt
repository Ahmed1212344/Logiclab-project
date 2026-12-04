package com.legendAhmed.logiclab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.ui.theme.Brand
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.Violet


/* ============================ Small widgets ============================ */
@Composable
fun SettingsDialog(username: String, dark: Boolean, showGrid: Boolean, pal: Pal, onToggleDark: (Boolean) -> Unit, onToggleGrid: (Boolean) -> Unit, onLogout: () -> Unit, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        title = {
            Column {
                Text("Settings", color = pal.ink, fontWeight = FontWeight.Bold)
                Text("Logged in as $username", color = pal.sub, fontSize = 12.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Appearance 1: Light / Dark Mode
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Dark Mode", color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Switch between Light and Dark theme", color = pal.sub, fontSize = 11.sp)
                    }
                    Switch(checked = dark, onCheckedChange = onToggleDark)
                }

                // Appearance 2: Canvas Grid Dots
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Canvas Grid", color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Show alignment grid dots in editor", color = pal.sub, fontSize = 11.sp)
                    }
                    Switch(checked = showGrid, onCheckedChange = onToggleGrid)
                }

                HorizontalDivider(color = pal.grid)

                // Log Out
                OutlinedButton(
                    onClick = onLogout,
                    border = BorderStroke(1.dp, Danger),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Log Out", color = Danger, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text("Done", color = Violet) }
        }
    )
}
/**
 * This Helper Function For Design
 **/
@Composable
fun Pill(text: String, selected: Boolean, pal: Pal, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Text(
        text, fontSize = 13.sp, fontWeight = FontWeight.Bold,
        color = if (selected) Color.White else pal.ink,
        modifier = Modifier.clip(shape)
            .background(if (selected) Brand else Brush.linearGradient(listOf(pal.card, pal.card)))
            .border(1.dp, if (selected) Color.Transparent else pal.low, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}

/**
 * This function used for Show Icon Appearance in Editor screen and Home Screen
 **/
@Composable
fun RoundGlyph(glyph: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        Modifier.size(40.dp).clip(CircleShape).clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(glyph, color = Color.White.copy(alpha = if (enabled) 1f else 0.4f), fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

/**
 * This function used for Name Project after create new project
 **/
@Composable
fun NameDialog(title: String, initial: String, pal: Pal, onDismiss: () -> Unit, onOk: (String) -> Unit) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        title = { Text(title, color = pal.ink) },
        text = { OutlinedTextField(value = text, onValueChange = { text = it.take(32) }, singleLine = true) },
        confirmButton = { TextButton(onClick = { onOk(text.trim()) }) { Text("OK", color = Violet) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = pal.sub) } }
    )
}

/** Label for every element, plus a value for resistors (ohms) and batteries (volts). */
@Composable
fun NodeDialog(n: Node, pal: Pal, onDismiss: () -> Unit, onOk: (String, Float?) -> Unit) {
    var label by remember { mutableStateOf(n.label) }
    var value by remember { mutableStateOf(formatValue(n.value)) }
    val hasValue = n.kind == Kind.RESISTOR || n.kind == Kind.BATTERY
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        title = { Text(if (hasValue) "Label and value" else "Label", color = pal.ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = label, onValueChange = { label = it.take(16) }, singleLine = true,
                    label = { Text("Label") }
                )
                if (hasValue) {
                    OutlinedTextField(
                        value = value, onValueChange = { value = it.take(10) }, singleLine = true,
                        label = { Text(if (n.kind == Kind.BATTERY) "Volts (for example 5)" else "Ohms (for example 330 or 4.7k)") }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onOk(label.trim(), if (hasValue) parseValue(value) else null) }) { Text("OK", color = Violet) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = pal.sub) } }
    )
}