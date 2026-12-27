package com.legendAhmed.logiclab.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.legendAhmed.logiclab.core.localization.LocalAppStrings
import com.legendAhmed.logiclab.core.model.AppPolicy
import com.legendAhmed.logiclab.core.model.BOOTSTRAP_DEV_EMAIL
import com.legendAhmed.logiclab.core.model.DevAdminRecord
import com.legendAhmed.logiclab.core.model.RuleType
import com.legendAhmed.logiclab.core.model.TargetType
import com.legendAhmed.logiclab.core.model.isBootstrapDevEmail
import com.legendAhmed.logiclab.data.RemoteControlRepository
import com.legendAhmed.logiclab.ui.components.Pill
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.LampOn
import com.legendAhmed.logiclab.ui.theme.OnlineGreen
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont
import com.legendAhmed.logiclab.ui.viewmodel.DevConsoleUiState
import com.legendAhmed.logiclab.ui.viewmodel.DevConsoleViewModel
import com.legendAhmed.logiclab.ui.viewmodel.SyncStatus

@Composable
fun DevConsoleScreen(
    repository: RemoteControlRepository,
    currentUserId: String,
    currentEmail: String,
    isEmailVerified: Boolean,
    installedVersionCode: Int,
    installedVersionName: String,
    currentDeviceId: String = "",
    pal: Pal,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val s = LocalAppStrings.current
    val isAr = s.isArabic
    val ctx = LocalContext.current

    val devVm: DevConsoleViewModel = viewModel(
        key = "dev_console_$currentUserId",
        factory = viewModelFactory {
            initializer {
                DevConsoleViewModel(
                    repository = repository,
                    currentUserId = currentUserId
                )
            }
        }
    )

    val syncStatus by devVm.syncStatus.collectAsStateWithLifecycle()
    val policyState by devVm.policyState.collectAsStateWithLifecycle()
    val rulesState by devVm.rulesState.collectAsStateWithLifecycle()
    val devicesState by devVm.devicesState.collectAsStateWithLifecycle()
    val adminsState by devVm.adminsState.collectAsStateWithLifecycle()

    val isPrimaryBootstrapDev = isBootstrapDevEmail(currentEmail, isEmailVerified)
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAdminsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(devVm) {
        devVm.toastMessage.collect { msg ->
            Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
        }
    }

    val policy = (policyState as? DevConsoleUiState.Success)?.data ?: AppPolicy()
    val rules = (rulesState as? DevConsoleUiState.Success)?.data.orEmpty()
    val devices = (devicesState as? DevConsoleUiState.Success)?.data.orEmpty()
    val admins = (adminsState as? DevConsoleUiState.Success)?.data.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pal.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(pal.card)
                .border(BorderStroke(1.dp, pal.border))
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("dev_console_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = if (isAr) "رجوع" else "Back",
                    tint = pal.ink
                )
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                Text(
                    text = if (isAr) "لوحة تحكم المطور" else "Developer Console",
                    color = pal.ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = currentEmail,
                    color = pal.sub,
                    fontSize = 11.sp,
                    fontFamily = TechMonoFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Live Sync Status Badge
            val (badgeColor, badgeIcon, badgeText) = when (syncStatus) {
                SyncStatus.SYNCED -> Triple(OnlineGreen, Icons.Default.CloudDone, if (isAr) "متزامن" else "Synced")
                SyncStatus.SAVING -> Triple(LampOn, Icons.Default.Sync, if (isAr) "حفظ..." else "Saving")
                SyncStatus.ERROR -> Triple(Danger, Icons.Default.CloudOff, if (isAr) "خطأ" else "Error")
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(badgeColor.copy(alpha = 0.14f))
                    .border(1.dp, badgeColor.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(badgeIcon, contentDescription = null, tint = badgeColor, modifier = Modifier.size(13.dp))
                Text(badgeText, color = badgeColor, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.width(2.dp))
            IconButton(
                onClick = { showAdminsDialog = true },
                modifier = Modifier.testTag("dev_console_admins_button")
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = if (isAr) "حسابات المطورين" else "Developer Admins",
                    tint = pal.primary
                )
            }
        }

        // Sub-tab bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf(
                if (isAr) "الميزات" else "Toggles",
                if (isAr) "الإصدارات" else "Versions",
                if (isAr) "الوصول (${rules.size})" else "Access (${rules.size})",
                if (isAr) "الأجهزة (${devices.size})" else "Devices (${devices.size})"
            )
            tabs.forEachIndexed { idx, label ->
                Pill(
                    text = label,
                    selected = selectedTab == idx,
                    pal = pal,
                    modifier = Modifier.testTag("dev_tab_$idx")
                ) { selectedTab = idx }
            }
        }

        // Status banner if loading or error
        val activeError = when (selectedTab) {
            0, 1 -> (policyState as? DevConsoleUiState.Error)?.message
            2 -> (rulesState as? DevConsoleUiState.Error)?.message
            else -> (devicesState as? DevConsoleUiState.Error)?.message
        }
        val activeLoading = when (selectedTab) {
            0, 1 -> policyState is DevConsoleUiState.Loading
            2 -> rulesState is DevConsoleUiState.Loading
            else -> devicesState is DevConsoleUiState.Loading
        }

        if (activeError != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Danger.copy(alpha = 0.12f))
                    .border(1.dp, Danger.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.CloudOff, contentDescription = null, tint = Danger, modifier = Modifier.size(16.dp))
                Text(activeError, color = Danger, fontSize = 12.sp)
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                activeLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = pal.primary)
                    }
                }
                selectedTab == 0 -> DevTogglesTab(
                    policy = policy,
                    isAr = isAr,
                    pal = pal,
                    onToggleFeature = devVm::toggleFeature,
                    onSetGroupEnabled = devVm::setGroupEnabled,
                    onResetAll = devVm::resetAllFeaturesEnabled,
                    onSetMaintenance = devVm::setMaintenanceMode
                )
                selectedTab == 1 -> DevVersionsTab(
                    policy = policy,
                    installedVersionCode = installedVersionCode,
                    installedVersionName = installedVersionName,
                    isAr = isAr,
                    pal = pal,
                    onSaveMinVersion = devVm::updateMinVersion,
                    onAddOverride = devVm::addVersionOverride,
                    onRemoveOverride = devVm::removeVersionOverride
                )
                selectedTab == 2 -> DevAccessRulesTab(
                    policy = policy,
                    rules = rules,
                    isAr = isAr,
                    pal = pal,
                    onSetEnforcementMode = devVm::setEnforcementMode,
                    onAddRule = devVm::addOrUpdateAccessRule,
                    onToggleRuleActive = devVm::toggleRuleActive,
                    onDeleteRule = devVm::deleteRule
                )
                else -> DevDevicesTab(
                    devices = devices,
                    rules = rules,
                    policy = policy,
                    currentDeviceId = currentDeviceId,
                    isAr = isAr,
                    pal = pal,
                    onQuickBlacklist = { dev ->
                        devVm.addOrUpdateAccessRule(
                            RuleType.BLACKLIST,
                            TargetType.DEVICE_ID,
                            dev.id,
                            if (isAr) "تم حظر الجهاز من لوحة المطور" else "Blacklisted from Dev Console"
                        )
                    },
                    onQuickWhitelist = { dev ->
                        devVm.addOrUpdateAccessRule(
                            RuleType.WHITELIST,
                            TargetType.DEVICE_ID,
                            dev.id,
                            if (isAr) "تمت إضافة الجهاز للقائمة البيضاء" else "Whitelisted from Dev Console"
                        )
                    }
                )
            }
        }
    }

    if (showAdminsDialog) {
        DevAdminsDialog(
            admins = admins,
            canManage = isPrimaryBootstrapDev,
            isAr = isAr,
            pal = pal,
            onAddAdmin = devVm::addDevAdmin,
            onRemoveAdmin = devVm::removeDevAdmin,
            onDismiss = { showAdminsDialog = false }
        )
    }
}

@Composable
private fun DevAdminsDialog(
    admins: List<DevAdminRecord>,
    canManage: Boolean,
    isAr: Boolean,
    pal: Pal,
    onAddAdmin: (String, String, String) -> Unit,
    onRemoveAdmin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var uidInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    val shape = RoundedCornerShape(6.dp)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = {
            Text(
                if (isAr) "المطورون المعتمدون" else "Authorized Dev Admins",
                color = pal.ink,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(pal.primary.copy(alpha = 0.1f))
                        .border(1.dp, pal.primary.copy(alpha = 0.4f), shape)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(OnlineGreen))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (isAr) "المطور الرئيسي (دائم)" else "Primary Developer (Locked)",
                            color = pal.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        )
                        Text(
                            BOOTSTRAP_DEV_EMAIL.ifBlank {
                                if (isAr) "غير مضبوط محلياً" else "Not configured locally"
                            },
                            color = pal.ink,
                            fontSize = 11.5.sp,
                            fontFamily = TechMonoFont
                        )
                    }
                }

                if (admins.isNotEmpty()) {
                    HorizontalDivider(color = pal.border)
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 180.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(admins, key = { it.id }) { admin ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(pal.bg)
                                    .border(1.dp, pal.border, shape)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        admin.email.ifBlank { admin.displayName.ifBlank { admin.id } },
                                        color = pal.ink,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "UID: ${admin.id}",
                                        color = pal.sub,
                                        fontSize = 10.sp,
                                        fontFamily = TechMonoFont,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (canManage) {
                                    IconButton(
                                        onClick = { onRemoveAdmin(admin.id) },
                                        modifier = Modifier.testTag("remove_admin_${admin.id}")
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = if (isAr) "حذف" else "Remove",
                                            tint = Danger,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        if (isAr) "لا يوجد مطورون إضافيون حالياً." else "No extra developer UIDs added yet.",
                        color = pal.sub,
                        fontSize = 12.sp
                    )
                }

                if (canManage) {
                    HorizontalDivider(color = pal.border)
                    Text(
                        if (isAr) "إضافة مطور عبر UID" else "Grant Dev Access by UID",
                        color = pal.ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = uidInput,
                        onValueChange = { uidInput = it },
                        singleLine = true,
                        label = { Text("Firebase Auth UID", fontSize = 11.sp) },
                        colors = devTextFieldColors(pal),
                        modifier = Modifier.fillMaxWidth().testTag("dev_admin_uid_input")
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        singleLine = true,
                        label = { Text(if (isAr) "البريد الإلكتروني" else "Email", fontSize = 11.sp) },
                        colors = devTextFieldColors(pal),
                        modifier = Modifier.fillMaxWidth().testTag("dev_admin_email_input")
                    )
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        singleLine = true,
                        label = { Text(if (isAr) "الاسم (اختياري)" else "Display Name (optional)", fontSize = 11.sp) },
                        colors = devTextFieldColors(pal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(2.dp))
                    Button(
                        onClick = {
                            val cleanUid = uidInput.trim()
                            val cleanEmail = emailInput.trim()
                            if (cleanUid.isNotBlank() && cleanEmail.isNotBlank()) {
                                onAddAdmin(cleanUid, cleanEmail, nameInput.trim())
                                uidInput = ""
                                emailInput = ""
                                nameInput = ""
                            }
                        },
                        enabled = uidInput.trim().isNotBlank() && emailInput.trim().contains("@"),
                        colors = ButtonDefaults.buttonColors(containerColor = pal.primary, contentColor = Color.White),
                        shape = shape,
                        modifier = Modifier.fillMaxWidth().testTag("dev_admin_add_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isAr) "إضافة مطور" else "Add Admin", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isAr) "إغلاق" else "Close", color = pal.primary, fontWeight = FontWeight.Bold)
            }
        }
    )
}
