package com.legendAhmed.logiclab.ui.dialogs

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.core.localization.AppLanguage
import com.legendAhmed.logiclab.core.localization.LocalAppLanguage
import com.legendAhmed.logiclab.core.localization.LocalAppStrings
import com.legendAhmed.logiclab.core.localization.localizedName
import com.legendAhmed.logiclab.core.model.AppNotification
import com.legendAhmed.logiclab.core.model.NotificationType
import com.legendAhmed.logiclab.core.model.StorageMode
import com.legendAhmed.logiclab.core.model.UserRole
import com.legendAhmed.logiclab.ui.components.Pill
import com.legendAhmed.logiclab.ui.components.UserAvatar
import com.legendAhmed.logiclab.ui.theme.AppPalette
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.OnlineGreen
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PRESET_AVATAR_ICONS = listOf("🧑‍🎓", "👨‍💻", "👩‍💻", "⚡", "🔌", "🤖", "🧠", "🛰️", "🔧", "🏢", "🦊", "🚀")

/* ============================ Profile Icon & Photo Picker Dialog ============================ */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileIconPickerDialog(
    username: String,
    role: UserRole,
    currentIcon: String,
    currentPhotoPath: String?,
    pal: Pal,
    onSelectIcon: (String) -> Unit,
    onPickPhoto: (Uri) -> Unit,
    onResetPhoto: () -> Unit,
    onClose: () -> Unit
) {
    val s = LocalAppStrings.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) onPickPhoto(uri)
    }
    val shape = RoundedCornerShape(6.dp)

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                UserAvatar(role, currentIcon, currentPhotoPath, pal, size = 42.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(s.profileIconTitle, color = pal.ink, fontWeight = FontWeight.Bold)
                    Text(s.customizeAvatarSub(username), color = pal.sub, fontSize = 12.sp)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(s.chooseIconLabel, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PRESET_AVATAR_ICONS.forEach { icon ->
                        val picked = currentPhotoPath == null && currentIcon == icon
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(shape)
                                .background(if (picked) pal.primary.copy(alpha = 0.16f) else pal.bg)
                                .border(1.dp, if (picked) pal.primary else pal.border, shape)
                                .clickable { onSelectIcon(icon) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(icon, fontSize = 22.sp)
                        }
                    }
                }

                HorizontalDivider(color = pal.border)
                Button(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                    shape = shape,
                    modifier = Modifier.fillMaxWidth().testTag("pick_profile_photo_button")
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.pickPhotoGallery, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                if (currentPhotoPath != null || currentIcon.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            onResetPhoto()
                            onSelectIcon("")
                        },
                        border = BorderStroke(1.dp, pal.border),
                        shape = shape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(s.resetDefaultIcon, color = pal.ink, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text(s.done, color = pal.primary) }
        }
    )
}

/* ============================ Notifications Dialog ============================ */
@Composable
fun NotificationsDialog(
    notifications: List<AppNotification>,
    pal: Pal,
    notifPermissionGranted: Boolean = true,
    onRequestNotificationPermission: () -> Unit = {},
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit,
    onClose: () -> Unit
) {
    val s = LocalAppStrings.current
    val formatter = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = pal.primary)
                Spacer(Modifier.width(8.dp))
                Text(s.notificationsTitle, color = pal.ink, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (notifications.any { !it.read }) {
                    TextButton(onClick = onMarkAllRead) {
                        Text(s.markRead, color = pal.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!notifPermissionGranted) {
                    val bannerShape = RoundedCornerShape(6.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(bannerShape)
                            .background(pal.bg)
                            .border(1.dp, pal.primary, bannerShape)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(s.notifPermTitle, color = pal.ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(s.notifPermOffSub, color = pal.sub, fontSize = 10.5.sp)
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = onRequestNotificationPermission,
                            colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                            shape = bannerShape,
                            modifier = Modifier.testTag("notif_dialog_allow_button")
                        ) {
                            Text(s.allowBtn, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (notifications.isEmpty()) {
                    Text(
                        s.noNotificationsYet,
                        color = pal.sub,
                        fontSize = 13.sp
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 340.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(notifications, key = { it.id }) { n ->
                            val icon = when (n.type) {
                                NotificationType.UPDATE -> Icons.Default.SystemUpdate
                                NotificationType.ANNOUNCEMENT -> Icons.Default.Campaign
                                NotificationType.INVITE -> Icons.Default.Key
                                NotificationType.TEAM -> Icons.Default.Groups
                                NotificationType.SYSTEM -> Icons.Default.Notifications
                            }
                            val shape = RoundedCornerShape(6.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(if (!n.read) pal.primary.copy(alpha = 0.09f) else pal.bg)
                                    .border(1.dp, if (!n.read) pal.primary else pal.border, shape)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(pal.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(n.title, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                        if (!n.read) {
                                            Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(pal.primary))
                                        }
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(n.body, color = pal.sub, fontSize = 12.sp, lineHeight = 16.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        formatter.format(Date(n.timestamp)),
                                        color = pal.sub.copy(alpha = 0.8f),
                                        fontSize = 10.sp,
                                        fontFamily = TechMonoFont
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            if (notifications.isNotEmpty()) {
                TextButton(onClick = onClearAll) { Text(s.clearAll, color = Danger) }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text(s.close, color = pal.primary) }
        }
    )
}

/* ============================ Settings Dialog ============================ */
@Composable
fun SettingsDialog(
    username: String,
    userRole: UserRole,
    isLoggedIn: Boolean,
    nickname: String = "",
    googleDisplayName: String = "",
    dark: Boolean,
    showGrid: Boolean,
    followSystem: Boolean,
    selectedLanguage: AppLanguage,
    selectedPalette: AppPalette,
    storageMode: StorageMode,
    externalFolderName: String,
    fileSaveAuthorized: Boolean = false,
    hasExternalFolderPerm: Boolean = false,
    notifPermissionGranted: Boolean = false,
    cameraPermissionGranted: Boolean = false,
    micPermissionGranted: Boolean = false,
    pal: Pal,
    onToggleDark: (Boolean) -> Unit,
    onToggleGrid: (Boolean) -> Unit,
    onToggleFollowSystem: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectPalette: (AppPalette) -> Unit,
    onSelectStorageMode: (StorageMode) -> Unit,
    onPickExternalFolder: () -> Unit,
    onAuthorizeFileAccess: () -> Unit = {},
    onRevokeFileAccess: () -> Unit = {},
    onRequestNotificationPermission: () -> Unit = {},
    onRequestCameraPermission: () -> Unit = {},
    onRequestMicrophonePermission: () -> Unit = {},
    onSaveNickname: (String) -> Unit = {},
    onOpenAvatarPicker: () -> Unit = {},
    onOpenOrganizationPanel: () -> Unit,
    onSwitchUser: () -> Unit,
    onSignIn: () -> Unit = {},
    onOpenTerms: () -> Unit,
    onOpenCredits: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit = {},
    onOpenDevConsole: () -> Unit = {},
    onCheckForUpdates: () -> Unit = {},
    onOpenWhatsNew: () -> Unit = {},
    onGoogleSignOut: () -> Unit = {},
    onClose: () -> Unit
) {
    val s = LocalAppStrings.current
    val activeLang = LocalAppLanguage.current
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    val policy = com.legendAhmed.logiclab.core.model.LocalEffectivePolicy.current
    val accountSync = com.legendAhmed.logiclab.ui.LocalAccountSync.current
    val syncStatus = accountSync?.syncStatus?.collectAsStateWithLifecycle()?.value
    val isAr = s.isArabic
    val controlShape = RoundedCornerShape(6.dp)
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showUpdateStatusDialog by remember { mutableStateOf(false) }
    val defaultDisplayName = remember(googleDisplayName, username) {
        googleDisplayName.trim().ifBlank { username }
    }
    var nicknameInput by remember(nickname, defaultDisplayName) {
        mutableStateOf(nickname.trim().ifBlank { defaultDisplayName })
    }
    val effectiveDisplayName = nickname.trim().ifBlank { defaultDisplayName }

    fun requireFlag(flag: com.legendAhmed.logiclab.core.model.AppFeatureFlag, action: () -> Unit) {
        if (policy.isEnabled(flag)) action()
        else Toast.makeText(ctx, com.legendAhmed.logiclab.core.model.featureDisabledToast(flag, isAr), Toast.LENGTH_SHORT).show()
    }

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = {
            Column {
                Text(s.settingsTitle, color = pal.ink, fontWeight = FontWeight.Bold)
                Text(
                    if (isLoggedIn) s.signedInAs(effectiveDisplayName, if (userRole == UserRole.ORGANIZATION) s.roleOrganization else s.roleUser)
                    else s.guestPrefsSub,
                    color = pal.sub,
                    fontSize = 12.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isLoggedIn) {
                    Text(
                        if (isAr) "الاسم المستعار" else "Nickname",
                        color = pal.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = nicknameInput,
                            onValueChange = { nicknameInput = it.take(40) },
                            label = {
                                Text(
                                    if (isAr) "الاسم الظاهر" else "Display name",
                                    fontSize = 12.sp
                                )
                            },
                            placeholder = {
                                Text(defaultDisplayName, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            },
                            singleLine = true,
                            shape = controlShape,
                            modifier = Modifier.weight(1f).testTag("settings_nickname_input")
                        )
                        Button(
                            onClick = {
                                val cleaned = nicknameInput.trim()
                                // Store empty string when equal to Google default so it stays linked to Google name
                                val valueToSave = if (cleaned.equals(defaultDisplayName, ignoreCase = false)) "" else cleaned
                                onSaveNickname(valueToSave)
                                nicknameInput = cleaned.ifBlank { defaultDisplayName }
                                Toast.makeText(
                                    ctx,
                                    if (isAr) "تم حفظ الاسم المستعار" else "Nickname saved",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            shape = controlShape,
                            colors = ButtonDefaults.buttonColors(containerColor = pal.primary, contentColor = Color.White),
                            modifier = Modifier.height(52.dp).testTag("settings_save_nickname_button")
                        ) {
                            Text(if (isAr) "حفظ" else "Save", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        }
                    }
                    if (googleDisplayName.isNotBlank()) {
                        Text(
                            if (isAr) "الافتراضي من حساب Google: $googleDisplayName"
                            else "Default from Google account: $googleDisplayName",
                            color = pal.sub,
                            fontSize = 11.sp
                        )
                    }
                    OutlinedButton(
                        onClick = { requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.APPEARANCE_AVATAR, onOpenAvatarPicker) },
                        border = BorderStroke(1.dp, pal.primary),
                        shape = controlShape,
                        modifier = Modifier.fillMaxWidth().testTag("change_profile_icon_button")
                    ) {
                        Icon(Icons.Default.Face, contentDescription = null, tint = pal.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(s.changeProfileIconBtn, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    HorizontalDivider(color = pal.border)
                }

                // --- Storage Location ---
                Text(s.projectStorageTitle, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Pill(
                        text = s.inAppStorage,
                        selected = storageMode == StorageMode.APP,
                        pal = pal,
                        modifier = Modifier.weight(1f)
                    ) { onSelectStorageMode(StorageMode.APP) }
                    Pill(
                        text = s.externalFolderStorage,
                        selected = storageMode == StorageMode.EXTERNAL,
                        pal = pal,
                        modifier = Modifier.weight(1f)
                    ) { requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.STORAGE_EXTERNAL_SAF) { onSelectStorageMode(StorageMode.EXTERNAL) } }
                }
                if (storageMode == StorageMode.EXTERNAL) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(controlShape)
                            .background(pal.bg)
                            .border(1.dp, pal.border, controlShape)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = pal.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.deviceFolderLabel, color = pal.ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(externalFolderName, color = pal.sub, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        TextButton(onClick = onPickExternalFolder) {
                            Text(s.chooseFolderBtn, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                } else {
                    Text(
                        s.inAppDataStoreNote,
                        color = pal.sub,
                        fontSize = 11.sp
                    )
                }

                HorizontalDivider(color = pal.border)

                // --- Security & Permissions (Upfront controls; no recommendation skip banners) ---
                val fileAccessOk = fileSaveAuthorized && (storageMode != StorageMode.EXTERNAL || hasExternalFolderPerm)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.testTag("settings_security_header")
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = pal.primary, modifier = Modifier.size(16.dp))
                    Text(s.securityPermissionsTitle, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                // 1. File Save & Folder Access
                SecurityPermissionRow(
                    icon = Icons.Default.FolderOpen,
                    title = s.fileAccessPermTitle,
                    subtitle = when {
                        fileAccessOk && storageMode == StorageMode.EXTERNAL -> s.fileAccessFolderSub(externalFolderName)
                        fileAccessOk -> s.fileAccessAppSub
                        else -> s.fileAccessLockedSub
                    },
                    granted = fileAccessOk,
                    grantedText = s.grantedBadge,
                    lockedText = s.lockedBadge,
                    pal = pal,
                    testTag = "settings_perm_file_row",
                    trailingAction = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = onAuthorizeFileAccess,
                                modifier = Modifier.testTag("settings_authorize_file_button")
                            ) {
                                Text(s.authorizeBtn, color = pal.primary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                            if (fileAccessOk || hasExternalFolderPerm) {
                                TextButton(
                                    onClick = onRevokeFileAccess,
                                    modifier = Modifier.testTag("settings_revoke_file_button")
                                ) {
                                    Text(s.revokeBtn, color = Danger, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                )

                // 2. System Notifications
                SecurityPermissionRow(
                    icon = Icons.Default.Notifications,
                    title = s.notifPermTitle,
                    subtitle = if (notifPermissionGranted) s.notifPermGrantedSub else s.notifPermOffSub,
                    granted = notifPermissionGranted,
                    grantedText = s.grantedBadge,
                    lockedText = s.lockedBadge,
                    pal = pal,
                    testTag = "settings_perm_notif_row",
                    trailingAction = {
                        if (!notifPermissionGranted) {
                            TextButton(
                                onClick = onRequestNotificationPermission,
                                modifier = Modifier.testTag("settings_allow_notif_button")
                            ) {
                                Text(s.allowBtn, color = pal.primary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                )

                // 3. Camera Permission
                SecurityPermissionRow(
                    icon = Icons.Default.CameraAlt,
                    title = s.cameraPermTitle,
                    subtitle = if (cameraPermissionGranted) s.cameraPermGrantedSub else s.cameraPermOffSub,
                    granted = cameraPermissionGranted,
                    grantedText = s.grantedBadge,
                    lockedText = s.lockedBadge,
                    pal = pal,
                    testTag = "settings_perm_camera_row",
                    trailingAction = {
                        if (!cameraPermissionGranted) {
                            TextButton(
                                onClick = onRequestCameraPermission,
                                modifier = Modifier.testTag("settings_allow_camera_button")
                            ) {
                                Text(s.allowBtn, color = pal.primary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                )

                // 4. Microphone Permission
                SecurityPermissionRow(
                    icon = Icons.Default.Mic,
                    title = s.micPermTitle,
                    subtitle = if (micPermissionGranted) s.micPermGrantedSub else s.micPermOffSub,
                    granted = micPermissionGranted,
                    grantedText = s.grantedBadge,
                    lockedText = s.lockedBadge,
                    pal = pal,
                    testTag = "settings_perm_mic_row",
                    trailingAction = {
                        if (!micPermissionGranted) {
                            TextButton(
                                onClick = onRequestMicrophonePermission,
                                modifier = Modifier.testTag("settings_allow_mic_button")
                            ) {
                                Text(s.allowBtn, color = pal.primary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                )

                HorizontalDivider(color = pal.border)

                // --- Appearance & Language ---
                Text(s.appearanceLanguageTitle, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(s.followSystemTitle, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            if (followSystem) s.followSystemOnDesc else s.followSystemOffDesc,
                            color = pal.sub,
                            fontSize = 11.sp,
                            lineHeight = 14.sp
                        )
                    }
                    Switch(
                        checked = followSystem,
                        onCheckedChange = onToggleFollowSystem,
                        modifier = Modifier.testTag("follow_system_switch")
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth().alpha(if (followSystem) 0.45f else 1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(s.languageLabel, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val langShown = if (followSystem) activeLang else selectedLanguage
                        listOf(
                            AppLanguage.EN to s.langEnglishLabel,
                            AppLanguage.AR to s.langArabicLabel
                        ).forEach { (lang, label) ->
                            val picked = langShown == lang
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(controlShape)
                                    .background(if (picked) pal.primary else pal.bg)
                                    .border(1.dp, if (picked) pal.primary else pal.border, controlShape)
                                    .clickable(enabled = !followSystem) {
                                        requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.APPEARANCE_LANGUAGE) { onSelectLanguage(lang) }
                                    }
                                    .padding(vertical = 10.dp)
                                    .testTag("lang_option_${lang.code}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    label,
                                    color = if (picked) Color.White else pal.ink,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Row(
                    Modifier.fillMaxWidth().alpha(if (followSystem) 0.45f else 1f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(s.darkModeTitle, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            if (followSystem) s.darkModeSystemSub else s.darkModeOnSub,
                            color = pal.sub,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = dark,
                        enabled = !followSystem,
                        onCheckedChange = { want ->
                            requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.APPEARANCE_THEME) { onToggleDark(want) }
                        }
                    )
                }

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(s.canvasGridTitle, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(s.canvasGridSub, color = pal.sub, fontSize = 11.sp)
                    }
                    Switch(checked = showGrid, onCheckedChange = onToggleGrid)
                }

                Text(s.accentThemeTitle, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppPalette.entries.chunked(3).forEach { rowEntries ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowEntries.forEach { p ->
                                val picked = p == selectedPalette
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(controlShape)
                                        .background(if (picked) p.primary.copy(alpha = 0.14f) else pal.bg)
                                        .border(1.dp, if (picked) p.primary else pal.border, controlShape)
                                        .clickable {
                                            requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.APPEARANCE_THEME) { onSelectPalette(p) }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 9.dp)
                                        .testTag("theme_option_${p.id}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(p.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (picked) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                                        }
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        p.localizedName(s),
                                        color = if (picked) p.primary else pal.ink,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // --- Developer Console (Strictly Dev Account Only) ---
                if (policy.isDevAccount) {
                    HorizontalDivider(color = pal.border)
                    Button(
                        onClick = {
                            onClose()
                            onOpenDevConsole()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = pal.primary, contentColor = Color.White),
                        shape = controlShape,
                        modifier = Modifier.fillMaxWidth().testTag("open_dev_console_button")
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (isAr) "لوحة تحكم المطور" else "Developer Console",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                // --- Device Install ID & Version Info ---
                if (policy.deviceId.isNotBlank()) {
                    HorizontalDivider(color = pal.border)
                    Text(
                        if (isAr) "معرّف الجهاز والإصدار" else "Device & Version Info",
                        color = pal.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(controlShape)
                            .background(pal.bg)
                            .border(1.dp, pal.border, controlShape)
                            .padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                policy.deviceId,
                                color = pal.ink,
                                fontSize = 12.sp,
                                fontFamily = com.legendAhmed.logiclab.ui.theme.TechMonoFont,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "V${policy.installedVersionName} (${policy.installedVersionCode})",
                                color = pal.sub,
                                fontSize = 11.sp,
                                fontFamily = com.legendAhmed.logiclab.ui.theme.TechMonoFont
                            )
                            Text(
                                if (isAr) "الإصدارات السابقة: V3.7 · V3.5.2 · V3.5 · V2.4"
                                else "Previous: V3.7 · V3.5.2 · V3.5 · V2.4",
                                color = pal.sub.copy(alpha = 0.85f),
                                fontSize = 10.sp
                            )
                        }
                        IconButton(
                            onClick = {
                                clipboard.setText(androidx.compose.ui.text.AnnotatedString(policy.deviceId))
                                Toast.makeText(
                                    ctx,
                                    if (isAr) "تم نسخ معرّف الجهاز" else "Copied device ID",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            modifier = Modifier.testTag("settings_copy_device_id")
                        ) {
                            Icon(
                                Icons.Default.ContentCopy,
                                contentDescription = if (isAr) "نسخ معرّف الجهاز" else "Copy device ID",
                                tint = pal.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            onCheckForUpdates()
                            showUpdateStatusDialog = true
                        },
                        border = BorderStroke(1.dp, pal.primary.copy(alpha = 0.7f)),
                        shape = controlShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_check_updates_button")
                    ) {
                        Icon(
                            Icons.Default.SystemUpdate,
                            contentDescription = null,
                            tint = pal.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (isAr) "التحقق من التحديثات" else "Check for Updates",
                            color = pal.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            onClose()
                            onOpenWhatsNew()
                        },
                        border = BorderStroke(1.dp, pal.border),
                        shape = controlShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_whats_new_button")
                    ) {
                        Text(
                            if (isAr) "ما الجديد في V3.8 · الميزات الجديدة" else "What's New in V3.8 · New Features",
                            color = pal.ink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                    // --- Cloud Account Sync Status & Manual Sync ---
                    val syncLabel = when {
                        accountSync == null -> if (isAr) "غير متصل بحساب Google للسحابة" else "Not connected to Google cloud sync"
                        syncStatus?.state == com.legendAhmed.logiclab.ui.SyncState.SYNCING ->
                            if (isAr) "جارٍ المزامنة مع السحابة..." else "Syncing with cloud..."
                        syncStatus?.state == com.legendAhmed.logiclab.ui.SyncState.SYNCED ->
                            if (isAr) "تمت المزامنة · ${syncStatus.projectCount} مشاريع · ${syncStatus.teamCount} فرق"
                            else "Synced · ${syncStatus.projectCount} projects · ${syncStatus.teamCount} teams"
                        syncStatus?.state == com.legendAhmed.logiclab.ui.SyncState.ERROR ->
                            if (isAr) "خطأ في المزامنة: ${syncStatus.errorCode ?: "ERROR"}"
                            else "Sync error: ${syncStatus.errorCode ?: "ERROR"}"
                        else -> if (isAr) "المزامنة جاهزة" else "Sync ready"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(controlShape)
                            .background(pal.bg)
                            .border(1.dp, if (syncStatus?.state == com.legendAhmed.logiclab.ui.SyncState.ERROR) Danger.copy(alpha = 0.7f) else pal.border, controlShape)
                            .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Sync,
                            contentDescription = null,
                            tint = if (syncStatus?.state == com.legendAhmed.logiclab.ui.SyncState.ERROR) Danger else pal.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            syncLabel,
                            color = if (syncStatus?.state == com.legendAhmed.logiclab.ui.SyncState.ERROR) Danger else pal.ink,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        if (accountSync != null) {
                            TextButton(
                                enabled = syncStatus?.state != com.legendAhmed.logiclab.ui.SyncState.SYNCING,
                                onClick = { accountSync.triggerSyncNow() },
                                modifier = Modifier.testTag("settings_sync_now_button")
                            ) {
                                Text(
                                    if (isAr) "مزامنة" else "Sync",
                                    color = pal.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            onClose()
                            onGoogleSignOut()
                        },
                        border = BorderStroke(1.dp, pal.border),
                        shape = controlShape,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_google_sign_out_button")
                    ) {
                        Text(
                            if (isAr) "تسجيل الخروج من حساب Google" else "Sign Out of Google",
                            color = pal.ink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                }

                // --- Organization Owner Panel ---
                if (isLoggedIn && userRole == UserRole.ORGANIZATION) {
                    HorizontalDivider(color = pal.border)
                    Button(
                        onClick = { requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.ACCOUNTS_ORG_PANEL, onOpenOrganizationPanel) },
                        colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                        shape = controlShape,
                        modifier = Modifier.fillMaxWidth().testTag("open_org_panel_button")
                    ) {
                        Icon(Icons.Default.Business, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(s.orgOwnerPanelBtn, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                HorizontalDivider(color = pal.border)

                // --- Hyperlinks: Terms & Developer Credits ---
                Text(s.aboutLegalTitle, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = s.termsAndConditions,
                        color = pal.primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .clickable(onClick = onOpenTerms)
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("terms_hyperlink")
                    )
                    Text(
                        text = s.developerCredits,
                        color = pal.primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .clickable(onClick = onOpenCredits)
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("credits_hyperlink")
                    )
                }

                HorizontalDivider(color = pal.border)
                if (isLoggedIn) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { requireFlag(com.legendAhmed.logiclab.core.model.AppFeatureFlag.ACCOUNTS_LOCAL_SWITCH, onSwitchUser) },
                            border = BorderStroke(1.dp, pal.primary),
                            shape = controlShape,
                            modifier = Modifier.weight(1f).testTag("settings_switch_user_button")
                        ) {
                            Icon(Icons.Default.SwitchAccount, contentDescription = null, tint = pal.primary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.switchUserBtn, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onLogout,
                            border = BorderStroke(1.dp, Danger),
                            shape = controlShape,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.logOutBtn, color = Danger, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        border = BorderStroke(1.dp, Danger),
                        shape = controlShape,
                        modifier = Modifier.fillMaxWidth().testTag("settings_delete_account_button")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Danger, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.deleteAccountBtn, color = Danger, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                } else {
                    Button(
                        onClick = onSignIn,
                        colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                        shape = controlShape,
                        modifier = Modifier.fillMaxWidth().testTag("settings_sign_in_button")
                    ) {
                        Icon(Icons.Default.Login, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.signInCreateBtn, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text(s.done, color = pal.primary) }
        }
    )

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = pal.card,
            shape = RoundedCornerShape(8.dp),
            title = { Text(s.deleteAccountTitle, color = Danger, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (userRole == UserRole.ORGANIZATION) {
                        s.deleteOrgAccountConfirm(username)
                    } else {
                        s.deleteAccountConfirm(username)
                    },
                    color = pal.sub,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    },
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    Text(s.delete, color = Danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(s.cancel, color = pal.sub)
                }
            }
        )
    }

    if (showUpdateStatusDialog) {
        val safeUrl = policy.safeUpdateUrl
        val hasUpdate = policy.hasUpdateAvailable
        val isRequired = policy.isForceUpdateRequired
        val latestLabel = policy.resolvedUpdateVersionLabel
        val statusAccent = when {
            isRequired -> Danger
            hasUpdate -> com.legendAhmed.logiclab.ui.theme.LampOn
            else -> pal.primary
        }

        AlertDialog(
            onDismissRequest = { showUpdateStatusDialog = false },
            containerColor = pal.card,
            shape = RoundedCornerShape(8.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.SystemUpdate,
                        contentDescription = null,
                        tint = statusAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when {
                            isRequired -> if (isAr) "تحديث إلزامي متاح" else "Required Update Available"
                            hasUpdate -> if (isAr) "يتوفر إصدار جديد" else "Update Available"
                            else -> if (isAr) "حالة التحديثات" else "Update Status"
                        },
                        color = pal.ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isAr) {
                            "الإصدار المثبّت: V${policy.installedVersionName} (${policy.installedVersionCode})"
                        } else {
                            "Installed: V${policy.installedVersionName} (${policy.installedVersionCode})"
                        },
                        color = pal.ink,
                        fontSize = 12.5.sp,
                        fontFamily = com.legendAhmed.logiclab.ui.theme.TechMonoFont,
                        fontWeight = FontWeight.Bold
                    )
                    if (hasUpdate) {
                        if (latestLabel.isNotBlank()) {
                            Text(
                                text = if (isAr) "أحدث إصدار: $latestLabel" else "Latest available: $latestLabel",
                                color = statusAccent,
                                fontSize = 12.5.sp,
                                fontFamily = com.legendAhmed.logiclab.ui.theme.TechMonoFont,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (policy.updateMessage.isNotBlank()) {
                            Text(
                                text = policy.updateMessage,
                                color = pal.sub,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp
                            )
                        }
                    } else {
                        Text(
                            text = if (isAr) {
                                "أنت تستخدم أحدث إصدار من LogicLab!"
                            } else {
                                "You're up to date!"
                            },
                            color = pal.ink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (!policy.syncedFromCloud) {
                        Text(
                            text = if (isAr) {
                                "سجّل الدخول بحساب Google للتحقق من أحدث الإصدارات مباشرة من الخادم."
                            } else {
                                "Sign in with Google to check live updates from the server."
                            },
                            color = pal.sub,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            },
            confirmButton = {
                if (safeUrl != null) {
                    Button(
                        onClick = {
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                ctx.startActivity(intent)
                            }.onFailure {
                                Toast.makeText(
                                    ctx,
                                    if (isAr) "تعذّر فتح المتصفح لرابط التحديث" else "Could not open browser for update link",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = statusAccent,
                            contentColor = if (isRequired || !hasUpdate) Color.White else Color(0xFF1A1400)
                        ),
                        shape = controlShape,
                        modifier = Modifier.height(48.dp).testTag("update_status_download_button")
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                hasUpdate -> if (isAr) "تنزيل التحديث" else "Download Update"
                                else -> if (isAr) "عرض الإصدارات" else "View Releases"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    TextButton(
                        onClick = { showUpdateStatusDialog = false },
                        modifier = Modifier.height(48.dp).testTag("update_status_close_button")
                    ) {
                        Text(if (isAr) "إغلاق" else "Close", color = pal.primary, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = if (safeUrl != null) {
                {
                    TextButton(
                        onClick = { showUpdateStatusDialog = false },
                        modifier = Modifier.height(48.dp).testTag("update_status_close_button")
                    ) {
                        Text(if (isAr) "إغلاق" else "Close", color = pal.sub)
                    }
                }
            } else null
        )
    }
}

@Composable
private fun SecurityPermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    grantedText: String,
    lockedText: String,
    pal: Pal,
    testTag: String,
    trailingAction: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(pal.bg)
            .border(1.dp, if (granted) OnlineGreen.copy(alpha = 0.55f) else pal.border, shape)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (granted) OnlineGreen else pal.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = pal.ink, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (granted) grantedText else lockedText,
                    color = if (granted) OnlineGreen else pal.primary,
                    fontSize = 10.sp,
                    fontFamily = TechMonoFont,
                    fontWeight = FontWeight.Bold
                )
            }
            trailingAction()
        }
        Text(subtitle, color = pal.sub, fontSize = 11.sp, lineHeight = 15.sp)
    }
}

/* ============================ Terms & Conditions Dialog ============================ */
@Composable
fun TermsDialog(pal: Pal, onClose: () -> Unit) {
    val s = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Description, contentDescription = null, tint = pal.primary)
                Spacer(Modifier.width(8.dp))
                Text(s.termsAndConditions, color = pal.ink, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(s.termsSection1Title, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(s.termsSection1Body, color = pal.sub, fontSize = 12.sp, lineHeight = 18.sp)
                Text(s.termsSection2Title, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(s.termsSection2Body, color = pal.sub, fontSize = 12.sp, lineHeight = 18.sp)
                Text(s.termsSection3Title, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(s.termsSection3Body, color = pal.sub, fontSize = 12.sp, lineHeight = 18.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text(s.close, color = pal.primary) }
        }
    )
}

/* ============================ Developer Credits Dialog ============================ */
@Composable
fun CreditsDialog(pal: Pal, onClose: () -> Unit) {
    val s = LocalAppStrings.current
    val iconBoxShape = RoundedCornerShape(6.dp)
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(iconBoxShape)
                        .background(pal.bg)
                        .border(1.dp, pal.border, iconBoxShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Memory,
                        contentDescription = null,
                        tint = pal.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(s.developerCredits, color = pal.ink, fontWeight = FontWeight.Bold)
                    Text(s.creditsBuiltWith, color = pal.sub, fontSize = 11.5.sp)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CreditCard(
                    icon = Icons.Default.Code,
                    name = s.creditsAuthors,
                    role = s.creditsRole,
                    detail = s.creditsDetails,
                    pal = pal
                )
                CreditCard(
                    icon = Icons.Default.School,
                    name = s.creditsDept,
                    role = s.creditsAcademic,
                    detail = s.creditsAcademicDesc,
                    pal = pal
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text(s.close, color = pal.primary, fontWeight = FontWeight.Bold) }
        }
    )
}

@Composable
private fun CreditCard(icon: ImageVector, name: String, role: String, detail: String, pal: Pal) {
    val shape = RoundedCornerShape(6.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(pal.bg)
            .border(1.dp, pal.border, shape)
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(pal.card)
                .border(1.dp, pal.border, RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = pal.primary, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(name, color = pal.ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(role, color = pal.primary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(detail, color = pal.sub, fontSize = 11.5.sp, lineHeight = 16.sp)
        }
    }
}
