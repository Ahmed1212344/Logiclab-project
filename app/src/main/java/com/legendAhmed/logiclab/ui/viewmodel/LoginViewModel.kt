package com.legendAhmed.logiclab.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.legendAhmed.logiclab.core.model.OrgCreationSummary
import com.legendAhmed.logiclab.core.model.ProvisionedMemberInfo
import com.legendAhmed.logiclab.core.model.UserRole
import com.legendAhmed.logiclab.core.model.formatOrgKeyInput
import com.legendAhmed.logiclab.core.model.generateEnrollKey
import com.legendAhmed.logiclab.core.model.generateOrgKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Base64

data class LoginUiState(
    val authMethod: String = "google",
    val isRegister: Boolean = false,
    val identifier: String = "",
    val email: String = "",
    val password: String = "",
    val showPass: Boolean = false,
    val selectedRole: UserRole = UserRole.USER,
    val loginOrgKey: String = "",
    val enrollToOrg: Boolean = false,
    val enrollKey: String = "",
    val emailVerified: Boolean = false,
    val verifiedFirebaseUid: String? = null,
    val verifiedFirebaseEmail: String? = null,
    val orgName: String = "",
    val orgDepartment: String = "",
    val orgContact: String = "",
    val accountCountText: String = "2",
    val memberRoles: List<String> = listOf("Engineer", "Tester"),
    val generatedOrgKey: String = "",
    val generatedEnrollKey: String = "",
    val orgProvisionSummary: OrgCreationSummary? = null,
    val agreedToTerms: Boolean = false,
    val error: String? = null,
    val showSettings: Boolean = false,
    val showTerms: Boolean = false,
    val showCredits: Boolean = false
)

class LoginViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private const val K_AUTH_METHOD = "login_auth_method"
        private const val K_IS_REGISTER = "login_is_register"
        private const val K_IDENTIFIER = "login_identifier"
        private const val K_EMAIL = "login_email"
        private const val K_PASSWORD = "login_password"
        private const val K_SHOW_PASS = "login_show_pass"
        private const val K_ROLE = "login_role"
        private const val K_LOGIN_ORG_KEY = "login_org_key"
        private const val K_ENROLL_TO_ORG = "login_enroll_to_org"
        private const val K_ENROLL_KEY = "login_enroll_key"
        private const val K_EMAIL_VERIFIED = "login_email_verified"
        private const val K_VERIFIED_FB_UID = "login_verified_fb_uid"
        private const val K_VERIFIED_FB_EMAIL = "login_verified_fb_email"
        private const val K_ORG_NAME = "login_org_name"
        private const val K_ORG_DEPT = "login_org_dept"
        private const val K_ORG_CONTACT = "login_org_contact"
        private const val K_ACC_COUNT = "login_acc_count"
        private const val K_MEMBER_ROLES = "login_member_roles"
        private const val K_GEN_ORG_KEY = "login_gen_org_key"
        private const val K_GEN_ENROLL_KEY = "login_gen_enroll_key"
        private const val K_SUMMARY_JSON = "login_summary_json"
        private const val K_AGREED = "login_agreed"
        private const val K_ERROR = "login_error"
        private const val K_SHOW_SETTINGS = "login_show_settings"
        private const val K_SHOW_TERMS = "login_show_terms"
        private const val K_SHOW_CREDITS = "login_show_credits"
    }

    private val initialOrgKey: String = savedStateHandle.get<String>(K_GEN_ORG_KEY)
        ?: generateOrgKey().also { savedStateHandle[K_GEN_ORG_KEY] = it }

    private val initialEnrollKey: String = savedStateHandle.get<String>(K_GEN_ENROLL_KEY)
        ?: generateEnrollKey().also { savedStateHandle[K_GEN_ENROLL_KEY] = it }

    private val _uiState = MutableStateFlow(
        LoginUiState(
            authMethod = savedStateHandle.get<String>(K_AUTH_METHOD) ?: "google",
            isRegister = savedStateHandle.get<Boolean>(K_IS_REGISTER) ?: false,
            identifier = savedStateHandle.get<String>(K_IDENTIFIER) ?: "",
            email = savedStateHandle.get<String>(K_EMAIL) ?: "",
            password = savedStateHandle.get<String>(K_PASSWORD) ?: "",
            showPass = savedStateHandle.get<Boolean>(K_SHOW_PASS) ?: false,
            selectedRole = savedStateHandle.get<String>(K_ROLE)
                ?.let { runCatching { UserRole.valueOf(it) }.getOrNull() } ?: UserRole.USER,
            loginOrgKey = savedStateHandle.get<String>(K_LOGIN_ORG_KEY) ?: "",
            enrollToOrg = savedStateHandle.get<Boolean>(K_ENROLL_TO_ORG) ?: false,
            enrollKey = savedStateHandle.get<String>(K_ENROLL_KEY) ?: "",
            emailVerified = savedStateHandle.get<Boolean>(K_EMAIL_VERIFIED) ?: false,
            verifiedFirebaseUid = savedStateHandle.get<String>(K_VERIFIED_FB_UID),
            verifiedFirebaseEmail = savedStateHandle.get<String>(K_VERIFIED_FB_EMAIL),
            orgName = savedStateHandle.get<String>(K_ORG_NAME) ?: "",
            orgDepartment = savedStateHandle.get<String>(K_ORG_DEPT) ?: "",
            orgContact = savedStateHandle.get<String>(K_ORG_CONTACT) ?: "",
            accountCountText = savedStateHandle.get<String>(K_ACC_COUNT) ?: "2",
            memberRoles = savedStateHandle.get<ArrayList<String>>(K_MEMBER_ROLES)?.toList()
                ?: listOf("Engineer", "Tester"),
            generatedOrgKey = initialOrgKey,
            generatedEnrollKey = initialEnrollKey,
            orgProvisionSummary = parseSummary(savedStateHandle.get<String>(K_SUMMARY_JSON)),
            agreedToTerms = savedStateHandle.get<Boolean>(K_AGREED) ?: false,
            error = savedStateHandle.get<String>(K_ERROR),
            showSettings = savedStateHandle.get<Boolean>(K_SHOW_SETTINGS) ?: false,
            showTerms = savedStateHandle.get<Boolean>(K_SHOW_TERMS) ?: false,
            showCredits = savedStateHandle.get<Boolean>(K_SHOW_CREDITS) ?: false
        )
    )
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun setSelectedRole(role: UserRole) {
        savedStateHandle[K_ROLE] = role.name
        savedStateHandle[K_ERROR] = null
        _uiState.update { it.copy(selectedRole = role, error = null) }
    }

    fun toggleRegisterMode() {
        val next = !_uiState.value.isRegister
        savedStateHandle[K_IS_REGISTER] = next
        savedStateHandle[K_ERROR] = null
        _uiState.update { it.copy(isRegister = next, error = null) }
    }

    fun setIdentifier(v: String) {
        savedStateHandle[K_IDENTIFIER] = v
        savedStateHandle[K_ERROR] = null
        _uiState.update { it.copy(identifier = v, error = null) }
    }

    fun setAuthMethod(method: String) {
        val clean = if (method == "account") "account" else "google"
        savedStateHandle[K_AUTH_METHOD] = clean
        savedStateHandle[K_ERROR] = null
        _uiState.update { it.copy(authMethod = clean, error = null) }
    }

    fun setEmail(v: String) {
        val matchesVerified = _uiState.value.verifiedFirebaseEmail?.equals(v.trim(), ignoreCase = true) == true
        savedStateHandle[K_EMAIL] = v
        savedStateHandle[K_EMAIL_VERIFIED] = matchesVerified
        if (!matchesVerified) {
            savedStateHandle[K_VERIFIED_FB_UID] = null
            savedStateHandle[K_VERIFIED_FB_EMAIL] = null
        }
        savedStateHandle[K_ERROR] = null
        _uiState.update {
            it.copy(
                email = v,
                emailVerified = matchesVerified,
                verifiedFirebaseUid = if (matchesVerified) it.verifiedFirebaseUid else null,
                verifiedFirebaseEmail = if (matchesVerified) it.verifiedFirebaseEmail else null,
                error = null
            )
        }
    }

    fun setFirebaseVerified(uid: String, email: String) {
        val cleanEmail = email.trim().lowercase()
        savedStateHandle[K_EMAIL] = cleanEmail
        savedStateHandle[K_EMAIL_VERIFIED] = true
        savedStateHandle[K_VERIFIED_FB_UID] = uid
        savedStateHandle[K_VERIFIED_FB_EMAIL] = cleanEmail
        savedStateHandle[K_ERROR] = null
        _uiState.update {
            it.copy(
                email = cleanEmail,
                emailVerified = true,
                verifiedFirebaseUid = uid,
                verifiedFirebaseEmail = cleanEmail,
                error = null
            )
        }
    }

    fun clearFirebaseVerification() {
        savedStateHandle[K_EMAIL_VERIFIED] = false
        savedStateHandle[K_VERIFIED_FB_UID] = null
        savedStateHandle[K_VERIFIED_FB_EMAIL] = null
        savedStateHandle[K_ERROR] = null
        _uiState.update {
            it.copy(
                emailVerified = false,
                verifiedFirebaseUid = null,
                verifiedFirebaseEmail = null,
                error = null
            )
        }
    }

    fun setPassword(v: String) {
        savedStateHandle[K_PASSWORD] = v
        savedStateHandle[K_ERROR] = null
        _uiState.update { it.copy(password = v, error = null) }
    }

    fun toggleShowPass() {
        val next = !_uiState.value.showPass
        savedStateHandle[K_SHOW_PASS] = next
        _uiState.update { it.copy(showPass = next) }
    }

    fun setLoginOrgKey(raw: String) {
        val formatted = formatOrgKeyInput(raw, 3)
        savedStateHandle[K_LOGIN_ORG_KEY] = formatted
        savedStateHandle[K_ERROR] = null
        _uiState.update { it.copy(loginOrgKey = formatted, error = null) }
    }

    fun setEnrollToOrg(enabled: Boolean) {
        savedStateHandle[K_ENROLL_TO_ORG] = enabled
        savedStateHandle[K_ERROR] = null
        _uiState.update { it.copy(enrollToOrg = enabled, error = null) }
    }

    fun setEnrollKey(raw: String) {
        val formatted = formatOrgKeyInput(raw, 2)
        savedStateHandle[K_ENROLL_KEY] = formatted
        savedStateHandle[K_ERROR] = null
        _uiState.update { it.copy(enrollKey = formatted, error = null) }
    }

    fun setOrgName(v: String) {
        savedStateHandle[K_ORG_NAME] = v
        savedStateHandle[K_ERROR] = null
        _uiState.update { it.copy(orgName = v, error = null) }
    }

    fun setOrgDepartment(v: String) {
        savedStateHandle[K_ORG_DEPT] = v
        savedStateHandle[K_ERROR] = null
        _uiState.update { it.copy(orgDepartment = v, error = null) }
    }

    fun setOrgContact(v: String) {
        savedStateHandle[K_ORG_CONTACT] = v
        savedStateHandle[K_ERROR] = null
        _uiState.update { it.copy(orgContact = v, error = null) }
    }

    fun setAccountCountInput(raw: String) {
        val clean = raw.filter { it.isDigit() }.take(2)
        savedStateHandle[K_ACC_COUNT] = clean
        savedStateHandle[K_ERROR] = null
        val count = clean.toIntOrNull()?.coerceIn(1, 20)
        val updatedRoles = if (count != null) resizeRoles(_uiState.value.memberRoles, count) else _uiState.value.memberRoles
        savedStateHandle[K_MEMBER_ROLES] = ArrayList(updatedRoles)
        _uiState.update { it.copy(accountCountText = clean, memberRoles = updatedRoles, error = null) }
    }

    fun syncMemberRolesCount(count: Int): List<String> {
        val updated = resizeRoles(_uiState.value.memberRoles, count.coerceIn(1, 20))
        savedStateHandle[K_MEMBER_ROLES] = ArrayList(updated)
        _uiState.update { it.copy(memberRoles = updated) }
        return updated
    }

    fun updateMemberRole(index: Int, roleTitle: String) {
        val current = _uiState.value.memberRoles.toMutableList()
        if (index in current.indices) {
            current[index] = roleTitle
            savedStateHandle[K_MEMBER_ROLES] = ArrayList(current)
            _uiState.update { it.copy(memberRoles = current) }
        }
    }

    fun regenerateOrgKey() {
        val next = generateOrgKey()
        savedStateHandle[K_GEN_ORG_KEY] = next
        _uiState.update { it.copy(generatedOrgKey = next) }
    }

    fun regenerateEnrollKey() {
        val next = generateEnrollKey()
        savedStateHandle[K_GEN_ENROLL_KEY] = next
        _uiState.update { it.copy(generatedEnrollKey = next) }
    }

    fun setOrgProvisionSummary(summary: OrgCreationSummary?) {
        savedStateHandle[K_SUMMARY_JSON] = summary?.let(::serializeSummary)
        _uiState.update { it.copy(orgProvisionSummary = summary) }
    }

    fun setAgreedToTerms(agreed: Boolean) {
        savedStateHandle[K_AGREED] = agreed
        savedStateHandle[K_ERROR] = null
        _uiState.update { it.copy(agreedToTerms = agreed, error = null) }
    }

    fun setError(msg: String?) {
        savedStateHandle[K_ERROR] = msg
        _uiState.update { it.copy(error = msg) }
    }

    fun setShowSettings(show: Boolean) {
        savedStateHandle[K_SHOW_SETTINGS] = show
        _uiState.update { it.copy(showSettings = show) }
    }

    fun setShowTerms(show: Boolean) {
        savedStateHandle[K_SHOW_TERMS] = show
        _uiState.update { it.copy(showTerms = show) }
    }

    fun setShowCredits(show: Boolean) {
        savedStateHandle[K_SHOW_CREDITS] = show
        _uiState.update { it.copy(showCredits = show) }
    }

    private fun resizeRoles(current: List<String>, targetCount: Int): List<String> {
        val list = current.toMutableList()
        while (list.size < targetCount) list.add("Role ${list.size + 1}")
        while (list.size > targetCount) list.removeAt(list.lastIndex)
        return list
    }

    private fun enc(v: String): String =
        Base64.getEncoder().encodeToString(v.toByteArray(Charsets.UTF_8))

    private fun dec(v: String): String =
        String(Base64.getDecoder().decode(v), Charsets.UTF_8)

    private fun serializeSummary(s: OrgCreationSummary): String = buildString {
        append("K|").append(enc(s.orgKey)).append('|').append(enc(s.enrollKey)).append('\n')
        s.members.forEach { m ->
            append("M|")
                .append(enc(m.username)).append('|')
                .append(enc(m.customRoleTitle)).append('|')
                .append(enc(m.tempPassword)).append('\n')
        }
    }

    private fun parseSummary(raw: String?): OrgCreationSummary? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            var orgKey = ""
            var enrollKey = ""
            val members = ArrayList<ProvisionedMemberInfo>()
            raw.lineSequence().forEach { line ->
                if (line.isBlank()) return@forEach
                val p = line.split('|')
                when (p[0]) {
                    "K" -> if (p.size >= 3) {
                        orgKey = dec(p[1])
                        enrollKey = dec(p[2])
                    }
                    "M" -> if (p.size >= 4) {
                        members.add(
                            ProvisionedMemberInfo(
                                username = dec(p[1]),
                                customRoleTitle = dec(p[2]),
                                tempPassword = dec(p[3])
                            )
                        )
                    }
                }
            }
            if (orgKey.isBlank() && enrollKey.isBlank()) null
            else OrgCreationSummary(orgKey = orgKey, enrollKey = enrollKey, members = members)
        }.getOrNull()
    }
}
