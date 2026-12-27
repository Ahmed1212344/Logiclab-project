package com.legendAhmed.logiclab.data

import android.content.Context
import android.os.Build
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import com.legendAhmed.logiclab.R
import com.legendAhmed.logiclab.core.model.AccessRule
import com.legendAhmed.logiclab.core.model.AppPolicy
import com.legendAhmed.logiclab.core.model.DevAdminRecord
import com.legendAhmed.logiclab.core.model.DeviceRecord
import com.legendAhmed.logiclab.core.model.POLICY_CONFIG_DOC_ID
import com.legendAhmed.logiclab.core.model.TargetType
import com.legendAhmed.logiclab.core.model.accessRuleDocId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Firebase Firestore repository backing remote feature flags, version gating,
 * blacklist/whitelist rules, device registry check-ins, and dev-admin allowlist.
 *
 * Always targets the provisioned custom database ID (`R.string.firestore_database_id`).
 */
class RemoteControlRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> Flow<T>.logAndRethrow(op: OperationType, path: String, expectedUid: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            if (auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(firestoreError ?: error, op, path)
            }
            throw error
        }

    fun observePolicy(currentUserId: String): Flow<AppPolicy> = flow {
        val path = "app_config/$POLICY_CONFIG_DOC_ID"
        emitAll(
            db.collection("app_config").document(POLICY_CONFIG_DOC_ID)
                .snapshots()
                .map { snap -> AppPolicy.fromSnapshot(snap) }
                .logAndRethrow(OperationType.GET, path, currentUserId)
        )
    }

    fun observeDevAdminDoc(uid: String): Flow<Boolean> = flow {
        val path = "dev_admins/$uid"
        emitAll(
            db.collection("dev_admins").document(uid)
                .snapshots()
                .map { snap -> snap.exists() }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(false)
                }
        )
    }

    /**
     * Observes only access rules targeting this specific device, version, username, and verified email.
     * Matches `firestore.rules` strictly without ever reading other users' PII.
     */
    fun observeMyAccessRules(
        currentUserId: String,
        deviceId: String,
        email: String,
        isEmailVerified: Boolean,
        username: String,
        versionCode: Int
    ): Flow<List<AccessRule>> {
        val deviceRuleId = accessRuleDocId(TargetType.DEVICE_ID, deviceId)
        val versionRuleId = accessRuleDocId(TargetType.VERSION_CODE, versionCode.toString())
        val usernameRuleId = if (username.isNotBlank()) accessRuleDocId(TargetType.USERNAME, username) else null

        val deviceFlow: Flow<AccessRule?> = db.collection("access_rules").document(deviceRuleId)
            .snapshots()
            .map { AccessRule.fromSnapshot(it) }
            .catch { error ->
                val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fs == null && error is CancellationException) throw error
                emit(null)
            }

        val versionFlow: Flow<AccessRule?> = db.collection("access_rules").document(versionRuleId)
            .snapshots()
            .map { AccessRule.fromSnapshot(it) }
            .catch { error ->
                val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fs == null && error is CancellationException) throw error
                emit(null)
            }

        val usernameFlow: Flow<AccessRule?> = if (usernameRuleId != null) {
            db.collection("access_rules").document(usernameRuleId)
                .snapshots()
                .map { AccessRule.fromSnapshot(it) }
                .catch { error ->
                    val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fs == null && error is CancellationException) throw error
                    emit(null)
                }
        } else {
            flowOf(null)
        }

        val emailFlow: Flow<List<AccessRule>> = if (isEmailVerified && email.isNotBlank()) {
            val emailLower = email.trim().lowercase()
            db.collection("access_rules")
                .whereEqualTo("targetType", TargetType.EMAIL.wire)
                .whereEqualTo("targetValue", emailLower)
                .snapshots()
                .map { snap -> snap.documents.mapNotNull { AccessRule.fromSnapshot(it) } }
                .catch { error ->
                    val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fs == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        } else {
            flowOf(emptyList())
        }

        return combine(deviceFlow, versionFlow, usernameFlow, emailFlow) { dev, ver, user, emails ->
            buildList {
                dev?.let { add(it) }
                ver?.let { add(it) }
                user?.let { add(it) }
                addAll(emails)
            }.distinctBy { it.id }
        }
    }

    fun observeAllAccessRules(currentUserId: String): Flow<List<AccessRule>> = flow {
        val path = "access_rules"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { AccessRule.fromSnapshot(it) }
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logAndRethrow(OperationType.LIST, path, currentUserId)
        )
    }

    fun observeAllDevices(currentUserId: String): Flow<List<DeviceRecord>> = flow {
        val path = "devices"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { DeviceRecord.fromSnapshot(it) }
                        .sortedByDescending { it.lastSeenAt?.seconds ?: 0L }
                }
                .logAndRethrow(OperationType.LIST, path, currentUserId)
        )
    }

    fun observeAllDevAdmins(currentUserId: String): Flow<List<DevAdminRecord>> = flow {
        val path = "dev_admins"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { DevAdminRecord.fromSnapshot(it) }
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(OperationType.LIST, path, currentUserId)
        )
    }

    /**
     * Checks in the current phone installation while preserving immutable `createdAt` and `ownerUid`.
     */
    suspend fun registerOrHeartbeatDevice(
        deviceId: String,
        email: String,
        username: String,
        versionName: String,
        versionCode: Int
    ): Result<Unit> {
        val path = "devices/$deviceId"
        return try {
            val uid = requireUserId()
            require(deviceId.isNotBlank() && deviceId.length <= 128) { "Invalid device ID" }
            val docRef = db.collection("devices").document(deviceId)
            val existing = docRef.get().await()
            val platform = "Android ${Build.VERSION.RELEASE ?: ""} (API ${Build.VERSION.SDK_INT})".trim().take(64)
            val safeEmail = email.trim().lowercase().take(160)
            val safeUser = username.trim().take(64)
            val safeVerName = versionName.trim().ifBlank { "1.0" }.take(32)
            val safeVerCode = versionCode.coerceIn(1, 1_000_000).toLong()
            if (!existing.exists()) {
                val payload = mapOf(
                    "ownerUid" to uid,
                    "email" to safeEmail,
                    "username" to safeUser,
                    "versionName" to safeVerName,
                    "versionCode" to safeVerCode,
                    "platform" to platform,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "lastSeenAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val existingOwner = existing.getString("ownerUid")
                if (existingOwner != uid) {
                    return Result.success(Unit)
                }
                val update = mapOf(
                    "email" to safeEmail,
                    "username" to safeUser,
                    "versionName" to safeVerName,
                    "versionCode" to safeVerCode,
                    "platform" to platform,
                    "lastSeenAt" to FieldValue.serverTimestamp()
                )
                docRef.update(update).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun savePolicy(policy: AppPolicy): Result<Unit> {
        val path = "app_config/$POLICY_CONFIG_DOC_ID"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("app_config").document(POLICY_CONFIG_DOC_ID)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(policy.toCreateMap(uid)).await()
            } else {
                docRef.update(policy.toUpdateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertAccessRule(rule: AccessRule): Result<String> {
        val tType = TargetType.fromWire(rule.targetType)
        val docId = rule.id.ifBlank { accessRuleDocId(tType, rule.targetValue) }
        val path = "access_rules/$docId"
        return try {
            val uid = requireUserId()
            require(rule.normalizedValue().isNotBlank()) { "Rule target cannot be blank" }
            val docRef = db.collection("access_rules").document(docId)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(rule.toCreateMap(uid)).await()
            } else {
                docRef.update(rule.toUpdateMap()).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleAccessRuleActive(ruleId: String, active: Boolean): Result<Unit> {
        val path = "access_rules/$ruleId"
        return try {
            requireUserId()
            require(ruleId.isNotBlank()) { "Rule ID cannot be blank" }
            db.collection("access_rules").document(ruleId)
                .update(
                    mapOf(
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAccessRule(ruleId: String): Result<Unit> {
        val path = "access_rules/$ruleId"
        return try {
            requireUserId()
            require(ruleId.isNotBlank()) { "Rule ID cannot be blank" }
            db.collection("access_rules").document(ruleId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addDevAdmin(adminUid: String, email: String, displayName: String): Result<Unit> {
        val safeUid = adminUid.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "")
        val path = "dev_admins/$safeUid"
        return try {
            val uid = requireUserId()
            require(safeUid.isNotBlank()) { "Admin UID cannot be blank" }
            require(email.trim().length >= 3) { "Valid email is required" }
            db.collection("dev_admins").document(safeUid)
                .set(
                    mapOf(
                        "email" to email.trim().lowercase().take(160),
                        "displayName" to displayName.trim().take(80),
                        "addedByUid" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeDevAdmin(adminUid: String): Result<Unit> {
        val path = "dev_admins/$adminUid"
        return try {
            requireUserId()
            require(adminUid.isNotBlank()) { "Admin UID cannot be blank" }
            db.collection("dev_admins").document(adminUid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertVerifiedUserProfile(
        username: String,
        role: String,
        orgName: String,
        authProvider: String,
        migratedFromLocal: Boolean
    ): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val verifiedEmail = user.email?.trim()?.lowercase().orEmpty()
        if (!user.isEmailVerified || verifiedEmail.length < 3) {
            return Result.failure(IllegalStateException("A verified email is required to sync profile."))
        }
        val safeUsername = username.trim().ifBlank { verifiedEmail.substringBefore('@') }.take(64)
        val safeRole = if (role.equals("ORGANIZATION", ignoreCase = true)) "ORGANIZATION" else "USER"
        val safeOrgName = orgName.trim().take(120)
        val safeProvider = if (authProvider == "firebase_linked") "firebase_linked" else "google"
        val path = "user_profiles/$uid"
        return try {
            val docRef = db.collection("user_profiles").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "ownerUid" to uid,
                        "username" to safeUsername,
                        "email" to verifiedEmail.take(160),
                        "role" to safeRole,
                        "orgName" to safeOrgName,
                        "authProvider" to safeProvider,
                        "emailVerified" to true,
                        "migratedFromLocal" to migratedFromLocal,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "username" to safeUsername,
                        "email" to verifiedEmail.take(160),
                        "role" to safeRole,
                        "orgName" to safeOrgName,
                        "authProvider" to safeProvider,
                        "emailVerified" to true,
                        "migratedFromLocal" to (migratedFromLocal || (snap.getBoolean("migratedFromLocal") == true)),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}

