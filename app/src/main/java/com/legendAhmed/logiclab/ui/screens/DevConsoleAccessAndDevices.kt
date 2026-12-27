package com.legendAhmed.logiclab.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.core.model.AccessRule
import com.legendAhmed.logiclab.core.model.AppPolicy
import com.legendAhmed.logiclab.core.model.BOOTSTRAP_DEV_EMAIL
import com.legendAhmed.logiclab.core.model.DeviceRecord
import com.legendAhmed.logiclab.core.model.EnforcementMode
import com.legendAhmed.logiclab.core.model.RuleType
import com.legendAhmed.logiclab.core.model.TargetType
import com.legendAhmed.logiclab.ui.components.Pill
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.LampOn
import com.legendAhmed.logiclab.ui.theme.OnlineGreen
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DevAccessRulesTab(
    policy: AppPolicy,
    rules: List<AccessRule>,
    isAr: Boolean,
    pal: Pal,
    onSetEnforcementMode: (EnforcementMode) -> Unit,
    onAddRule: (RuleType, TargetType, String, String) -> Unit,
    onToggleRuleActive: (String, Boolean) -> Unit,
    onDeleteRule: (String) -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    val currentMode = EnforcementMode.fromWire(policy.enforcementMode)
    var filter by remember { mutableStateOf("all") } // all, blacklist, whitelist
    var search by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var confirmWhitelistOnly by remember { mutableStateOf(false) }

    val filtered = remember(rules, filter, search) {
        val q = search.trim()
        rules.filter { r ->
            val typeOk = when (filter) {
                "blacklist" -> RuleType.fromWire(r.ruleType) == RuleType.BLACKLIST
                "whitelist" -> RuleType.fromWire(r.ruleType) == RuleType.WHITELIST
                else -> true
            }
            val qOk = q.isEmpty() ||
                r.targetValue.contains(q, ignoreCase = true) ||
                r.reason.contains(q, ignoreCase = true) ||
                r.targetType.contains(q, ignoreCase = true)
            typeOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "enforcement_mode") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(pal.card)
                    .border(1.dp, if (currentMode == EnforcementMode.WHITELIST_ONLY) LampOn else pal.border, shape)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = pal.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isAr) "وضع التحكم بالوصول" else "Access Enforcement Mode",
                        color = pal.ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Text(
                    if (currentMode == EnforcementMode.WHITELIST_ONLY) {
                        if (isAr) "وضع القائمة البيضاء فقط: يُحظر الجميع عدا المسموح لهم."
                        else "Whitelist-Only: all phones are blocked unless explicitly whitelisted."
                    } else {
                        if (isAr) "وضع القائمة السوداء: يُسمح للجميع عدا المحظورين."
                        else "Blacklist Mode: everyone is allowed unless matched by a blacklist rule."
                    },
                    color = pal.sub,
                    fontSize = 11.5.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(
                        text = if (isAr) "قائمة سوداء" else "Blacklist Mode",
                        selected = currentMode == EnforcementMode.BLACKLIST,
                        pal = pal,
                        modifier = Modifier.weight(1f).testTag("dev_mode_blacklist")
                    ) { onSetEnforcementMode(EnforcementMode.BLACKLIST) }
                    Pill(
                        text = if (isAr) "بيضاء فقط" else "Whitelist Only",
                        selected = currentMode == EnforcementMode.WHITELIST_ONLY,
                        pal = pal,
                        modifier = Modifier.weight(1f).testTag("dev_mode_whitelist_only")
                    ) {
                        if (currentMode != EnforcementMode.WHITELIST_ONLY) confirmWhitelistOnly = true
                    }
                }
            }
        }

        item(key = "rules_toolbar") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Pill(if (isAr) "الكل (${rules.size})" else "All (${rules.size})", filter == "all", pal) { filter = "all" }
                    Pill(if (isAr) "السوداء" else "Blacklist", filter == "blacklist", pal) { filter = "blacklist" }
                    Pill(if (isAr) "البيضاء" else "Whitelist", filter == "whitelist", pal) { filter = "whitelist" }
                }
                Button(
                    onClick = { showAddDialog = true },
                    shape = shape,
                    colors = ButtonDefaults.buttonColors(containerColor = pal.primary, contentColor = Color.White),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("dev_add_access_rule")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isAr) "إضافة" else "Add", fontWeight = FontWeight.Bold)
                }
            }
        }

        item(key = "rules_search") {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(if (isAr) "ابحث بالمعرّف أو البريد أو السبب..." else "Search ID, email, username, or reason...", color = pal.sub, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = pal.primary, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (search.isNotEmpty()) {
                        IconButton(onClick = { search = "" }) {
                            Icon(Icons.Default.Close, contentDescription = if (isAr) "مسح" else "Clear", tint = pal.sub, modifier = Modifier.size(18.dp))
                        }
                    }
                },
                singleLine = true,
                shape = shape,
                colors = devTextFieldColors(pal),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (filtered.isEmpty()) {
            item(key = "rules_empty") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(pal.card)
                        .border(1.dp, pal.border, shape)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (isAr) "لا توجد قواعد مطابقة حالياً." else "No access rules match your filter.",
                        color = pal.sub,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { rule ->
                val isBlack = RuleType.fromWire(rule.ruleType) == RuleType.BLACKLIST
                val accent = if (isBlack) Danger else OnlineGreen
                val tLabel = when (TargetType.fromWire(rule.targetType)) {
                    TargetType.DEVICE_ID -> if (isAr) "جهاز" else "Device ID"
                    TargetType.EMAIL -> if (isAr) "بريد" else "Email"
                    TargetType.USERNAME -> if (isAr) "مستخدم" else "Username"
                    TargetType.VERSION_CODE -> if (isAr) "إصدار" else "Version"
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(pal.card)
                        .border(1.dp, if (rule.active) accent.copy(alpha = 0.55f) else pal.border, shape)
                        .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (isBlack) Icons.Default.Block else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (isBlack) (if (isAr) "حظر" else "BLACKLIST") else (if (isAr) "سماح" else "WHITELIST"),
                            color = accent,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = if (isAr) null else TechMonoFont
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            tLabel,
                            color = pal.sub,
                            fontSize = 10.5.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(pal.bg)
                                .border(1.dp, pal.border, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                        Spacer(Modifier.weight(1f))
                        Switch(
                            checked = rule.active,
                            onCheckedChange = { onToggleRuleActive(rule.id, it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = accent
                            )
                        )
                        IconButton(onClick = { onDeleteRule(rule.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = if (isAr) "حذف" else "Delete", tint = pal.sub, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(
                        rule.targetValue,
                        color = pal.ink,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = TechMonoFont,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    if (rule.reason.isNotBlank()) {
                        Text(
                            rule.reason,
                            color = pal.sub,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(top = 2.dp, end = 8.dp, bottom = 6.dp)
                        )
                    } else {
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddAccessRuleDialog(
            isAr = isAr,
            pal = pal,
            onDismiss = { showAddDialog = false },
            onSave = { rType, tType, target, reason ->
                showAddDialog = false
                onAddRule(rType, tType, target, reason)
            }
        )
    }

    if (confirmWhitelistOnly) {
        AlertDialog(
            onDismissRequest = { confirmWhitelistOnly = false },
            containerColor = pal.card,
            title = { Text(if (isAr) "تفعيل القائمة البيضاء فقط؟" else "Enable Whitelist-Only Mode?", color = pal.ink, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (isAr) "سيتم منع كل الأجهزة والحسابات غير الموجودة في القائمة البيضاء (يظل حساب المطوّر مفتوحاً)."
                    else "Every phone not explicitly whitelisted will be blocked. Your verified dev account remains accessible.",
                    color = pal.sub,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmWhitelistOnly = false
                        onSetEnforcementMode(EnforcementMode.WHITELIST_ONLY)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LampOn, contentColor = Color.Black)
                ) { Text(if (isAr) "تفعيل" else "Enable", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmWhitelistOnly = false }) { Text(if (isAr) "إلغاء" else "Cancel", color = pal.sub) }
            }
        )
    }
}

@Composable
private fun AddAccessRuleDialog(
    isAr: Boolean,
    pal: Pal,
    onDismiss: () -> Unit,
    onSave: (RuleType, TargetType, String, String) -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    var ruleType by remember { mutableStateOf(RuleType.BLACKLIST) }
    var targetType by remember { mutableStateOf(TargetType.DEVICE_ID) }
    var targetValue by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }

    val hint = when (targetType) {
        TargetType.DEVICE_ID -> if (isAr) "مثال: d_a1b2c3..." else "e.g. d_a1b2c3..."
        TargetType.EMAIL -> if (isAr) "مثال: user@gmail.com" else "e.g. user@gmail.com"
        TargetType.USERNAME -> if (isAr) "مثال: student01" else "e.g. student01"
        TargetType.VERSION_CODE -> if (isAr) "مثال: 1" else "e.g. 1"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        title = { Text(if (isAr) "إضافة قاعدة وصول" else "Add Access Rule", color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(if (isAr) "حظر" else "Blacklist", ruleType == RuleType.BLACKLIST, pal, Modifier.weight(1f)) {
                        ruleType = RuleType.BLACKLIST
                    }
                    Pill(if (isAr) "سماح" else "Whitelist", ruleType == RuleType.WHITELIST, pal, Modifier.weight(1f)) {
                        ruleType = RuleType.WHITELIST
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Pill(if (isAr) "معرّف الجهاز" else "Device ID", targetType == TargetType.DEVICE_ID, pal) { targetType = TargetType.DEVICE_ID }
                    Pill(if (isAr) "البريد" else "Email", targetType == TargetType.EMAIL, pal) { targetType = TargetType.EMAIL }
                    Pill(if (isAr) "اسم المستخدم" else "Username", targetType == TargetType.USERNAME, pal) { targetType = TargetType.USERNAME }
                    Pill(if (isAr) "الإصدار" else "Version", targetType == TargetType.VERSION_CODE, pal) { targetType = TargetType.VERSION_CODE }
                }
                OutlinedTextField(
                    value = targetValue,
                    onValueChange = { targetValue = it.take(160) },
                    label = { Text(hint, fontSize = 12.sp) },
                    singleLine = true,
                    colors = devTextFieldColors(pal),
                    shape = shape,
                    modifier = Modifier.fillMaxWidth().testTag("dev_rule_target_input")
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it.take(240) },
                    label = { Text(if (isAr) "السبب / ملاحظة" else "Reason / note", fontSize = 12.sp) },
                    colors = devTextFieldColors(pal),
                    shape = shape,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(ruleType, targetType, targetValue, reason) },
                enabled = targetValue.trim().isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (ruleType == RuleType.BLACKLIST) Danger else OnlineGreen,
                    contentColor = Color.White
                )
            ) { Text(if (isAr) "حفظ" else "Save", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (isAr) "إلغاء" else "Cancel", color = pal.sub) }
        }
    )
}

@Composable
fun DevDevicesTab(
    devices: List<DeviceRecord>,
    rules: List<AccessRule>,
    policy: AppPolicy,
    currentDeviceId: String,
    isAr: Boolean,
    pal: Pal,
    onQuickBlacklist: (DeviceRecord) -> Unit,
    onQuickWhitelist: (DeviceRecord) -> Unit
) {
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val shape = RoundedCornerShape(6.dp)
    var search by remember { mutableStateOf("") }
    val fmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    val filtered = remember(devices, search) {
        val q = search.trim()
        if (q.isEmpty()) devices
        else devices.filter {
            it.id.contains(q, ignoreCase = true) ||
                it.email.contains(q, ignoreCase = true) ||
                it.username.contains(q, ignoreCase = true) ||
                it.versionName.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "devices_search") {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(if (isAr) "ابحث في الأجهزة المتصلة..." else "Search connected devices...", color = pal.sub, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = pal.primary, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (search.isNotEmpty()) {
                        IconButton(onClick = { search = "" }) {
                            Icon(Icons.Default.Close, contentDescription = if (isAr) "مسح" else "Clear", tint = pal.sub, modifier = Modifier.size(18.dp))
                        }
                    }
                },
                singleLine = true,
                shape = shape,
                colors = devTextFieldColors(pal),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (filtered.isEmpty()) {
            item(key = "devices_empty") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(pal.card)
                        .border(1.dp, pal.border, shape)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (isAr) "لا توجد أجهزة مسجلة مطابقة." else "No connected devices found.",
                        color = pal.sub,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { dev ->
                val isDevPhone = BOOTSTRAP_DEV_EMAIL.isNotBlank() &&
                    dev.email.equals(BOOTSTRAP_DEV_EMAIL, ignoreCase = true)
                val matching = rules.filter { it.active && it.matches(dev.id, dev.email, dev.username, dev.versionCode) }
                val isWhitelisted = matching.any { RuleType.fromWire(it.ruleType) == RuleType.WHITELIST }
                val isBlacklisted = !isWhitelisted && matching.any { RuleType.fromWire(it.ruleType) == RuleType.BLACKLIST }
                val isOutdated = !isWhitelisted && !isDevPhone && policy.minVersionCode > 0 && dev.versionCode < policy.minVersionCode

                val (statusText, statusColor) = when {
                    isDevPhone -> (if (isAr) "مطوّر" else "DEV") to pal.primary
                    isWhitelisted -> (if (isAr) "بيضاء" else "WHITELISTED") to OnlineGreen
                    isBlacklisted -> (if (isAr) "محظور" else "BLACKLISTED") to Danger
                    isOutdated -> (if (isAr) "قديم" else "OUTDATED") to LampOn
                    else -> (if (isAr) "مسموح" else "ALLOWED") to OnlineGreen
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(pal.card)
                        .border(1.dp, if (dev.id == currentDeviceId) pal.primary else pal.border, shape)
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = statusColor, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                dev.username.ifBlank { dev.email.ifBlank { dev.id } } +
                                    if (dev.id == currentDeviceId) (if (isAr) " (هذا الهاتف)" else " (This phone)") else "",
                                color = pal.ink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                dev.id,
                                color = pal.sub,
                                fontSize = 11.sp,
                                fontFamily = TechMonoFont
                            )
                        }
                        Text(
                            statusText,
                            color = statusColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = if (isAr) null else TechMonoFont,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(statusColor.copy(alpha = 0.14f))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${dev.email.ifBlank { "-" }}  •  v${dev.versionName} (${dev.versionCode})",
                        color = pal.sub,
                        fontSize = 11.5.sp
                    )
                    val lastSeenStr = dev.lastSeenAt?.toDate()?.let { fmt.format(it) } ?: "—"
                    Text(
                        "${dev.platform}  •  " + (if (isAr) "آخر ظهور: " else "Seen: ") + lastSeenStr,
                        color = pal.sub.copy(alpha = 0.85f),
                        fontSize = 10.5.sp,
                        fontFamily = if (isAr) null else TechMonoFont
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(dev.id))
                                Toast.makeText(ctx, if (isAr) "تم نسخ معرّف الجهاز" else "Copied device ID", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = if (isAr) "نسخ المعرّف" else "Copy ID", tint = pal.primary, modifier = Modifier.size(18.dp))
                        }
                        OutlinedButton(
                            onClick = { onQuickWhitelist(dev) },
                            border = BorderStroke(1.dp, OnlineGreen),
                            shape = shape,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text(if (isAr) "قائمة بيضاء" else "Whitelist", color = OnlineGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onQuickBlacklist(dev) },
                            border = BorderStroke(1.dp, Danger),
                            shape = shape,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text(if (isAr) "حظر" else "Blacklist", color = Danger, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
