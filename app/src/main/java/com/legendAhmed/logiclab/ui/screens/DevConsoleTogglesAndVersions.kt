package com.legendAhmed.logiclab.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.core.model.AppFeatureFlag
import com.legendAhmed.logiclab.core.model.AppPolicy
import com.legendAhmed.logiclab.core.model.FeatureGroup
import com.legendAhmed.logiclab.core.model.VersionFeatureOverride
import com.legendAhmed.logiclab.core.model.VersionMatchType
import com.legendAhmed.logiclab.ui.components.Pill
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.LampOn
import com.legendAhmed.logiclab.ui.theme.OnlineGreen
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont

@Composable
fun DevTogglesTab(
    policy: AppPolicy,
    isAr: Boolean,
    pal: Pal,
    onToggleFeature: (AppFeatureFlag, Boolean) -> Unit,
    onSetGroupEnabled: (FeatureGroup, Boolean) -> Unit,
    onResetAll: () -> Unit,
    onSetMaintenance: (Boolean, String) -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    var search by remember { mutableStateOf("") }
    var maintMsg by remember(policy.maintenanceMessage) { mutableStateOf(policy.maintenanceMessage) }
    var confirmMaintEnable by remember { mutableStateOf(false) }
    val expandedGroups = remember {
        mutableStateMapOf<FeatureGroup, Boolean>().apply {
            FeatureGroup.entries.forEach { put(it, true) }
        }
    }

    val q = search.trim()
    val groups = remember(q, isAr) {
        FeatureGroup.entries.mapNotNull { group ->
            val items = AppFeatureFlag.entries.filter { f ->
                f.group == group && (
                    q.isEmpty() ||
                        f.labelEn.contains(q, ignoreCase = true) ||
                        f.labelAr.contains(q, ignoreCase = true) ||
                        f.descEn.contains(q, ignoreCase = true) ||
                        f.key.contains(q, ignoreCase = true)
                    )
            }
            if (items.isEmpty()) null else group to items
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Master Maintenance Kill-Switch
        item(key = "maintenance_card") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(pal.card)
                    .border(
                        1.dp,
                        if (policy.maintenanceMode) Danger else pal.border,
                        shape
                    )
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background((if (policy.maintenanceMode) Danger else LampOn).copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Build,
                            contentDescription = null,
                            tint = if (policy.maintenanceMode) Danger else LampOn,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (isAr) "وضع الصيانة الشامل" else "Global Maintenance Mode",
                            color = pal.ink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            if (policy.maintenanceMode) {
                                if (isAr) "مفعّل — التطبيق مقفل للمستخدمين" else "ACTIVE — Non-dev phones are locked"
                            } else {
                                if (isAr) "إيقاف التطبيق بالكامل برسالة مخصصة" else "Lock all non-dev phones with a custom message"
                            },
                            color = if (policy.maintenanceMode) Danger else pal.sub,
                            fontSize = 11.5.sp
                        )
                    }
                    Switch(
                        checked = policy.maintenanceMode,
                        onCheckedChange = { checked ->
                            if (checked) confirmMaintEnable = true
                            else onSetMaintenance(false, maintMsg)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Danger
                        ),
                        modifier = Modifier.testTag("dev_maintenance_switch")
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = maintMsg,
                    onValueChange = { maintMsg = it.take(400) },
                    label = { Text(if (isAr) "رسالة الصيانة" else "Maintenance message", fontSize = 12.sp) },
                    colors = devTextFieldColors(pal),
                    shape = shape,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onResetAll,
                        border = BorderStroke(1.dp, OnlineGreen),
                        shape = shape,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("dev_reset_all_enabled")
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = null, tint = OnlineGreen, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (isAr) "تفعيل الكل" else "Enable All",
                            color = OnlineGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = { onSetMaintenance(policy.maintenanceMode, maintMsg) },
                        shape = shape,
                        colors = ButtonDefaults.buttonColors(containerColor = pal.primary, contentColor = Color.White),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text(if (isAr) "حفظ الرسالة" else "Save Message", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Search filter
        item(key = "toggle_search") {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(if (isAr) "ابحث عن ميزة أو مفتاح..." else "Search feature or key...", color = pal.sub, fontSize = 13.sp) },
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
                modifier = Modifier.fillMaxWidth().testTag("dev_toggles_search")
            )
        }

        // Collapsible Feature Categories
        items(groups, key = { it.first.name }) { (group, flags) ->
            val expanded = expandedGroups[group] ?: true
            val enabledCount = flags.count { policy.featureFlags[it.key] ?: true }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(pal.card)
                    .border(1.dp, pal.border, shape)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedGroups[group] = !expanded }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (isAr) group.titleAr else group.titleEn,
                            color = pal.ink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            "$enabledCount / ${flags.size} " + if (isAr) "مفعّل" else "enabled",
                            color = if (enabledCount == flags.size) OnlineGreen else LampOn,
                            fontSize = 11.sp,
                            fontFamily = if (isAr) null else TechMonoFont
                        )
                    }
                    TextButton(onClick = { onSetGroupEnabled(group, enabledCount < flags.size) }) {
                        Text(
                            if (enabledCount < flags.size) {
                                if (isAr) "تفعيل الكل" else "All On"
                            } else {
                                if (isAr) "إيقاف الكل" else "All Off"
                            },
                            color = pal.primary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = pal.sub
                    )
                }
                AnimatedVisibility(visible = expanded) {
                    Column {
                        flags.forEachIndexed { idx, flag ->
                            if (idx == 0) HorizontalDivider(color = pal.border)
                            val checked = policy.featureFlags[flag.key] ?: true
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        if (isAr) flag.labelAr else flag.labelEn,
                                        color = pal.ink,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp
                                    )
                                    Text(
                                        if (isAr) flag.descAr else flag.descEn,
                                        color = pal.sub,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    )
                                    Text(
                                        flag.key,
                                        color = pal.sub.copy(alpha = 0.7f),
                                        fontSize = 9.5.sp,
                                        fontFamily = TechMonoFont
                                    )
                                }
                                Switch(
                                    checked = checked,
                                    onCheckedChange = { onToggleFeature(flag, it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = OnlineGreen,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = Danger.copy(alpha = 0.7f)
                                    ),
                                    modifier = Modifier.testTag("dev_flag_${flag.key}")
                                )
                            }
                            if (idx < flags.lastIndex) {
                                HorizontalDivider(color = pal.border.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 14.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmMaintEnable) {
        AlertDialog(
            onDismissRequest = { confirmMaintEnable = false },
            containerColor = pal.card,
            title = { Text(if (isAr) "تفعيل وضع الصيانة؟" else "Enable Maintenance Mode?", color = pal.ink, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (isAr) "سيتم قفل التطبيق فوراً على جميع الهواتف غير المطوّرة."
                    else "All non-developer phones will immediately see the maintenance screen. Your dev account stays unlocked.",
                    color = pal.sub,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmMaintEnable = false
                        onSetMaintenance(true, maintMsg)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Danger, contentColor = Color.White)
                ) { Text(if (isAr) "تفعيل" else "Lock App", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmMaintEnable = false }) {
                    Text(if (isAr) "إلغاء" else "Cancel", color = pal.sub)
                }
            }
        )
    }
}

@Composable
fun DevVersionsTab(
    policy: AppPolicy,
    installedVersionCode: Int,
    installedVersionName: String,
    isAr: Boolean,
    pal: Pal,
    onSaveMinVersion: (Int, String, Int, String, String) -> Unit,
    onAddOverride: (VersionFeatureOverride) -> Unit,
    onRemoveOverride: (Int) -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    var minVerInput by remember(policy.minVersionCode) { mutableStateOf(policy.minVersionCode.toString()) }
    var latestVerNameInput by remember(policy.latestVersionName) { mutableStateOf(policy.latestVersionName) }
    var latestVerCodeInput by remember(policy.latestVersionCode) {
        mutableStateOf(if (policy.latestVersionCode > 0) policy.latestVersionCode.toString() else "")
    }
    var updateUrlInput by remember(policy.updateUrl) { mutableStateOf(policy.updateUrl) }
    var updateMsg by remember(policy.updateMessage) { mutableStateOf(policy.updateMessage) }
    val trimmedUrl = updateUrlInput.trim()
    val urlInvalid = trimmedUrl.isNotEmpty() && !com.legendAhmed.logiclab.core.model.isSafeUpdateUrl(trimmedUrl)
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "min_version_card") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(pal.card)
                    .border(1.dp, pal.border, shape)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = LampOn, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (isAr) "إدارة الإصدارات ورابط التحديث" else "Version Gate & Release URL",
                            color = pal.ink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            if (isAr) "الإصدار الحالي على هذا الهاتف: V$installedVersionName ($installedVersionCode)"
                            else "This phone: V$installedVersionName (code $installedVersionCode)",
                            color = pal.sub,
                            fontSize = 11.sp,
                            fontFamily = if (isAr) null else TechMonoFont
                        )
                    }
                }
                OutlinedTextField(
                    value = minVerInput,
                    onValueChange = { minVerInput = it.filter { c -> c.isDigit() }.take(7) },
                    label = { Text(if (isAr) "الحد الأدنى لرقم الإصدار (0 للتعطيل)" else "Min versionCode (0 = disabled)", fontSize = 12.sp) },
                    singleLine = true,
                    colors = devTextFieldColors(pal),
                    shape = shape,
                    modifier = Modifier.fillMaxWidth().testTag("dev_min_version_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = latestVerNameInput,
                        onValueChange = { latestVerNameInput = it.take(32) },
                        label = { Text(if (isAr) "أحدث اسم إصدار" else "Latest versionName", fontSize = 12.sp) },
                        placeholder = { Text("3.8.1", fontSize = 12.sp, color = pal.sub.copy(alpha = 0.6f)) },
                        singleLine = true,
                        colors = devTextFieldColors(pal),
                        shape = shape,
                        modifier = Modifier.weight(1f).testTag("dev_latest_version_name_input")
                    )
                    OutlinedTextField(
                        value = latestVerCodeInput,
                        onValueChange = { latestVerCodeInput = it.filter { c -> c.isDigit() }.take(7) },
                        label = { Text(if (isAr) "أحدث versionCode" else "Latest versionCode", fontSize = 12.sp) },
                        placeholder = { Text("30801", fontSize = 12.sp, color = pal.sub.copy(alpha = 0.6f)) },
                        singleLine = true,
                        colors = devTextFieldColors(pal),
                        shape = shape,
                        modifier = Modifier.weight(1f).testTag("dev_latest_version_code_input")
                    )
                }
                OutlinedTextField(
                    value = updateUrlInput,
                    onValueChange = { updateUrlInput = it.take(300) },
                    label = {
                        Text(
                            if (isAr) "رابط إصدارات GitHub (https://...)" else "GitHub Releases URL (https://...)",
                            fontSize = 12.sp
                        )
                    },
                    placeholder = {
                        Text(
                            "https://github.com/.../releases/latest",
                            fontSize = 11.5.sp,
                            color = pal.sub.copy(alpha = 0.6f)
                        )
                    },
                    isError = urlInvalid,
                    supportingText = if (urlInvalid) {
                        {
                            Text(
                                if (isAr) "يجب أن يبدأ الرابط بـ https://" else "URL must start with https:// and have a valid host",
                                color = Danger,
                                fontSize = 11.sp
                            )
                        }
                    } else null,
                    singleLine = true,
                    colors = devTextFieldColors(pal),
                    shape = shape,
                    modifier = Modifier.fillMaxWidth().testTag("dev_update_url_input")
                )
                OutlinedTextField(
                    value = updateMsg,
                    onValueChange = { updateMsg = it.take(400) },
                    label = { Text(if (isAr) "رسالة التحديث" else "Update message", fontSize = 12.sp) },
                    colors = devTextFieldColors(pal),
                    shape = shape,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onSaveMinVersion(
                            minVerInput.toIntOrNull() ?: 0,
                            latestVerNameInput,
                            latestVerCodeInput.toIntOrNull() ?: 0,
                            trimmedUrl,
                            updateMsg
                        )
                    },
                    enabled = !urlInvalid,
                    shape = shape,
                    colors = ButtonDefaults.buttonColors(containerColor = pal.primary, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dev_save_min_version")
                ) {
                    Text(if (isAr) "حفظ إعدادات الإصدار" else "Save Version Settings", fontWeight = FontWeight.Bold)
                }
            }
        }

        item(key = "overrides_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (isAr) "تعطيل ميزات لإصدارات أقدم" else "Per-Version Feature Overrides",
                        color = pal.ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        if (isAr) "عطّل ميزات محددة لأي إصدار قديم."
                        else "Disable specific features on older or exact versionCodes.",
                        color = pal.sub,
                        fontSize = 11.5.sp
                    )
                }
                Button(
                    onClick = { showAddDialog = true },
                    shape = shape,
                    colors = ButtonDefaults.buttonColors(containerColor = pal.primary, contentColor = Color.White),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("dev_add_version_override")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isAr) "قاعدة" else "Add", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (policy.versionOverrides.isEmpty()) {
            item(key = "no_overrides") {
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
                        if (isAr) "لا توجد قواعد إصدارات مضافة بعد." else "No version override rules yet.",
                        color = pal.sub,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            itemsIndexed(policy.versionOverrides) { index, ov ->
                val matchesThis = ov.matches(installedVersionCode)
                val opText = if (VersionMatchType.fromWire(ov.matchType) == VersionMatchType.AT_MOST) "<=" else "=="
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(pal.card)
                        .border(1.dp, if (matchesThis) LampOn else pal.border, shape)
                        .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "versionCode $opText ${ov.versionCode}",
                                color = pal.ink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                fontFamily = TechMonoFont
                            )
                            if (matchesThis) {
                                Text(
                                    if (isAr) "يطابق هذا الهاتف" else "Matches this phone",
                                    color = LampOn,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(LampOn.copy(alpha = 0.14f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (ov.note.isNotBlank()) {
                            Text(ov.note, color = pal.sub, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                        Spacer(Modifier.height(4.dp))
                        val labels = ov.disabledFeatures.mapNotNull { AppFeatureFlag.byKey(it) }
                            .joinToString(", ") { if (isAr) it.labelAr else it.labelEn }
                        Text(
                            (if (isAr) "معطّل: " else "Disabled: ") + labels.ifBlank { ov.disabledFeatures.joinToString(", ") },
                            color = Danger,
                            fontSize = 11.5.sp
                        )
                    }
                    IconButton(onClick = { onRemoveOverride(index) }) {
                        Icon(Icons.Default.Delete, contentDescription = if (isAr) "حذف القاعدة" else "Remove rule", tint = Danger, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddVersionOverrideDialog(
            defaultVersionCode = installedVersionCode,
            isAr = isAr,
            pal = pal,
            onDismiss = { showAddDialog = false },
            onSave = { ov ->
                showAddDialog = false
                onAddOverride(ov)
            }
        )
    }
}

@Composable
private fun AddVersionOverrideDialog(
    defaultVersionCode: Int,
    isAr: Boolean,
    pal: Pal,
    onDismiss: () -> Unit,
    onSave: (VersionFeatureOverride) -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    var matchType by remember { mutableStateOf(VersionMatchType.AT_MOST) }
    var verInput by remember { mutableStateOf(defaultVersionCode.toString()) }
    var note by remember { mutableStateOf("") }
    val selectedFlags = remember { mutableStateListOf<String>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        title = { Text(if (isAr) "قاعدة تعطيل لإصدار" else "Add Version Override", color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(
                        text = if (isAr) "أقدم أو يساوي <=" else "Older or Equal <=",
                        selected = matchType == VersionMatchType.AT_MOST,
                        pal = pal,
                        modifier = Modifier.weight(1f)
                    ) { matchType = VersionMatchType.AT_MOST }
                    Pill(
                        text = if (isAr) "يساوي ==" else "Exact ==",
                        selected = matchType == VersionMatchType.EXACT,
                        pal = pal,
                        modifier = Modifier.weight(1f)
                    ) { matchType = VersionMatchType.EXACT }
                }
                OutlinedTextField(
                    value = verInput,
                    onValueChange = { verInput = it.filter { c -> c.isDigit() }.take(7) },
                    label = { Text(if (isAr) "رقم الإصدار" else "versionCode", fontSize = 12.sp) },
                    singleLine = true,
                    colors = devTextFieldColors(pal),
                    shape = shape,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(120) },
                    label = { Text(if (isAr) "ملاحظة (اختياري)" else "Note (optional)", fontSize = 12.sp) },
                    singleLine = true,
                    colors = devTextFieldColors(pal),
                    shape = shape,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    if (isAr) "اختر الميزات المراد تعطيلها (${selectedFlags.size}):" else "Select features to disable (${selectedFlags.size}):",
                    color = pal.ink,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
                LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f, fill = false)) {
                    items(AppFeatureFlag.entries, key = { it.key }) { flag ->
                        val checked = flag.key in selectedFlags
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) selectedFlags.remove(flag.key)
                                    else selectedFlags.add(flag.key)
                                }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    if (it) { if (flag.key !in selectedFlags) selectedFlags.add(flag.key) }
                                    else selectedFlags.remove(flag.key)
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Danger)
                            )
                            Text(
                                if (isAr) flag.labelAr else flag.labelEn,
                                color = pal.ink,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val code = verInput.toIntOrNull()?.coerceAtLeast(1) ?: return@Button
                    if (selectedFlags.isEmpty()) return@Button
                    onSave(
                        VersionFeatureOverride(
                            matchType = matchType.wire,
                            versionCode = code,
                            disabledFeatures = selectedFlags.toList(),
                            note = note.trim()
                        )
                    )
                },
                enabled = (verInput.toIntOrNull() ?: 0) >= 1 && selectedFlags.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = pal.primary, contentColor = Color.White)
            ) { Text(if (isAr) "حفظ" else "Save", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (isAr) "إلغاء" else "Cancel", color = pal.sub) }
        }
    )
}

@Composable
fun devTextFieldColors(pal: Pal) = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = pal.bg,
    unfocusedContainerColor = pal.bg,
    focusedBorderColor = pal.primary,
    unfocusedBorderColor = pal.border,
    focusedTextColor = pal.ink,
    unfocusedTextColor = pal.ink,
    cursorColor = pal.primary,
    focusedLabelColor = pal.primary,
    unfocusedLabelColor = pal.sub
)
