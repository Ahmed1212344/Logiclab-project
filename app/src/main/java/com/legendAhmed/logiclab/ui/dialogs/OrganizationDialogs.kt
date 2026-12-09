package com.legendAhmed.logiclab.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.core.localization.LocalAppStrings
import com.legendAhmed.logiclab.core.model.NotificationType
import com.legendAhmed.logiclab.core.model.UserAccount
import com.legendAhmed.logiclab.core.model.UserPermissions
import com.legendAhmed.logiclab.core.model.UserRole
import com.legendAhmed.logiclab.core.model.generateTempPassword
import com.legendAhmed.logiclab.data.Store
import com.legendAhmed.logiclab.ui.components.Pill
import com.legendAhmed.logiclab.ui.components.UserAvatar
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.OnlineGreen
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/* ============================ Switch User Quick Picker ============================ */
@Composable
fun SwitchUserDialog(
    store: Store,
    currentUsername: String,
    pal: Pal,
    onSwitchAccount: (String) -> Unit,
    onSignInAnother: () -> Unit,
    onClose: () -> Unit
) {
    val s = LocalAppStrings.current
    val accounts = remember { store.getUsers() }
    val orgsById = remember(accounts) { store.getOrganizations().associateBy { it.id } }

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SwitchAccount, contentDescription = null, tint = pal.primary)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(s.switchUserTitle, color = pal.ink, fontWeight = FontWeight.Bold)
                    Text(s.switchUserSub, color = pal.sub, fontSize = 12.sp)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (accounts.isEmpty()) {
                    Text(s.noSavedAccounts, color = pal.sub, fontSize = 13.sp)
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(accounts, key = { it.username }) { acct ->
                            val isActive = acct.username.equals(currentUsername, ignoreCase = true)
                            val org = acct.organizationId?.let { orgsById[it] }
                            val subtitle = buildString {
                                append(if (acct.role == UserRole.ORGANIZATION) s.roleOrgOwner else acct.customRoleTitle.ifBlank { s.roleUser })
                                if (org != null) append(" | ${org.name}")
                                if (acct.email.isNotBlank()) append("\n${acct.email}")
                            }
                            val shape = RoundedCornerShape(6.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(if (isActive) pal.primary.copy(alpha = 0.12f) else pal.bg)
                                    .border(1.dp, if (isActive) pal.primary else pal.border, shape)
                                    .clickable {
                                        if (!isActive) onSwitchAccount(acct.username)
                                        else onClose()
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UserAvatar(
                                    role = acct.role,
                                    avatarIcon = acct.avatarIcon,
                                    avatarPhotoPath = acct.avatarPhotoPath,
                                    pal = pal,
                                    size = 38.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(acct.username, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(subtitle, color = pal.sub, fontSize = 11.sp, lineHeight = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                if (isActive) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = OnlineGreen, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onSignInAnother,
                    border = BorderStroke(1.dp, pal.primary),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth().testTag("switch_user_login_option")
                ) {
                    Icon(Icons.Default.Login, contentDescription = null, tint = pal.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.signInAnotherAccount, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text(s.close, color = pal.primary) }
        }
    )
}

/* ============================ Organization Owner Control Panel ============================ */
@Composable
fun OrganizationOwnerDialog(
    store: Store,
    pal: Pal,
    ownerAccount: UserAccount,
    onCopyKey: (String) -> Unit,
    onMembersUpdated: () -> Unit,
    onClose: () -> Unit
) {
    val s = LocalAppStrings.current
    var org by remember(ownerAccount.organizationId) {
        mutableStateOf(store.organizationById(ownerAccount.organizationId))
    }
    var showOwnerKey by remember { mutableStateOf(false) }
    var members by remember {
        mutableStateOf(
            org?.let { store.organizationMembers(it.id) }
                ?: store.getUsers().filter { !it.username.equals(ownerAccount.username, ignoreCase = true) }
        )
    }
    var activities by remember {
        mutableStateOf(org?.let { store.orgActivities(it.id) } ?: emptyList())
    }
    var panelTab by remember { mutableStateOf(0) } // 0 = Members, 1 = User Activity & Notifications
    var editingMember by remember { mutableStateOf<UserAccount?>(null) }
    var addingNewMember by remember { mutableStateOf(false) }
    var showAnnouncementDialog by remember { mutableStateOf(false) }
    val timeFmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    fun refreshMembers() {
        val freshOrg = store.organizationById(ownerAccount.organizationId)
        org = freshOrg
        members = freshOrg?.let { store.organizationMembers(it.id) }
            ?: store.getUsers().filter { !it.username.equals(ownerAccount.username, ignoreCase = true) }
        activities = freshOrg?.let { store.orgActivities(it.id) } ?: emptyList()
        onMembersUpdated()
    }

    val controlShape = RoundedCornerShape(6.dp)
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Business, contentDescription = null, tint = pal.primary)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(s.orgControlTitle, color = pal.ink, fontWeight = FontWeight.Bold)
                    Text(
                        org?.name ?: s.manageMembersSub,
                        color = pal.sub,
                        fontSize = 12.sp
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                org?.let { currentOrg ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(controlShape)
                            .background(pal.bg)
                            .border(1.dp, pal.border, controlShape)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("${currentOrg.department} | ${currentOrg.contact}", color = pal.sub, fontSize = 11.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${s.orgOwnerLoginKeyLabel}: ${if (showOwnerKey) currentOrg.licenseKey else "••••-••••-••••"}",
                                color = pal.ink,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = TechMonoFont,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { showOwnerKey = !showOwnerKey },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = if (showOwnerKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showOwnerKey) s.hide else s.show,
                                    tint = pal.sub,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(
                                onClick = { onCopyKey(currentOrg.licenseKey) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = s.copy, tint = pal.primary, modifier = Modifier.size(16.dp))
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${s.memberEnrollKeyLabel}: ${currentOrg.enrollKey}",
                                color = pal.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = TechMonoFont,
                                modifier = Modifier.weight(1f).testTag("org_panel_enroll_key")
                            )
                            IconButton(
                                onClick = {
                                    store.regenerateOrganizationEnrollKey(currentOrg.id)
                                    refreshMembers()
                                },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = s.regenerateEnrollKeyBtn, tint = pal.sub, modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = { onCopyKey(currentOrg.enrollKey) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = s.copy, tint = pal.primary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { addingNewMember = true },
                        colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                        shape = controlShape,
                        modifier = Modifier.weight(1f).testTag("org_add_member_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.addMemberBtn, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { showAnnouncementDialog = true },
                        border = BorderStroke(1.dp, pal.border),
                        shape = controlShape,
                        modifier = Modifier.weight(1f).testTag("org_send_announcement_button")
                    ) {
                        Icon(Icons.Default.Campaign, contentDescription = null, tint = pal.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.announceBtn, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Pill(s.orgMembersTab(members.size), panelTab == 0, pal, Modifier.weight(1f)) { panelTab = 0 }
                    Pill(s.orgActivityTab(activities.size), panelTab == 1, pal, Modifier.weight(1f)) {
                        activities = org?.let { store.orgActivities(it.id) } ?: emptyList()
                        panelTab = 1
                    }
                }

                if (panelTab == 0) {
                    if (members.isEmpty()) {
                        Text(
                            s.noOrgMembersYet,
                            color = pal.sub,
                            fontSize = 12.5.sp
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 310.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(members, key = { it.username }) { m ->
                                val p = m.permissions
                                val enabledCount = (if (p.canCreateProject) 1 else 0) +
                                    (if (p.canDeleteProject) 1 else 0) +
                                    (if (p.canEditCircuit) 1 else 0) +
                                    (if (p.canSaveProject) 1 else 0) +
                                    (if (p.canUseFullMode) 1 else 0) +
                                    (if (p.canShareExport) 1 else 0) +
                                    (if (p.canImport) 1 else 0)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(controlShape)
                                        .background(pal.bg)
                                        .border(1.dp, pal.border, controlShape)
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(m.username, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text(
                                                text = if (m.isOrgProvisioned) s.provisionedOrgBadge else s.enrolledOrgBadge,
                                                color = if (m.isOrgProvisioned) pal.primary else OnlineGreen,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            s.memberLineStats(m.customRoleTitle.ifBlank { s.roleUser }, m.age, enabledCount),
                                            color = pal.primary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (m.email.isNotBlank()) {
                                            Text(m.email, color = pal.sub, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    IconButton(onClick = { editingMember = m }) {
                                        Icon(Icons.Default.Edit, contentDescription = s.edit, tint = pal.primary, modifier = Modifier.size(19.dp))
                                    }
                                    IconButton(onClick = {
                                        store.deleteOrganizationMember(m.username)
                                        refreshMembers()
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = s.delete, tint = Danger, modifier = Modifier.size(19.dp))
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (activities.isEmpty()) {
                        Text(
                            s.noOrgActivityYet,
                            color = pal.sub,
                            fontSize = 12.5.sp
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = {
                                org?.let { currentOrg ->
                                    store.clearOrgActivities(currentOrg.id)
                                    activities = emptyList()
                                }
                            }) {
                                Text(s.clearLogBtn, color = Danger, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 290.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(activities, key = { it.id }) { act ->
                                val icon = when (act.type) {
                                    NotificationType.UPDATE -> Icons.Default.SystemUpdate
                                    NotificationType.ANNOUNCEMENT -> Icons.Default.Campaign
                                    NotificationType.INVITE -> Icons.Default.Key
                                    NotificationType.TEAM -> Icons.Default.Groups
                                    NotificationType.SYSTEM -> Icons.Default.Notifications
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(controlShape)
                                        .background(pal.bg)
                                        .border(1.dp, pal.border, controlShape)
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    androidx.compose.foundation.layout.Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(pal.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Column(Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                act.actorUsername,
                                                color = pal.primary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                timeFmt.format(Date(act.timestamp)),
                                                color = pal.sub,
                                                fontSize = 10.sp,
                                                fontFamily = TechMonoFont
                                            )
                                        }
                                        Text(act.title, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        Text(act.detail, color = pal.sub, fontSize = 11.5.sp, lineHeight = 15.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text(s.done, color = pal.primary) }
        }
    )

    editingMember?.let { member ->
        MemberEditorDialog(
            title = s.editMemberTitle(member.username),
            initialUsername = member.username,
            initialEmail = member.email,
            initialPassword = "",
            isEditing = true,
            initialAge = member.age,
            initialRoleTitle = member.customRoleTitle,
            initialPermissions = member.permissions,
            pal = pal,
            onSave = { newUser, email, pass, age, roleTitle, perms ->
                val (_, err) = store.updateOrganizationMember(
                    oldUsername = member.username,
                    newUsername = newUser,
                    email = email,
                    password = pass,
                    age = age,
                    customRoleTitle = roleTitle,
                    permissions = perms,
                    ar = s.isArabic
                )
                if (err == null) {
                    editingMember = null
                    refreshMembers()
                }
                err
            },
            onDismiss = { editingMember = null }
        )
    }

    if (addingNewMember) {
        val suggested = remember { store.nextDefaultEmpUsername() }
        val num = suggested.removePrefix("Emp#")
        val slug = org?.name?.lowercase()?.filter { it.isLetterOrDigit() }?.ifBlank { "org" }?.take(10) ?: "org"
        val initialGenPass = remember { generateTempPassword() }
        MemberEditorDialog(
            title = s.addOrgMemberTitle,
            initialUsername = suggested,
            initialEmail = "emp$num@$slug.org",
            initialPassword = initialGenPass,
            isEditing = false,
            initialAge = 22,
            initialRoleTitle = "Member",
            initialPermissions = UserPermissions(),
            pal = pal,
            onSave = { newUser, email, pass, age, roleTitle, perms ->
                val (_, err) = store.addOrganizationMember(
                    orgId = org?.id ?: "",
                    username = newUser,
                    email = email,
                    password = pass,
                    age = age,
                    customRoleTitle = roleTitle,
                    permissions = perms,
                    ar = s.isArabic
                )
                if (err == null) {
                    store.pushNotification(
                        recipientUsername = newUser,
                        title = "Welcome to ${org?.name ?: "Organization"}",
                        body = "Your account was created with role '${roleTitle.ifBlank { "Member" }}'. Enrollment Key: ${org?.enrollKey ?: ""}",
                        type = NotificationType.INVITE
                    )
                    addingNewMember = false
                    refreshMembers()
                }
                err
            },
            onDismiss = { addingNewMember = false }
        )
    }

    if (showAnnouncementDialog) {
        var annTitle by remember { mutableStateOf("") }
        var annBody by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAnnouncementDialog = false },
            containerColor = pal.card,
            shape = RoundedCornerShape(8.dp),
            title = { Text(s.orgAnnouncementTitle, color = pal.ink, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        s.sendAnnToMembers(members.size),
                        color = pal.sub,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = annTitle,
                        onValueChange = { annTitle = it },
                        label = { Text(s.annTitleLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth().testTag("org_announcement_title_input")
                    )
                    OutlinedTextField(
                        value = annBody,
                        onValueChange = { annBody = it },
                        label = { Text(s.annMessageLabel) },
                        minLines = 2,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth().testTag("org_announcement_body_input")
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (annTitle.isNotBlank() || annBody.isNotBlank()) {
                            val title = annTitle.trim().ifBlank { org?.name ?: s.orgAnnouncementTitle }
                            val body = annBody.trim().ifBlank { title }
                            val recipients = (members.map { it.username } + ownerAccount.username).distinct()
                            recipients.forEach { recipient ->
                                store.pushNotification(
                                    recipientUsername = recipient,
                                    title = "[Org] $title",
                                    body = body,
                                    type = NotificationType.ANNOUNCEMENT
                                )
                            }
                            showAnnouncementDialog = false
                            onMembersUpdated()
                        }
                    },
                    modifier = Modifier.testTag("confirm_org_announcement_button")
                ) {
                    Text(s.send, color = pal.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAnnouncementDialog = false }) { Text(s.cancel, color = pal.sub) }
            }
        )
    }
}

@Composable
private fun MemberEditorDialog(
    title: String,
    initialUsername: String,
    initialEmail: String,
    initialPassword: String,
    isEditing: Boolean = false,
    initialAge: Int,
    initialRoleTitle: String,
    initialPermissions: UserPermissions,
    pal: Pal,
    onSave: (String, String, String, Int, String, UserPermissions) -> String?,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var username by remember { mutableStateOf(initialUsername) }
    var email by remember { mutableStateOf(initialEmail) }
    var password by remember { mutableStateOf(initialPassword) }
    var showPass by remember { mutableStateOf(false) }
    var ageText by remember { mutableStateOf(initialAge.toString()) }
    var roleTitle by remember { mutableStateOf(initialRoleTitle) }
    var perms by remember { mutableStateOf(initialPermissions) }
    var error by remember { mutableStateOf<String?>(null) }
    val fieldShape = RoundedCornerShape(6.dp)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = { Text(title, color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it; error = null },
                        label = { Text(s.usernameLabel) },
                        singleLine = true,
                        shape = fieldShape,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = roleTitle,
                        onValueChange = { roleTitle = it },
                        label = { Text(s.roleTitleHint) },
                        singleLine = true,
                        shape = fieldShape,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; error = null },
                        label = { Text(s.emailAddress) },
                        singleLine = true,
                        shape = fieldShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; error = null },
                        label = { Text(s.passwordLabel) },
                        supportingText = if (isEditing) {
                            { Text(s.keepPasswordHint, color = pal.sub, fontSize = 11.sp) }
                        } else null,
                        singleLine = true,
                        shape = fieldShape,
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            TextButton(onClick = { showPass = !showPass }) {
                                Text(if (showPass) s.hide else s.show, color = pal.primary, fontSize = 11.sp)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { v -> ageText = v.filter { it.isDigit() }.take(3) },
                        label = { Text(s.ageLabel) },
                        singleLine = true,
                        shape = fieldShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(s.permissionsLabel, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Row {
                            TextButton(onClick = { perms = UserPermissions() }) {
                                Text(s.allowAllBtn, color = pal.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = {
                                perms = UserPermissions(false, false, false, false, false, false, false)
                            }) {
                                Text(s.lockAllBtn, color = Danger, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                item {
                    PermSwitchItem(s.permCreateProjects, perms.canCreateProject, "perm_create_switch") {
                        perms = perms.copy(canCreateProject = it)
                    }
                    PermSwitchItem(s.permDeleteProjects, perms.canDeleteProject, "perm_delete_switch") {
                        perms = perms.copy(canDeleteProject = it)
                    }
                    PermSwitchItem(s.permEditCanvas, perms.canEditCircuit, "perm_edit_switch") {
                        perms = perms.copy(canEditCircuit = it)
                    }
                    PermSwitchItem(s.permSaveProjects, perms.canSaveProject, "perm_save_switch") {
                        perms = perms.copy(canSaveProject = it)
                    }
                    PermSwitchItem(s.permFullAnalog, perms.canUseFullMode, "perm_full_switch") {
                        perms = perms.copy(canUseFullMode = it)
                    }
                    PermSwitchItem(s.permExportShare, perms.canShareExport, "perm_export_switch") {
                        perms = perms.copy(canShareExport = it)
                    }
                    PermSwitchItem(s.permImportProjects, perms.canImport, "perm_import_switch") {
                        perms = perms.copy(canImport = it)
                    }
                }
                if (error != null) {
                    item { Text(error!!, color = Danger, fontSize = 12.sp) }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parsedAge = ageText.toIntOrNull() ?: 22
                val err = onSave(username, email, password, parsedAge, roleTitle, perms)
                if (err != null) error = err
            }) {
                Text(s.save, color = pal.primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel, color = pal.sub) }
        }
    )
}

@Composable
private fun PermSwitchItem(label: String, checked: Boolean, testTag: String, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.5.sp)
        Switch(checked = checked, onCheckedChange = onChange, modifier = Modifier.testTag(testTag))
    }
}
