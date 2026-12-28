package com.legendAhmed.logiclab.ui.screens

import android.Manifest
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.legendAhmed.logiclab.core.localization.LocalAppStrings
import com.legendAhmed.logiclab.ui.viewmodel.TeamViewModel
import com.legendAhmed.logiclab.core.model.ChatMediaType
import com.legendAhmed.logiclab.core.model.Team
import com.legendAhmed.logiclab.core.model.TeamMessage
import com.legendAhmed.logiclab.core.model.TeamPublicProject
import com.legendAhmed.logiclab.core.model.UserRole
import com.legendAhmed.logiclab.core.model.generateTeamKey
import com.legendAhmed.logiclab.data.Store
import com.legendAhmed.logiclab.ui.components.Pill
import com.legendAhmed.logiclab.ui.components.UserAvatar
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.OnlineGreen
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val chatBitmapCache = LruCache<String, ImageBitmap>(24)

private fun loadChatImageBitmap(path: String): ImageBitmap? {
    chatBitmapCache.get(path)?.let { return it }
    val bmp = runCatching {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, opts)
        var sample = 1
        while (opts.outWidth / sample > 1080 || opts.outHeight / sample > 1080) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        BitmapFactory.decodeFile(path, decodeOpts)?.asImageBitmap()
    }.getOrNull() ?: return null
    chatBitmapCache.put(path, bmp)
    return bmp
}

private fun formatDurationSec(sec: Int): String {
    val safe = sec.coerceAtLeast(0)
    return "%d:%02d".format(Locale.US, safe / 60, safe % 60)
}

@Composable
fun TeamsTabContent(
    store: Store,
    username: String,
    pal: Pal,
    onTeamChanged: () -> Unit,
    onPermissionsChanged: () -> Unit = {},
    onOpenTeamProject: (TeamPublicProject) -> Unit,
    teamViewModel: TeamViewModel = viewModel()
) {
    val ctx = LocalContext.current
    val s = LocalAppStrings.current
    val clipboard = LocalClipboardManager.current
    val remotePolicy = com.legendAhmed.logiclab.core.model.LocalEffectivePolicy.current
    val accountSync = com.legendAhmed.logiclab.ui.LocalAccountSync.current
    val syncVersion by store.syncVersion.collectAsStateWithLifecycle()
    val vmState by teamViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(syncVersion) {
        if (syncVersion > 0) {
            teamViewModel.bumpTeamVersion()
            teamViewModel.bumpChatVersion()
        }
    }

    val teamVersion = vmState.teamVersion
    val selectedTeamId = vmState.selectedTeamId
    val showJoinDialog = vmState.showJoinDialog
    val showCreateDialog = vmState.showCreateDialog
    val showSearchDialog = vmState.showSearchDialog
    val prefillJoinTeamName = vmState.prefillJoinTeamName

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
            onBack = { teamViewModel.selectTeam(null) },
            onTeamUpdated = {
                teamViewModel.bumpTeamVersion()
                onTeamChanged()
            },
            onPermissionsChanged = onPermissionsChanged,
            onOpenPublicProject = onOpenTeamProject,
            teamViewModel = teamViewModel
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TeamActionCard(
                    title = s.joinTeamTitle,
                    subtitle = s.joinTeamSub,
                    icon = Icons.Default.GroupAdd,
                    accent = pal.primary,
                    pal = pal,
                    testTag = "join_team_card",
                    onClick = {
                        if (remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.TEAMS_CREATE_JOIN)) {
                            teamViewModel.setShowJoinDialog(true, prefillName = null)
                        } else {
                            Toast.makeText(ctx, com.legendAhmed.logiclab.core.model.featureDisabledToast(com.legendAhmed.logiclab.core.model.AppFeatureFlag.TEAMS_CREATE_JOIN, s.isArabic), Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            item {
                TeamActionCard(
                    title = s.createTeamTitle,
                    subtitle = s.createTeamSub,
                    icon = Icons.Default.Add,
                    accent = pal.secondary,
                    pal = pal,
                    testTag = "create_team_card",
                    onClick = {
                        if (remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.TEAMS_CREATE_JOIN)) {
                            teamViewModel.setShowCreateDialog(true)
                        } else {
                            Toast.makeText(ctx, com.legendAhmed.logiclab.core.model.featureDisabledToast(com.legendAhmed.logiclab.core.model.AppFeatureFlag.TEAMS_CREATE_JOIN, s.isArabic), Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            item {
                TeamActionCard(
                    title = s.searchTeamTitle,
                    subtitle = s.searchTeamSub,
                    icon = Icons.Default.Search,
                    accent = pal.primary,
                    pal = pal,
                    testTag = "search_team_card",
                    onClick = { teamViewModel.setShowSearchDialog(true) }
                )
            }

            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    s.myTeamsCount(myTeams.size),
                    color = pal.ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (myTeams.isEmpty()) {
                item {
                    val shape = RoundedCornerShape(6.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(pal.card)
                            .border(1.dp, pal.border, shape)
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Groups, contentDescription = null, tint = pal.sub, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(s.noTeamsJoined, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            s.noTeamsJoinedSub,
                            color = pal.sub,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                items(myTeams, key = { it.id }) { team ->
                    val isLeader = team.leaderUsername.equals(username, ignoreCase = true)
                    val shape = RoundedCornerShape(6.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(pal.card)
                            .border(1.dp, pal.border, shape)
                            .clickable { teamViewModel.selectTeam(team.id) }
                            .padding(14.dp)
                            .testTag("team_item_${team.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(pal.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Groups, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    team.name,
                                    color = pal.ink,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isLeader) {
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        s.leaderBadge,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(pal.primary)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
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
                                s.membersAndKey(team.members.size, team.inviteKey),
                                color = pal.primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = TechMonoFont
                            )
                        }
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(team.inviteKey))
                            Toast.makeText(ctx, "${s.copied}: ${team.inviteKey}", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = s.copy, tint = pal.primary, modifier = Modifier.size(18.dp))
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
                val cloudRes = accountSync?.joinTeamByKey(key, username)
                val cloudTeam = cloudRes?.getOrNull()
                if (cloudTeam != null) {
                    teamViewModel.bumpTeamVersion()
                    onTeamChanged()
                    teamViewModel.setShowJoinDialog(false)
                    teamViewModel.selectTeam(cloudTeam.id)
                    Toast.makeText(ctx, s.joinedTeamToast(cloudTeam.name), Toast.LENGTH_SHORT).show()
                    null
                } else if (cloudRes?.isFailure == true) {
                    cloudRes.exceptionOrNull()?.message
                        ?: if (s.isArabic) "تعذر الانضمام إلى الفريق عبر السحابة." else "Could not join team from cloud."
                } else {
                    val (joined, err) = store.joinTeamByKey(key, username, ar = s.isArabic)
                    if (joined != null) {
                        teamViewModel.bumpTeamVersion()
                        onTeamChanged()
                        teamViewModel.setShowJoinDialog(false)
                        teamViewModel.selectTeam(joined.id)
                        Toast.makeText(ctx, s.joinedTeamToast(joined.name), Toast.LENGTH_SHORT).show()
                    }
                    err
                }
            },
            onDismiss = { teamViewModel.setShowJoinDialog(false) }
        )
    }

    if (showCreateDialog) {
        CreateTeamDialog(
            pal = pal,
            onCreate = { name, desc, customKey ->
                val (created, err) = store.createTeam(name, desc, customKey, username, ar = s.isArabic)
                if (created != null) {
                    teamViewModel.bumpTeamVersion()
                    onTeamChanged()
                    teamViewModel.setShowCreateDialog(false)
                    teamViewModel.selectTeam(created.id)
                    Toast.makeText(ctx, s.teamCreatedToast(created.inviteKey), Toast.LENGTH_SHORT).show()
                }
                err
            },
            onDismiss = { teamViewModel.setShowCreateDialog(false) }
        )
    }

    if (showSearchDialog) {
        SearchTeamsDialog(
            store = store,
            username = username,
            pal = pal,
            onOpenTeam = { team ->
                teamViewModel.setShowSearchDialog(false)
                teamViewModel.selectTeam(team.id)
            },
            onJoinWithKey = { team ->
                teamViewModel.setShowSearchDialog(false)
                teamViewModel.setShowJoinDialog(true, prefillName = team.name)
            },
            onDismiss = { teamViewModel.setShowSearchDialog(false) }
        )
    }
}

@Composable
private fun TeamActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    pal: Pal,
    testTag: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(pal.card)
            .border(1.dp, pal.border, shape)
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(accent),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = pal.ink, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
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
    onPermissionsChanged: () -> Unit = {},
    onOpenPublicProject: (TeamPublicProject) -> Unit,
    teamViewModel: TeamViewModel = viewModel()
) {
    val ctx = LocalContext.current
    val s = LocalAppStrings.current
    val clipboard = LocalClipboardManager.current
    val remotePolicy = com.legendAhmed.logiclab.core.model.LocalEffectivePolicy.current
    val isLeader = team.leaderUsername.equals(username, ignoreCase = true)
    val vmState by teamViewModel.uiState.collectAsStateWithLifecycle()

    val subTab = vmState.detailSubTab // 0 = Public Projects, 1 = Chat, 2 = Members
    val msgText = vmState.msgText
    val chatVersion = vmState.chatVersion
    val showKeyDialog = vmState.showKeyDialog
    val showRolesDialog = vmState.showRolesDialog
    val showLeaveConfirm = vmState.showLeaveConfirm
    val moderationTarget = vmState.moderationTarget

    // Chat media attachment, voice recording, and playback state
    val showAttachMenu = vmState.showAttachMenu

    var isRecording by remember { mutableStateOf(false) }
    var recordStartMs by remember { mutableStateOf(0L) }
    var recordElapsedSec by remember { mutableStateOf(0) }
    var activeRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var activeRecordFile by remember { mutableStateOf<File?>(null) }

    var playingMsgId by remember { mutableStateOf<String?>(null) }
    var playProgress by remember { mutableStateOf(0f) }
    var activePlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    val accountSync = com.legendAhmed.logiclab.ui.LocalAccountSync.current
    LaunchedEffect(team.id, accountSync) {
        if (accountSync != null) {
            accountSync.observeTeamMessages(team.id).collect { remoteMsgs ->
                if (store.mergeRemoteTeamMessages(team.id, remoteMsgs)) {
                    teamViewModel.bumpChatVersion()
                }
            }
        }
    }

    val publicProjects = remember(team.members, team.id, chatVersion) { store.teamPublicProjects(team) }
    val messages = remember(team.id, chatVersion) { store.teamMessages(team.id) }
    val previewImageMsg = remember(vmState.previewImageMsgId, messages) {
        vmState.previewImageMsgId?.let { id -> messages.firstOrNull { it.id == id } }
    }
    val usersMap = remember(team.members) {
        store.getUsers().associateBy { it.username.lowercase() }
    }
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val chatListState = rememberLazyListState()

    fun stopPlayback() {
        runCatching { activePlayer?.stop() }
        runCatching { activePlayer?.release() }
        activePlayer = null
        playingMsgId = null
        playProgress = 0f
    }

    fun togglePlayback(msg: TeamMessage) {
        val path = msg.mediaPath
        if (playingMsgId == msg.id) {
            stopPlayback()
            return
        }
        stopPlayback()
        if (path.isNullOrBlank() || !File(path).exists()) {
            Toast.makeText(ctx, s.playbackFailedToast, Toast.LENGTH_SHORT).show()
            return
        }
        val player = runCatching {
            MediaPlayer().apply {
                setDataSource(path)
                prepare()
                setOnCompletionListener {
                    runCatching { release() }
                    if (playingMsgId == msg.id) {
                        activePlayer = null
                        playingMsgId = null
                        playProgress = 0f
                    }
                }
                start()
            }
        }.getOrNull()
        if (player == null) {
            Toast.makeText(ctx, s.playbackFailedToast, Toast.LENGTH_SHORT).show()
        } else {
            activePlayer = player
            playingMsgId = msg.id
            playProgress = 0f
        }
    }

    fun startVoiceRecording() {
        if (isRecording) return
        stopPlayback()
        val outFile = store.createChatAudioFile()
        val recorder = runCatching {
            val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(ctx)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            r.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(96000)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
        }.getOrNull()
        if (recorder == null) {
            runCatching { outFile.delete() }
            Toast.makeText(ctx, s.recordingFailedToast, Toast.LENGTH_SHORT).show()
        } else {
            activeRecorder = recorder
            activeRecordFile = outFile
            recordStartMs = System.currentTimeMillis()
            recordElapsedSec = 0
            isRecording = true
        }
    }

    fun stopVoiceRecording(send: Boolean) {
        val rec = activeRecorder
        val file = activeRecordFile
        val elapsedMs = System.currentTimeMillis() - recordStartMs
        activeRecorder = null
        activeRecordFile = null
        isRecording = false
        runCatching { rec?.stop() }
        runCatching { rec?.release() }
        if (send && file != null && file.exists() && file.length() > 0L) {
            val secs = max(1, (elapsedMs / 1000L).toInt())
            store.sendTeamMessage(
                teamId = team.id,
                senderUsername = username,
                text = msgText,
                mediaType = ChatMediaType.VOICE,
                mediaPath = file.absolutePath,
                durationSec = secs
            )
            teamViewModel.setMsgText("")
            teamViewModel.bumpChatVersion()
        } else {
            runCatching { file?.delete() }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val savedPath = store.saveChatImageFromUri(uri)
        if (savedPath != null) {
            store.sendTeamMessage(
                teamId = team.id,
                senderUsername = username,
                text = msgText,
                mediaType = ChatMediaType.IMAGE,
                mediaPath = savedPath
            )
            teamViewModel.setMsgText("")
            teamViewModel.bumpChatVersion()
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val file = vmState.pendingCameraFilePath?.let(::File)
        teamViewModel.setPendingCameraFilePath(null)
        if (success && file != null && file.exists() && file.length() > 0L) {
            store.sendTeamMessage(
                teamId = team.id,
                senderUsername = username,
                text = msgText,
                mediaType = ChatMediaType.IMAGE,
                mediaPath = file.absolutePath
            )
            teamViewModel.setMsgText("")
            teamViewModel.bumpChatVersion()
        } else {
            runCatching { file?.delete() }
        }
    }

    fun launchCameraCapture() {
        val file = store.createChatImageFile()
        val uri = runCatching {
            FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
        }.getOrNull()
        if (uri == null) {
            runCatching { file.delete() }
            Toast.makeText(ctx, s.cameraLaunchErrorToast, Toast.LENGTH_SHORT).show()
            return
        }
        teamViewModel.setPendingCameraFilePath(file.absolutePath)
        runCatching {
            takePictureLauncher.launch(uri)
        }.onFailure {
            teamViewModel.setPendingCameraFilePath(null)
            runCatching { file.delete() }
            Toast.makeText(ctx, s.cameraLaunchErrorToast, Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onPermissionsChanged()
        if (granted || store.hasCameraPermission()) {
            launchCameraCapture()
        } else {
            Toast.makeText(ctx, s.cameraPermDeniedToast, Toast.LENGTH_SHORT).show()
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onPermissionsChanged()
        if (granted || store.hasMicrophonePermission()) {
            startVoiceRecording()
        } else {
            Toast.makeText(ctx, s.micPermDeniedToast, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            recordElapsedSec = ((System.currentTimeMillis() - recordStartMs) / 1000L).toInt()
            delay(250)
        }
    }

    LaunchedEffect(playingMsgId, activePlayer) {
        while (playingMsgId != null && activePlayer != null) {
            val dur = runCatching { activePlayer?.duration ?: 0 }.getOrDefault(0)
            val pos = runCatching { activePlayer?.currentPosition ?: 0 }.getOrDefault(0)
            playProgress = if (dur > 0) (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f) else 0f
            delay(100)
        }
    }

    LaunchedEffect(subTab, messages.size) {
        if (subTab == 1 && messages.isNotEmpty()) {
            chatListState.animateScrollToItem(messages.lastIndex)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { activeRecorder?.stop() }
            runCatching { activeRecorder?.release() }
            activeRecorder = null
            if (isRecording) {
                runCatching { activeRecordFile?.delete() }
            }
            activeRecordFile = null
            stopPlayback()
        }
    }

    BackHandler { onBack() }

    Column(modifier = Modifier.fillMaxSize()) {
        val controlShape = RoundedCornerShape(6.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(pal.topBar)
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.backDesc, tint = pal.ink)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(Modifier.weight(1f)) {
                        Text(team.name, color = pal.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            s.leaderAndMembers(team.leaderUsername, team.members.size),
                            color = pal.sub,
                            fontSize = 11.5.sp
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(controlShape)
                            .background(pal.bg)
                            .border(1.dp, pal.primary, controlShape)
                            .clickable {
                                clipboard.setText(AnnotatedString(team.inviteKey))
                                Toast.makeText(ctx, "${s.copied}: ${team.inviteKey}", Toast.LENGTH_SHORT).show()
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("team_copy_key_pill"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Key, contentDescription = null, tint = pal.primary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(team.inviteKey, color = pal.primary, fontWeight = FontWeight.Bold, fontFamily = TechMonoFont, fontSize = 12.sp)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.ContentCopy, contentDescription = s.copy, tint = pal.primary, modifier = Modifier.size(13.dp))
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
                            onClick = { teamViewModel.setShowRolesDialog(true) },
                            border = BorderStroke(1.dp, pal.border),
                            shape = controlShape,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp).testTag("leader_manage_roles_button")
                        ) {
                            Icon(Icons.Default.Palette, contentDescription = null, tint = pal.primary, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(s.rolesBtn, color = pal.ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { teamViewModel.setShowKeyDialog(true) },
                            border = BorderStroke(1.dp, pal.primary),
                            shape = controlShape,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp).testTag("leader_edit_key_button")
                        ) {
                            Text(s.inviteKeyBtn, color = pal.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedButton(
                        onClick = { teamViewModel.setShowLeaveConfirm(true) },
                        border = BorderStroke(1.dp, Danger),
                        shape = controlShape,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp).testTag("leave_team_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = Danger, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.leave, color = Danger, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(s.publicCountTab(publicProjects.size), subTab == 0, pal) { teamViewModel.setDetailSubTab(0) }
                    Pill(s.chatCountTab(messages.size), subTab == 1, pal) { teamViewModel.setDetailSubTab(1) }
                    Pill(s.membersCountTab(team.members.size), subTab == 2, pal) { teamViewModel.setDetailSubTab(2) }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = pal.border)
        }

        when (subTab) {
            0 -> {
                if (publicProjects.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Public, contentDescription = null, tint = pal.sub, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(10.dp))
                            Text(s.noPublicProjectsYet, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                s.noPublicProjectsSub,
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
                            val (nodeCount, wireCount, modeName) = remember(proj.data, s) {
                                val lines = proj.data.lines()
                                Triple(
                                    lines.count { it.startsWith("N|") },
                                    lines.count { it.startsWith("W|") },
                                    if (lines.any { it == "M|FULL" }) s.modeFull else s.modeNormal
                                )
                            }
                            val ownerAcct = usersMap[proj.ownerUsername.lowercase()]
                            val shape = RoundedCornerShape(6.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(pal.card)
                                    .border(1.dp, pal.border, shape)
                                    .clickable { onOpenPublicProject(proj) }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UserAvatar(
                                    role = ownerAcct?.role ?: UserRole.USER,
                                    avatarIcon = ownerAcct?.avatarIcon ?: "",
                                    avatarPhotoPath = ownerAcct?.avatarPhotoPath,
                                    pal = pal,
                                    size = 40.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(proj.projectName, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(
                                        s.projectBySummary(proj.ownerUsername, nodeCount, wireCount, modeName),
                                        color = pal.sub,
                                        fontSize = 11.5.sp
                                    )
                                }
                                Text(
                                    s.open,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(pal.primary)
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
                        state = chatListState,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (messages.isEmpty()) {
                            item {
                                Text(
                                    s.noChatMessagesYet(team.name),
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
                                    val bubbleShape = RoundedCornerShape(6.dp)
                                    Column(
                                        modifier = Modifier
                                            .widthIn(max = 280.dp)
                                            .clip(bubbleShape)
                                            .background(if (isMe) pal.primary else pal.card)
                                            .border(1.dp, if (isMe) pal.primary else pal.border, bubbleShape)
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        val senderRole = team.roleNameFor(m.senderUsername)
                                        val senderRoleColor = Color(team.roleColorFor(senderRole))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                if (isMe) s.you else m.senderUsername,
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
                                                fontSize = 10.sp,
                                                fontFamily = TechMonoFont
                                            )
                                        }

                                        if (m.mediaType == ChatMediaType.IMAGE && !m.mediaPath.isNullOrBlank()) {
                                            val imgBitmap = remember(m.mediaPath) { loadChatImageBitmap(m.mediaPath) }
                                            Spacer(Modifier.height(6.dp))
                                            if (imgBitmap != null) {
                                                Image(
                                                    bitmap = imgBitmap,
                                                    contentDescription = s.imageAttachmentLabel,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(min = 120.dp, max = 195.dp)
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .border(
                                                            1.dp,
                                                            if (isMe) Color.White.copy(alpha = 0.35f) else pal.border,
                                                            RoundedCornerShape(4.dp)
                                                        )
                                                        .clickable { teamViewModel.setPreviewImageMsgId(m.id) }
                                                        .testTag("chat_image_${m.id}")
                                                )
                                            } else {
                                                Text(
                                                    "[${s.imageAttachmentLabel}]",
                                                    color = if (isMe) Color.White.copy(alpha = 0.85f) else pal.sub,
                                                    fontSize = 12.sp,
                                                    fontFamily = TechMonoFont
                                                )
                                            }
                                        } else if (m.mediaType == ChatMediaType.VOICE && !m.mediaPath.isNullOrBlank()) {
                                            val isPlaying = playingMsgId == m.id
                                            val progressVal = if (isPlaying) playProgress else 0f
                                            Spacer(Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(
                                                        if (isMe) Color.White.copy(alpha = 0.14f)
                                                        else pal.bg
                                                    )
                                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isMe) Color.White else pal.primary)
                                                        .clickable { togglePlayback(m) }
                                                        .testTag("voice_play_${m.id}"),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                                        contentDescription = if (isPlaying) s.stopVoiceDesc else s.playVoiceDesc,
                                                        tint = if (isMe) pal.primary else Color.White,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                Column(Modifier.weight(1f)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            s.voiceNoteLabel,
                                                            color = if (isMe) Color.White else pal.ink,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            formatDurationSec(m.durationSec),
                                                            color = if (isMe) Color.White.copy(alpha = 0.85f) else pal.sub,
                                                            fontSize = 10.5.sp,
                                                            fontFamily = TechMonoFont
                                                        )
                                                    }
                                                    Spacer(Modifier.height(4.dp))
                                                    LinearProgressIndicator(
                                                        progress = { progressVal },
                                                        color = if (isMe) Color.White else pal.primary,
                                                        trackColor = if (isMe) Color.White.copy(alpha = 0.28f) else pal.border,
                                                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                                                    )
                                                }
                                            }
                                        }

                                        if (m.text.isNotBlank()) {
                                            Spacer(Modifier.height(if (m.mediaType == ChatMediaType.TEXT) 2.dp else 6.dp))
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
                    }

                    HorizontalDivider(thickness = 1.dp, color = pal.border)
                    if (isRecording) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(pal.topBar)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(Danger)
                            )
                            Text(
                                "${s.recordingBadge}  ${formatDurationSec(recordElapsedSec)}",
                                color = Danger,
                                fontSize = 14.sp,
                                fontFamily = TechMonoFont,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(pal.card)
                                    .border(1.dp, Danger, RoundedCornerShape(6.dp))
                                    .clickable { stopVoiceRecording(send = false) }
                                    .testTag("chat_cancel_record_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = s.cancelRecordingDesc, tint = Danger, modifier = Modifier.size(20.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(pal.primary)
                                    .clickable { stopVoiceRecording(send = true) }
                                    .testTag("chat_send_record_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = s.sendVoiceDesc, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(pal.topBar)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(pal.card)
                                        .border(1.dp, pal.border, RoundedCornerShape(6.dp))
                                        .clickable {
                                            if (remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.TEAMS_MEDIA)) {
                                                teamViewModel.setShowAttachMenu(true)
                                            } else {
                                                Toast.makeText(ctx, com.legendAhmed.logiclab.core.model.featureDisabledToast(com.legendAhmed.logiclab.core.model.AppFeatureFlag.TEAMS_MEDIA, s.isArabic), Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        .testTag("team_chat_attach_image_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Image, contentDescription = s.attachImageDesc, tint = pal.primary, modifier = Modifier.size(20.dp))
                                }
                                DropdownMenu(
                                    expanded = showAttachMenu,
                                    onDismissRequest = { teamViewModel.setShowAttachMenu(false) },
                                    modifier = Modifier.background(pal.card)
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(s.photoGalleryOption, color = pal.ink, fontWeight = FontWeight.SemiBold) },
                                        leadingIcon = { Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = pal.primary) },
                                        onClick = {
                                            teamViewModel.setShowAttachMenu(false)
                                            galleryLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        modifier = Modifier.testTag("chat_pick_gallery_button")
                                    )
                                    DropdownMenuItem(
                                        text = { Text(s.takePhotoOption, color = pal.ink, fontWeight = FontWeight.SemiBold) },
                                        leadingIcon = { Icon(Icons.Default.CameraAlt, contentDescription = null, tint = pal.primary) },
                                        onClick = {
                                            teamViewModel.setShowAttachMenu(false)
                                            if (store.hasCameraPermission()) {
                                                launchCameraCapture()
                                            } else {
                                                cameraPermLauncher.launch(Manifest.permission.CAMERA)
                                            }
                                        },
                                        modifier = Modifier.testTag("chat_take_photo_button")
                                    )
                                }
                            }
                            Spacer(Modifier.width(6.dp))
                            OutlinedTextField(
                                value = msgText,
                                onValueChange = { teamViewModel.setMsgText(it) },
                                placeholder = { Text(s.messagePlaceholder(team.name), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                singleLine = true,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f).testTag("team_chat_input")
                            )
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(pal.card)
                                    .border(1.dp, pal.border, RoundedCornerShape(6.dp))
                                    .clickable {
                                        if (!remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.TEAMS_MEDIA)) {
                                            Toast.makeText(ctx, com.legendAhmed.logiclab.core.model.featureDisabledToast(com.legendAhmed.logiclab.core.model.AppFeatureFlag.TEAMS_MEDIA, s.isArabic), Toast.LENGTH_SHORT).show()
                                        } else if (store.hasMicrophonePermission()) {
                                            startVoiceRecording()
                                        } else {
                                            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                    .testTag("team_chat_mic_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Mic, contentDescription = s.recordVoiceDesc, tint = pal.primary, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(pal.primary)
                                    .clickable {
                                        if (!remotePolicy.isEnabled(com.legendAhmed.logiclab.core.model.AppFeatureFlag.TEAMS_CHAT)) {
                                            Toast.makeText(ctx, com.legendAhmed.logiclab.core.model.featureDisabledToast(com.legendAhmed.logiclab.core.model.AppFeatureFlag.TEAMS_CHAT, s.isArabic), Toast.LENGTH_SHORT).show()
                                        } else if (msgText.isNotBlank()) {
                                            store.sendTeamMessage(team.id, username, msgText)
                                            teamViewModel.setMsgText("")
                                            teamViewModel.bumpChatVersion()
                                        }
                                    }
                                    .testTag("team_chat_send_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = s.send, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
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
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(pal.card)
                                    .border(1.dp, pal.border, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(s.teamRolesModTitle, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(s.teamRolesModSub, color = pal.sub, fontSize = 11.sp)
                                }
                                TextButton(onClick = { teamViewModel.setShowRolesDialog(true) }) {
                                    Text(s.customizeBtn, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
                        val shape = RoundedCornerShape(6.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(pal.card)
                                .border(1.dp, pal.border, shape)
                                .clickable(enabled = isLeader && !isTeamLeader) { teamViewModel.setModerationTarget(member) }
                                .padding(12.dp)
                                .testTag("team_member_card_$member")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                UserAvatar(
                                    role = acct?.role ?: UserRole.USER,
                                    avatarIcon = acct?.avatarIcon ?: "",
                                    avatarPhotoPath = acct?.avatarPhotoPath,
                                    pal = pal,
                                    size = 38.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(member, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        if (member.equals(username, ignoreCase = true)) {
                                            Text(s.you, color = OnlineGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                                                if (isAdmin) s.demotedToast(member) else s.promotedToast(member),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        modifier = Modifier.testTag("promote_demote_$member")
                                    ) {
                                        Text(
                                            if (isAdmin) s.demoteBtn else s.promoteBtn,
                                            color = pal.primary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                    IconButton(
                                        onClick = { teamViewModel.setModerationTarget(member) },
                                        modifier = Modifier.size(36.dp).testTag("manage_member_$member")
                                    ) {
                                        Icon(Icons.Default.ManageAccounts, contentDescription = s.manageMemberTitle(member), tint = pal.ink, modifier = Modifier.size(19.dp))
                                    }
                                }
                            }
                        }
                    }

                    if (isLeader && team.bannedUsers.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                s.bannedUsersCount(team.bannedUsers.size),
                                color = Danger,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        items(team.bannedUsers, key = { "banned_$it" }) { bannedUser ->
                            val shape = RoundedCornerShape(6.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(Danger.copy(alpha = 0.08f))
                                    .border(1.dp, Danger.copy(alpha = 0.5f), shape)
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
                                        Toast.makeText(ctx, s.unbannedToast(bannedUser), Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.testTag("unban_$bannedUser")
                                ) {
                                    Text(s.unbanBtn, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
                val (updated, err) = store.updateTeamKey(team.id, customKey, ar = s.isArabic)
                if (updated != null) {
                    teamViewModel.setShowKeyDialog(false)
                    onTeamUpdated()
                    Toast.makeText(ctx, s.inviteKeyUpdatedToast(updated.inviteKey), Toast.LENGTH_SHORT).show()
                }
                err
            },
            onDismiss = { teamViewModel.setShowKeyDialog(false) }
        )
    }

    if (showRolesDialog) {
        ManageTeamRolesDialog(
            team = team,
            pal = pal,
            onSaveRole = { name, colorHex ->
                val (updated, err) = store.saveCustomTeamRole(team.id, name, colorHex, ar = s.isArabic)
                if (updated != null) {
                    onTeamUpdated()
                }
                err
            },
            onDeleteRole = { name ->
                store.deleteCustomTeamRole(team.id, name)
                onTeamUpdated()
            },
            onDismiss = { teamViewModel.setShowRolesDialog(false) }
        )
    }

    moderationTarget?.let { target ->
        MemberModerationDialog(
            memberUsername = target,
            team = team,
            pal = pal,
            onAssignRole = { roleName ->
                store.setTeamMemberRole(team.id, target, roleName)
                teamViewModel.setModerationTarget(null)
                onTeamUpdated()
                Toast.makeText(ctx, s.memberNowRoleToast(target, roleName), Toast.LENGTH_SHORT).show()
            },
            onKick = {
                store.kickTeamMember(team.id, target)
                teamViewModel.setModerationTarget(null)
                onTeamUpdated()
                Toast.makeText(ctx, s.kickedToast(target, team.name), Toast.LENGTH_SHORT).show()
            },
            onBan = {
                store.banTeamMember(team.id, target)
                teamViewModel.setModerationTarget(null)
                onTeamUpdated()
                Toast.makeText(ctx, s.bannedToast(target, team.name), Toast.LENGTH_SHORT).show()
            },
            onDismiss = { teamViewModel.setModerationTarget(null) }
        )
    }

    if (showLeaveConfirm) {
        AlertDialog(
            onDismissRequest = { teamViewModel.setShowLeaveConfirm(false) },
            containerColor = pal.card,
            title = { Text(s.leaveTeamTitle(team.name), color = pal.ink, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (isLeader && team.members.size > 1) {
                        s.leaveLeaderTransfer
                    } else if (isLeader) {
                        s.leaveLeaderDelete(team.name)
                    } else {
                        s.leaveMemberWarn(team.name)
                    },
                    color = pal.sub,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        store.leaveTeam(team.id, username)
                        teamViewModel.setShowLeaveConfirm(false)
                        onTeamUpdated()
                        onBack()
                        Toast.makeText(ctx, s.leftTeamToast(team.name), Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("confirm_leave_team_button")
                ) {
                    Text(s.leave, color = Danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { teamViewModel.setShowLeaveConfirm(false) }) { Text(s.cancel, color = pal.sub) }
            }
        )
    }

    previewImageMsg?.let { imgMsg ->
        val fullBmp = remember(imgMsg.mediaPath) { imgMsg.mediaPath?.let { loadChatImageBitmap(it) } }
        AlertDialog(
            onDismissRequest = { teamViewModel.setPreviewImageMsgId(null) },
            containerColor = pal.card,
            shape = RoundedCornerShape(8.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(s.imagePreviewTitle, color = pal.ink, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = { teamViewModel.setPreviewImageMsgId(null) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = s.close, tint = pal.sub)
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (fullBmp != null) {
                        Image(
                            bitmap = fullBmp,
                            contentDescription = s.imagePreviewTitle,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 380.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, pal.border, RoundedCornerShape(6.dp))
                        )
                    }
                    if (imgMsg.text.isNotBlank()) {
                        Text(imgMsg.text, color = pal.ink, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { teamViewModel.setPreviewImageMsgId(null) }) {
                    Text(s.close, color = pal.primary, fontWeight = FontWeight.Bold)
                }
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
            .clip(RoundedCornerShape(4.dp))
            .background(roleColor)
            .padding(horizontal = if (small) 6.dp else 8.dp, vertical = if (small) 1.dp else 2.dp)
    )
}

/* ============================ Team Dialogs ============================ */
@Composable
private fun JoinTeamDialog(
    pal: Pal,
    teamHint: String? = null,
    onJoin: suspend (String) -> String?,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var keyInput by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var isJoining by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isJoining) onDismiss() },
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = { Text(s.joinTeamTitle.removePrefix("+ "), color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (teamHint != null) s.enterTeamCodeHint(teamHint)
                    else s.pasteTeamKeyHint,
                    color = pal.sub,
                    fontSize = 12.5.sp
                )
                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { if (!isJoining) { keyInput = it.uppercase().take(16); error = null } },
                    label = { Text(s.inviteKeyExampleLabel) },
                    singleLine = true,
                    enabled = !isJoining,
                    shape = RoundedCornerShape(6.dp),
                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = pal.primary) },
                    modifier = Modifier.fillMaxWidth().testTag("join_team_key_input")
                )
                if (isJoining) {
                    LinearProgressIndicator(
                        color = pal.primary,
                        trackColor = pal.border,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (error != null) Text(error!!, color = Danger, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isJoining,
                onClick = {
                    isJoining = true
                    error = null
                    scope.launch {
                        try {
                            val err = onJoin(keyInput)
                            if (err != null) error = err
                        } finally {
                            isJoining = false
                        }
                    }
                },
                modifier = Modifier.testTag("confirm_join_team_button")
            ) {
                Text(if (isJoining) "..." else s.joinBtn, color = pal.primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(enabled = !isJoining, onClick = onDismiss) { Text(s.cancel, color = pal.sub) }
        }
    )
}

@Composable
private fun CreateTeamDialog(
    pal: Pal,
    onCreate: (String, String, String) -> String?,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var customKey by remember { mutableStateOf(generateTeamKey()) }
    var error by remember { mutableStateOf<String?>(null) }
    val fieldShape = RoundedCornerShape(6.dp)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = { Text(s.createTeamTitle.removePrefix("+ "), color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text(s.teamNameLabel) },
                    singleLine = true,
                    shape = fieldShape,
                    modifier = Modifier.fillMaxWidth().testTag("create_team_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(s.teamDescLabel) },
                    singleLine = true,
                    shape = fieldShape,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = customKey,
                    onValueChange = { customKey = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(12); error = null },
                    label = { Text(s.teamInviteKeyInputLabel) },
                    singleLine = true,
                    shape = fieldShape,
                    trailingIcon = {
                        IconButton(onClick = { customKey = generateTeamKey(); error = null }) {
                            Icon(Icons.Default.Refresh, contentDescription = s.newKeyBtn, tint = pal.primary)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("create_team_key_input")
                )
                Text(
                    s.teamShareKeyNote,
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
                Text(s.create, color = pal.primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel, color = pal.sub) }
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
    val s = LocalAppStrings.current
    var query by remember { mutableStateOf("") }
    val results = remember(query) { store.searchTeams(query) }
    val controlShape = RoundedCornerShape(6.dp)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = { Text(s.searchTeamsTitle, color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(s.searchTeamsQueryLabel) },
                    singleLine = true,
                    shape = controlShape,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = pal.primary) },
                    modifier = Modifier.fillMaxWidth().testTag("search_team_input")
                )
                if (results.isEmpty()) {
                    Text(s.noMatchingTeams, color = pal.sub, fontSize = 12.5.sp)
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(results, key = { it.id }) { team ->
                            val isMember = team.members.any { it.equals(username, ignoreCase = true) }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(controlShape)
                                    .background(pal.bg)
                                    .border(1.dp, pal.border, controlShape)
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(team.name, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        s.leaderAndMembers(team.leaderUsername, team.members.size),
                                        color = pal.sub,
                                        fontSize = 11.sp
                                    )
                                }
                                Button(
                                    onClick = { if (isMember) onOpenTeam(team) else onJoinWithKey(team) },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (isMember) OnlineGreen else pal.primary),
                                    shape = controlShape,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text(if (isMember) s.open else s.enterKeyBtn, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(s.close, color = pal.primary) }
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
    val s = LocalAppStrings.current
    var keyInput by remember { mutableStateOf(currentKey) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = { Text(s.teamInviteKeyTitle, color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(s.teamInviteKeySub, color = pal.sub, fontSize = 12.sp)
                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(12); error = null },
                    label = { Text(s.inviteKeyOnlyLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    trailingIcon = {
                        IconButton(onClick = { keyInput = generateTeamKey(); error = null }) {
                            Icon(Icons.Default.Refresh, contentDescription = s.newKeyBtn, tint = pal.primary)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) Text(error!!, color = Danger, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = { error = onSave(keyInput) }) {
                Text(s.updateKeyBtn, color = pal.primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel, color = pal.sub) }
        }
    )
}

private val roleColorSwatches = listOf(
    0xFF64748BL,
    0xFF7C3AEDL,
    0xFF2563EBL,
    0xFF0D9488L,
    0xFF16A34AL,
    0xFFD97706L,
    0xFFDC2626L,
    0xFFEA580CL,
    0xFF0284C7L,
    0xFF4F46E5L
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
    val s = LocalAppStrings.current
    var editingRoleName by remember { mutableStateOf(team.customRoles.firstOrNull()?.name ?: "Standard") }
    var newRoleName by remember { mutableStateOf("") }
    var newRoleColor by remember { mutableStateOf(roleColorSwatches[2]) }
    var error by remember { mutableStateOf<String?>(null) }

    val selectedRoleDef = team.customRoles.firstOrNull { it.name.equals(editingRoleName, ignoreCase = true) }
    val controlShape = RoundedCornerShape(6.dp)
    val badgeShape = RoundedCornerShape(4.dp)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = { Text(s.teamRolesColorsTitle, color = pal.ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(s.tapRoleToCustomize, color = pal.sub, fontSize = 12.sp)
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
                                .clip(badgeShape)
                                .background(Color(role.colorHex))
                                .border(2.dp, if (picked) pal.ink else Color.Transparent, badgeShape)
                                .clickable { editingRoleName = role.name }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(role.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            if (!isDefault) {
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = s.delete,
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
                        s.colorForRole(selectedRoleDef.name),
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
                                    .size(28.dp)
                                    .clip(badgeShape)
                                    .background(Color(hex))
                                    .border(2.dp, if (isSelected) pal.ink else Color.Transparent, badgeShape)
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

                HorizontalDivider(color = pal.border)
                Text(s.addCustomRoleTitle, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                OutlinedTextField(
                    value = newRoleName,
                    onValueChange = { newRoleName = it.take(20); error = null },
                    label = { Text(s.roleNameHint) },
                    singleLine = true,
                    shape = controlShape,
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
                                .clip(badgeShape)
                                .background(Color(hex))
                                .border(2.dp, if (isSelected) pal.ink else Color.Transparent, badgeShape)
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
                    shape = controlShape,
                    modifier = Modifier.fillMaxWidth().testTag("add_custom_role_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.addCustomRoleBtn, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(s.done, color = pal.primary) }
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
    val s = LocalAppStrings.current
    val currentRole = team.roleNameFor(memberUsername)
    val badgeShape = RoundedCornerShape(4.dp)
    val controlShape = RoundedCornerShape(6.dp)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = pal.card,
        shape = RoundedCornerShape(8.dp),
        title = {
            Column {
                Text(s.manageMemberTitle(memberUsername), color = pal.ink, fontWeight = FontWeight.Bold)
                Text(s.currentRoleLabel(currentRole), color = pal.sub, fontSize = 12.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(s.assignRoleLabel, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    team.customRoles.forEach { role ->
                        val picked = role.name.equals(currentRole, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .clip(badgeShape)
                                .background(Color(role.colorHex))
                                .border(2.dp, if (picked) pal.ink else Color.Transparent, badgeShape)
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

                HorizontalDivider(color = pal.border)
                Text(s.moderationLabel, color = Danger, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onKick,
                        border = BorderStroke(1.dp, pal.primary),
                        shape = controlShape,
                        modifier = Modifier.weight(1f).testTag("kick_member_button")
                    ) {
                        Icon(Icons.Default.PersonRemove, contentDescription = null, tint = pal.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.kickBtn, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Button(
                        onClick = onBan,
                        colors = ButtonDefaults.buttonColors(containerColor = Danger),
                        shape = controlShape,
                        modifier = Modifier.weight(1f).testTag("ban_member_button")
                    ) {
                        Icon(Icons.Default.Block, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.banBtn, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(s.close, color = pal.primary) }
        }
    )
}
