package com.legendAhmed.logiclab

import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.ui.theme.AppPalette
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.OnlineGreen
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

private val avatarBitmapCache = LruCache<String, ImageBitmap>(24)
private val PRESET_AVATAR_ICONS = listOf("🧑‍🎓", "👨‍💻", "👩‍💻", "⚡", "🔌", "🤖", "🧠", "🛰️", "🔧", "🏢", "🦊", "🚀")

/* ============================ User Avatar & Profile Header ============================ */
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
    skipFileRec: Boolean = false,
    skipNotifRec: Boolean = false,
    skipCameraRec: Boolean = false,
    skipMicRec: Boolean = false,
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
    onSkipRecommendation: (SecurityRecommendation) -> Unit = {},
    onOpenAvatarPicker: () -> Unit = {},
    onOpenOrganizationPanel: () -> Unit,
    onSwitchUser: () -> Unit,
    onSignIn: () -> Unit = {},
    onOpenTerms: () -> Unit,
    onOpenCredits: () -> Unit,
    onLogout: () -> Unit,
    onClose: () -> Unit
) {
    val s = LocalAppStrings.current
    val activeLang = LocalAppLanguage.current
    val controlShape = RoundedCornerShape(6.dp)

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = {
            Column {
                Text(s.settingsTitle, color = pal.ink, fontWeight = FontWeight.Bold)
                Text(
                    if (isLoggedIn) s.signedInAs(username, if (userRole == UserRole.ORGANIZATION) s.roleOrganization else s.roleUser)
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
                    OutlinedButton(
                        onClick = onOpenAvatarPicker,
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
                    ) { onSelectStorageMode(StorageMode.EXTERNAL) }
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

                val fileAccessOk = fileSaveAuthorized && (storageMode != StorageMode.EXTERNAL || hasExternalFolderPerm)

                // Compact upfront file save permission status under Project Storage (available before saving)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(controlShape)
                        .background(pal.bg)
                        .border(1.dp, pal.border, controlShape)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (fileAccessOk) OnlineGreen else pal.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(s.savePermLabel, color = pal.ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (fileAccessOk) s.savePermReadyBadge else s.savePermAskBadge,
                            color = if (fileAccessOk) OnlineGreen else pal.primary,
                            fontSize = 10.sp,
                            fontFamily = TechMonoFont,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(
                        onClick = onAuthorizeFileAccess,
                        modifier = Modifier.testTag("settings_authorize_file_button")
                    ) {
                        Text(
                            if (fileAccessOk) s.changeBtn else s.authorizeBtn,
                            color = pal.primary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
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

                // --- Recommended Security & Permissions (disappears when all skipped or allowed) ---
                data class PermRec(
                    val type: SecurityRecommendation,
                    val icon: ImageVector,
                    val title: String,
                    val body: String,
                    val tagKey: String,
                    val onAllow: () -> Unit
                )
                val recItems = buildList {
                    if (!fileAccessOk && !skipFileRec) {
                        add(PermRec(SecurityRecommendation.FILE_ACCESS, Icons.Default.FolderOpen, s.fileAccessPermTitle, s.fileRecSub, "file", onAuthorizeFileAccess))
                    }
                    if (!notifPermissionGranted && !skipNotifRec) {
                        add(PermRec(SecurityRecommendation.NOTIFICATIONS, Icons.Default.Notifications, s.notifPermTitle, s.notifRecSub, "notif", onRequestNotificationPermission))
                    }
                    if (!cameraPermissionGranted && !skipCameraRec) {
                        add(PermRec(SecurityRecommendation.CAMERA, Icons.Default.CameraAlt, s.cameraPermTitle, s.cameraRecSub, "camera", onRequestCameraPermission))
                    }
                    if (!micPermissionGranted && !skipMicRec) {
                        add(PermRec(SecurityRecommendation.MICROPHONE, Icons.Default.Mic, s.micPermTitle, s.micRecSub, "mic", onRequestMicrophonePermission))
                    }
                }

                if (recItems.isNotEmpty()) {
                    HorizontalDivider(color = pal.border)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.testTag("settings_recommendations_header")
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = pal.primary, modifier = Modifier.size(16.dp))
                        Text(s.recommendedSecurityTitle, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    recItems.forEach { rec ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(controlShape)
                                .background(pal.bg)
                                .border(1.dp, pal.border, controlShape)
                                .padding(10.dp)
                                .testTag("settings_rec_card_${rec.tagKey}"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = rec.icon,
                                    contentDescription = null,
                                    tint = pal.primary,
                                    modifier = Modifier.size(18.dp).padding(top = 1.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(rec.title, color = pal.ink, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                    Text(rec.body, color = pal.sub, fontSize = 11.sp, lineHeight = 15.sp)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onSkipRecommendation(rec.type) },
                                    border = BorderStroke(1.dp, pal.border),
                                    shape = controlShape,
                                    modifier = Modifier.weight(1f).testTag("settings_skip_${rec.tagKey}_button")
                                ) {
                                    Text(s.skipBtn, color = pal.sub, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = rec.onAllow,
                                    colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                                    shape = controlShape,
                                    modifier = Modifier.weight(1f).testTag("settings_allow_${rec.tagKey}_button")
                                ) {
                                    Text(s.allowBtn, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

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
                                    .clickable(enabled = !followSystem) { onSelectLanguage(lang) }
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
                    Switch(checked = dark, enabled = !followSystem, onCheckedChange = onToggleDark)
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
                                        .clickable { onSelectPalette(p) }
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

                // --- Organization Owner Panel ---
                if (isLoggedIn && userRole == UserRole.ORGANIZATION) {
                    HorizontalDivider(color = pal.border)
                    Button(
                        onClick = onOpenOrganizationPanel,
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
                            onClick = onSwitchUser,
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

/* ============================ Import & Export Project Dialogs ============================ */
@Composable
fun ImportProjectDialog(
    pal: Pal,
    onImportByKey: (String) -> String?,
    onImportFromLocal: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var tab by remember { mutableStateOf(0) } // 0 = Key (XXXX-XXXX), 1 = Local file
    var keyText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val shape = RoundedCornerShape(6.dp)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = { Text(s.importProjectDialogTitle, color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(s.fromUserKeyTab, tab == 0, pal, Modifier.weight(1f)) { tab = 0; error = null }
                    Pill(s.fromLocalFileTab, tab == 1, pal, Modifier.weight(1f)) { tab = 1; error = null }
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
                            keyText = formatShareKeyInput(it)
                            error = null
                        },
                        label = { Text(s.shareKeyLabel) },
                        placeholder = { Text("AB12-CD34") },
                        singleLine = true,
                        shape = shape,
                        leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = pal.primary) },
                        modifier = Modifier.fillMaxWidth().testTag("import_key_input")
                    )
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
                    onClick = {
                        val clean = keyText.filter { it.isLetterOrDigit() }
                        if (clean.length != 8) {
                            error = s.full8CharKeyError
                        } else {
                            val err = onImportByKey(keyText)
                            if (err != null) error = err
                        }
                    },
                    modifier = Modifier.testTag("confirm_import_key_button")
                ) {
                    Text(s.importBtn, color = pal.primary, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel, color = pal.sub) }
        }
    )
}

@Composable
fun ExportProjectDialog(
    pal: Pal,
    generatedKey: String,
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

/* ============================ Small Shared Widgets ============================ */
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
fun RoundGlyph(glyph: String, pal: Pal, enabled: Boolean = true, onClick: () -> Unit) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        Modifier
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

/* ============================ Learn Screen Schematic Preview Canvas ============================ */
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