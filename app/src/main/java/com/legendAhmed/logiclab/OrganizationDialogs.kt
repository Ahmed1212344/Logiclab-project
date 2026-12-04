package com.legendAhmed.logiclab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.filled.SystemUpdate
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.OnlineGreen
import com.legendAhmed.logiclab.ui.theme.Pal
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
    val accounts = remember { store.getUsers() }
    val orgsById = remember(accounts) { store.getOrganizations().associateBy { it.id } }

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SwitchAccount, contentDescription = null, tint = pal.primary)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Switch User", color = pal.ink, fontWeight = FontWeight.Bold)
                    Text("Pick a saved account or sign in", color = pal.sub, fontSize = 12.sp)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (accounts.isEmpty()) {
                    Text("No saved accounts on this device yet.", color = pal.sub, fontSize = 13.sp)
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
                                append(if (acct.role == UserRole.ORGANIZATION) "Organization Owner" else acct.customRoleTitle.ifBlank { "User" })
                                if (org != null) append(" • ${org.name}")
                                if (acct.email.isNotBlank()) append("\n${acct.email}")
                            }
                            val shape = RoundedCornerShape(14.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(if (isActive) pal.primary.copy(alpha = 0.12f) else pal.bg)
                                    .border(1.5.dp, if (isActive) pal.primary else pal.grid, shape)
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
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = OnlineGreen, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onSignInAnother,
                    border = BorderStroke(1.dp, pal.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("switch_user_login_option")
                ) {
                    Icon(Icons.Default.Login, contentDescription = null, tint = pal.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign in with another account", color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text("Close", color = pal.primary) }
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
    val org = remember(ownerAccount.organizationId) { store.organizationById(ownerAccount.organizationId) }
    var members by remember {
        mutableStateOf(
            if (org != null) store.organizationMembers(org.id)
            else store.getUsers().filter { !it.username.equals(ownerAccount.username, ignoreCase = true) }
        )
    }
    var activities by remember {
        mutableStateOf(if (org != null) store.orgActivities(org.id) else emptyList())
    }
    var panelTab by remember { mutableStateOf(0) } // 0 = Members, 1 = User Activity & Notifications
    var editingMember by remember { mutableStateOf<UserAccount?>(null) }
    var addingNewMember by remember { mutableStateOf(false) }
    var showAnnouncementDialog by remember { mutableStateOf(false) }
    val timeFmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    fun refreshMembers() {
        members = if (org != null) store.organizationMembers(org.id)
        else store.getUsers().filter { !it.username.equals(ownerAccount.username, ignoreCase = true) }
        activities = if (org != null) store.orgActivities(org.id) else emptyList()
        onMembersUpdated()
    }

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = pal.card,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Business, contentDescription = null, tint = pal.primary)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text("Organization Control", color = pal.ink, fontWeight = FontWeight.Bold)
                    Text(
                        org?.name ?: "Manage all member accounts & permissions",
                        color = pal.sub,
                        fontSize = 12.sp
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (org != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(pal.bg)
                            .border(1.dp, pal.grid, RoundedCornerShape(14.dp))
                            .padding(10.dp)
                    ) {
                        Text("${org.department} • ${org.contact}", color = pal.sub, fontSize = 11.sp)
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Key: ${org.licenseKey}",
                                color = pal.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onCopyKey(org.licenseKey) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy Org Key", tint = pal.primary, modifier = Modifier.size(16.dp))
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
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("org_add_member_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Member", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { showAnnouncementDialog = true },
                        border = BorderStroke(1.dp, pal.secondary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("org_send_announcement_button")
                    ) {
                        Icon(Icons.Default.Campaign, contentDescription = null, tint = pal.secondary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Announce", color = pal.secondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Pill("Members (${members.size})", panelTab == 0, pal, Modifier.weight(1f)) { panelTab = 0 }
                    Pill("Activity (${activities.size})", panelTab == 1, pal, Modifier.weight(1f)) {
                        activities = if (org != null) store.orgActivities(org.id) else emptyList()
                        panelTab = 1
                    }
                }

                if (panelTab == 0) {
                    if (members.isEmpty()) {
                        Text(
                            "No employee accounts yet. Tap 'Add Member' to create one.",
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
                                val shape = RoundedCornerShape(14.dp)
                                val p = m.permissions
                                val enabledCount = (if (p.canCreateProject) 1 else 0) +
                                    (if (p.canDeleteProject) 1 else 0) +
                                    (if (p.canEditCircuit) 1 else 0) +
                                    (if (p.canUseFullMode) 1 else 0) +
                                    (if (p.canShareExport) 1 else 0) +
                                    (if (p.canImport) 1 else 0)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(shape)
                                        .background(pal.bg)
                                        .border(1.dp, pal.grid, shape)
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(m.username, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(
                                            "${m.customRoleTitle.ifBlank { "Member" }} • Age ${m.age} • $enabledCount/6 perms",
                                            color = pal.primary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (m.email.isNotBlank()) {
                                            Text(m.email, color = pal.sub, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    IconButton(onClick = { editingMember = m }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit ${m.username}", tint = pal.primary, modifier = Modifier.size(19.dp))
                                    }
                                    IconButton(onClick = {
                                        store.deleteOrganizationMember(m.username)
                                        refreshMembers()
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete ${m.username}", tint = Danger, modifier = Modifier.size(19.dp))
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (activities.isEmpty()) {
                        Text(
                            "No activity recorded yet for users in this organization. Sign-ins, projects, team chats, role changes, and alerts appear here automatically.",
                            color = pal.sub,
                            fontSize = 12.5.sp
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = {
                                if (org != null) {
                                    store.clearOrgActivities(org.id)
                                    activities = emptyList()
                                }
                            }) {
                                Text("Clear Log", color = Danger, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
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
                                val shape = RoundedCornerShape(14.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(shape)
                                        .background(pal.bg)
                                        .border(1.dp, pal.grid, shape)
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(pal.brand),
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
                                                fontSize = 10.sp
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
            TextButton(onClick = onClose) { Text("Done", color = pal.primary) }
        }
    )

    editingMember?.let { member ->
        MemberEditorDialog(
            title = "Edit ${member.username}",
            initialUsername = member.username,
            initialEmail = member.email,
            initialPassword = member.password,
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
                    permissions = perms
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
        MemberEditorDialog(
            title = "Add Organization Member",
            initialUsername = suggested,
            initialEmail = "emp$num@$slug.org",
            initialPassword = "emp${num}123",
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
                    permissions = perms
                )
                if (err == null) {
                    store.pushNotification(
                        recipientUsername = newUser,
                        title = "Welcome to ${org?.name ?: "Organization"}",
                        body = "Your account was created with role '${roleTitle.ifBlank { "Member" }}'. Org Key: ${org?.licenseKey ?: ""}",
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
            title = { Text("Organization Announcement", color = pal.ink, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Send a notification to all ${members.size} organization members:",
                        color = pal.sub,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = annTitle,
                        onValueChange = { annTitle = it },
                        label = { Text("Announcement Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("org_announcement_title_input")
                    )
                    OutlinedTextField(
                        value = annBody,
                        onValueChange = { annBody = it },
                        label = { Text("Message") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("org_announcement_body_input")
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (annTitle.isNotBlank() || annBody.isNotBlank()) {
                            val title = annTitle.trim().ifBlank { org?.name ?: "Organization Announcement" }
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
                    Text("Send", color = pal.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAnnouncementDialog = false }) { Text("Cancel", color = pal.sub) }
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
    initialAge: Int,
    initialRoleTitle: String,
    initialPermissions: UserPermissions,
    pal: Pal,
    onSave: (String, String, String, Int, String, UserPermissions) -> String?,
    onDismiss: () -> Unit
) {
    var username by remember { mutableStateOf(initialUsername) }
    var email by remember { mutableStateOf(initialEmail) }
    var password by remember { mutableStateOf(initialPassword) }
    var showPass by remember { mutableStateOf(false) }
    var ageText by remember { mutableStateOf(initialAge.toString()) }
    var roleTitle by remember { mutableStateOf(initialRoleTitle) }
    var perms by remember { mutableStateOf(initialPermissions) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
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
                        label = { Text("Username") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = roleTitle,
                        onValueChange = { roleTitle = it },
                        label = { Text("Role Title (e.g. Engineer, Tester)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; error = null },
                        label = { Text("Email") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; error = null },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            TextButton(onClick = { showPass = !showPass }) {
                                Text(if (showPass) "Hide" else "Show", color = pal.primary, fontSize = 11.sp)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { v -> ageText = v.filter { it.isDigit() }.take(3) },
                        label = { Text("Age") },
                        singleLine = true,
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
                        Text("Permissions", color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Row {
                            TextButton(onClick = { perms = UserPermissions() }) {
                                Text("Allow All", color = pal.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = {
                                perms = UserPermissions(false, false, false, false, false, false)
                            }) {
                                Text("Lock All", color = Danger, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                item {
                    PermSwitchItem("Create Projects", perms.canCreateProject) { perms = perms.copy(canCreateProject = it) }
                    PermSwitchItem("Delete Projects", perms.canDeleteProject) { perms = perms.copy(canDeleteProject = it) }
                    PermSwitchItem("Edit Canvas & Wire", perms.canEditCircuit) { perms = perms.copy(canEditCircuit = it) }
                    PermSwitchItem("Full Analog Mode", perms.canUseFullMode) { perms = perms.copy(canUseFullMode = it) }
                    PermSwitchItem("Export / Share", perms.canShareExport) { perms = perms.copy(canShareExport = it) }
                    PermSwitchItem("Import Projects", perms.canImport) { perms = perms.copy(canImport = it) }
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
                Text("Save", color = pal.primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = pal.sub) }
        }
    )
}

@Composable
private fun PermSwitchItem(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.5.sp)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
