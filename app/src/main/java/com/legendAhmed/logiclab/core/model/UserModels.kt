package com.legendAhmed.logiclab.core.model

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class UserRole { USER, ORGANIZATION }

enum class StorageMode { APP, EXTERNAL }

@Immutable
data class UserPermissions(
    val canCreateProject: Boolean = true,
    val canDeleteProject: Boolean = true,
    val canEditCircuit: Boolean = true,
    val canSaveProject: Boolean = true,
    val canUseFullMode: Boolean = true,
    val canShareExport: Boolean = true,
    val canImport: Boolean = true
)

@Immutable
data class OrganizationProfile(
    val id: String,
    val name: String,
    val department: String,
    val contact: String,
    val licenseKey: String,
    val ownerUsername: String
)

enum class NotificationType { UPDATE, ANNOUNCEMENT, INVITE, TEAM, SYSTEM }

@Immutable
data class AppNotification(
    val id: String,
    val recipientUsername: String,
    val title: String,
    val body: String,
    val type: NotificationType,
    val timestamp: Long,
    val read: Boolean = false
)

@Immutable
data class TeamRoleDef(
    val name: String,
    val colorHex: Long
)

fun defaultTeamRoles(): List<TeamRoleDef> = listOf(
    TeamRoleDef("Standard", 0xFF64748BL),
    TeamRoleDef("Admin", 0xFF7C3AEDL)
)

@Immutable
data class Team(
    val id: String,
    val name: String,
    val description: String,
    val leaderUsername: String,
    val inviteKey: String,
    val members: List<String>,
    val customRoles: List<TeamRoleDef> = defaultTeamRoles(),
    val memberRoles: Map<String, String> = emptyMap(),
    val bannedUsers: List<String> = emptyList()
) {
    fun roleNameFor(username: String): String {
        if (username.equals(leaderUsername, ignoreCase = true)) return "Leader"
        return memberRoles.entries.firstOrNull { it.key.equals(username, ignoreCase = true) }?.value
            ?: "Standard"
    }

    fun roleColorFor(roleName: String): Long {
        if (roleName.equals("Leader", ignoreCase = true)) return 0xFFF59E0BL
        return customRoles.firstOrNull { it.name.equals(roleName, ignoreCase = true) }?.colorHex
            ?: if (roleName.equals("Admin", ignoreCase = true)) 0xFF7C3AEDL else 0xFF64748BL
    }
}

enum class ChatMediaType { TEXT, IMAGE, VOICE }

@Immutable
data class TeamMessage(
    val id: String,
    val senderUsername: String,
    val text: String,
    val timestamp: Long,
    val mediaType: ChatMediaType = ChatMediaType.TEXT,
    val mediaPath: String? = null,
    val durationSec: Int = 0
)

@Immutable
data class TeamPublicProject(
    val ownerUsername: String,
    val projectName: String,
    val data: String
)

@Immutable
data class OrgActivityLog(
    val id: String,
    val orgId: String,
    val actorUsername: String,
    val title: String,
    val detail: String,
    val type: NotificationType,
    val timestamp: Long
)

@Immutable
data class UserAccount(
    val username: String,
    val email: String = "",
    val password: String,
    val role: UserRole = UserRole.USER,
    val plan: String = "Basic",
    val age: Int = 18,
    val organizationId: String? = null,
    val customRoleTitle: String = "",
    val avatarIcon: String = "",
    val avatarPhotoPath: String? = null,
    val permissions: UserPermissions = UserPermissions()
)

sealed class LoginResult {
    data object Success : LoginResult()
    data class Error(val message: String) : LoginResult()
}

class AppState {
    var screen by mutableStateOf("home")
    var name by mutableStateOf("")
    var tab by mutableStateOf(0)
}

enum class LessonCategory {
    ALL,
    COMBINATIONAL,
    SEQUENTIAL,
    ELECTRONICS
}

class Lesson(
    val name: String,
    val idea: String,
    val table: String,
    val key: String,
    val mode: Mode = Mode.NORMAL,
    val category: LessonCategory = LessonCategory.COMBINATIONAL
)

fun formatShareKeyInput(input: String): String {
    val clean = input.uppercase().filter { it.isLetterOrDigit() }.take(8)
    return if (clean.length > 4) "${clean.substring(0, 4)}-${clean.substring(4)}" else clean
}

fun isValidEmail(email: String): Boolean {
    val t = email.trim()
    val at = t.indexOf('@')
    if (at <= 0 || at >= t.length - 3) return false
    val domain = t.substring(at + 1)
    val dot = domain.lastIndexOf('.')
    return dot > 0 && dot < domain.length - 1 && !t.contains(' ')
}

fun generateOtpCode(): String = (100000..999999).random().toString()

fun generateOrgKey(): String {
    val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    val raw = buildString { repeat(12) { append(alphabet.random()) } }
    return "${raw.substring(0, 4)}-${raw.substring(4, 8)}-${raw.substring(8, 12)}"
}

fun generateTeamKey(): String {
    val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    return buildString { repeat(4) { append(alphabet.random()) } }
}
