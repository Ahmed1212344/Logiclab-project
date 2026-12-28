package com.legendAhmed.logiclab.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.legendAhmed.logiclab.R
import com.legendAhmed.logiclab.core.model.AppNotification
import com.legendAhmed.logiclab.core.model.ChatMediaType
import com.legendAhmed.logiclab.core.model.LoginResult
import com.legendAhmed.logiclab.core.model.NotificationType
import com.legendAhmed.logiclab.core.model.OrgActivityLog
import com.legendAhmed.logiclab.core.model.OrganizationProfile
import com.legendAhmed.logiclab.core.model.ProvisionedMemberInfo
import com.legendAhmed.logiclab.core.model.StorageMode
import com.legendAhmed.logiclab.core.model.Team
import com.legendAhmed.logiclab.core.model.TeamMessage
import com.legendAhmed.logiclab.core.model.TeamPublicProject
import com.legendAhmed.logiclab.core.model.TeamRoleDef
import com.legendAhmed.logiclab.core.model.UserAccount
import com.legendAhmed.logiclab.core.model.UserPermissions
import com.legendAhmed.logiclab.core.model.UserRole
import com.legendAhmed.logiclab.core.model.defaultTeamRoles
import com.legendAhmed.logiclab.core.model.generateEnrollKey
import com.legendAhmed.logiclab.core.model.generateTeamKey
import com.legendAhmed.logiclab.core.model.generateTempPassword
import com.legendAhmed.logiclab.core.model.hashPassword
import com.legendAhmed.logiclab.core.model.isHashedPassword
import com.legendAhmed.logiclab.core.model.isValidEmail
import com.legendAhmed.logiclab.core.model.normalizeKeyCode
import com.legendAhmed.logiclab.core.model.verifyPassword
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private val Context.logicLabDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "logic_lab_v3_ds",
    produceMigrations = { context ->
        listOf(SharedPreferencesMigration(context, "logic_lab_v3"))
    }
)

class Store(private val ctx: Context) {
    private val dataStore = ctx.applicationContext.logicLabDataStore
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val snapshot = ConcurrentHashMap<String, Any>()
    private val writeChannel = Channel<MutablePreferences.() -> Unit>(Channel.UNLIMITED)
    private val readyDeferred = CompletableDeferred<Unit>()

    val isReady: Boolean get() = readyDeferred.isCompleted

    @Volatile
    var onLocalMutation: ((SyncMutation) -> Unit)? = null

    private val _syncVersion = MutableStateFlow(0)
    val syncVersion: StateFlow<Int> = _syncVersion.asStateFlow()

    private fun bumpSyncVersion() {
        _syncVersion.value = _syncVersion.value + 1
    }

    private fun emitMutation(mutation: SyncMutation) {
        onLocalMutation?.invoke(mutation)
    }

    private fun dsLong(key: String, default: Long = 0L): Long =
        (snapshot[key] as? Number)?.toLong() ?: default

    private fun putLong(key: String, value: Long) {
        snapshot[key] = value
        val prefKey = longPreferencesKey(key)
        writeChannel.trySend { this[prefKey] = value }
    }

    suspend fun awaitReady() {
        readyDeferred.await()
    }

    init {
        ioScope.launch {
            try {
                val initial = dataStore.data.first()
                initial.asMap().forEach { (key, value) ->
                    snapshot.putIfAbsent(key.name, value)
                }
            } finally {
                readyDeferred.complete(Unit)
            }
            for (firstOp in writeChannel) {
                val batch = ArrayList<MutablePreferences.() -> Unit>(4)
                batch.add(firstOp)
                while (true) {
                    val next = writeChannel.tryReceive().getOrNull() ?: break
                    batch.add(next)
                }
                runCatching {
                    dataStore.edit { prefs ->
                        batch.forEach { op -> op(prefs) }
                    }
                }
            }
        }
    }

    private fun dsString(key: String, default: String? = null): String? =
        snapshot[key] as? String ?: default

    private fun dsInt(key: String, default: Int = 0): Int =
        (snapshot[key] as? Number)?.toInt() ?: default

    private fun dsBoolean(key: String, default: Boolean = false): Boolean =
        snapshot[key] as? Boolean ?: default

    private fun putString(key: String, value: String) {
        snapshot[key] = value
        val prefKey = stringPreferencesKey(key)
        writeChannel.trySend { this[prefKey] = value }
    }

    private fun removeString(key: String) {
        snapshot.remove(key)
        val prefKey = stringPreferencesKey(key)
        writeChannel.trySend { remove(prefKey) }
    }

    private fun putInt(key: String, value: Int) {
        snapshot[key] = value
        val prefKey = intPreferencesKey(key)
        writeChannel.trySend { this[prefKey] = value }
    }

    private fun putBoolean(key: String, value: Boolean) {
        snapshot[key] = value
        val prefKey = booleanPreferencesKey(key)
        writeChannel.trySend { this[prefKey] = value }
    }

    private fun enqueueEdit(block: MutablePreferences.() -> Unit) {
        writeChannel.trySend(block)
    }

    private var cachedOrgs: List<OrganizationProfile>? = null
    private var cachedUsers: List<UserAccount>? = null
    private var cachedNotifications: List<AppNotification>? = null
    private var cachedTeams: List<Team>? = null
    private val orgActivityCache = HashMap<String, List<OrgActivityLog>>()

    // --- 1. Multi-User Accounts, Organizations & Owner Permissions ---
    private fun parsePermissions(obj: JSONObject?): UserPermissions {
        if (obj == null) return UserPermissions()
        return UserPermissions(
            canCreateProject = obj.optBoolean("create", true),
            canDeleteProject = obj.optBoolean("delete", true),
            canEditCircuit = obj.optBoolean("edit", true),
            canSaveProject = obj.optBoolean("save", true),
            canUseFullMode = obj.optBoolean("full", true),
            canShareExport = obj.optBoolean("export", true),
            canImport = obj.optBoolean("import", true)
        )
    }

    private fun serializePermissions(p: UserPermissions): JSONObject = JSONObject().apply {
        put("create", p.canCreateProject)
        put("delete", p.canDeleteProject)
        put("edit", p.canEditCircuit)
        put("save", p.canSaveProject)
        put("full", p.canUseFullMode)
        put("export", p.canShareExport)
        put("import", p.canImport)
    }

    fun getOrganizations(): List<OrganizationProfile> {
        cachedOrgs?.let { return it }
        val raw = dsString("orgs_json", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            val license = obj.optString("key", "")
            val fallbackEnroll = normalizeKeyCode(license).take(8).let {
                if (it.length == 8) "${it.substring(0, 4)}-${it.substring(4, 8)}" else license
            }
            OrganizationProfile(
                id = obj.getString("id"),
                name = obj.getString("name"),
                department = obj.optString("dept", ""),
                contact = obj.optString("contact", ""),
                licenseKey = license,
                enrollKey = obj.optString("enrollKey", "").ifBlank { fallbackEnroll },
                ownerUsername = obj.optString("owner", "")
            )
        }.also { cachedOrgs = it }
    }

    private fun saveOrganizations(orgs: List<OrganizationProfile>) {
        val snapshot = orgs.toList()
        cachedOrgs = snapshot
        val arr = JSONArray()
        snapshot.forEach { org ->
            arr.put(JSONObject().apply {
                put("id", org.id)
                put("name", org.name)
                put("dept", org.department)
                put("contact", org.contact)
                put("key", org.licenseKey)
                put("enrollKey", org.enrollKey)
                put("owner", org.ownerUsername)
            })
        }
        putString("orgs_json", arr.toString())
    }

    fun organizationById(orgId: String?): OrganizationProfile? {
        if (orgId.isNullOrBlank()) return null
        return getOrganizations().firstOrNull { it.id == orgId }
    }

    fun organizationByEnrollKey(rawKey: String): OrganizationProfile? {
        val norm = normalizeKeyCode(rawKey)
        if (norm.isBlank()) return null
        return getOrganizations().firstOrNull { normalizeKeyCode(it.enrollKey) == norm }
    }

    fun regenerateOrganizationEnrollKey(orgId: String): String? {
        val current = getOrganizations()
        if (current.none { it.id == orgId }) return null
        val existingNorms = current.map { normalizeKeyCode(it.enrollKey) }.toSet()
        var nextKey: String
        do {
            nextKey = generateEnrollKey()
        } while (normalizeKeyCode(nextKey) in existingNorms)
        saveOrganizations(current.map { if (it.id == orgId) it.copy(enrollKey = nextKey) else it })
        return nextKey
    }

    fun organizationMembers(orgId: String): List<UserAccount> =
        getUsers().filter { it.organizationId == orgId && it.role == UserRole.USER }

    fun getUsers(): List<UserAccount> {
        cachedUsers?.let { return it }
        val raw = dsString("users_json", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            val roleStr = obj.optString("role", "USER")
            val role = when (roleStr) {
                "ORGANIZATION", "ADMIN" -> UserRole.ORGANIZATION
                else -> UserRole.USER
            }
            val uname = obj.getString("u")
            val plan = obj.optString("plan", "Basic")
            val orgId = obj.optString("orgId", "").ifBlank { null }
            val inferredProvisioned = role == UserRole.USER && orgId != null &&
                (plan.equals("Organization", ignoreCase = true) || uname.startsWith("Emp#", ignoreCase = true))
            val isProvisioned = if (obj.has("orgProv")) obj.optBoolean("orgProv", false) else inferredProvisioned
            UserAccount(
                username = uname,
                email = obj.optString("email", ""),
                password = obj.getString("p"),
                role = role,
                plan = plan,
                age = obj.optInt("age", 18),
                organizationId = orgId,
                customRoleTitle = obj.optString("roleTitle", ""),
                avatarIcon = obj.optString("avatarIcon", ""),
                avatarPhotoPath = obj.optString("avatarPhoto", "").ifBlank { null },
                permissions = parsePermissions(obj.optJSONObject("perms")),
                isOrgProvisioned = isProvisioned,
                firebaseUid = obj.optString("fbUid", "").ifBlank { null },
                emailVerified = obj.optBoolean("fbVerified", false),
                authProvider = obj.optString("authProv", "legacy_local").ifBlank { "legacy_local" },
                nickname = obj.optString("nickname", "")
            )
        }.also { cachedUsers = it }
    }

    private fun saveUsers(users: List<UserAccount>) {
        val snapshot = users.toList()
        cachedUsers = snapshot
        val arr = JSONArray()
        snapshot.forEach { user ->
            arr.put(JSONObject().apply {
                put("u", user.username)
                put("email", user.email)
                put("p", user.password)
                put("role", user.role.name)
                put("plan", user.plan)
                put("age", user.age)
                put("orgId", user.organizationId ?: "")
                put("roleTitle", user.customRoleTitle)
                put("avatarIcon", user.avatarIcon)
                put("avatarPhoto", user.avatarPhotoPath ?: "")
                put("perms", serializePermissions(user.permissions))
                put("orgProv", user.isOrgProvisioned)
                put("fbUid", user.firebaseUid ?: "")
                put("fbVerified", user.emailVerified)
                put("authProv", user.authProvider)
                put("nickname", user.nickname)
            })
        }
        putString("users_json", arr.toString())
    }

    fun nextDefaultEmpUsername(existingUsers: List<UserAccount> = getUsers()): String {
        var idx = 1
        while (existingUsers.any { it.username.equals("Emp#$idx", ignoreCase = true) }) {
            idx++
        }
        return "Emp#$idx"
    }

    fun registerUser(
        username: String,
        email: String,
        password: String,
        plan: String = "Basic",
        age: Int = 18,
        enrollToOrg: Boolean = false,
        enrollKey: String = "",
        ar: Boolean = false,
        firebaseUid: String? = null,
        emailVerified: Boolean = false,
        authProvider: String = "firebase_linked"
    ): Pair<Boolean, String?> {
        val clean = username.trim()
        val cleanEmail = email.trim()
        if (clean.isBlank() || password.isBlank()) {
            return false to if (ar) "اسم المستخدم وكلمة المرور مطلوبان." else "Username and password are required."
        }
        if (!isValidEmail(cleanEmail)) {
            return false to if (ar) "يرجى إدخال بريد إلكتروني صحيح." else "Please enter a valid email address."
        }
        if (firebaseUid.isNullOrBlank() || !emailVerified) {
            return false to if (ar) "يجب التحقق من البريد الإلكتروني عبر Firebase أولاً." else "Please verify your email with Firebase first."
        }
        val matchedOrg = if (enrollToOrg) {
            organizationByEnrollKey(enrollKey)
                ?: return false to if (ar) "مفتاح الانضمام للمؤسسة غير صحيح أو مفقود." else "Invalid or missing Organization Enrollment Key."
        } else null

        val current = getUsers().toMutableList()
        if (current.any { it.username.equals(clean, ignoreCase = true) }) {
            return false to if (ar) "اسم المستخدم موجود بالفعل." else "Username already exists."
        }
        if (current.any { it.email.isNotBlank() && it.email.equals(cleanEmail, ignoreCase = true) }) {
            return false to if (ar) "يوجد حساب مسجل بهذا البريد الإلكتروني بالفعل." else "An account with this email already exists."
        }
        if (current.any { it.firebaseUid == firebaseUid }) {
            return false to if (ar) "حساب Google هذا مرتبط بحساب آخر بالفعل." else "This Google account is already linked to another LogicLab account."
        }
        current.add(
            UserAccount(
                username = clean,
                email = cleanEmail,
                password = hashPassword(password),
                role = UserRole.USER,
                plan = if (matchedOrg != null) "Enrolled" else plan,
                age = age,
                organizationId = matchedOrg?.id,
                customRoleTitle = if (matchedOrg != null) "Enrolled" else "Standard",
                permissions = UserPermissions(),
                isOrgProvisioned = false,
                firebaseUid = firebaseUid,
                emailVerified = true,
                authProvider = authProvider
            )
        )
        saveUsers(current)
        if (matchedOrg != null) {
            recordOrgUserActivity(
                actorUsername = clean,
                title = "User Enrolled",
                detail = "$clean enrolled in ${matchedOrg.name} via enrollment key.",
                type = NotificationType.SYSTEM
            )
            pushNotification(
                recipientUsername = matchedOrg.ownerUsername,
                title = if (ar) "عضو جديد منضم" else "New Enrolled Member",
                body = if (ar) "انضم '$clean' إلى '${matchedOrg.name}' عبر مفتاح الانضمام." else "'$clean' enrolled into '${matchedOrg.name}' using the enrollment key.",
                type = NotificationType.SYSTEM
            )
        }
        return true to null
    }

    fun registerOrganization(
        ownerUsername: String,
        ownerEmail: String,
        ownerPassword: String,
        orgName: String,
        orgDepartment: String,
        orgContact: String,
        memberRoles: List<String>,
        orgKey: String,
        enrollKey: String = generateEnrollKey(),
        ar: Boolean = false,
        firebaseUid: String? = null,
        emailVerified: Boolean = false,
        authProvider: String = "firebase_linked"
    ): Pair<List<ProvisionedMemberInfo>?, String?> {
        val cleanOwner = ownerUsername.trim()
        val cleanEmail = ownerEmail.trim()
        val cleanOrg = orgName.trim()
        val cleanDept = orgDepartment.trim()
        val cleanContact = orgContact.trim()
        val cleanOrgKey = orgKey.trim().uppercase()
        val cleanEnrollKey = enrollKey.trim().uppercase().ifBlank { generateEnrollKey() }

        if (cleanOwner.isBlank() || ownerPassword.isBlank()) {
            return null to if (ar) "اسم مستخدم المالك وكلمة المرور مطلوبان." else "Owner username and password are required."
        }
        if (!isValidEmail(cleanEmail)) {
            return null to if (ar) "يرجى إدخال بريد إلكتروني صحيح." else "Please enter a valid email address."
        }
        if (firebaseUid.isNullOrBlank() || !emailVerified) {
            return null to if (ar) "يجب التحقق من بريد المالك عبر Firebase أولاً." else "Please verify the owner email with Firebase first."
        }
        if (cleanOrg.isBlank() || cleanDept.isBlank() || cleanContact.isBlank()) {
            return null to if (ar) "يرجى ملء جميع بيانات المؤسسة." else "Please fill in all organization details."
        }
        if (normalizeKeyCode(cleanOrgKey).length < 8) {
            return null to if (ar) "مفتاح المؤسسة غير صالح." else "Invalid organization login key."
        }
        val current = getUsers().toMutableList()
        if (current.any { it.username.equals(cleanOwner, ignoreCase = true) }) {
            return null to if (ar) "اسم مستخدم المالك موجود بالفعل." else "Owner username already exists."
        }
        if (current.any { it.email.isNotBlank() && it.email.equals(cleanEmail, ignoreCase = true) }) {
            return null to if (ar) "يوجد حساب مسجل بهذا البريد الإلكتروني بالفعل." else "An account with this email already exists."
        }
        if (current.any { it.firebaseUid == firebaseUid }) {
            return null to if (ar) "حساب Google هذا مرتبط بحساب آخر بالفعل." else "This Google account is already linked to another LogicLab account."
        }

        val orgId = "org_${System.currentTimeMillis()}"
        val orgs = getOrganizations().toMutableList()
        orgs.add(
            OrganizationProfile(
                id = orgId,
                name = cleanOrg,
                department = cleanDept,
                contact = cleanContact,
                licenseKey = cleanOrgKey,
                enrollKey = cleanEnrollKey,
                ownerUsername = cleanOwner
            )
        )
        saveOrganizations(orgs)

        val ownerAccount = UserAccount(
            username = cleanOwner,
            email = cleanEmail,
            password = hashPassword(ownerPassword),
            role = UserRole.ORGANIZATION,
            plan = "Organization",
            age = 25,
            organizationId = orgId,
            customRoleTitle = "Owner",
            permissions = UserPermissions(),
            isOrgProvisioned = false,
            firebaseUid = firebaseUid,
            emailVerified = true,
            authProvider = authProvider
        )
        current.add(ownerAccount)

        val slug = cleanOrg.lowercase().filter { it.isLetterOrDigit() }.ifBlank { "org" }.take(10)
        val createdMembers = ArrayList<ProvisionedMemberInfo>()
        memberRoles.forEach { roleInput ->
            val empName = nextDefaultEmpUsername(current)
            val empNum = empName.removePrefix("Emp#")
            val roleTitle = roleInput.trim().ifBlank { "Member" }
            val tempPass = generateTempPassword()
            val member = UserAccount(
                username = empName,
                email = "emp$empNum@$slug.org",
                password = hashPassword(tempPass),
                role = UserRole.USER,
                plan = "Organization",
                age = 22,
                organizationId = orgId,
                customRoleTitle = roleTitle,
                permissions = UserPermissions(),
                isOrgProvisioned = true
            )
            current.add(member)
            createdMembers.add(ProvisionedMemberInfo(empName, roleTitle, tempPass))
        }
        saveUsers(current)
        return createdMembers to null
    }

    fun addOrganizationMember(
        orgId: String,
        username: String,
        email: String,
        password: String,
        age: Int,
        customRoleTitle: String,
        permissions: UserPermissions,
        ar: Boolean = false
    ): Pair<Boolean, String?> {
        val clean = username.trim()
        val cleanEmail = email.trim()
        if (clean.isBlank() || password.isBlank()) {
            return false to if (ar) "لا يمكن أن يكون اسم المستخدم أو كلمة المرور فارغاً." else "Username and password cannot be empty."
        }
        if (cleanEmail.isNotBlank() && !isValidEmail(cleanEmail)) {
            return false to if (ar) "صيغة البريد الإلكتروني غير صالحة." else "Invalid email format."
        }
        val current = getUsers().toMutableList()
        if (current.any { it.username.equals(clean, ignoreCase = true) }) {
            return false to if (ar) "اسم المستخدم موجود بالفعل." else "Username already exists."
        }
        if (cleanEmail.isNotBlank() && current.any { it.email.equals(cleanEmail, ignoreCase = true) }) {
            return false to if (ar) "البريد الإلكتروني مستخدم لحساب آخر." else "Email already used by another account."
        }
        current.add(
            UserAccount(
                username = clean,
                email = cleanEmail,
                password = hashPassword(password),
                role = UserRole.USER,
                plan = "Organization",
                age = age.coerceIn(12, 100),
                organizationId = orgId,
                customRoleTitle = customRoleTitle.trim().ifBlank { "Member" },
                permissions = permissions,
                isOrgProvisioned = true
            )
        )
        saveUsers(current)
        return true to null
    }

    fun updateOrganizationMember(
        oldUsername: String,
        newUsername: String,
        email: String,
        password: String,
        age: Int,
        customRoleTitle: String,
        permissions: UserPermissions,
        ar: Boolean = false
    ): Pair<Boolean, String?> {
        val cleanNew = newUsername.trim()
        val cleanEmail = email.trim()
        if (cleanNew.isBlank()) {
            return false to if (ar) "لا يمكن أن يكون اسم المستخدم فارغاً." else "Username cannot be empty."
        }
        if (cleanEmail.isNotBlank() && !isValidEmail(cleanEmail)) {
            return false to if (ar) "صيغة البريد الإلكتروني غير صالحة." else "Invalid email format."
        }
        val current = getUsers()
        val target = current.firstOrNull { it.username.equals(oldUsername, ignoreCase = true) }
            ?: return false to if (ar) "لم يتم العثور على الحساب." else "Account not found."
        if (!oldUsername.equals(cleanNew, ignoreCase = true) &&
            current.any { it.username.equals(cleanNew, ignoreCase = true) }
        ) {
            return false to if (ar) "اسم المستخدم '$cleanNew' مستخدم بالفعل." else "Username '$cleanNew' is already taken."
        }
        if (cleanEmail.isNotBlank() && current.any {
                !it.username.equals(oldUsername, ignoreCase = true) && it.email.equals(cleanEmail, ignoreCase = true)
            }
        ) {
            return false to if (ar) "البريد '$cleanEmail' مستخدم بالفعل." else "Email '$cleanEmail' is already used."
        }

        val nextPassHash = if (password.isNotBlank()) hashPassword(password) else target.password
        val updatedUsers = current.map { u ->
            if (u.username.equals(oldUsername, ignoreCase = true)) {
                u.copy(
                    username = cleanNew,
                    email = cleanEmail,
                    password = nextPassHash,
                    age = age.coerceIn(12, 100),
                    customRoleTitle = customRoleTitle.trim().ifBlank { u.customRoleTitle },
                    permissions = permissions
                )
            } else u
        }
        saveUsers(updatedUsers)

        if (target.username != cleanNew) {
            val oldPrefix = "u_${target.username}_"
            val newPrefix = "u_${cleanNew}_"
            val oldNames = (dsString("${oldPrefix}names", "") ?: "").split("\n").filter { it.isNotBlank() }
            val projCopies = oldNames.map { proj ->
                Triple(
                    proj,
                    dsString("${oldPrefix}p_$proj", "") ?: "",
                    if (snapshot.containsKey("${oldPrefix}pub_$proj")) dsBoolean("${oldPrefix}pub_$proj", false) else null
                )
            }
            val shouldUpdateActive = currentUser()?.equals(target.username, ignoreCase = true) == true
            if (oldNames.isNotEmpty()) {
                val joinedNames = oldNames.joinToString("\n")
                snapshot["${newPrefix}names"] = joinedNames
                snapshot.remove("${oldPrefix}names")
                projCopies.forEach { (proj, data, isPub) ->
                    snapshot["${newPrefix}p_$proj"] = data
                    snapshot.remove("${oldPrefix}p_$proj")
                    if (isPub != null) {
                        snapshot["${newPrefix}pub_$proj"] = isPub
                        snapshot.remove("${oldPrefix}pub_$proj")
                    }
                }
            }
            if (shouldUpdateActive) {
                snapshot["active_user"] = cleanNew
            }
            enqueueEdit {
                if (oldNames.isNotEmpty()) {
                    this[stringPreferencesKey("${newPrefix}names")] = oldNames.joinToString("\n")
                    remove(stringPreferencesKey("${oldPrefix}names"))
                    projCopies.forEach { (proj, data, isPub) ->
                        this[stringPreferencesKey("${newPrefix}p_$proj")] = data
                        remove(stringPreferencesKey("${oldPrefix}p_$proj"))
                        if (isPub != null) {
                            this[booleanPreferencesKey("${newPrefix}pub_$proj")] = isPub
                            remove(booleanPreferencesKey("${oldPrefix}pub_$proj"))
                        }
                    }
                }
                if (shouldUpdateActive) {
                    this[stringPreferencesKey("active_user")] = cleanNew
                }
            }
        }
        return true to null
    }

    private fun purgeUserArtifacts(canonical: String) {
        val userPrefix = "u_${canonical}_"
        val scopedKeys = snapshot.keys.filter { it.startsWith(userPrefix) }
        scopedKeys.forEach { snapshot.remove(it) }
        if (scopedKeys.isNotEmpty()) {
            enqueueEdit {
                scopedKeys.forEach { k ->
                    remove(stringPreferencesKey(k))
                    remove(booleanPreferencesKey(k))
                    remove(intPreferencesKey(k))
                }
            }
        }
        teamsForUser(canonical).forEach { team ->
            leaveTeam(team.id, canonical)
        }
    }

    fun deleteOrganizationMember(username: String): Boolean {
        val current = getUsers()
        val target = current.firstOrNull { it.username.equals(username, ignoreCase = true) } ?: return false
        if (target.role == UserRole.ORGANIZATION) return false
        if (!target.isOrgProvisioned) {
            // Enrolled user: revoke org access without deleting their personal account or circuits
            val updated = current.map { u ->
                if (u.username.equals(target.username, ignoreCase = true)) {
                    u.copy(
                        organizationId = null,
                        plan = "Basic",
                        customRoleTitle = "Standard",
                        permissions = UserPermissions(),
                        isOrgProvisioned = false
                    )
                } else u
            }
            saveUsers(updated)
            return true
        }
        // Account created by/with organization: delete completely
        purgeUserArtifacts(target.username)
        val remainingNotifs = allNotifications().filterNot {
            it.recipientUsername.equals(target.username, ignoreCase = true)
        }
        saveNotifications(remainingNotifs)
        saveUsers(current.filterNot { it.username.equals(target.username, ignoreCase = true) })
        if (currentUser()?.equals(target.username, ignoreCase = true) == true) {
            logout()
        }
        return true
    }

    fun deleteAccount(username: String): Boolean {
        val current = getUsers()
        val target = current.firstOrNull { it.username.equals(username, ignoreCase = true) } ?: return false
        val canonical = target.username

        purgeUserArtifacts(canonical)
        val remainingNotifs = allNotifications().filterNot {
            it.recipientUsername.equals(canonical, ignoreCase = true)
        }.toMutableList()

        var updatedUsers = current.filterNot { it.username.equals(canonical, ignoreCase = true) }

        // If owner deletes their Organization account:
        // 1) Delete all accounts created with/by the organization (isOrgProvisioned == true).
        // 2) Revoke (do NOT delete) any enrolled user accounts (isOrgProvisioned == false).
        if (target.role == UserRole.ORGANIZATION && !target.organizationId.isNullOrBlank()) {
            val orgId = target.organizationId
            val orgName = organizationById(orgId)?.name ?: "Organization"
            val remainingOrgs = getOrganizations().filterNot { it.id == orgId }
            saveOrganizations(remainingOrgs)
            clearOrgActivities(orgId)

            val orgProvisionedNames = HashSet<String>()
            val revokedUsers = ArrayList<String>()

            updatedUsers = updatedUsers.mapNotNull { u ->
                if (u.organizationId == orgId) {
                    if (u.isOrgProvisioned) {
                        orgProvisionedNames.add(u.username)
                        purgeUserArtifacts(u.username)
                        null
                    } else {
                        revokedUsers.add(u.username)
                        u.copy(
                            organizationId = null,
                            plan = "Basic",
                            customRoleTitle = "Standard",
                            permissions = UserPermissions(),
                            isOrgProvisioned = false
                        )
                    }
                } else {
                    u
                }
            }

            if (orgProvisionedNames.isNotEmpty()) {
                remainingNotifs.removeAll { notif ->
                    orgProvisionedNames.any { it.equals(notif.recipientUsername, ignoreCase = true) }
                }
            }
            revokedUsers.forEach { enrolledUser ->
                remainingNotifs.add(
                    0,
                    AppNotification(
                        id = "n_${System.currentTimeMillis()}_${enrolledUser.hashCode()}",
                        recipientUsername = enrolledUser,
                        title = "Organization Membership Revoked",
                        body = "Organization '$orgName' was deleted. Your enrollment was revoked, and your personal account remains active.",
                        type = NotificationType.SYSTEM,
                        timestamp = System.currentTimeMillis(),
                        read = false
                    )
                )
            }
        }

        saveNotifications(remainingNotifs)
        saveUsers(updatedUsers)
        if (currentUser()?.equals(canonical, ignoreCase = true) == true) {
            logout()
        }
        return true
    }

    fun login(
        identifier: String,
        password: String,
        selectedRole: UserRole = UserRole.USER,
        orgKey: String = "",
        ar: Boolean = false
    ): LoginResult {
        val clean = identifier.trim()
        val match = getUsers().firstOrNull {
            (it.username.equals(clean, ignoreCase = true) ||
                (it.email.isNotBlank() && it.email.equals(clean, ignoreCase = true))) &&
                verifyPassword(password, it.password)
        } ?: return LoginResult.Error(
            if (ar) "اسم المستخدم/البريد أو كلمة المرور غير صحيحة." else "Invalid username/email or password."
        )

        if (match.role != selectedRole) {
            val expected = if (match.role == UserRole.ORGANIZATION) {
                if (ar) "مؤسسة" else "Organization"
            } else {
                if (ar) "مستخدم" else "User"
            }
            return LoginResult.Error(
                if (ar) "هذا الحساب مسجل كـ $expected. اختر دور $expected."
                else "This account is registered under $expected. Select $expected role."
            )
        }

        if (selectedRole == UserRole.ORGANIZATION) {
            val cleanOrgKey = normalizeKeyCode(orgKey)
            if (cleanOrgKey.isBlank()) {
                return LoginResult.Error(
                    if (ar) "يرجى إدخال مفتاح المؤسسة المُعطى عند التسجيل."
                    else "Please enter the Organization Key given during registration."
                )
            }
            val org = organizationById(match.organizationId)
            if (org == null || normalizeKeyCode(org.licenseKey) != cleanOrgKey) {
                return LoginResult.Error(
                    if (ar) "مفتاح المؤسسة غير صحيح لهذا الحساب."
                    else "Invalid Organization Key for this account."
                )
            }
        }

        // Transparently upgrade any legacy plaintext password to PBKDF2-HMAC-SHA256
        val updatedMatch = if (!isHashedPassword(match.password)) {
            val hashed = hashPassword(password)
            val upgraded = getUsers().map {
                if (it.username.equals(match.username, ignoreCase = true)) it.copy(password = hashed) else it
            }
            saveUsers(upgraded)
            match.copy(password = hashed)
        } else match

        // Pre-Firebase local accounts must be migrated to a verified Firebase account before access
        if (updatedMatch.isLegacyUnverified()) {
            return LoginResult.MigrationRequired(updatedMatch)
        }

        putString("active_user", updatedMatch.username)
        recordOrgUserActivity(
            actorUsername = updatedMatch.username,
            title = "Signed In",
            detail = "${updatedMatch.username} signed into Logic Lab.",
            type = NotificationType.SYSTEM
        )
        return LoginResult.Success
    }

    fun userByUsername(username: String): UserAccount? =
        getUsers().firstOrNull { it.username.equals(username.trim(), ignoreCase = true) }

    fun legacyUnverifiedUsers(): List<UserAccount> =
        getUsers().filter { it.isLegacyUnverified() }

    /**
     * Migrates a pre-Firebase local account to a verified Firebase UID & email,
     * preserving all local projects, role, organization membership, teams, and settings.
     */
    fun migrateAccountToFirebase(
        username: String,
        firebaseUid: String,
        verifiedEmail: String,
        provider: String = "firebase_linked",
        ar: Boolean = false
    ): Pair<UserAccount?, String?> {
        val cleanUid = firebaseUid.trim()
        val cleanEmail = verifiedEmail.trim().lowercase()
        if (cleanUid.isBlank() || cleanEmail.length < 3) {
            return null to if (ar) "يلزم التحقق من حساب Firebase." else "Verified Firebase account is required."
        }
        val current = getUsers()
        val target = current.firstOrNull { it.username.equals(username.trim(), ignoreCase = true) }
            ?: return null to if (ar) "الحساب غير موجود." else "Account not found."
        val conflictUid = current.firstOrNull {
            !it.username.equals(target.username, ignoreCase = true) && it.firebaseUid == cleanUid
        }
        if (conflictUid != null) {
            return null to if (ar) {
                "حساب Google هذا مرتبط بالفعل بالحساب '${conflictUid.username}'."
            } else {
                "This Google account is already linked to '${conflictUid.username}'."
            }
        }
        val migrated = target.copy(
            email = cleanEmail,
            firebaseUid = cleanUid,
            emailVerified = true,
            authProvider = provider
        )
        saveUsers(current.map {
            if (it.username.equals(target.username, ignoreCase = true)) migrated else it
        })
        putString("active_user", migrated.username)
        recordOrgUserActivity(
            actorUsername = migrated.username,
            title = "Account Migrated",
            detail = "${migrated.username} migrated to verified Firebase account ($cleanEmail).",
            type = NotificationType.SYSTEM
        )
        return migrated to null
    }

    /**
     * Signs in directly with a verified Google Firebase account:
     * 1. Reuses any workspace already linked to this firebaseUid.
     * 2. Auto-migrates an existing unverified local account with the same verified email.
     * 3. Otherwise provisions a new verified workspace for this Google account.
     */
    fun findOrLinkGoogleAccount(
        firebaseUid: String,
        email: String,
        displayName: String = ""
    ): Pair<UserAccount, Boolean> {
        val cleanUid = firebaseUid.trim()
        val cleanEmail = email.trim().lowercase()
        val current = getUsers().toMutableList()

        val byUid = current.firstOrNull { it.firebaseUid == cleanUid }
        if (byUid != null) {
            val updated = if (cleanEmail.isNotBlank() && (!byUid.emailVerified || byUid.email != cleanEmail)) {
                byUid.copy(email = cleanEmail, emailVerified = true)
            } else byUid
            if (updated != byUid) {
                saveUsers(current.map { if (it.username == byUid.username) updated else it })
            }
            putString("active_user", updated.username)
            return updated to false
        }

        val byEmail = if (cleanEmail.isNotBlank()) {
            current.firstOrNull { it.email.isNotBlank() && it.email.equals(cleanEmail, ignoreCase = true) }
        } else null
        if (byEmail != null) {
            val wasLegacy = byEmail.isLegacyUnverified()
            val linked = byEmail.copy(
                email = cleanEmail,
                firebaseUid = cleanUid,
                emailVerified = true,
                authProvider = if (wasLegacy) "firebase_linked" else byEmail.authProvider
            )
            saveUsers(current.map { if (it.username == byEmail.username) linked else it })
            putString("active_user", linked.username)
            return linked to wasLegacy
        }

        // Create a fresh verified local workspace for this Google user
        val baseHandle = displayName.trim().ifBlank { cleanEmail.substringBefore('@') }
            .replace(Regex("[^a-zA-Z0-9_ ]"), "")
            .trim()
            .take(24)
            .ifBlank { "LogicUser" }
        var candidate = baseHandle
        var idx = 2
        while (current.any { it.username.equals(candidate, ignoreCase = true) }) {
            candidate = "${baseHandle}_$idx"
            idx++
        }
        val created = UserAccount(
            username = candidate,
            email = cleanEmail,
            password = hashPassword(generateTempPassword() + generateTempPassword()),
            role = UserRole.USER,
            plan = "Basic",
            age = 18,
            customRoleTitle = "Standard",
            permissions = UserPermissions(),
            isOrgProvisioned = false,
            firebaseUid = cleanUid,
            emailVerified = true,
            authProvider = "google"
        )
        current.add(created)
        saveUsers(current)
        putString("active_user", created.username)
        return created to false
    }

    fun switchUser(username: String): Boolean {
        val match = getUsers().firstOrNull { it.username.equals(username, ignoreCase = true) } ?: return false
        putString("active_user", match.username)
        recordOrgUserActivity(
            actorUsername = match.username,
            title = "Switched Session",
            detail = "Switched active account to ${match.username}.",
            type = NotificationType.SYSTEM
        )
        return true
    }

    fun logout() {
        removeString("active_user")
    }

    fun currentUser(): String? = dsString("active_user", null)

    fun currentUserAccount(): UserAccount? {
        val name = currentUser() ?: return null
        return getUsers().firstOrNull { it.username.equals(name, ignoreCase = true) }
    }

    fun effectivePermissions(): UserPermissions {
        val acct = currentUserAccount() ?: return UserPermissions()
        return if (acct.role == UserRole.ORGANIZATION) UserPermissions() else acct.permissions
    }

    fun canCurrentAccountSave(): Boolean {
        val p = effectivePermissions()
        return p.canSaveProject && p.canEditCircuit
    }

    // --- 2. Storage Mode & File Access Security ---
    fun isFileSaveAuthorized(): Boolean = dsBoolean("${prefix()}file_save_auth", false)

    fun setFileSaveAuthorized(granted: Boolean) {
        putBoolean("${prefix()}file_save_auth", granted)
    }

    fun hasValidExternalFolderPermission(): Boolean {
        val raw = externalTreeUri() ?: return false
        val target = runCatching { Uri.parse(raw) }.getOrNull() ?: return false
        return runCatching {
            ctx.contentResolver.persistedUriPermissions.any {
                it.uri == target && it.isReadPermission && it.isWritePermission
            }
        }.getOrDefault(false)
    }

    fun canSaveForCurrentMode(): Boolean =
        if (storageMode() == StorageMode.EXTERNAL) {
            isFileSaveAuthorized() && hasValidExternalFolderPermission()
        } else {
            isFileSaveAuthorized()
        }

    fun revokeFileAccessPermissions() {
        val raw = externalTreeUri()
        if (raw != null) {
            runCatching {
                val uri = Uri.parse(raw)
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                ctx.contentResolver.releasePersistableUriPermission(uri, flags)
            }
        }
        removeString("external_tree_uri")
        setStorageMode(StorageMode.APP)
        setFileSaveAuthorized(false)
    }

    fun hasNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return runCatching {
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)
    }

    fun hasCameraPermission(): Boolean = runCatching {
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    fun hasMicrophonePermission(): Boolean = runCatching {
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    private fun postSystemNotificationIfAllowed(title: String, body: String) {
        if (!hasNotificationPermission()) return
        runCatching {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    "logiclab_alerts",
                    "Logic Lab Alerts",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Team updates, organization announcements, and circuit save notices."
                }
                nm.createNotificationChannel(channel)
            }
            val notif = NotificationCompat.Builder(ctx, "logiclab_alerts")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .build()
            nm.notify((System.currentTimeMillis() and 0x7FFFFFFF).toInt(), notif)
        }
    }

    fun storageMode(): StorageMode {
        val raw = dsString("storage_mode", StorageMode.APP.name)
        return runCatching { StorageMode.valueOf(raw ?: StorageMode.APP.name) }.getOrDefault(StorageMode.APP)
    }

    fun setStorageMode(mode: StorageMode) {
        putString("storage_mode", mode.name)
    }

    fun externalTreeUri(): String? = dsString("external_tree_uri", null)

    fun setExternalTreeUri(uri: Uri?) {
        if (uri == null) {
            removeString("external_tree_uri")
            return
        }
        runCatching {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            ctx.contentResolver.takePersistableUriPermission(uri, flags)
        }
        putString("external_tree_uri", uri.toString())
        setFileSaveAuthorized(true)
    }

    fun externalFolderLabel(): String {
        val raw = externalTreeUri() ?: return "Not selected"
        val uri = runCatching { Uri.parse(raw) }.getOrNull() ?: return "Selected folder"
        val docId = runCatching { DocumentsContract.getTreeDocumentId(uri) }.getOrNull() ?: uri.lastPathSegment
        return docId?.substringAfterLast(':')?.ifBlank { docId } ?: "Selected folder"
    }

    private fun prefix(): String = "u_${currentUser() ?: "guest"}_"

    private fun externalEntries(): List<Pair<String, Uri>> {
        val raw = externalTreeUri() ?: return emptyList()
        val treeUri = runCatching { Uri.parse(raw) }.getOrNull() ?: return emptyList()
        val treeDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull() ?: return emptyList()
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocId)
        val byName = LinkedHashMap<String, Pair<String, Uri>>()
        val proj = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE
        )
        runCatching {
            ctx.contentResolver.query(childrenUri, proj, null, null, null)?.use { cursor ->
                val idCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                while (cursor.moveToNext()) {
                    val docId = cursor.getString(idCol) ?: continue
                    val displayName = cursor.getString(nameCol) ?: continue
                    val mime = if (mimeCol >= 0) cursor.getString(mimeCol) else ""
                    if (mime == DocumentsContract.Document.MIME_TYPE_DIR) continue
                    val isMd = displayName.endsWith(".md", ignoreCase = true)
                    val isLegacy = displayName.endsWith(".logiclab", ignoreCase = true) ||
                        displayName.endsWith(".txt", ignoreCase = true)
                    if (isMd || isLegacy) {
                        val projName = displayName.substringBeforeLast('.')
                        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                        if (isMd || !byName.containsKey(projName)) {
                            byName[projName] = displayName to docUri
                        }
                    }
                }
            }
        }
        return byName.entries.map { (name, pair) -> name to pair.second }
    }

    private fun dsNames(): List<String> =
        (dsString("${prefix()}names", "") ?: "").split("\n").filter { it.isNotBlank() }

    private fun dsRead(name: String): String =
        dsString("${prefix()}p_$name", "") ?: ""

    private fun dsSave(name: String, data: String, updatedAtMs: Long = System.currentTimeMillis()) {
        val pfx = prefix()
        val list = dsNames().toMutableList()
        if (name !in list) list.add(0, name)
        val joined = list.joinToString("\n")
        val namesKey = "${pfx}names"
        val dataKey = "${pfx}p_$name"
        val tsKey = "${pfx}ts_$name"
        snapshot[namesKey] = joined
        snapshot[dataKey] = data
        snapshot[tsKey] = updatedAtMs
        enqueueEdit {
            this[stringPreferencesKey(namesKey)] = joined
            this[stringPreferencesKey(dataKey)] = data
            this[longPreferencesKey(tsKey)] = updatedAtMs
        }
    }

    private fun dsDelete(name: String, deletedAtMs: Long = System.currentTimeMillis()) {
        val pfx = prefix()
        val joined = dsNames().filter { it != name }.joinToString("\n")
        val namesKey = "${pfx}names"
        val dataKey = "${pfx}p_$name"
        val pubKey = "${pfx}pub_$name"
        val tsKey = "${pfx}ts_$name"
        snapshot[namesKey] = joined
        snapshot.remove(dataKey)
        snapshot.remove(pubKey)
        snapshot[tsKey] = deletedAtMs
        enqueueEdit {
            this[stringPreferencesKey(namesKey)] = joined
            remove(stringPreferencesKey(dataKey))
            remove(booleanPreferencesKey(pubKey))
            this[longPreferencesKey(tsKey)] = deletedAtMs
        }
    }

    fun projectUpdatedAtMs(name: String): Long = dsLong("${prefix()}ts_$name", 0L)

    fun markProjectSyncedAt(name: String, updatedAtMs: Long) {
        val tsKey = "${prefix()}ts_$name"
        snapshot[tsKey] = updatedAtMs
        enqueueEdit { this[longPreferencesKey(tsKey)] = updatedAtMs }
    }

    /**
     * Saves a default starter circuit locally with timestamp 1L and no cloud push,
     * so cloud-synced projects and deletions always take precedence on a fresh device.
     */
    fun saveSeedDemo(name: String, data: String) {
        dsSave(name, data, updatedAtMs = 1L)
    }

    fun names(): List<String> {
        if (storageMode() == StorageMode.EXTERNAL && hasValidExternalFolderPermission()) {
            val ext = externalEntries().map { it.first }
            return (ext + dsNames()).distinct()
        }
        return dsNames()
    }

    fun read(name: String): String {
        if (storageMode() == StorageMode.EXTERNAL && hasValidExternalFolderPermission()) {
            val match = externalEntries().firstOrNull { it.first == name }
            if (match != null) {
                val text = runCatching {
                    ctx.contentResolver.openInputStream(match.second)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                if (!text.isNullOrEmpty()) return text
            }
        }
        return dsRead(name)
    }

    fun writeTextToUri(uri: Uri, content: String): Boolean {
        val modes = listOf("wt", "w", "rwt")
        for (mode in modes) {
            val ok = runCatching {
                ctx.contentResolver.openOutputStream(uri, mode)?.bufferedWriter()?.use {
                    it.write(content)
                    it.flush()
                } != null
            }.getOrDefault(false)
            if (ok) return true
        }
        return false
    }

    /**
     * Persists a circuit to in-app storage and, when configured, to the authorized external SAF folder.
     * Returns false if the signed-in organization member lacks save or edit permission.
     */
    fun save(name: String, data: String): Boolean {
        val perms = effectivePermissions()
        if (!perms.canSaveProject || !perms.canEditCircuit) {
            return false
        }
        val nowMs = System.currentTimeMillis()
        dsSave(name, data, nowMs)
        emitMutation(
            SyncMutation.ProjectSaved(
                name = name,
                data = data,
                isPublic = isProjectPublic(name),
                updatedAtMs = nowMs
            )
        )
        if (storageMode() == StorageMode.EXTERNAL && hasValidExternalFolderPermission()) {
            val raw = externalTreeUri() ?: return true
            val treeUri = runCatching { Uri.parse(raw) }.getOrNull() ?: return true
            val existing = externalEntries().firstOrNull { it.first == name }?.second
            val safeFileName = name.replace(Regex("[\\\\/:*?\"<>|]"), "_").ifBlank { "circuit" }
            val targetUri = existing ?: runCatching {
                val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
                val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, treeDocId)
                DocumentsContract.createDocument(ctx.contentResolver, parentUri, "text/markdown", "$safeFileName.md")
            }.getOrNull()
            if (targetUri != null) {
                val mdContent = formatCircuitMarkdown(name, data, currentUser() ?: "Guest")
                writeTextToUri(targetUri, mdContent)
            }
        }
        return true
    }

    fun delete(name: String) {
        val nowMs = System.currentTimeMillis()
        dsDelete(name, nowMs)
        emitMutation(SyncMutation.ProjectDeleted(name = name, updatedAtMs = nowMs))
        if (storageMode() == StorageMode.EXTERNAL && externalTreeUri() != null) {
            externalEntries().firstOrNull { it.first == name }?.second?.let { uri ->
                runCatching { DocumentsContract.deleteDocument(ctx.contentResolver, uri) }
            }
        }
        currentUser()?.let { user ->
            recordOrgUserActivity(user, "Deleted Project", "Deleted circuit '$name'.", NotificationType.SYSTEM)
        }
    }

    /**
     * Renames a saved circuit in place, preserving its list order and public visibility flag.
     * Returns false if the user lacks save/edit permission or the new name is blank.
     */
    fun rename(oldName: String, newName: String, data: String, isPublic: Boolean): Boolean {
        val perms = effectivePermissions()
        if (!perms.canSaveProject || !perms.canEditCircuit) return false
        val trimmedNew = newName.trim()
        if (trimmedNew.isEmpty()) return false
        if (trimmedNew == oldName) return true

        val pfx = prefix()
        val updatedList = dsNames().map { if (it == oldName) trimmedNew else it }.toMutableList()
        if (trimmedNew !in updatedList) updatedList.add(0, trimmedNew)
        val joined = updatedList.distinct().joinToString("\n")
        val namesKey = "${pfx}names"
        val oldDataKey = "${pfx}p_$oldName"
        val newDataKey = "${pfx}p_$trimmedNew"
        val oldPubKey = "${pfx}pub_$oldName"
        val newPubKey = "${pfx}pub_$trimmedNew"

        val nowMs = System.currentTimeMillis()
        val oldTsKey = "${pfx}ts_$oldName"
        val newTsKey = "${pfx}ts_$trimmedNew"
        snapshot[namesKey] = joined
        snapshot.remove(oldDataKey)
        snapshot[newDataKey] = data
        snapshot.remove(oldPubKey)
        snapshot[oldTsKey] = nowMs
        snapshot[newTsKey] = nowMs
        if (isPublic) snapshot[newPubKey] = true
        enqueueEdit {
            this[stringPreferencesKey(namesKey)] = joined
            remove(stringPreferencesKey(oldDataKey))
            this[stringPreferencesKey(newDataKey)] = data
            remove(booleanPreferencesKey(oldPubKey))
            this[longPreferencesKey(oldTsKey)] = nowMs
            this[longPreferencesKey(newTsKey)] = nowMs
            if (isPublic) this[booleanPreferencesKey(newPubKey)] = true
        }
        emitMutation(
            SyncMutation.ProjectRenamed(
                oldName = oldName,
                newName = trimmedNew,
                data = data,
                isPublic = isPublic,
                updatedAtMs = nowMs
            )
        )

        if (storageMode() == StorageMode.EXTERNAL && hasValidExternalFolderPermission()) {
            val raw = externalTreeUri()
            val treeUri = raw?.let { runCatching { Uri.parse(it) }.getOrNull() }
            if (treeUri != null) {
                val safeFileName = trimmedNew.replace(Regex("[\\\\/:*?\"<>|]"), "_").ifBlank { "circuit" }
                val mdContent = formatCircuitMarkdown(trimmedNew, data, currentUser() ?: "Guest")
                val existingOld = externalEntries().firstOrNull { it.first == oldName }?.second
                if (existingOld != null) {
                    val renamedUri = runCatching {
                        DocumentsContract.renameDocument(ctx.contentResolver, existingOld, "$safeFileName.md")
                    }.getOrNull()
                    if (renamedUri != null) {
                        writeTextToUri(renamedUri, mdContent)
                    } else {
                        val fallbackUri = runCatching {
                            val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
                            val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, treeDocId)
                            DocumentsContract.createDocument(ctx.contentResolver, parentUri, "text/markdown", "$safeFileName.md")
                        }.getOrNull()
                        if (fallbackUri != null) {
                            writeTextToUri(fallbackUri, mdContent)
                            runCatching { DocumentsContract.deleteDocument(ctx.contentResolver, existingOld) }
                        }
                    }
                }
            }
        }
        return true
    }

    // --- 3. 8-Character Share Key Export / Import (XXXX-XXXX) ---
    fun exportWithKey(data: String): String {
        val json = JSONObject(dsString("shared_circuits_json", "{}") ?: "{}")
        var key: String
        do {
            key = generateEnrollKey()
        } while (json.has(key))
        json.put(key, data)
        putString("shared_circuits_json", json.toString())
        currentUser()?.let { user ->
            recordOrgUserActivity(user, "Exported Circuit", "Generated share key $key.", NotificationType.INVITE)
        }
        return key
    }

    fun saveSharedKeyLocally(rawKey: String, data: String) {
        val clean = rawKey.uppercase().filter { it.isLetterOrDigit() }
        if (clean.length != 8) return
        val formatted = "${clean.substring(0, 4)}-${clean.substring(4, 8)}"
        val json = JSONObject(dsString("shared_circuits_json", "{}") ?: "{}")
        json.put(formatted, data)
        putString("shared_circuits_json", json.toString())
    }

    fun importByKey(rawKey: String): String? {
        val clean = rawKey.uppercase().filter { it.isLetterOrDigit() }
        if (clean.length != 8) return null
        val formatted = "${clean.substring(0, 4)}-${clean.substring(4, 8)}"
        val json = JSONObject(dsString("shared_circuits_json", "{}") ?: "{}")
        val data = if (json.has(formatted)) json.getString(formatted) else null
        if (data != null) {
            currentUser()?.let { user ->
                recordOrgUserActivity(user, "Imported Circuit", "Imported circuit via key $formatted.", NotificationType.SYSTEM)
            }
        }
        return data
    }

    // --- 4. Profile Avatar & Per-Account Appearance ---
    fun updateProfileAvatar(
        username: String,
        icon: String? = null,
        photoUri: Uri? = null,
        clearPhoto: Boolean = false
    ) {
        var newPhotoPath: String? = null
        if (photoUri != null) {
            runCatching {
                val dir = File(ctx.filesDir, "avatars").apply { mkdirs() }
                val dest = File(dir, "av_${System.currentTimeMillis()}.jpg")
                ctx.contentResolver.openInputStream(photoUri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                }
                if (dest.exists() && dest.length() > 0L) {
                    newPhotoPath = dest.absolutePath
                }
            }
        }
        val updated = getUsers().map { u ->
            if (u.username.equals(username, ignoreCase = true)) {
                u.copy(
                    avatarIcon = icon ?: u.avatarIcon,
                    avatarPhotoPath = when {
                        clearPhoto -> null
                        newPhotoPath != null -> newPhotoPath
                        else -> u.avatarPhotoPath
                    }
                )
            } else u
        }
        saveUsers(updated)
        if (icon != null || clearPhoto) {
            emitMutation(SyncMutation.ProfileSettings)
        }
        recordOrgUserActivity(
            actorUsername = username,
            title = "Updated Profile Icon",
            detail = if (photoUri != null) "$username set a custom profile photo." else "$username changed profile icon.",
            type = NotificationType.SYSTEM
        )
    }

    fun updateNickname(username: String, nickname: String) {
        val clean = nickname.trim().take(40)
        val updated = getUsers().map { u ->
            if (u.username.equals(username, ignoreCase = true)) u.copy(nickname = clean) else u
        }
        saveUsers(updated)
        emitMutation(SyncMutation.ProfileSettings)
    }

    fun darkPref(): Int = dsInt("${prefix()}dark", -1)
    fun setDark(v: Boolean) {
        putInt("${prefix()}dark", if (v) 1 else 0)
        emitMutation(SyncMutation.ProfileSettings)
    }

    fun paletteId(): String = dsString("${prefix()}palette_id", "violet") ?: "violet"
    fun setPaletteId(id: String) {
        putString("${prefix()}palette_id", id)
        emitMutation(SyncMutation.ProfileSettings)
    }

    fun showGrid(): Boolean = dsBoolean("${prefix()}show_grid", true)
    fun setShowGrid(v: Boolean) {
        putBoolean("${prefix()}show_grid", v)
        emitMutation(SyncMutation.ProfileSettings)
    }

    fun languagePref(): String = dsString("${prefix()}lang", "en") ?: "en"
    fun setLanguagePref(code: String) {
        putString("${prefix()}lang", if (code == "ar") "ar" else "en")
        emitMutation(SyncMutation.ProfileSettings)
    }

    fun followSystemPref(): Boolean = dsBoolean("${prefix()}follow_sys", false)
    fun setFollowSystemPref(v: Boolean) {
        putBoolean("${prefix()}follow_sys", v)
        emitMutation(SyncMutation.ProfileSettings)
    }

    // --- 5. Project Visibility (Private / Public) ---
    fun isProjectPublic(projectName: String, ownerUsername: String = currentUser() ?: "guest"): Boolean =
        dsBoolean("u_${ownerUsername}_pub_$projectName", false)

    fun setProjectPublic(projectName: String, isPublic: Boolean) {
        val nowMs = System.currentTimeMillis()
        putBoolean("${prefix()}pub_$projectName", isPublic)
        putLong("${prefix()}ts_$projectName", nowMs)
        emitMutation(
            SyncMutation.ProjectSaved(
                name = projectName,
                data = dsRead(projectName),
                isPublic = isPublic,
                updatedAtMs = nowMs
            )
        )
        currentUser()?.let { user ->
            recordOrgUserActivity(
                actorUsername = user,
                title = "Visibility Updated",
                detail = "Marked '$projectName' as ${if (isPublic) "Public" else "Private"}.",
                type = NotificationType.SYSTEM
            )
        }
    }

    fun publicProjectsOf(username: String): List<TeamPublicProject> {
        val userPrefix = "u_${username}_"
        val userNames = (dsString("${userPrefix}names", "") ?: "").split("\n").filter { it.isNotBlank() }
        return userNames.mapNotNull { projName ->
            if (dsBoolean("${userPrefix}pub_$projName", false)) {
                val data = dsString("${userPrefix}p_$projName", "") ?: ""
                if (data.isNotBlank()) TeamPublicProject(username, projName, data) else null
            } else null
        }
    }

    // --- 6. In-App Notifications ---
    private fun allNotifications(): List<AppNotification> {
        cachedNotifications?.let { return it }
        val raw = dsString("notifications_json", "[]") ?: "[]"
        val arr = JSONArray(raw)
        val list = ArrayList<AppNotification>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val type = runCatching { NotificationType.valueOf(obj.optString("type", "SYSTEM")) }
                .getOrDefault(NotificationType.SYSTEM)
            list.add(
                AppNotification(
                    id = obj.getString("id"),
                    recipientUsername = obj.optString("to", "*"),
                    title = obj.getString("title"),
                    body = obj.getString("body"),
                    type = type,
                    timestamp = obj.optLong("ts", System.currentTimeMillis()),
                    read = obj.optBoolean("read", false)
                )
            )
        }
        return list.also { cachedNotifications = it }
    }

    private fun saveNotifications(list: List<AppNotification>) {
        val trimmed = list.take(80)
        cachedNotifications = trimmed
        val arr = JSONArray()
        trimmed.forEach { n ->
            arr.put(JSONObject().apply {
                put("id", n.id)
                put("to", n.recipientUsername)
                put("title", n.title)
                put("body", n.body)
                put("type", n.type.name)
                put("ts", n.timestamp)
                put("read", n.read)
            })
        }
        putString("notifications_json", arr.toString())
    }

    fun ensureWelcomeNotification() {
        if (!dsBoolean("welcome_notif_seeded", false)) {
            putBoolean("welcome_notif_seeded", true)
            pushNotification(
                recipientUsername = "*",
                title = "Logic Lab Workspace Ready",
                body = "Teams, chat, public/private project visibility, undo delete, and per-account appearance settings are enabled.",
                type = NotificationType.UPDATE
            )
        }
    }

    fun pushNotification(
        recipientUsername: String,
        title: String,
        body: String,
        type: NotificationType,
        mirrorToOrgOwner: Boolean = true
    ) {
        val list = allNotifications().toMutableList()
        val now = System.currentTimeMillis()
        list.add(
            0,
            AppNotification(
                id = "n_${now}_${(100..999).random()}",
                recipientUsername = recipientUsername,
                title = title,
                body = body,
                type = type,
                timestamp = now,
                read = false
            )
        )
        if (mirrorToOrgOwner && recipientUsername != "*") {
            val actor = getUsers().firstOrNull { it.username.equals(recipientUsername, ignoreCase = true) }
            val org = organizationById(actor?.organizationId)
            if (actor != null && org != null && !org.ownerUsername.equals(actor.username, ignoreCase = true)) {
                list.add(
                    0,
                    AppNotification(
                        id = "n_${now}_${(100..999).random()}_org",
                        recipientUsername = org.ownerUsername,
                        title = "[${actor.username}] $title",
                        body = body,
                        type = type,
                        timestamp = now,
                        read = false
                    )
                )
                appendOrgActivityEntry(org.id, actor.username, title, body, type, now)
            }
        }
        saveNotifications(list)
        if (recipientUsername != "*") {
            postSystemNotificationIfAllowed(title, body)
        }
    }

    private fun appendOrgActivityEntry(
        orgId: String,
        actorUsername: String,
        title: String,
        detail: String,
        type: NotificationType,
        timestamp: Long = System.currentTimeMillis()
    ) {
        val existing = orgActivities(orgId).toMutableList()
        existing.add(
            0,
            OrgActivityLog(
                id = "act_${timestamp}_${(100..999).random()}",
                orgId = orgId,
                actorUsername = actorUsername,
                title = title,
                detail = detail,
                type = type,
                timestamp = timestamp
            )
        )
        val trimmed = existing.take(150)
        orgActivityCache[orgId] = trimmed
        val arr = JSONArray()
        trimmed.forEach { a ->
            arr.put(JSONObject().apply {
                put("id", a.id)
                put("orgId", a.orgId)
                put("actor", a.actorUsername)
                put("title", a.title)
                put("detail", a.detail)
                put("type", a.type.name)
                put("ts", a.timestamp)
            })
        }
        putString("org_activity_$orgId", arr.toString())
    }

    fun recordOrgUserActivity(
        actorUsername: String,
        title: String,
        detail: String,
        type: NotificationType = NotificationType.SYSTEM
    ) {
        if (actorUsername.isBlank()) return
        val actor = getUsers().firstOrNull { it.username.equals(actorUsername, ignoreCase = true) } ?: return
        val org = organizationById(actor.organizationId) ?: return
        if (org.ownerUsername.equals(actor.username, ignoreCase = true)) return
        val now = System.currentTimeMillis()
        appendOrgActivityEntry(org.id, actor.username, title, detail, type, now)
        pushNotification(
            recipientUsername = org.ownerUsername,
            title = "[${actor.username}] $title",
            body = detail,
            type = type,
            mirrorToOrgOwner = false
        )
    }

    fun orgActivities(orgId: String): List<OrgActivityLog> {
        orgActivityCache[orgId]?.let { return it }
        val raw = dsString("org_activity_$orgId", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            val type = runCatching { NotificationType.valueOf(obj.optString("type", "SYSTEM")) }
                .getOrDefault(NotificationType.SYSTEM)
            OrgActivityLog(
                id = obj.getString("id"),
                orgId = obj.optString("orgId", orgId),
                actorUsername = obj.optString("actor", ""),
                title = obj.getString("title"),
                detail = obj.getString("detail"),
                type = type,
                timestamp = obj.optLong("ts", System.currentTimeMillis())
            )
        }.also { orgActivityCache[orgId] = it }
    }

    fun clearOrgActivities(orgId: String) {
        orgActivityCache[orgId] = emptyList()
        removeString("org_activity_$orgId")
    }

    fun notificationsForUser(username: String): List<AppNotification> =
        allNotifications().filter {
            it.recipientUsername == "*" || it.recipientUsername.equals(username, ignoreCase = true)
        }

    fun unreadNotificationCount(username: String): Int =
        allNotifications().count {
            !it.read && (it.recipientUsername == "*" || it.recipientUsername.equals(username, ignoreCase = true))
        }

    fun markAllNotificationsRead(username: String) {
        val updated = allNotifications().map {
            if (!it.read && (it.recipientUsername == "*" || it.recipientUsername.equals(username, ignoreCase = true))) {
                it.copy(read = true)
            } else it
        }
        saveNotifications(updated)
    }

    fun clearNotifications(username: String) {
        val remaining = allNotifications().filterNot {
            it.recipientUsername == "*" || it.recipientUsername.equals(username, ignoreCase = true)
        }
        saveNotifications(remaining)
    }

    // --- 7. Teams, Roles, Moderation & Chat ---
    fun getTeams(): List<Team> {
        cachedTeams?.let { return it }
        val raw = dsString("teams_json", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            val membersArr = obj.optJSONArray("members") ?: JSONArray()
            val members = List(membersArr.length()) { idx -> membersArr.getString(idx) }

            val rolesArr = obj.optJSONArray("roles")
            val customRoles = if (rolesArr != null && rolesArr.length() > 0) {
                List(rolesArr.length()) { idx ->
                    val r = rolesArr.getJSONObject(idx)
                    TeamRoleDef(
                        name = r.getString("name"),
                        colorHex = r.optLong("color", 0xFF64748BL)
                    )
                }
            } else {
                defaultTeamRoles()
            }

            val mRolesObj = obj.optJSONObject("memberRoles")
            val memberRoles = LinkedHashMap<String, String>()
            if (mRolesObj != null) {
                val keys = mRolesObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    memberRoles[k] = mRolesObj.getString(k)
                }
            }

            val bannedArr = obj.optJSONArray("banned") ?: JSONArray()
            val banned = List(bannedArr.length()) { idx -> bannedArr.getString(idx) }

            Team(
                id = obj.getString("id"),
                name = obj.getString("name"),
                description = obj.optString("desc", ""),
                leaderUsername = obj.getString("leader"),
                inviteKey = obj.getString("key"),
                members = members,
                customRoles = customRoles,
                memberRoles = memberRoles,
                bannedUsers = banned
            )
        }.also { cachedTeams = it }
    }

    private fun saveTeams(teams: List<Team>) {
        val snapshot = teams.toList()
        cachedTeams = snapshot
        val arr = JSONArray()
        snapshot.forEach { t ->
            arr.put(JSONObject().apply {
                put("id", t.id)
                put("name", t.name)
                put("desc", t.description)
                put("leader", t.leaderUsername)
                put("key", t.inviteKey)
                put("members", JSONArray().apply { t.members.forEach { put(it) } })
                put("roles", JSONArray().apply {
                    t.customRoles.forEach { r ->
                        put(JSONObject().apply {
                            put("name", r.name)
                            put("color", r.colorHex)
                        })
                    }
                })
                put("memberRoles", JSONObject().apply {
                    t.memberRoles.forEach { (k, v) -> put(k, v) }
                })
                put("banned", JSONArray().apply { t.bannedUsers.forEach { put(it) } })
            })
        }
        putString("teams_json", arr.toString())
    }

    fun teamsForUser(username: String): List<Team> =
        getTeams().filter { t -> t.members.any { it.equals(username, ignoreCase = true) } }

    fun searchTeams(query: String): List<Team> {
        val q = query.trim().lowercase()
        val all = getTeams()
        if (q.isBlank()) return all
        return all.filter {
            it.name.lowercase().contains(q) ||
                it.description.lowercase().contains(q) ||
                it.leaderUsername.lowercase().contains(q)
        }
    }

    fun createTeam(
        name: String,
        description: String,
        customKey: String,
        leaderUsername: String,
        ar: Boolean = false
    ): Pair<Team?, String?> {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return null to if (ar) "اسم الفريق مطلوب." else "Team name is required."
        val teams = getTeams().toMutableList()
        val rawKey = customKey.trim().uppercase().filter { it.isLetterOrDigit() }
        val finalKey = if (rawKey.isBlank()) {
            var k: String
            do {
                k = generateTeamKey()
            } while (teams.any { it.inviteKey.equals(k, ignoreCase = true) })
            k
        } else {
            if (rawKey.length < 3) {
                return null to if (ar) "المفتاح المخصص يجب أن يكون 3 أحرف على الأقل." else "Custom key must be at least 3 characters."
            }
            if (teams.any { it.inviteKey.equals(rawKey, ignoreCase = true) }) {
                return null to if (ar) "مفتاح الدعوة '$rawKey' مستخدم بالفعل لفريق آخر." else "Invite key '$rawKey' is already used by another team."
            }
            rawKey
        }
        val team = Team(
            id = "team_${System.currentTimeMillis()}",
            name = cleanName,
            description = description.trim(),
            leaderUsername = leaderUsername,
            inviteKey = finalKey,
            members = listOf(leaderUsername),
            customRoles = defaultTeamRoles(),
            memberRoles = emptyMap(),
            bannedUsers = emptyList()
        )
        teams.add(0, team)
        saveTeams(teams)
        emitMutation(SyncMutation.TeamCreated(team))
        pushNotification(
            recipientUsername = leaderUsername,
            title = "Team Created: $cleanName",
            body = "Share invite key $finalKey so teammates can join and collaborate.",
            type = NotificationType.INVITE
        )
        return team to null
    }

    fun joinTeamByKey(rawKey: String, username: String, ar: Boolean = false): Pair<Team?, String?> {
        val cleanKey = rawKey.trim().uppercase()
        if (cleanKey.isBlank()) return null to if (ar) "أدخل مفتاح دعوة الفريق." else "Enter a team invite key."
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.inviteKey.equals(cleanKey, ignoreCase = true) }
        if (idx < 0) return null to if (ar) "لم يتم العثور على فريق بالمفتاح '$cleanKey'." else "No team found with invite key '$cleanKey'."
        val target = teams[idx]
        if (target.bannedUsers.any { it.equals(username, ignoreCase = true) }) {
            return null to if (ar) "تم حظرك من الانضمام إلى فريق '${target.name}'." else "You are banned from joining team '${target.name}'."
        }
        if (target.members.any { it.equals(username, ignoreCase = true) }) {
            return target to null
        }
        val newMemberRoles = target.memberRoles.toMutableMap().apply {
            this[username] = "Standard"
        }
        val updated = target.copy(
            members = target.members + username,
            memberRoles = newMemberRoles
        )
        teams[idx] = updated
        saveTeams(teams)
        pushNotification(
            recipientUsername = target.leaderUsername,
            title = "New Team Member",
            body = "$username joined team '${target.name}'.",
            type = NotificationType.TEAM
        )
        recordOrgUserActivity(
            actorUsername = username,
            title = "Joined Team '${target.name}'",
            detail = "$username joined team '${target.name}' (Leader: ${target.leaderUsername}).",
            type = NotificationType.TEAM
        )
        return updated to null
    }

    fun updateTeamKey(teamId: String, customKey: String, ar: Boolean = false): Pair<Team?, String?> {
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.id == teamId }
        if (idx < 0) return null to if (ar) "الفريق غير موجود." else "Team not found."
        val raw = customKey.trim().uppercase().filter { it.isLetterOrDigit() }
        val finalKey = if (raw.isBlank()) {
            var k: String
            do {
                k = generateTeamKey()
            } while (teams.any { it.id != teamId && it.inviteKey.equals(k, ignoreCase = true) })
            k
        } else {
            if (raw.length < 3) {
                return null to if (ar) "المفتاح المخصص يجب أن يكون 3 أحرف على الأقل." else "Custom key must be at least 3 characters."
            }
            if (teams.any { it.id != teamId && it.inviteKey.equals(raw, ignoreCase = true) }) {
                return null to if (ar) "مفتاح الدعوة '$raw' مستخدم بالفعل." else "Invite key '$raw' is already in use."
            }
            raw
        }
        val previousKey = teams[idx].inviteKey
        val updated = teams[idx].copy(inviteKey = finalKey)
        teams[idx] = updated
        saveTeams(teams)
        emitMutation(SyncMutation.TeamUpdated(updated, previousInviteKey = previousKey))
        updated.members.forEach { member ->
            pushNotification(
                recipientUsername = member,
                title = "New Team Invite Key",
                body = "Team '${updated.name}' invite key updated to $finalKey.",
                type = NotificationType.INVITE
            )
        }
        return updated to null
    }

    fun setTeamMemberRole(teamId: String, targetUsername: String, roleName: String): Team? {
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.id == teamId }
        if (idx < 0) return null
        val t = teams[idx]
        if (targetUsername.equals(t.leaderUsername, ignoreCase = true)) return t
        val canonicalMember = t.members.firstOrNull { it.equals(targetUsername, ignoreCase = true) } ?: return t
        val updatedRoles = t.memberRoles.filterKeys { !it.equals(targetUsername, ignoreCase = true) }.toMutableMap()
        updatedRoles[canonicalMember] = roleName
        val updated = t.copy(memberRoles = updatedRoles)
        teams[idx] = updated
        saveTeams(teams)
        emitMutation(SyncMutation.TeamUpdated(updated))
        pushNotification(
            recipientUsername = canonicalMember,
            title = "Team Role Updated",
            body = "Your role in '${t.name}' is now $roleName.",
            type = NotificationType.TEAM
        )
        recordOrgUserActivity(
            actorUsername = t.leaderUsername,
            title = "Updated Team Role",
            detail = "Set $canonicalMember's role in '${t.name}' to $roleName.",
            type = NotificationType.TEAM
        )
        return updated
    }

    fun saveCustomTeamRole(teamId: String, roleName: String, colorHex: Long, ar: Boolean = false): Pair<Team?, String?> {
        val clean = roleName.trim()
        if (clean.isBlank()) return null to if (ar) "لا يمكن أن يكون اسم الدور فارغاً." else "Role name cannot be empty."
        if (clean.equals("Leader", ignoreCase = true)) {
            return null to if (ar) "دور 'Leader' محجوز لمنشئ الفريق." else "'Leader' is reserved for the team creator."
        }
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.id == teamId }
        if (idx < 0) return null to if (ar) "الفريق غير موجود." else "Team not found."
        val t = teams[idx]
        val list = t.customRoles.toMutableList()
        val existingIdx = list.indexOfFirst { it.name.equals(clean, ignoreCase = true) }
        if (existingIdx >= 0) {
            list[existingIdx] = list[existingIdx].copy(colorHex = colorHex)
        } else {
            list.add(TeamRoleDef(clean, colorHex))
        }
        val updated = t.copy(customRoles = list)
        teams[idx] = updated
        saveTeams(teams)
        emitMutation(SyncMutation.TeamUpdated(updated))
        return updated to null
    }

    fun deleteCustomTeamRole(teamId: String, roleName: String): Team? {
        if (roleName.equals("Standard", ignoreCase = true) || roleName.equals("Admin", ignoreCase = true)) {
            return null
        }
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.id == teamId }
        if (idx < 0) return null
        val t = teams[idx]
        val remainingRoles = t.customRoles.filterNot { it.name.equals(roleName, ignoreCase = true) }
        val updatedMemberRoles = t.memberRoles.mapValues { (_, r) ->
            if (r.equals(roleName, ignoreCase = true)) "Standard" else r
        }
        val updated = t.copy(customRoles = remainingRoles, memberRoles = updatedMemberRoles)
        teams[idx] = updated
        saveTeams(teams)
        emitMutation(SyncMutation.TeamUpdated(updated))
        return updated
    }

    fun leaveTeam(teamId: String, username: String): Boolean {
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.id == teamId }
        if (idx < 0) return false
        val t = teams[idx]
        val remainingMembers = t.members.filterNot { it.equals(username, ignoreCase = true) }
        val updatedRoles = t.memberRoles.filterKeys { !it.equals(username, ignoreCase = true) }.toMutableMap()

        if (t.leaderUsername.equals(username, ignoreCase = true)) {
            if (remainingMembers.isEmpty()) {
                teams.removeAt(idx)
                saveTeams(teams)
                emitMutation(SyncMutation.TeamLeftOrDeleted(t, deleted = true))
            } else {
                val nextLeader = remainingMembers.firstOrNull {
                    t.roleNameFor(it).equals("Admin", ignoreCase = true)
                } ?: remainingMembers.first()
                updatedRoles.remove(nextLeader)
                val updatedTeam = t.copy(
                    leaderUsername = nextLeader,
                    members = remainingMembers,
                    memberRoles = updatedRoles
                )
                teams[idx] = updatedTeam
                saveTeams(teams)
                emitMutation(SyncMutation.TeamLeftOrDeleted(updatedTeam, deleted = false))
                pushNotification(
                    recipientUsername = nextLeader,
                    title = "You Are Now Team Leader",
                    body = "$username left '${t.name}'. Leadership was transferred to you.",
                    type = NotificationType.TEAM
                )
            }
        } else {
            val updatedTeam = t.copy(members = remainingMembers, memberRoles = updatedRoles)
            teams[idx] = updatedTeam
            saveTeams(teams)
            emitMutation(SyncMutation.TeamLeftOrDeleted(updatedTeam, deleted = false))
            pushNotification(
                recipientUsername = t.leaderUsername,
                title = "Member Left Team",
                body = "$username left team '${t.name}'.",
                type = NotificationType.TEAM
            )
        }
        recordOrgUserActivity(
            actorUsername = username,
            title = "Left Team '${t.name}'",
            detail = "$username left team '${t.name}'.",
            type = NotificationType.TEAM
        )
        return true
    }

    fun kickTeamMember(teamId: String, targetUsername: String): Team? {
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.id == teamId }
        if (idx < 0) return null
        val t = teams[idx]
        if (targetUsername.equals(t.leaderUsername, ignoreCase = true)) return t
        val updated = t.copy(
            members = t.members.filterNot { it.equals(targetUsername, ignoreCase = true) },
            memberRoles = t.memberRoles.filterKeys { !it.equals(targetUsername, ignoreCase = true) }
        )
        teams[idx] = updated
        saveTeams(teams)
        emitMutation(SyncMutation.TeamUpdated(updated))
        pushNotification(
            recipientUsername = targetUsername,
            title = "Kicked from Team '${t.name}'",
            body = "The team leader removed you from '${t.name}'.",
            type = NotificationType.TEAM
        )
        recordOrgUserActivity(
            actorUsername = t.leaderUsername,
            title = "Kicked Team Member",
            detail = "Kicked $targetUsername from '${t.name}'.",
            type = NotificationType.TEAM
        )
        return updated
    }

    fun banTeamMember(teamId: String, targetUsername: String): Team? {
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.id == teamId }
        if (idx < 0) return null
        val t = teams[idx]
        if (targetUsername.equals(t.leaderUsername, ignoreCase = true)) return t
        val banned = if (t.bannedUsers.any { it.equals(targetUsername, ignoreCase = true) }) {
            t.bannedUsers
        } else {
            t.bannedUsers + targetUsername
        }
        val updated = t.copy(
            members = t.members.filterNot { it.equals(targetUsername, ignoreCase = true) },
            memberRoles = t.memberRoles.filterKeys { !it.equals(targetUsername, ignoreCase = true) },
            bannedUsers = banned
        )
        teams[idx] = updated
        saveTeams(teams)
        emitMutation(SyncMutation.TeamUpdated(updated))
        pushNotification(
            recipientUsername = targetUsername,
            title = "Banned from Team '${t.name}'",
            body = "The team leader banned you from '${t.name}'.",
            type = NotificationType.TEAM
        )
        recordOrgUserActivity(
            actorUsername = t.leaderUsername,
            title = "Banned Team Member",
            detail = "Banned $targetUsername from '${t.name}'.",
            type = NotificationType.TEAM
        )
        return updated
    }

    fun unbanTeamMember(teamId: String, targetUsername: String): Team? {
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.id == teamId }
        if (idx < 0) return null
        val t = teams[idx]
        val updated = t.copy(
            bannedUsers = t.bannedUsers.filterNot { it.equals(targetUsername, ignoreCase = true) }
        )
        teams[idx] = updated
        saveTeams(teams)
        emitMutation(SyncMutation.TeamUpdated(updated))
        pushNotification(
            recipientUsername = targetUsername,
            title = "Unbanned from Team '${t.name}'",
            body = "You were unbanned from '${t.name}' and can rejoin using invite key ${t.inviteKey}.",
            type = NotificationType.TEAM
        )
        return updated
    }

    fun teamPublicProjects(team: Team): List<TeamPublicProject> =
        team.members.flatMap { member -> publicProjectsOf(member) }

    private fun chatMediaDir(): File =
        File(ctx.filesDir, "chat_media").apply { mkdirs() }

    fun createChatImageFile(): File =
        File(chatMediaDir(), "cam_${System.currentTimeMillis()}.jpg")

    fun createChatAudioFile(): File =
        File(chatMediaDir(), "voice_${System.currentTimeMillis()}.m4a")

    fun saveChatImageFromUri(uri: Uri): String? = runCatching {
        val dest = File(chatMediaDir(), "img_${System.currentTimeMillis()}.jpg")
        ctx.contentResolver.openInputStream(uri)?.use { input ->
            dest.outputStream().use { output -> input.copyTo(output) }
        }
        if (dest.exists() && dest.length() > 0L) dest.absolutePath else null
    }.getOrNull()

    fun teamMessages(teamId: String): List<TeamMessage> {
        val raw = dsString("team_chat_$teamId", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            val mediaType = runCatching {
                ChatMediaType.valueOf(obj.optString("type", ChatMediaType.TEXT.name))
            }.getOrDefault(ChatMediaType.TEXT)
            TeamMessage(
                id = obj.getString("id"),
                senderUsername = obj.getString("sender"),
                text = obj.optString("text", ""),
                timestamp = obj.optLong("ts", System.currentTimeMillis()),
                mediaType = mediaType,
                mediaPath = obj.optString("mediaPath", "").ifBlank { null },
                durationSec = obj.optInt("durationSec", 0)
            )
        }
    }

    fun sendTeamMessage(
        teamId: String,
        senderUsername: String,
        text: String,
        mediaType: ChatMediaType = ChatMediaType.TEXT,
        mediaPath: String? = null,
        durationSec: Int = 0
    ) {
        val clean = text.trim()
        if (mediaType == ChatMediaType.TEXT && clean.isBlank()) return
        if (mediaType != ChatMediaType.TEXT && mediaPath.isNullOrBlank()) return
        val existing = teamMessages(teamId).toMutableList()
        val newMsg = TeamMessage(
            id = "m_${System.currentTimeMillis()}_${(100..999).random()}",
            senderUsername = senderUsername,
            text = clean,
            timestamp = System.currentTimeMillis(),
            mediaType = mediaType,
            mediaPath = mediaPath,
            durationSec = durationSec
        )
        existing.add(newMsg)
        val arr = JSONArray()
        existing.takeLast(120).forEach { m ->
            arr.put(JSONObject().apply {
                put("id", m.id)
                put("sender", m.senderUsername)
                put("text", m.text)
                put("ts", m.timestamp)
                put("type", m.mediaType.name)
                put("mediaPath", m.mediaPath ?: "")
                put("durationSec", m.durationSec)
            })
        }
        putString("team_chat_$teamId", arr.toString())
        emitMutation(SyncMutation.TeamMessageSent(teamId = teamId, message = newMsg))
        val teamName = getTeams().firstOrNull { it.id == teamId }?.name ?: "Team"
        val activitySummary = when (mediaType) {
            ChatMediaType.IMAGE -> "$senderUsername sent an image."
            ChatMediaType.VOICE -> "$senderUsername sent a voice note (${durationSec}s)."
            ChatMediaType.TEXT -> "$senderUsername: \"${clean.take(80)}\""
        }
        recordOrgUserActivity(
            actorUsername = senderUsername,
            title = "Team Chat in '$teamName'",
            detail = activitySummary,
            type = NotificationType.TEAM
        )
    }

    // --- 5. Disk-Backed Active Editor Recovery Snapshot (Survives Process Death) ---
    data class EditorRecoverySnapshot(
        val circuitData: String,
        val undoStack: List<String>,
        val redoStack: List<String>,
        val copiedGroupJson: String?,
        val projectName: String
    )

    private val recoveryLock = Any()

    private fun recoveryFile(): File = File(ctx.filesDir, "active_editor_recovery.json")

    fun saveEditorRecoverySnapshot(snapshot: EditorRecoverySnapshot) {
        val payload = JSONObject().apply {
            put("circuitData", snapshot.circuitData)
            put("projectName", snapshot.projectName)
            put("copiedGroup", snapshot.copiedGroupJson ?: "")
            put("undo", JSONArray().apply { snapshot.undoStack.takeLast(60).forEach { put(it) } })
            put("redo", JSONArray().apply { snapshot.redoStack.takeLast(60).forEach { put(it) } })
        }.toString()
        ioScope.launch {
            synchronized(recoveryLock) {
                runCatching {
                    val tmp = File(ctx.filesDir, "active_editor_recovery.json.tmp")
                    tmp.writeText(payload)
                    val dest = recoveryFile()
                    if (!tmp.renameTo(dest)) {
                        dest.writeText(payload)
                        tmp.delete()
                    }
                }
            }
        }
    }

    fun loadEditorRecoverySnapshot(): EditorRecoverySnapshot? = synchronized(recoveryLock) {
        runCatching {
            val file = recoveryFile()
            if (!file.exists()) return@runCatching null
            val obj = JSONObject(file.readText())
            val circuitData = obj.optString("circuitData", "")
            val undoArr = obj.optJSONArray("undo") ?: JSONArray()
            val redoArr = obj.optJSONArray("redo") ?: JSONArray()
            val undo = List(undoArr.length()) { undoArr.getString(it) }
            val redo = List(redoArr.length()) { redoArr.getString(it) }
            val copied = obj.optString("copiedGroup", "").ifBlank { null }
            val projectName = obj.optString("projectName", "")
            EditorRecoverySnapshot(
                circuitData = circuitData,
                undoStack = undo,
                redoStack = redo,
                copiedGroupJson = copied,
                projectName = projectName
            )
        }.getOrNull()
    }

    fun clearEditorRecoverySnapshot() {
        ioScope.launch {
            synchronized(recoveryLock) {
                runCatching { recoveryFile().delete() }
            }
        }
    }

    // --- 6. Remote Control Device ID & Offline Policy Cache ---
    /**
     * Returns a random, app-scoped installation identifier (no hardware identifiers).
     * Persisted once in DataStore so blacklist/whitelist targeting remains stable across restarts.
     */
    fun installId(): String {
        val key = "remote_install_id"
        val existing = dsString(key, null)?.trim()
        if (!existing.isNullOrBlank() && existing.matches(Regex("^[a-zA-Z0-9_\\-]{4,64}$"))) {
            return existing
        }
        val generated = "d_" + java.util.UUID.randomUUID().toString().replace("-", "").take(16)
        putString(key, generated)
        return generated
    }

    fun cachedRemotePolicyJson(): String? = dsString("remote_policy_cache_json", null)

    fun saveCachedRemotePolicyJson(json: String) {
        putString("remote_policy_cache_json", json)
    }

    fun cachedAccessRulesJson(): String? = dsString("remote_access_rules_cache_json", null)

    fun saveCachedAccessRulesJson(json: String) {
        putString("remote_access_rules_cache_json", json)
    }

    // --- 7. Cloud Sync Merge Helpers (Never re-emit local mutations) ---
    fun localSyncableProjects(): List<Triple<String, String, Boolean>> =
        dsNames().mapNotNull { name ->
            val data = dsRead(name)
            if (name.isBlank()) null else Triple(name, data, isProjectPublic(name))
        }

    fun applyRemoteProfileAndSettings(profile: SyncedProfile): Boolean {
        val activeName = currentUser() ?: return false
        var changed = false
        val currentUsers = getUsers()
        val updatedUsers = currentUsers.map { u ->
            if (!u.username.equals(activeName, ignoreCase = true)) {
                u
            } else {
                val nextNick = profile.nickname ?: u.nickname
                val nextAvatar = if (profile.avatarIcon != null && profile.avatarIcon.isNotBlank()) {
                    profile.avatarIcon
                } else {
                    u.avatarIcon
                }
                if (nextNick != u.nickname || nextAvatar != u.avatarIcon) {
                    changed = true
                    u.copy(nickname = nextNick, avatarIcon = nextAvatar)
                } else u
            }
        }
        if (changed) {
            saveUsers(updatedUsers)
        }
        val pfx = prefix()
        profile.darkPref?.let { remoteDark ->
            val clamped = remoteDark.coerceIn(-1, 1)
            if (dsInt("${pfx}dark", -1) != clamped) {
                putInt("${pfx}dark", clamped)
                changed = true
            }
        }
        profile.paletteId?.takeIf { it.isNotBlank() }?.let { remotePal ->
            if (dsString("${pfx}palette_id", "violet") != remotePal) {
                putString("${pfx}palette_id", remotePal)
                changed = true
            }
        }
        profile.showGrid?.let { remoteGrid ->
            if (dsBoolean("${pfx}show_grid", true) != remoteGrid) {
                putBoolean("${pfx}show_grid", remoteGrid)
                changed = true
            }
        }
        profile.languagePref?.takeIf { it == "en" || it == "ar" }?.let { remoteLang ->
            if (dsString("${pfx}lang", "en") != remoteLang) {
                putString("${pfx}lang", remoteLang)
                changed = true
            }
        }
        profile.followSystemPref?.let { remoteFollow ->
            if (dsBoolean("${pfx}follow_sys", false) != remoteFollow) {
                putBoolean("${pfx}follow_sys", remoteFollow)
                changed = true
            }
        }
        if (changed) bumpSyncVersion()
        return changed
    }

    fun applyRemoteProjects(remoteProjects: List<SyncedProject>): Boolean {
        val pfx = prefix()
        var changed = false
        for (proj in remoteProjects) {
            val localTs = dsLong("${pfx}ts_${proj.name}", 0L)
            val existsLocally = proj.name in dsNames()
            if (proj.deleted) {
                if (existsLocally && proj.updatedAtMs >= localTs) {
                    dsDelete(proj.name, proj.updatedAtMs)
                    changed = true
                }
            } else {
                val localData = if (existsLocally) dsRead(proj.name) else ""
                val localPub = isProjectPublic(proj.name)
                if (!existsLocally || proj.updatedAtMs > localTs || (proj.updatedAtMs == localTs && (localData != proj.data || localPub != proj.isPublic))) {
                    if (localTs == 0L || proj.updatedAtMs >= localTs || !existsLocally) {
                        dsSave(proj.name, proj.data, proj.updatedAtMs)
                        putBoolean("${pfx}pub_${proj.name}", proj.isPublic)
                        changed = true
                    }
                }
            }
        }
        if (changed) bumpSyncVersion()
        return changed
    }

    fun upsertLocalTeamFromCloud(team: Team) {
        val teams = getTeams().toMutableList()
        val idx = teams.indexOfFirst { it.id == team.id }
        if (idx >= 0) {
            teams[idx] = team
        } else {
            teams.add(0, team)
        }
        saveTeams(teams)
        bumpSyncVersion()
    }

    fun applyRemoteTeams(remoteTeams: List<Team>): Boolean {
        if (remoteTeams.isEmpty()) return false
        val current = getTeams().toMutableList()
        var changed = false
        for (rt in remoteTeams) {
            val idx = current.indexOfFirst { it.id == rt.id }
            if (idx < 0) {
                current.add(0, rt)
                changed = true
            } else if (current[idx] != rt) {
                current[idx] = rt
                changed = true
            }
        }
        if (changed) {
            saveTeams(current)
            bumpSyncVersion()
        }
        return changed
    }

    fun mergeRemoteTeamMessages(teamId: String, remoteMessages: List<TeamMessage>): Boolean {
        val existing = teamMessages(teamId)
        val byId = LinkedHashMap<String, TeamMessage>()
        existing.forEach { byId[it.id] = it }
        var changed = false
        for (rm in remoteMessages) {
            val prev = byId[rm.id]
            if (prev == null) {
                byId[rm.id] = rm
                changed = true
            }
        }
        if (changed) {
            val merged = byId.values.sortedBy { it.timestamp }.takeLast(120)
            val arr = JSONArray()
            merged.forEach { m ->
                arr.put(JSONObject().apply {
                    put("id", m.id)
                    put("sender", m.senderUsername)
                    put("text", m.text)
                    put("ts", m.timestamp)
                    put("type", m.mediaType.name)
                    put("mediaPath", m.mediaPath ?: "")
                    put("durationSec", m.durationSec)
                })
            }
            putString("team_chat_$teamId", arr.toString())
            bumpSyncVersion()
        }
        return changed
    }
}

