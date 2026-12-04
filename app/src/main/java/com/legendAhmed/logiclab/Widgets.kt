package com.legendAhmed.logiclab

import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoLibrary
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.ui.theme.AppPalette
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.OnlineGreen
import com.legendAhmed.logiclab.ui.theme.Pal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

private val avatarBitmapCache = LruCache<String, ImageBitmap>(24)
private val PRESET_AVATAR_ICONS = listOf("🧑‍🎓", "👨‍💻", "👩‍💻", "⚡", "🔌", "🤖", "🧠", "🛰️", "🔧", "🏢", "🦊", "🚀")

/* ============================ User Avatar & Profile Header ============================ */
@Composable
fun UserAvatar(
    role: UserRole,
    avatarIcon: String = "",
    avatarPhotoPath: String? = null,
    pal: Pal,
    size: Dp = 42.dp
) {
    val bmp = remember(avatarPhotoPath) {
        avatarPhotoPath?.let { path ->
            avatarBitmapCache.get(path) ?: runCatching {
                BitmapFactory.decodeFile(path)?.asImageBitmap()?.also { avatarBitmapCache.put(path, it) }
            }.getOrNull()
        }
    }
    val emoji = avatarIcon.ifBlank { if (role == UserRole.ORGANIZATION) "🏢" else "🧑‍🎓" }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(pal.bg)
            .border(1.5.dp, pal.low.copy(alpha = 0.6f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = "Profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(emoji, fontSize = (size.value * 0.48f).sp)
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
    val roleLabel = when {
        role == UserRole.ORGANIZATION -> "Organization • Owner"
        customRoleTitle.isNotBlank() && customRoleTitle != "Standard" -> customRoleTitle
        else -> "User"
    }
    val shape = RoundedCornerShape(28.dp)

    Row(
        modifier = modifier
            .clip(shape)
            .background(pal.card.copy(alpha = 0.95f))
            .border(1.dp, pal.grid, shape)
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp)
            .testTag("user_profile_header"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(horizontalAlignment = Alignment.End) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("👋", fontSize = 15.sp)
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "أهلاً، $username",
                    color = pal.ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = roleLabel,
                color = pal.sub,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(10.dp))
        Box(modifier = Modifier.size(42.dp)) {
            UserAvatar(
                role = role,
                avatarIcon = avatarIcon,
                avatarPhotoPath = avatarPhotoPath,
                pal = pal,
                size = 42.dp
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-1).dp, y = (-1).dp)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(pal.card)
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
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
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) onPickPhoto(uri)
    }

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                UserAvatar(role, currentIcon, currentPhotoPath, pal, size = 44.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Profile Icon", color = pal.ink, fontWeight = FontWeight.Bold)
                    Text("Customize $username's icon or photo", color = pal.sub, fontSize = 12.sp)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Choose an icon", color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PRESET_AVATAR_ICONS.forEach { icon ->
                        val picked = currentPhotoPath == null && (currentIcon == icon || (currentIcon.isBlank() && icon == if (role == UserRole.ORGANIZATION) "🏢" else "🧑‍🎓"))
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (picked) pal.primary.copy(alpha = 0.16f) else pal.bg)
                                .border(1.5.dp, if (picked) pal.primary else pal.grid, CircleShape)
                                .clickable { onSelectIcon(icon) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(icon, fontSize = 22.sp)
                        }
                    }
                }

                HorizontalDivider(color = pal.grid)
                Button(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("pick_profile_photo_button")
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Pick Photo from Gallery", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                if (currentPhotoPath != null) {
                    OutlinedButton(
                        onClick = onResetPhoto,
                        border = BorderStroke(1.dp, pal.sub),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Use Icon Instead of Photo", color = pal.ink, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text("Done", color = pal.primary) }
        }
    )
}

/* ============================ Notifications Dialog ============================ */
@Composable
fun NotificationsDialog(
    notifications: List<AppNotification>,
    pal: Pal,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit,
    onClose: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = pal.primary)
                Spacer(Modifier.width(8.dp))
                Text("Notifications", color = pal.ink, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (notifications.any { !it.read }) {
                    TextButton(onClick = onMarkAllRead) {
                        Text("Mark Read", color = pal.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        text = {
            if (notifications.isEmpty()) {
                Text(
                    "No notifications yet. App updates, organization announcements, and invite codes appear here.",
                    color = pal.sub,
                    fontSize = 13.sp
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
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
                        val shape = RoundedCornerShape(14.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(if (!n.read) pal.primary.copy(alpha = 0.09f) else pal.bg)
                                .border(1.dp, if (!n.read) pal.primary.copy(alpha = 0.5f) else pal.grid, shape)
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(pal.brand),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(n.title, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                    if (!n.read) {
                                        Box(Modifier.size(8.dp).clip(CircleShape).background(pal.primary))
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(n.body, color = pal.sub, fontSize = 12.sp, lineHeight = 16.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(formatter.format(Date(n.timestamp)), color = pal.sub.copy(alpha = 0.8f), fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            if (notifications.isNotEmpty()) {
                TextButton(onClick = onClearAll) { Text("Clear All", color = Danger) }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text("Close", color = pal.primary) }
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
    selectedPalette: AppPalette,
    storageMode: StorageMode,
    externalFolderName: String,
    pal: Pal,
    onToggleDark: (Boolean) -> Unit,
    onToggleGrid: (Boolean) -> Unit,
    onSelectPalette: (AppPalette) -> Unit,
    onSelectStorageMode: (StorageMode) -> Unit,
    onPickExternalFolder: () -> Unit,
    onOpenAvatarPicker: () -> Unit = {},
    onOpenOrganizationPanel: () -> Unit,
    onSwitchUser: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenCredits: () -> Unit,
    onLogout: () -> Unit,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        title = {
            Column {
                Text("Settings", color = pal.ink, fontWeight = FontWeight.Bold)
                Text(
                    if (isLoggedIn) "Signed in as $username (${if (userRole == UserRole.ORGANIZATION) "Organization" else "User"})"
                    else "Guest preferences",
                    color = pal.sub,
                    fontSize = 12.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isLoggedIn) {
                    OutlinedButton(
                        onClick = onOpenAvatarPicker,
                        border = BorderStroke(1.dp, pal.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("change_profile_icon_button")
                    ) {
                        Icon(Icons.Default.Face, contentDescription = null, tint = pal.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Change Profile Icon / Photo", color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    HorizontalDivider(color = pal.grid)
                }
                // --- Storage Location ---
                Text("Project Storage", color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Pill(
                        text = "In-App",
                        selected = storageMode == StorageMode.APP,
                        pal = pal,
                        modifier = Modifier.weight(1f)
                    ) { onSelectStorageMode(StorageMode.APP) }
                    Pill(
                        text = "External Folder",
                        selected = storageMode == StorageMode.EXTERNAL,
                        pal = pal,
                        modifier = Modifier.weight(1f)
                    ) { onSelectStorageMode(StorageMode.EXTERNAL) }
                }
                if (storageMode == StorageMode.EXTERNAL) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(pal.bg)
                            .border(1.dp, pal.grid, RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = pal.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Device Folder", color = pal.ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(externalFolderName, color = pal.sub, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        TextButton(onClick = onPickExternalFolder) {
                            Text("Choose", color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                } else {
                    Text(
                        "Saved directly inside the app using Jetpack DataStore.",
                        color = pal.sub,
                        fontSize = 11.sp
                    )
                }

                HorizontalDivider(color = pal.grid)

                // --- Appearance & Palettes ---
                Text("Appearance", color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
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

                Text("Color Palette", color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppPalette.entries.forEach { p ->
                        val picked = p == selectedPalette
                        val chipShape = RoundedCornerShape(14.dp)
                        Row(
                            modifier = Modifier
                                .clip(chipShape)
                                .background(if (picked) p.primary.copy(alpha = 0.14f) else pal.bg)
                                .border(1.5.dp, if (picked) p.primary else pal.grid, chipShape)
                                .clickable { onSelectPalette(p) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(p.primary, p.secondary))),
                                contentAlignment = Alignment.Center
                            ) {
                                if (picked) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                }
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                p.displayName,
                                color = if (picked) p.primary else pal.ink,
                                fontSize = 12.sp,
                                fontWeight = if (picked) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                // --- Organization Owner Panel ---
                if (isLoggedIn && userRole == UserRole.ORGANIZATION) {
                    HorizontalDivider(color = pal.grid)
                    Button(
                        onClick = onOpenOrganizationPanel,
                        colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("open_org_panel_button")
                    ) {
                        Icon(Icons.Default.Business, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Organization Owner Control Panel", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                HorizontalDivider(color = pal.grid)

                // --- Hyperlinks: Terms & Animated Developer Credits ---
                Text("About & Legal", color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Terms & Conditions",
                        color = pal.secondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenTerms)
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("terms_hyperlink")
                    )
                    Text(
                        text = "Developer Credits",
                        color = pal.primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenCredits)
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("credits_hyperlink")
                    )
                }

                if (isLoggedIn) {
                    HorizontalDivider(color = pal.grid)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSwitchUser,
                            border = BorderStroke(1.dp, pal.primary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("settings_switch_user_button")
                        ) {
                            Icon(Icons.Default.SwitchAccount, contentDescription = null, tint = pal.primary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Switch User", color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onLogout,
                            border = BorderStroke(1.dp, Danger),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Log Out", color = Danger, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text("Done", color = pal.primary) }
        }
    )
}

/* ============================ Terms & Conditions Dialog ============================ */
@Composable
fun TermsDialog(pal: Pal, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Description, contentDescription = null, tint = pal.primary)
                Spacer(Modifier.width(8.dp))
                Text("Terms & Conditions", color = pal.ink, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("1. Offline Educational Workspace", color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    "Logic Lab runs offline on your device. User accounts, organization keys, circuit projects, and share keys are stored locally in Jetpack DataStore or in the external folder you explicitly select.",
                    color = pal.sub, fontSize = 12.sp, lineHeight = 18.sp
                )
                Text("2. User & Organization Roles", color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    "Organization owners can provision Emp# accounts, assign custom roles, update credentials, and manage permissions for organization members on the same device.",
                    color = pal.sub, fontSize = 12.sp, lineHeight = 18.sp
                )
                Text("3. Simulation Accuracy", color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    "Logic Lab is designed for learning digital logic and basic nodal electronics. Always verify physical hardware designs before powering real components.",
                    color = pal.sub, fontSize = 12.sp, lineHeight = 18.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text("Close", color = pal.primary) }
        }
    )
}

/* ============================ Animated Developer Credits Dialog ============================ */
@Composable
fun CreditsDialog(pal: Pal, onClose: () -> Unit) {
    var stage by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        delay(80); stage = 1
        delay(120); stage = 2
        delay(120); stage = 3
    }

    val pulse = rememberInfiniteTransition(label = "credits_pulse")
    val badgeScale by pulse.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badge_scale"
    )

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .scale(badgeScale)
                        .clip(CircleShape)
                        .background(pal.brand),
                    contentAlignment = Alignment.Center
                ) {
                    Text("⚡", fontSize = 18.sp)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Developer Credits", color = pal.ink, fontWeight = FontWeight.Bold)
                    Text("Crafted with Kotlin & Jetpack Compose", color = pal.sub, fontSize = 11.sp)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AnimatedVisibility(
                    visible = stage >= 1,
                    enter = fadeIn(tween(350)) + slideInVertically(tween(350)) { 20 }
                ) {
                    CreditCard(
                        emoji = "👨‍💻",
                        name = "Ahmed & Yousef",
                        role = "Lead Android & Simulation Engineers",
                        detail = "Digital 74xx IC logic solver, Modified Nodal Analysis engine, interactive canvas & multi-user workspace.",
                        pal = pal
                    )
                }
                AnimatedVisibility(
                    visible = stage >= 2,
                    enter = fadeIn(tween(350)) + slideInVertically(tween(350)) { 24 }
                ) {
                    CreditCard(
                        emoji = "🎓",
                        name = "Computer Science Department — MET",
                        role = "Level 3 Academic Project",
                        detail = "Designed for students learning Boolean algebra, sequential latches, and breadboard electronics.",
                        pal = pal
                    )
                }
                AnimatedVisibility(
                    visible = stage >= 3,
                    enter = fadeIn(tween(350)) + slideInVertically(tween(350)) { 28 }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(pal.brand)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Thank you for building circuits with Logic Lab!",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text("Awesome", color = pal.primary) }
        }
    )
}

@Composable
private fun CreditCard(emoji: String, name: String, role: String, detail: String, pal: Pal) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(pal.bg)
            .border(1.dp, pal.grid, shape)
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(pal.card)
                .border(1.dp, pal.grid, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 18.sp)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(name, color = pal.ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(role, color = pal.primary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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
    var tab by remember { mutableStateOf(0) } // 0 = Key (XXXX-XXXX), 1 = Local file
    var keyText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        title = { Text("Import Project", color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("From User Key", tab == 0, pal, Modifier.weight(1f)) { tab = 0; error = null }
                    Pill("From Local File", tab == 1, pal, Modifier.weight(1f)) { tab = 1; error = null }
                }
                if (tab == 0) {
                    Text(
                        "Enter the 8-character share key (format XXXX-XXXX) shared by a user:",
                        color = pal.sub,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = keyText,
                        onValueChange = {
                            keyText = formatShareKeyInput(it)
                            error = null
                        },
                        label = { Text("Share Key (XXXX-XXXX)") },
                        placeholder = { Text("AB12-CD34") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = pal.primary) },
                        modifier = Modifier.fillMaxWidth().testTag("import_key_input")
                    )
                    if (error != null) {
                        Text(error!!, color = Danger, fontSize = 12.sp)
                    }
                } else {
                    Text(
                        "Browse your device to select a saved .logiclab or circuit text file.",
                        color = pal.sub,
                        fontSize = 12.sp
                    )
                    Button(
                        onClick = onImportFromLocal,
                        colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("import_local_file_button")
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Choose Local File", color = Color.White, fontWeight = FontWeight.Bold)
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
                            error = "Please enter a full 8-character key (XXXX-XXXX)."
                        } else {
                            val err = onImportByKey(keyText)
                            if (err != null) error = err
                        }
                    },
                    modifier = Modifier.testTag("confirm_import_key_button")
                ) {
                    Text("Import", color = pal.primary, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = pal.sub) }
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
    var tab by remember { mutableStateOf(0) } // 0 = For User Key (XXXX-XXXX), 1 = Local file

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        title = { Text("Export Project", color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("For User (Key)", tab == 0, pal, Modifier.weight(1f)) { tab = 0 }
                    Pill("Local File", tab == 1, pal, Modifier.weight(1f)) { tab = 1 }
                }
                if (tab == 0) {
                    Text(
                        "Share this 8-character key so another user can import your circuit:",
                        color = pal.sub,
                        fontSize = 12.sp
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(pal.bg)
                            .border(1.5.dp, pal.primary, RoundedCornerShape(16.dp))
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = generatedKey,
                            color = pal.primary,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 2.sp,
                            modifier = Modifier.testTag("exported_share_key_text")
                        )
                    }
                    Button(
                        onClick = { onCopyKey(generatedKey) },
                        colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("copy_export_key_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Copy Share Key", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text(
                        "Save this circuit as a .logiclab file anywhere on your device.",
                        color = pal.sub,
                        fontSize = 12.sp
                    )
                    Button(
                        onClick = onExportToLocal,
                        colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("export_local_file_button")
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Save to Device", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done", color = pal.primary) }
        }
    )
}

/* ============================ Small Shared Widgets ============================ */
@Composable
fun Pill(text: String, selected: Boolean, pal: Pal, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    val bgMod = if (selected) Modifier.background(pal.brand) else Modifier.background(pal.card)
    Text(
        text, fontSize = 13.sp, fontWeight = FontWeight.Bold,
        color = if (selected) Color.White else pal.ink,
        modifier = modifier
            .clip(shape)
            .then(bgMod)
            .border(1.dp, if (selected) Color.Transparent else pal.low, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}

@Composable
fun RoundGlyph(glyph: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        Modifier.size(40.dp).clip(CircleShape).clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(glyph, color = Color.White.copy(alpha = if (enabled) 1f else 0.4f), fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun NameDialog(title: String, initial: String, pal: Pal, onDismiss: () -> Unit, onOk: (String) -> Unit) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        title = { Text(title, color = pal.ink) },
        text = { OutlinedTextField(value = text, onValueChange = { text = it.take(32) }, singleLine = true) },
        confirmButton = { TextButton(onClick = { onOk(text.trim()) }) { Text("OK", color = pal.primary) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = pal.sub) } }
    )
}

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
            TextButton(onClick = { onOk(label.trim(), if (hasValue) parseValue(value) else null) }) { Text("OK", color = pal.primary) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = pal.sub) } }
    )
}