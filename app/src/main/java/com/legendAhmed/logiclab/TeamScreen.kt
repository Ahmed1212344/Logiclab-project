package com.legendAhmed.logiclab

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.OnlineGreen
import com.legendAhmed.logiclab.ui.theme.Pal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TeamsTabContent(
    store: Store,
    username: String,
    pal: Pal,
    onTeamChanged: () -> Unit,
    onOpenTeamProject: (TeamPublicProject) -> Unit
) {
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var teamVersion by remember { mutableStateOf(0) }
    var selectedTeamId by remember { mutableStateOf<String?>(null) }
    var showJoinDialog by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var prefillJoinTeamName by remember { mutableStateOf<String?>(null) }

    val myTeams = remember(teamVersion, username) { store.teamsForUser(username) }
    val selectedTeam = remember(teamVersion, selectedTeamId, myTeams) {
        selectedTeamId?.let { id -> myTeams.firstOrNull { it.id == id } }
    }

    if (selectedTeam != null) {
        TeamDetailScreen(
            team = selectedTeam,
            store = store,
            username = username,
            pal = pal,
            onBack = { selectedTeamId = null },
            onTeamUpdated = {
                teamVersion++
                onTeamChanged()
            },
            onOpenPublicProject = onOpenTeamProject
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. + Join Team
            item {
                TeamActionCard(
                    title = "+ Join Team",
                    subtitle = "Paste an invite key (XXXX or custom) to join a group",
                    icon = Icons.Default.GroupAdd,
                    accent = pal.primary,
                    pal = pal,
                    testTag = "join_team_card",
                    onClick = {
                        prefillJoinTeamName = null
                        showJoinDialog = true
                    }
                )
            }

            // 2. + Create New Team (under Join Team)
            item {
                TeamActionCard(
                    title = "+ Create New Team",
                    subtitle = "Start a team with an XXXX invite code or custom key",
                    icon = Icons.Default.Add,
                    accent = pal.secondary,
                    pal = pal,
                    testTag = "create_team_card",
                    onClick = { showCreateDialog = true }
                )
            }

            // 3. Search Team (under Create New Team)
            item {
                TeamActionCard(
                    title = "Search Team",
                    subtitle = "Find existing teams and groups by name or leader",
                    icon = Icons.Default.Search,
                    accent = pal.primary,
                    pal = pal,
                    testTag = "search_team_card",
                    onClick = { showSearchDialog = true }
                )
            }

            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    "My Teams (${myTeams.size})",
                    color = pal.ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (myTeams.isEmpty()) {
                item {
                    val shape = RoundedCornerShape(18.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(pal.card)
                            .border(1.dp, pal.grid, shape)
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Groups, contentDescription = null, tint = pal.sub, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("You haven't joined any teams yet", color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            "Join with a 4-character invite code, create your own team, or search above.",
                            color = pal.sub,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                items(myTeams, key = { it.id }) { team ->
                    val isLeader = team.leaderUsername.equals(username, ignoreCase = true)
                    val shape = RoundedCornerShape(20.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(pal.card)
                            .border(1.dp, pal.grid, shape)
                            .clickable { selectedTeamId = team.id }
                            .padding(16.dp)
                            .testTag("team_item_${team.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(pal.brand),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Groups, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    team.name,
                                    color = pal.ink,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isLeader) {
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "Leader",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(pal.primary)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (team.description.isNotBlank()) {
                                Text(
                                    team.description,
                                    color = pal.sub,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                "${team.members.size} members • Key: ${team.inviteKey}",
                                color = pal.primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(team.inviteKey))
                            Toast.makeText(ctx, "Copied invite key ${team.inviteKey}", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Team Key", tint = pal.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    if (showJoinDialog) {
        JoinTeamDialog(
            pal = pal,
            teamHint = prefillJoinTeamName,
            onJoin = { key ->
                val (joined, err) = store.joinTeamByKey(key, username)
                if (joined != null) {
                    teamVersion++
                    onTeamChanged()
                    showJoinDialog = false
                    selectedTeamId = joined.id
                    Toast.makeText(ctx, "Joined ${joined.name}", Toast.LENGTH_SHORT).show()
                }
                err
            },
            onDismiss = { showJoinDialog = false }
        )
    }

    if (showCreateDialog) {
        CreateTeamDialog(
            pal = pal,
            onCreate = { name, desc, customKey ->
                val (created, err) = store.createTeam(name, desc, customKey, username)
                if (created != null) {
                    teamVersion++
                    onTeamChanged()
                    showCreateDialog = false
                    selectedTeamId = created.id
                    Toast.makeText(ctx, "Team created! Key: ${created.inviteKey}", Toast.LENGTH_SHORT).show()
                }
                err
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    if (showSearchDialog) {
        SearchTeamsDialog(
            store = store,
            username = username,
            pal = pal,
            onOpenTeam = { team ->
                showSearchDialog = false
                selectedTeamId = team.id
            },
            onJoinWithKey = { team ->
                showSearchDialog = false
                prefillJoinTeamName = team.name
                showJoinDialog = true
            },
            onDismiss = { showSearchDialog = false }
        )
    }
}

@Composable
private fun TeamActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    pal: Pal,
    testTag: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(pal.card)
            .border(1.5.dp, accent.copy(alpha = 0.7f), shape)
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(pal.brand),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = pal.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = pal.sub, fontSize = 12.sp)
        }
    }
}

/* ============================ Team Detail: Projects, Chat & Members ============================ */
@Composable
fun TeamDetailScreen(
    team: Team,
    store: Store,
    username: String,
    pal: Pal,
    onBack: () -> Unit,
    onTeamUpdated: () -> Unit,
    onOpenPublicProject: (TeamPublicProject) -> Unit
) {
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val isLeader = team.leaderUsername.equals(username, ignoreCase = true)

    var subTab by remember { mutableStateOf(0) } // 0 = Public Projects, 1 = Chat, 2 = Members
    var msgText by remember { mutableStateOf("") }
    var chatVersion by remember { mutableStateOf(0) }
    var showKeyDialog by remember { mutableStateOf(false) }
    var showRolesDialog by remember { mutableStateOf(false) }
    var showLeaveConfirm by remember { mutableStateOf(false) }
    var moderationTarget by remember { mutableStateOf<String?>(null) }

    val publicProjects = remember(team.members, team.id, chatVersion) { store.teamPublicProjects(team) }
    val messages = remember(team.id, chatVersion) { store.teamMessages(team.id) }
    val usersMap = remember(team.members) {
        store.getUsers().associateBy { it.username.lowercase() }
    }
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    BackHandler { onBack() }

    Column(modifier = Modifier.fillMaxSize()) {
        // Team header bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(pal.card)
                .border(1.dp, pal.grid)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to teams", tint = pal.ink)
                }
                Spacer(Modifier.width(4.dp))
                Column(Modifier.weight(1f)) {
                    Text(team.name, color = pal.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "Leader: ${team.leaderUsername} • ${team.members.size} members",
                        color = pal.sub,
                        fontSize = 11.5.sp
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(pal.bg)
                        .border(1.dp, pal.primary, RoundedCornerShape(12.dp))
                        .clickable {
                            clipboard.setText(AnnotatedString(team.inviteKey))
                            Toast.makeText(ctx, "Copied invite key ${team.inviteKey}", Toast.LENGTH_SHORT).show()
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("team_copy_key_pill"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Key, contentDescription = null, tint = pal.primary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(team.inviteKey, color = pal.primary, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy key", tint = pal.primary, modifier = Modifier.size(13.dp))
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isLeader) {
                    OutlinedButton(
                        onClick = { showRolesDialog = true },
                        border = BorderStroke(1.dp, pal.secondary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp).testTag("leader_manage_roles_button")
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = pal.secondary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Roles", color = pal.secondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { showKeyDialog = true },
                        border = BorderStroke(1.dp, pal.primary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp).testTag("leader_edit_key_button")
                    ) {
                        Text("Invite Key", color = pal.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = { showLeaveConfirm = true },
                    border = BorderStroke(1.dp, Danger),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp).testTag("leave_team_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = Danger, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Leave", color = Danger, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill("Public (${publicProjects.size})", subTab == 0, pal) { subTab = 0 }
                Pill("Chat (${messages.size})", subTab == 1, pal) { subTab = 1 }
                Pill("Members (${team.members.size})", subTab == 2, pal) { subTab = 2 }
            }
        }

        when (subTab) {
            0 -> {
                if (publicProjects.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Public, contentDescription = null, tint = pal.sub, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(10.dp))
                            Text("No Public Team Projects Yet", color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Projects stay Private by default. Any member can switch a project to Public on the Projects tab to share it here.",
                                color = pal.sub,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(publicProjects, key = { "${it.ownerUsername}_${it.projectName}" }) { proj ->
                            val (nodeCount, wireCount, modeName) = remember(proj.data) {
                                val lines = proj.data.lines()
                                Triple(
                                    lines.count { it.startsWith("N|") },
                                    lines.count { it.startsWith("W|") },
                                    if (lines.any { it == "M|FULL" }) "Full" else "Normal"
                                )
                            }
                            val ownerAcct = usersMap[proj.ownerUsername.lowercase()]
                            val shape = RoundedCornerShape(18.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(pal.card)
                                    .border(1.dp, pal.grid, shape)
                                    .clickable { onOpenPublicProject(proj) }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UserAvatar(
                                    role = ownerAcct?.role ?: UserRole.USER,
                                    avatarIcon = ownerAcct?.avatarIcon ?: "",
                                    avatarPhotoPath = ownerAcct?.avatarPhotoPath,
                                    pal = pal,
                                    size = 42.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(proj.projectName, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(
                                        "By ${proj.ownerUsername} • $nodeCount items, $wireCount wires ($modeName)",
                                        color = pal.sub,
                                        fontSize = 11.5.sp
                                    )
                                }
                                Text(
                                    "Open",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(pal.brand)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                Column(Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (messages.isEmpty()) {
                            item {
                                Text(
                                    "Start chatting with ${team.name}!",
                                    color = pal.sub,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(top = 24.dp)
                                )
                            }
                        } else {
                            items(messages, key = { it.id }) { m ->
                                val isMe = m.senderUsername.equals(username, ignoreCase = true)
                                val senderAcct = usersMap[m.senderUsername.lowercase()]
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    if (!isMe) {
                                        UserAvatar(
                                            role = senderAcct?.role ?: UserRole.USER,
                                            avatarIcon = senderAcct?.avatarIcon ?: "",
                                            avatarPhotoPath = senderAcct?.avatarPhotoPath,
                                            pal = pal,
                                            size = 30.dp
                                        )
                                        Spacer(Modifier.width(6.dp))
                                    }
                                    val bubbleShape = RoundedCornerShape(16.dp)
                                    Column(
                                        modifier = Modifier
                                            .clip(bubbleShape)
                                            .background(if (isMe) pal.primary else pal.card)
                                            .border(1.dp, if (isMe) pal.primary else pal.grid, bubbleShape)
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        val senderRole = team.roleNameFor(m.senderUsername)
                                        val senderRoleColor = Color(team.roleColorFor(senderRole))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                if (isMe) "You" else m.senderUsername,
                                                color = if (isMe) Color.White.copy(alpha = 0.9f) else pal.primary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            TeamRoleBadge(
                                                roleName = senderRole,
                                                roleColor = if (isMe) Color.White.copy(alpha = 0.25f) else senderRoleColor,
                                                textColor = Color.White,
                                                small = true
                                            )
                                            Text(
                                                timeFormatter.format(Date(m.timestamp)),
                                                color = if (isMe) Color.White.copy(alpha = 0.7f) else pal.sub,
                                                fontSize = 10.sp
                                            )
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            m.text,
                                            color = if (isMe) Color.White else pal.ink,
                                            fontSize = 13.5.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(pal.card)
                            .border(1.dp, pal.grid)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = msgText,
                            onValueChange = { msgText = it },
                            placeholder = { Text("Message ${team.name}...") },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.weight(1f).testTag("team_chat_input")
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(pal.brand)
                                .clickable {
                                    if (msgText.isNotBlank()) {
                                        store.sendTeamMessage(team.id, username, msgText)
                                        msgText = ""
                                        chatVersion++
                                    }
                                }
                                .testTag("team_chat_send_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isLeader) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(pal.card)
                                    .border(1.dp, pal.grid, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text("Team Roles & Moderation", color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Promote/demote members, customize roles & colors, kick or ban", color = pal.sub, fontSize = 11.sp)
                                }
                                TextButton(onClick = { showRolesDialog = true }) {
                                    Text("Customize", color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    items(team.members, key = { it }) { member ->
                        val acct = usersMap[member.lowercase()]
                        val isTeamLeader = member.equals(team.leaderUsername, ignoreCase = true)
                        val memberRole = team.roleNameFor(member)
                        val roleColor = Color(team.roleColorFor(memberRole))
                        val isAdmin = memberRole.equals("Admin", ignoreCase = true)
                        val shape = RoundedCornerShape(16.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(pal.card)
                                .border(1.dp, pal.grid, shape)
                                .clickable(enabled = isLeader && !isTeamLeader) { moderationTarget = member }
                                .padding(12.dp)
                                .testTag("team_member_card_$member")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                UserAvatar(
                                    role = acct?.role ?: UserRole.USER,
                                    avatarIcon = acct?.avatarIcon ?: "",
                                    avatarPhotoPath = acct?.avatarPhotoPath,
                                    pal = pal,
                                    size = 40.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(member, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        if (member.equals(username, ignoreCase = true)) {
                                            Text("You", color = OnlineGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    TeamRoleBadge(roleName = memberRole, roleColor = roleColor)
                                }
                                if (isLeader && !isTeamLeader) {
                                    TextButton(
                                        onClick = {
                                            val nextRole = if (isAdmin) "Standard" else "Admin"
                                            store.setTeamMemberRole(team.id, member, nextRole)
                                            onTeamUpdated()
                                            Toast.makeText(
                                                ctx,
                                                if (isAdmin) "Demoted $member to Standard" else "Promoted $member to Admin",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        modifier = Modifier.testTag("promote_demote_$member")
                                    ) {
                                        Text(
                                            if (isAdmin) "Demote" else "Promote",
                                            color = pal.primary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                    IconButton(
                                        onClick = { moderationTarget = member },
                                        modifier = Modifier.size(36.dp).testTag("manage_member_$member")
                                    ) {
                                        Icon(Icons.Default.ManageAccounts, contentDescription = "Manage $member", tint = pal.ink, modifier = Modifier.size(19.dp))
                                    }
                                }
                            }
                        }
                    }

                    if (isLeader && team.bannedUsers.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Banned Users (${team.bannedUsers.size})",
                                color = Danger,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        items(team.bannedUsers, key = { "banned_$it" }) { bannedUser ->
                            val shape = RoundedCornerShape(14.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(Danger.copy(alpha = 0.08f))
                                    .border(1.dp, Danger.copy(alpha = 0.4f), shape)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Block, contentDescription = null, tint = Danger, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(bannedUser, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                TextButton(
                                    onClick = {
                                        store.unbanTeamMember(team.id, bannedUser)
                                        onTeamUpdated()
                                        Toast.makeText(ctx, "Unbanned $bannedUser", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.testTag("unban_$bannedUser")
                                ) {
                                    Text("Unban", color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showKeyDialog) {
        EditTeamKeyDialog(
            currentKey = team.inviteKey,
            pal = pal,
            onSave = { customKey ->
                val (updated, err) = store.updateTeamKey(team.id, customKey)
                if (updated != null) {
                    showKeyDialog = false
                    onTeamUpdated()
                    Toast.makeText(ctx, "Invite key updated to ${updated.inviteKey}", Toast.LENGTH_SHORT).show()
                }
                err
            },
            onDismiss = { showKeyDialog = false }
        )
    }

    if (showRolesDialog) {
        ManageTeamRolesDialog(
            team = team,
            pal = pal,
            onSaveRole = { name, colorHex ->
                val (updated, err) = store.saveCustomTeamRole(team.id, name, colorHex)
                if (updated != null) {
                    onTeamUpdated()
                }
                err
            },
            onDeleteRole = { name ->
                store.deleteCustomTeamRole(team.id, name)
                onTeamUpdated()
            },
            onDismiss = { showRolesDialog = false }
        )
    }

    moderationTarget?.let { target ->
        MemberModerationDialog(
            memberUsername = target,
            team = team,
            pal = pal,
            onAssignRole = { roleName ->
                store.setTeamMemberRole(team.id, target, roleName)
                moderationTarget = null
                onTeamUpdated()
                Toast.makeText(ctx, "$target is now $roleName", Toast.LENGTH_SHORT).show()
            },
            onKick = {
                store.kickTeamMember(team.id, target)
                moderationTarget = null
                onTeamUpdated()
                Toast.makeText(ctx, "Kicked $target from ${team.name}", Toast.LENGTH_SHORT).show()
            },
            onBan = {
                store.banTeamMember(team.id, target)
                moderationTarget = null
                onTeamUpdated()
                Toast.makeText(ctx, "Banned $target from ${team.name}", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { moderationTarget = null }
        )
    }

    if (showLeaveConfirm) {
        AlertDialog(
            onDismissRequest = { showLeaveConfirm = false },
            containerColor = pal.card,
            title = { Text("Leave ${team.name}?", color = pal.ink, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (isLeader && team.members.size > 1) {
                        "You are the team leader. Leaving will automatically transfer leadership to an Admin or the next member."
                    } else if (isLeader) {
                        "You are the only member. Leaving will delete '${team.name}'."
                    } else {
                        "You will no longer see ${team.name}'s chat or team projects unless you rejoin with an invite key."
                    },
                    color = pal.sub,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        store.leaveTeam(team.id, username)
                        showLeaveConfirm = false
                        onTeamUpdated()
                        onBack()
                        Toast.makeText(ctx, "Left ${team.name}", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("confirm_leave_team_button")
                ) {
                    Text("Leave", color = Danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveConfirm = false }) { Text("Cancel", color = pal.sub) }
            }
        )
    }
}

@Composable
private fun TeamRoleBadge(
    roleName: String,
    roleColor: Color,
    textColor: Color = Color.White,
    small: Boolean = false
) {
    Text(
        text = roleName,
        color = textColor,
        fontSize = if (small) 9.5.sp else 10.5.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(roleColor)
            .padding(horizontal = if (small) 6.dp else 8.dp, vertical = if (small) 1.dp else 2.dp)
    )
}

/* ============================ Team Dialogs ============================ */
@Composable
private fun JoinTeamDialog(
    pal: Pal,
    teamHint: String? = null,
    onJoin: (String) -> String?,
    onDismiss: () -> Unit
) {
    var keyInput by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        title = { Text("Join Team", color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (teamHint != null) "Enter the invite code for '$teamHint':"
                    else "Paste the 4-character (XXXX) or custom invite key shared by the team leader:",
                    color = pal.sub,
                    fontSize = 12.5.sp
                )
                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it.uppercase().take(16); error = null },
                    label = { Text("Invite Key (e.g. A7K2)") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = pal.primary) },
                    modifier = Modifier.fillMaxWidth().testTag("join_team_key_input")
                )
                if (error != null) Text(error!!, color = Danger, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(
                onClick = { error = onJoin(keyInput) },
                modifier = Modifier.testTag("confirm_join_team_button")
            ) {
                Text("Join", color = pal.primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = pal.sub) }
        }
    )
}

@Composable
private fun CreateTeamDialog(
    pal: Pal,
    onCreate: (String, String, String) -> String?,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var customKey by remember { mutableStateOf(generateTeamKey()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        title = { Text("Create New Team", color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Team Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("create_team_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = customKey,
                    onValueChange = { customKey = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(12); error = null },
                    label = { Text("Invite Key (XXXX or custom)") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { customKey = generateTeamKey(); error = null }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Generate XXXX Key", tint = pal.primary)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("create_team_key_input")
                )
                Text(
                    "Share this key with members so they can join, view public projects, and chat.",
                    color = pal.sub,
                    fontSize = 11.sp
                )
                if (error != null) Text(error!!, color = Danger, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(
                onClick = { error = onCreate(name, description, customKey) },
                modifier = Modifier.testTag("confirm_create_team_button")
            ) {
                Text("Create", color = pal.primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = pal.sub) }
        }
    )
}

@Composable
private fun SearchTeamsDialog(
    store: Store,
    username: String,
    pal: Pal,
    onOpenTeam: (Team) -> Unit,
    onJoinWithKey: (Team) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val results = remember(query) { store.searchTeams(query) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        title = { Text("Search Teams", color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Team name or leader") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = pal.primary) },
                    modifier = Modifier.fillMaxWidth().testTag("search_team_input")
                )
                if (results.isEmpty()) {
                    Text("No matching teams found.", color = pal.sub, fontSize = 12.5.sp)
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(results, key = { it.id }) { team ->
                            val isMember = team.members.any { it.equals(username, ignoreCase = true) }
                            val shape = RoundedCornerShape(14.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(pal.bg)
                                    .border(1.dp, pal.grid, shape)
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(team.name, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        "Leader: ${team.leaderUsername} • ${team.members.size} members",
                                        color = pal.sub,
                                        fontSize = 11.sp
                                    )
                                }
                                Button(
                                    onClick = { if (isMember) onOpenTeam(team) else onJoinWithKey(team) },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (isMember) OnlineGreen else pal.primary),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text(if (isMember) "Open" else "Enter Key", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = pal.primary) }
        }
    )
}

@Composable
private fun EditTeamKeyDialog(
    currentKey: String,
    pal: Pal,
    onSave: (String) -> String?,
    onDismiss: () -> Unit
) {
    var keyInput by remember { mutableStateOf(currentKey) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        title = { Text("Team Invite Key", color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Generate a new XXXX key or type a custom key:", color = pal.sub, fontSize = 12.sp)
                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(12); error = null },
                    label = { Text("Invite Key") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { keyInput = generateTeamKey(); error = null }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Random XXXX Key", tint = pal.primary)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) Text(error!!, color = Danger, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = { error = onSave(keyInput) }) {
                Text("Update Key", color = pal.primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = pal.sub) }
        }
    )
}

private val roleColorSwatches = listOf(
    0xFF64748BL, // Slate
    0xFF7C3AEDL, // Violet
    0xFF2563EBL, // Blue
    0xFF0D9488L, // Teal
    0xFF16A34AL, // Emerald
    0xFFF59E0BL, // Amber
    0xFFE11D48L, // Rose
    0xFFEA580CL, // Orange
    0xFF0891B2L, // Cyan
    0xFF4F46E5L  // Indigo
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ManageTeamRolesDialog(
    team: Team,
    pal: Pal,
    onSaveRole: (String, Long) -> String?,
    onDeleteRole: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var editingRoleName by remember { mutableStateOf(team.customRoles.firstOrNull()?.name ?: "Standard") }
    var newRoleName by remember { mutableStateOf("") }
    var newRoleColor by remember { mutableStateOf(roleColorSwatches[2]) }
    var error by remember { mutableStateOf<String?>(null) }

    val selectedRoleDef = team.customRoles.firstOrNull { it.name.equals(editingRoleName, ignoreCase = true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        title = { Text("Team Roles & Colors", color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Tap a role to customize its badge color:", color = pal.sub, fontSize = 12.sp)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    team.customRoles.forEach { role ->
                        val picked = role.name.equals(editingRoleName, ignoreCase = true)
                        val isDefault = role.name.equals("Standard", ignoreCase = true) || role.name.equals("Admin", ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(role.colorHex))
                                .border(2.dp, if (picked) pal.ink else Color.Transparent, RoundedCornerShape(50))
                                .clickable { editingRoleName = role.name }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(role.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            if (!isDefault) {
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete ${role.name}",
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable { onDeleteRole(role.name) }
                                )
                            }
                        }
                    }
                }

                if (selectedRoleDef != null) {
                    Text(
                        "Color for '${selectedRoleDef.name}':",
                        color = pal.ink,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        roleColorSwatches.forEach { hex ->
                            val isSelected = selectedRoleDef.colorHex == hex
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(2.dp, if (isSelected) pal.ink else Color.Transparent, CircleShape)
                                    .clickable { onSaveRole(selectedRoleDef.name, hex) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = pal.grid)
                Text("Add Custom Role", color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                OutlinedTextField(
                    value = newRoleName,
                    onValueChange = { newRoleName = it.take(20); error = null },
                    label = { Text("Role Name (e.g. Mentor, Reviewer)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("custom_role_name_input")
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    roleColorSwatches.forEach { hex ->
                        val isSelected = newRoleColor == hex
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(2.dp, if (isSelected) pal.ink else Color.Transparent, CircleShape)
                                .clickable { newRoleColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                            }
                        }
                    }
                }
                if (error != null) Text(error!!, color = Danger, fontSize = 12.sp)
                Button(
                    onClick = {
                        val err = onSaveRole(newRoleName, newRoleColor)
                        if (err != null) {
                            error = err
                        } else {
                            editingRoleName = newRoleName.trim()
                            newRoleName = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("add_custom_role_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Custom Role", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done", color = pal.primary) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemberModerationDialog(
    memberUsername: String,
    team: Team,
    pal: Pal,
    onAssignRole: (String) -> Unit,
    onKick: () -> Unit,
    onBan: () -> Unit,
    onDismiss: () -> Unit
) {
    val currentRole = team.roleNameFor(memberUsername)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        title = {
            Column {
                Text("Manage $memberUsername", color = pal.ink, fontWeight = FontWeight.Bold)
                Text("Current role: $currentRole", color = pal.sub, fontSize = 12.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Assign Role", color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    team.customRoles.forEach { role ->
                        val picked = role.name.equals(currentRole, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(role.colorHex))
                                .border(2.dp, if (picked) pal.ink else Color.Transparent, RoundedCornerShape(50))
                                .clickable { onAssignRole(role.name) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                .testTag("assign_role_${role.name}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (picked) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                            }
                            Text(role.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                HorizontalDivider(color = pal.grid)
                Text("Moderation", color = Danger, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onKick,
                        border = BorderStroke(1.dp, pal.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("kick_member_button")
                    ) {
                        Icon(Icons.Default.PersonRemove, contentDescription = null, tint = pal.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Kick", color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Button(
                        onClick = onBan,
                        colors = ButtonDefaults.buttonColors(containerColor = Danger),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("ban_member_button")
                    ) {
                        Icon(Icons.Default.Block, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ban", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = pal.primary) }
        }
    )
}

