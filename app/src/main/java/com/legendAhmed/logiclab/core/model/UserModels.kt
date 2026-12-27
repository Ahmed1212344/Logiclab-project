package com.legendAhmed.logiclab.core.model

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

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
    val enrollKey: String = "",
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
    val permissions: UserPermissions = UserPermissions(),
    val isOrgProvisioned: Boolean = false,
    val firebaseUid: String? = null,
    val emailVerified: Boolean = false,
    val authProvider: String = "legacy_local",
    val nickname: String = ""
) {
    /** True for any pre-Firebase local account that must be migrated to a verified Firebase account. */
    fun isLegacyUnverified(): Boolean = firebaseUid.isNullOrBlank() || !emailVerified

    /** Custom nickname if set, otherwise Google account display name, otherwise username. */
    fun displayName(googleDisplayName: String? = null): String =
        nickname.trim()
            .ifBlank { googleDisplayName?.trim().orEmpty() }
            .ifBlank { username }
}

const val GUEST_MAX_PROJECTS = 2

@Immutable
data class ProvisionedMemberInfo(
    val username: String,
    val customRoleTitle: String,
    val tempPassword: String
)

@Immutable
data class OrgCreationSummary(
    val orgKey: String,
    val enrollKey: String,
    val members: List<ProvisionedMemberInfo>
)

sealed class LoginResult {
    data object Success : LoginResult()
    data class MigrationRequired(val account: UserAccount) : LoginResult()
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
    REGISTERS,
    COUNTERS,
    MEMORY,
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

private val secureRng = SecureRandom()
private const val KEY_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
private const val PASS_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789!@#"
private const val HASH_PREFIX = "pbkdf2_v1"
private const val PBKDF2_ITERATIONS = 12_000
private const val PBKDF2_KEY_BITS = 256

fun formatShareKeyInput(input: String): String {
    val clean = input.uppercase().filter { it.isLetterOrDigit() }.take(8)
    return if (clean.length > 4) "${clean.substring(0, 4)}-${clean.substring(4)}" else clean
}

fun formatOrgKeyInput(input: String, groups: Int = 3): String {
    val maxChars = (groups.coerceIn(1, 4)) * 4
    val clean = input.uppercase().filter { it.isLetterOrDigit() }.take(maxChars)
    return clean.chunked(4).joinToString("-")
}

fun normalizeKeyCode(input: String): String =
    input.trim().uppercase().filter { it.isLetterOrDigit() }

fun isValidEmail(email: String): Boolean {
    val t = email.trim()
    val at = t.indexOf('@')
    if (at <= 0 || at >= t.length - 3) return false
    val domain = t.substring(at + 1)
    val dot = domain.lastIndexOf('.')
    return dot > 0 && dot < domain.length - 1 && !t.contains(' ')
}

fun generateOtpCode(): String = (100000 + secureRng.nextInt(900000)).toString()

fun generateOrgKey(): String {
    val raw = buildString(12) { repeat(12) { append(KEY_ALPHABET[secureRng.nextInt(KEY_ALPHABET.length)]) } }
    return "${raw.substring(0, 4)}-${raw.substring(4, 8)}-${raw.substring(8, 12)}"
}

fun generateEnrollKey(): String {
    val raw = buildString(8) { repeat(8) { append(KEY_ALPHABET[secureRng.nextInt(KEY_ALPHABET.length)]) } }
    return "${raw.substring(0, 4)}-${raw.substring(4, 8)}"
}

fun generateTeamKey(): String =
    buildString(4) { repeat(4) { append(KEY_ALPHABET[secureRng.nextInt(KEY_ALPHABET.length)]) } }

fun generateTempPassword(length: Int = 10): String =
    buildString(length) { repeat(length) { append(PASS_ALPHABET[secureRng.nextInt(PASS_ALPHABET.length)]) } }

fun isHashedPassword(stored: String): Boolean = stored.startsWith("$HASH_PREFIX$")

fun hashPassword(rawPassword: String): String {
    if (isHashedPassword(rawPassword)) return rawPassword
    val salt = ByteArray(16).also { secureRng.nextBytes(it) }
    val digest = pbkdf2(rawPassword.toCharArray(), salt)
    val encoder = Base64.getEncoder().withoutPadding()
    val enc = encoder.encodeToString(salt)
    val hashEnc = encoder.encodeToString(digest)
    return "$HASH_PREFIX$$enc$$hashEnc"
}

fun verifyPassword(rawPassword: String, stored: String): Boolean {
    if (stored.startsWith("$HASH_PREFIX$")) {
        val parts = stored.split("$")
        if (parts.size != 3) return false
        val salt = runCatching { Base64.getDecoder().decode(parts[1]) }.getOrNull() ?: return false
        val expected = runCatching { Base64.getDecoder().decode(parts[2]) }.getOrNull() ?: return false
        val actual = pbkdf2(rawPassword.toCharArray(), salt)
        return MessageDigest.isEqual(actual, expected)
    }
    // Legacy plaintext upgrade path for pre-hash accounts
    return MessageDigest.isEqual(
        rawPassword.toByteArray(Charsets.UTF_8),
        stored.toByteArray(Charsets.UTF_8)
    )
}

private fun pbkdf2(chars: CharArray, salt: ByteArray): ByteArray {
    val spec = PBEKeySpec(chars, salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS)
    return try {
        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    } finally {
        spec.clearPassword()
    }
}
