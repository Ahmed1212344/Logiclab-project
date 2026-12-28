package com.legendAhmed.logiclab.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.core.localization.LocalAppStrings
import com.legendAhmed.logiclab.core.model.Kind
import com.legendAhmed.logiclab.core.model.Node
import com.legendAhmed.logiclab.core.model.formatShareKeyInput
import com.legendAhmed.logiclab.core.model.formatValue
import com.legendAhmed.logiclab.core.model.parseValue
import com.legendAhmed.logiclab.core.simulation.TTResult
import com.legendAhmed.logiclab.core.simulation.formatBigCount
import com.legendAhmed.logiclab.ui.components.Pill
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont
import java.math.BigInteger
import kotlinx.coroutines.launch

/* ============================ Import & Export Project Dialogs ============================ */
@Composable
fun ImportProjectDialog(
    pal: Pal,
    onImportByKey: suspend (String) -> String?,
    onImportFromLocal: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var tab by remember { mutableStateOf(0) } // 0 = Key (XXXX-XXXX), 1 = Local file
    var keyText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var isImporting by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(6.dp)

    AlertDialog(
        onDismissRequest = { if (!isImporting) onDismiss() },
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = { Text(s.importProjectDialogTitle, color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(s.fromUserKeyTab, tab == 0, pal, Modifier.weight(1f)) {
                        if (!isImporting) { tab = 0; error = null }
                    }
                    Pill(s.fromLocalFileTab, tab == 1, pal, Modifier.weight(1f)) {
                        if (!isImporting) { tab = 1; error = null }
                    }
                }
                if (tab == 0) {
                    Text(
                        s.enter8CharKeyPrompt,
                        color = pal.sub,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = keyText,
                        onValueChange = {
                            if (!isImporting) {
                                keyText = formatShareKeyInput(it)
                                error = null
                            }
                        },
                        label = { Text(s.shareKeyLabel) },
                        placeholder = { Text("AB12-CD34") },
                        singleLine = true,
                        enabled = !isImporting,
                        shape = shape,
                        leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = pal.primary) },
                        modifier = Modifier.fillMaxWidth().testTag("import_key_input")
                    )
                    if (isImporting) {
                        androidx.compose.material3.LinearProgressIndicator(
                            color = pal.primary,
                            trackColor = pal.border,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (error != null) {
                        Text(error!!, color = Danger, fontSize = 12.sp)
                    }
                } else {
                    Text(
                        s.browseDeviceFileDesc,
                        color = pal.sub,
                        fontSize = 12.sp
                    )
                    Button(
                        onClick = onImportFromLocal,
                        colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                        shape = shape,
                        modifier = Modifier.fillMaxWidth().testTag("import_local_file_button")
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text(s.chooseLocalFileBtn, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            if (tab == 0) {
                TextButton(
                    enabled = !isImporting,
                    onClick = {
                        val clean = keyText.filter { it.isLetterOrDigit() }
                        if (clean.length != 8) {
                            error = s.full8CharKeyError
                        } else {
                            isImporting = true
                            error = null
                            scope.launch {
                                try {
                                    val err = onImportByKey(keyText)
                                    if (err != null) error = err
                                } finally {
                                    isImporting = false
                                }
                            }
                        }
                    },
                    modifier = Modifier.testTag("confirm_import_key_button")
                ) {
                    Text(if (isImporting) "..." else s.importBtn, color = pal.primary, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !isImporting, onClick = onDismiss) { Text(s.cancel, color = pal.sub) }
        }
    )
}

@Composable
fun ExportProjectDialog(
    pal: Pal,
    generatedKey: String,
    isCloudSynced: Boolean = true,
    cloudError: String? = null,
    onCopyKey: (String) -> Unit,
    onExportToLocal: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var tab by remember { mutableStateOf(0) } // 0 = For User Key (XXXX-XXXX), 1 = Local file
    val shape = RoundedCornerShape(6.dp)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = { Text(s.exportProjectDialogTitle, color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(s.forUserKeyTab, tab == 0, pal, Modifier.weight(1f)) { tab = 0 }
                    Pill(s.localFileTab, tab == 1, pal, Modifier.weight(1f)) { tab = 1 }
                }
                if (tab == 0) {
                    Text(
                        s.shareKeyPrompt,
                        color = pal.sub,
                        fontSize = 12.sp
                    )
                    if (!isCloudSynced) {
                        val suffix = cloudError?.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
                        Text(
                            if (s.isArabic) "تم حفظ الرمز محلياً فقط$suffix. سجّل الدخول بحساب Google وتحقق من الاتصال لمشاركته عبر الأجهزة."
                            else "Saved on this device only$suffix. Sign in with Google and check your connection to share across devices.",
                            color = Danger,
                            fontSize = 11.5.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(pal.bg)
                            .border(1.dp, pal.primary, shape)
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = generatedKey,
                            color = pal.primary,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = TechMonoFont,
                            letterSpacing = 2.sp,
                            modifier = Modifier.testTag("exported_share_key_text")
                        )
                    }
                    Button(
                        onClick = { onCopyKey(generatedKey) },
                        colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                        shape = shape,
                        modifier = Modifier.fillMaxWidth().testTag("copy_export_key_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(s.copyShareKeyBtn, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text(
                        s.saveCircuitFileDesc,
                        color = pal.sub,
                        fontSize = 12.sp
                    )
                    Button(
                        onClick = onExportToLocal,
                        colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                        shape = shape,
                        modifier = Modifier.fillMaxWidth().testTag("export_local_file_button")
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text(s.saveToDeviceBtn, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(s.done, color = pal.primary) }
        }
    )
}

/* ============================ Node & Name Input Dialogs ============================ */
@Composable
fun NameDialog(title: String, initial: String, pal: Pal, onDismiss: () -> Unit, onOk: (String) -> Unit) {
    val s = LocalAppStrings.current
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = { Text(title, color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.take(32) },
                singleLine = true,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = { TextButton(onClick = { onOk(text.trim()) }) { Text(s.ok, color = pal.primary) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel, color = pal.sub) } }
    )
}

@Composable
fun NodeDialog(n: Node, pal: Pal, onDismiss: () -> Unit, onOk: (String, Float?) -> Unit) {
    val s = LocalAppStrings.current
    var label by remember { mutableStateOf(n.label) }
    var value by remember { mutableStateOf(formatValue(n.value)) }
    val hasValue = n.kind == Kind.RESISTOR || n.kind == Kind.BATTERY
    val fieldShape = RoundedCornerShape(6.dp)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = { Text(if (hasValue) s.labelAndValueTitle else s.labelOnlyTitle, color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it.take(16) },
                    singleLine = true,
                    shape = fieldShape,
                    label = { Text(s.labelField) }
                )
                if (hasValue) {
                    OutlinedTextField(
                        value = value,
                        onValueChange = { value = it.take(10) },
                        singleLine = true,
                        shape = fieldShape,
                        label = { Text(if (n.kind == Kind.BATTERY) s.voltsField else s.ohmsField) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onOk(label.trim(), if (hasValue) parseValue(value) else null) }) { Text(s.ok, color = pal.primary) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel, color = pal.sub) } }
    )
}

/* ============================ File Access Security Permission Dialog ============================ */
@Composable
fun FileSecurityPermissionDialog(
    pal: Pal,
    onAuthorizeFolder: () -> Unit,
    onAuthorizeAppStorage: () -> Unit,
    onDeny: () -> Unit
) {
    val s = LocalAppStrings.current
    val btnShape = RoundedCornerShape(6.dp)
    AlertDialog(
        onDismissRequest = onDeny,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(btnShape)
                        .background(pal.bg)
                        .border(1.dp, pal.primary, btnShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = pal.primary, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(s.fileSecurityDialogTitle, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    s.fileSecurityDialogBody,
                    color = pal.sub,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                )
                Button(
                    onClick = onAuthorizeFolder,
                    colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                    shape = btnShape,
                    modifier = Modifier.fillMaxWidth().testTag("security_grant_folder_button")
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.allowFolderAccessBtn, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
                OutlinedButton(
                    onClick = onAuthorizeAppStorage,
                    border = BorderStroke(1.dp, pal.primary),
                    shape = btnShape,
                    modifier = Modifier.fillMaxWidth().testTag("security_grant_app_storage_button")
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = pal.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.allowAppSaveOnlyBtn, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDeny,
                modifier = Modifier.testTag("security_deny_file_button")
            ) {
                Text(s.cancel, color = Danger, fontWeight = FontWeight.Bold)
            }
        }
    )
}

/* ============================ Paged 2^n Unlimited Truth Table Dialog ============================ */
@Composable
fun TruthTableDialog(
    t: TTResult,
    page: BigInteger,
    pal: Pal,
    onPageChange: (BigInteger) -> Unit,
    onClose: () -> Unit
) {
    val s = LocalAppStrings.current
    val pageSizeBig = BigInteger.valueOf(64L)
    val totalPages = if (t.totalRows <= BigInteger.ZERO) {
        BigInteger.ONE
    } else {
        t.totalRows.add(pageSizeBig.subtract(BigInteger.ONE)).divide(pageSizeBig)
    }
    val hasMultiplePages = totalPages > BigInteger.ONE

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(s.truthTableTitle, color = pal.ink, modifier = Modifier.weight(1f))
                if (t.error == null && hasMultiplePages) {
                    Text(
                        s.pageOf(formatBigCount(page.add(BigInteger.ONE)), formatBigCount(totalPages)),
                        color = pal.sub,
                        fontSize = 12.sp,
                        fontFamily = TechMonoFont
                    )
                }
            }
        },
        text = {
            if (t.error != null) {
                Text(t.error, color = pal.sub)
            } else {
                val wideTable = t.heads.size > 6
                val hScroll = rememberScrollState()
                Column {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column(
                            modifier = if (wideTable) Modifier.horizontalScroll(hScroll) else Modifier.fillMaxWidth()
                        ) {
                            Row(
                                (if (wideTable) Modifier else Modifier.fillMaxWidth())
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(pal.primary)
                                    .padding(vertical = 8.dp, horizontal = if (wideTable) 4.dp else 0.dp)
                            ) {
                                t.heads.forEach { h ->
                                    Text(
                                        h,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = TechMonoFont,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = if (wideTable) Modifier.width(40.dp) else Modifier.weight(1f)
                                    )
                                }
                            }

                            LazyColumn(Modifier.heightIn(max = 320.dp)) {
                                items(t.rows.size) { rowIdx ->
                                    val r = t.rows[rowIdx]
                                    Row(
                                        (if (wideTable) Modifier else Modifier.fillMaxWidth())
                                            .padding(vertical = 6.dp, horizontal = if (wideTable) 4.dp else 0.dp)
                                    ) {
                                        r.forEachIndexed { i, v ->
                                            Text(
                                                v,
                                                color = if (i < t.nIn) pal.ink else pal.primary,
                                                fontSize = 14.sp,
                                                fontWeight = if (i < t.nIn) FontWeight.Normal else FontWeight.Bold,
                                                fontFamily = TechMonoFont,
                                                textAlign = TextAlign.Center,
                                                modifier = if (wideTable) Modifier.width(40.dp) else Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (hasMultiplePages) {
                        val startRow = page.multiply(pageSizeBig).add(BigInteger.ONE)
                        val endRow = page.add(BigInteger.ONE).multiply(pageSizeBig).min(t.totalRows)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Pill(s.prevPage, page > BigInteger.ZERO, pal) {
                                if (page > BigInteger.ZERO) onPageChange(page.subtract(BigInteger.ONE))
                            }
                            Text(
                                s.rowsRange(
                                    formatBigCount(startRow),
                                    formatBigCount(endRow),
                                    formatBigCount(t.totalRows)
                                ),
                                color = pal.sub,
                                fontSize = 11.sp,
                                fontFamily = TechMonoFont
                            )
                            Pill(s.nextPage, page < totalPages.subtract(BigInteger.ONE), pal) {
                                if (page < totalPages.subtract(BigInteger.ONE)) onPageChange(page.add(BigInteger.ONE))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text(s.close, color = pal.primary) } }
    )
}
