package com.legendAhmed.logiclab.core.model

import androidx.annotation.Keep
import androidx.compose.runtime.compositionLocalOf
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.legendAhmed.logiclab.BuildConfig
import org.json.JSONArray
import org.json.JSONObject

val BOOTSTRAP_DEV_EMAIL: String
    get() = BuildConfig.BOOTSTRAP_DEV_EMAIL.trim().lowercase()
const val POLICY_CONFIG_DOC_ID = "policy"

enum class FeatureGroup(val titleEn: String, val titleAr: String) {
    PROJECTS("Projects", "المشاريع"),
    EDITOR("Editor & Simulator", "المحرر والمحاكي"),
    ELECTRONICS("Full Electronics Mode", "وضع الإلكترونيات الكامل"),
    LEARN("Learn Hub", "مركز التعلم"),
    TEAMS("Teams & Chat", "الفرق والمحادثة"),
    SHARING("Sharing & Storage", "المشاركة والتخزين"),
    ACCOUNTS("Accounts & Organizations", "الحسابات والمؤسسات"),
    APPEARANCE("Appearance & Preferences", "المظهر والتفضيلات")
}

/**
 * Exhaustive catalog of remotely controllable features across LogicLab.
 * Keys are persisted verbatim in Firestore `app_config/policy.featureFlags`.
 */
enum class AppFeatureFlag(
    val key: String,
    val group: FeatureGroup,
    val labelEn: String,
    val labelAr: String,
    val descEn: String,
    val descAr: String
) {
    // Projects
    PROJECTS_CREATE("projects_create", FeatureGroup.PROJECTS, "Create Projects", "إنشاء المشاريع", "Allow creating new circuits from templates or blank canvas.", "السماح بإنشاء دوائر جديدة من القوالب أو لوحة فارغة."),
    PROJECTS_EDIT("projects_edit", FeatureGroup.PROJECTS, "Open & Edit Projects", "فتح وتعديل المشاريع", "Allow opening saved projects in the schematic editor.", "السماح بفتح المشاريع المحفوظة وتعديلها."),
    PROJECTS_RENAME("projects_rename", FeatureGroup.PROJECTS, "Rename Projects", "إعادة تسمية المشاريع", "Allow renaming saved project cards.", "السماح بإعادة تسمية المشاريع المحفوظة."),
    PROJECTS_COPY("projects_copy", FeatureGroup.PROJECTS, "Copy Projects", "نسخ المشاريع", "Allow duplicating existing projects.", "السماح بنسخ المشاريع الحالية."),
    PROJECTS_DELETE("projects_delete", FeatureGroup.PROJECTS, "Delete Projects", "حذف المشاريع", "Allow deleting saved projects.", "السماح بحذف المشاريع المحفوظة."),
    PROJECTS_SEARCH("projects_search", FeatureGroup.PROJECTS, "Search Bar", "شريط البحث", "Show search filtering on Projects and Learn tabs.", "إظهار شريط البحث في المشاريع والتعلم."),
    PROJECTS_UNDO_DELETE("projects_undo_delete", FeatureGroup.PROJECTS, "Undo Delete", "التراجع عن الحذف", "Allow restoring recently deleted projects.", "السماح باستعادة المشاريع المحذوفة مؤخراً."),

    // Editor & Simulator
    EDITOR_MODIFY("editor_modify", FeatureGroup.EDITOR, "Schematic Editing", "تعديل المخططات", "Allow placing, moving, wiring, and erasing nodes.", "السماح بإضافة وتحريك وتوصيل ومسح العناصر."),
    EDITOR_SIMULATE("editor_simulate", FeatureGroup.EDITOR, "Live Simulation", "المحاكاة المباشرة", "Allow running and stepping circuit simulation.", "السماح بتشغيل وإيقاف المحاكاة."),
    EDITOR_TRUTH_TABLE("editor_truth_table", FeatureGroup.EDITOR, "Truth Table", "جدول الحقيقة", "Allow generating and opening truth tables.", "السماح بإنشاء وعرض جداول الحقيقة."),
    EDITOR_TOOLS("editor_tools", FeatureGroup.EDITOR, "Rotate / Undo / Copy-Paste", "التدوير والتراجع والنسخ", "Allow rotate, undo/redo, and group copy-paste tools.", "السماح بأدوات التدوير والتراجع والنسخ واللصق."),
    EDITOR_LABELS("editor_labels", FeatureGroup.EDITOR, "Component Labels", "تسميات العناصر", "Allow adding and editing node labels.", "السماح بإضافة وتعديل أسماء العناصر."),

    // Full Electronics
    FULL_MODE("full_mode", FeatureGroup.ELECTRONICS, "Full Mode", "الوضع الكامل", "Allow Battery, GND, resistors, diodes, transistors, and 74xx power pins.", "السماح بالبطارية والأرضي والمقاومات والثنائيات والترانزستورات."),

    // Learn
    LEARN_TAB("learn_tab", FeatureGroup.LEARN, "Learn Tab", "تبويب التعلم", "Allow browsing the Learn curriculum tab.", "السماح بتصفح تبويب التعلم."),
    LEARN_PREVIEWS("learn_previews", FeatureGroup.LEARN, "Circuit Previews", "معاينات الدوائر", "Render live mini circuit previews inside lesson cards.", "عرض معاينات الدوائر داخل بطاقات الدروس."),
    LEARN_LOAD_TEMPLATE("learn_load_template", FeatureGroup.LEARN, "Load Templates", "تحميل القوالب", "Allow opening lesson circuits in the editor.", "السماح بفتح دوائر الدروس داخل المحرر."),

    // Teams & Chat
    TEAMS_TAB("teams_tab", FeatureGroup.TEAMS, "Teams Tab", "تبويب الفرق", "Allow opening the Teams section.", "السماح بفتح قسم الفرق."),
    TEAMS_CREATE_JOIN("teams_create_join", FeatureGroup.TEAMS, "Create & Join Teams", "إنشاء والانضمام للفرق", "Allow creating or joining teams with keys.", "السماح بإنشاء فرق جديدة أو الانضمام إليها."),
    TEAMS_CHAT("teams_chat", FeatureGroup.TEAMS, "Team Chat", "محادثة الفرق", "Allow sending text messages inside team rooms.", "السماح بإرسال الرسائل النصية في غرف الفرق."),
    TEAMS_MEDIA("teams_media", FeatureGroup.TEAMS, "Chat Camera & Voice", "الكاميرا والصوت في المحادثة", "Allow camera photos and voice notes in team chat.", "السماح بالصور والتسجيلات الصوتية داخل المحادثة."),
    TEAMS_PUBLIC_PROJECTS("teams_public_projects", FeatureGroup.TEAMS, "Public Projects Feed", "المشاريع العامة", "Allow marking projects public and viewing team shared projects.", "السماح بنشر المشاريع للعامة وتصفحها."),

    // Sharing & Storage
    SHARE_EXPORT_KEY("share_export_key", FeatureGroup.SHARING, "Export Share Key", "تصدير مفتاح المشاركة", "Allow generating 8-character circuit share keys.", "السماح بإنشاء مفاتيح مشاركة من 8 رموز."),
    SHARE_IMPORT_KEY("share_import_key", FeatureGroup.SHARING, "Import Share Key", "استيراد مفتاح المشاركة", "Allow importing circuits using 8-character keys.", "السماح باستيراد الدوائر عبر مفتاح المشاركة."),
    STORAGE_LOCAL_EXPORT("storage_local_export", FeatureGroup.SHARING, "Local File Import/Export", "استيراد وتصدير الملفات", "Allow exporting and opening local .md/.logiclab files.", "السماح بتصدير وفتح ملفات الدوائر المحلية."),
    STORAGE_EXTERNAL_SAF("storage_external_saf", FeatureGroup.SHARING, "External Folder Sync", "مزامنة المجلد الخارجي", "Allow linking external device storage folders.", "السماح بربط مجلد خارجي على الجهاز."),

    // Accounts & Orgs
    ACCOUNTS_GUEST("accounts_guest", FeatureGroup.ACCOUNTS, "Guest Workspace", "وضع الضيف", "Allow using local workspace features without a local account.", "السماح باستخدام مساحة العمل المحلية بدون حساب محلي."),
    ACCOUNTS_LOCAL_SWITCH("accounts_local_switch", FeatureGroup.ACCOUNTS, "Local Accounts & Switch", "الحسابات المحلية والتبديل", "Allow local profile creation and account switching.", "السماح بإنشاء وتبديل الحسابات المحلية."),
    ACCOUNTS_ORG_PANEL("accounts_org_panel", FeatureGroup.ACCOUNTS, "Organization Panel", "لوحة المؤسسة", "Allow accessing organization owner and member controls.", "السماح بالوصول إلى لوحة إدارة المؤسسة."),
    ACCOUNTS_NOTIFICATIONS("accounts_notifications", FeatureGroup.ACCOUNTS, "Notifications", "الإشعارات", "Allow opening in-app notifications.", "السماح بفتح مركز الإشعارات."),

    // Appearance & Preferences
    APPEARANCE_THEME("appearance_theme", FeatureGroup.APPEARANCE, "Theme & Palette Picker", "المظهر والألوان", "Allow switching dark/light theme and accent palettes.", "السماح بتغيير الوضع الداكن/الفاتح والألوان."),
    APPEARANCE_LANGUAGE("appearance_language", FeatureGroup.APPEARANCE, "Language Switcher", "تبديل اللغة", "Allow toggling between English and Arabic.", "السماح بالتبديل بين الإنجليزية والعربية."),
    APPEARANCE_AVATAR("appearance_avatar", FeatureGroup.APPEARANCE, "Profile Avatar Picker", "تغيير الصورة الشخصية", "Allow changing local profile icons and photos.", "السماح بتغيير أيقونة أو صورة الملف الشخصي.");

    companion object {
        fun defaultFlagsMap(): Map<String, Boolean> = entries.associate { it.key to true }
        fun byKey(key: String): AppFeatureFlag? = entries.firstOrNull { it.key == key }
    }
}

enum class EnforcementMode(val wire: String) {
    BLACKLIST("blacklist"),
    WHITELIST_ONLY("whitelist_only");

    companion object {
        fun fromWire(raw: String?): EnforcementMode =
            entries.firstOrNull { it.wire.equals(raw, ignoreCase = true) } ?: BLACKLIST
    }
}

enum class RuleType(val wire: String) {
    BLACKLIST("blacklist"),
    WHITELIST("whitelist");

    companion object {
        fun fromWire(raw: String?): RuleType =
            entries.firstOrNull { it.wire.equals(raw, ignoreCase = true) } ?: BLACKLIST
    }
}

enum class TargetType(val wire: String) {
    DEVICE_ID("device_id"),
    EMAIL("email"),
    USERNAME("username"),
    VERSION_CODE("version_code");

    companion object {
        fun fromWire(raw: String?): TargetType =
            entries.firstOrNull { it.wire.equals(raw, ignoreCase = true) } ?: DEVICE_ID
    }
}

enum class VersionMatchType(val wire: String) {
    AT_MOST("at_most"),
    EXACT("exact");

    companion object {
        fun fromWire(raw: String?): VersionMatchType =
            entries.firstOrNull { it.wire.equals(raw, ignoreCase = true) } ?: AT_MOST
    }
}

@Keep
@IgnoreExtraProperties
data class VersionFeatureOverride(
    val matchType: String = VersionMatchType.AT_MOST.wire,
    val versionCode: Int = 1,
    val disabledFeatures: List<String> = emptyList(),
    val note: String = ""
) {
    fun matches(installedVersionCode: Int): Boolean = when (VersionMatchType.fromWire(matchType)) {
        VersionMatchType.AT_MOST -> installedVersionCode <= versionCode
        VersionMatchType.EXACT -> installedVersionCode == versionCode
    }

    fun toMap(): Map<String, Any> = mapOf(
        "matchType" to VersionMatchType.fromWire(matchType).wire,
        "versionCode" to versionCode.coerceIn(1, 1_000_000).toLong(),
        "disabledFeatures" to disabledFeatures.distinct().take(AppFeatureFlag.entries.size),
        "note" to note.take(160)
    )

    companion object {
        fun fromMap(map: Map<*, *>): VersionFeatureOverride {
            val matchRaw = map["matchType"] as? String ?: VersionMatchType.AT_MOST.wire
            val ver = (map["versionCode"] as? Number)?.toInt() ?: 1
            val disabled = (map["disabledFeatures"] as? List<*>)
                ?.mapNotNull { it as? String }
                .orEmpty()
            val note = map["note"] as? String ?: ""
            return VersionFeatureOverride(
                matchType = VersionMatchType.fromWire(matchRaw).wire,
                versionCode = ver,
                disabledFeatures = disabled,
                note = note
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class AppPolicy(
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "LogicLab is temporarily under maintenance. Please check back soon.",
    val enforcementMode: String = EnforcementMode.BLACKLIST.wire,
    val minVersionCode: Int = 0,
    val updateMessage: String = "Please update LogicLab to continue using the app.",
    val latestVersionName: String = "",
    val latestVersionCode: Int = 0,
    val updateUrl: String = "",
    val featureFlags: Map<String, Boolean> = AppFeatureFlag.defaultFlagsMap(),
    val versionOverrides: List<VersionFeatureOverride> = emptyList(),
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(adminUid: String): Map<String, Any> = mapOf(
        "maintenanceMode" to maintenanceMode,
        "maintenanceMessage" to maintenanceMessage.take(400),
        "enforcementMode" to EnforcementMode.fromWire(enforcementMode).wire,
        "minVersionCode" to minVersionCode.coerceIn(0, 1_000_000).toLong(),
        "updateMessage" to updateMessage.take(400),
        "latestVersionName" to latestVersionName.trim().take(32),
        "latestVersionCode" to latestVersionCode.coerceIn(0, 1_000_000).toLong(),
        "updateUrl" to updateUrl.trim().take(300),
        "featureFlags" to normalizeFlags(featureFlags),
        "versionOverrides" to versionOverrides.take(40).map { it.toMap() },
        "updatedByUid" to adminUid,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(adminUid: String): Map<String, Any> = mapOf(
        "maintenanceMode" to maintenanceMode,
        "maintenanceMessage" to maintenanceMessage.take(400),
        "enforcementMode" to EnforcementMode.fromWire(enforcementMode).wire,
        "minVersionCode" to minVersionCode.coerceIn(0, 1_000_000).toLong(),
        "updateMessage" to updateMessage.take(400),
        "latestVersionName" to latestVersionName.trim().take(32),
        "latestVersionCode" to latestVersionCode.coerceIn(0, 1_000_000).toLong(),
        "updateUrl" to updateUrl.trim().take(300),
        "featureFlags" to normalizeFlags(featureFlags),
        "versionOverrides" to versionOverrides.take(40).map { it.toMap() },
        "updatedByUid" to adminUid,
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toCacheJson(): String {
        val root = JSONObject()
        root.put("maintenanceMode", maintenanceMode)
        root.put("maintenanceMessage", maintenanceMessage)
        root.put("enforcementMode", enforcementMode)
        root.put("minVersionCode", minVersionCode)
        root.put("updateMessage", updateMessage)
        root.put("latestVersionName", latestVersionName)
        root.put("latestVersionCode", latestVersionCode)
        root.put("updateUrl", updateUrl)
        val flagsObj = JSONObject()
        normalizeFlags(featureFlags).forEach { (k, v) -> flagsObj.put(k, v) }
        root.put("featureFlags", flagsObj)
        val overridesArr = JSONArray()
        versionOverrides.forEach { ov ->
            val o = JSONObject()
            o.put("matchType", ov.matchType)
            o.put("versionCode", ov.versionCode)
            o.put("note", ov.note)
            val disArr = JSONArray()
            ov.disabledFeatures.forEach { disArr.put(it) }
            o.put("disabledFeatures", disArr)
            overridesArr.put(o)
        }
        root.put("versionOverrides", overridesArr)
        return root.toString()
    }

    companion object {
        private fun normalizeFlags(raw: Map<String, Boolean>): Map<String, Boolean> {
            val result = AppFeatureFlag.defaultFlagsMap().toMutableMap()
            raw.forEach { (k, v) ->
                if (k.length in 1..64 && result.size < 80) {
                    result[k] = v
                }
            }
            return result
        }

        fun fromSnapshot(snap: DocumentSnapshot): AppPolicy {
            if (!snap.exists()) return AppPolicy()
            val data = snap.data ?: return AppPolicy()
            val rawFlags = (data["featureFlags"] as? Map<*, *>).orEmpty()
            val parsedFlags = AppFeatureFlag.defaultFlagsMap().toMutableMap()
            rawFlags.forEach { (k, v) ->
                if (k is String && v is Boolean) {
                    parsedFlags[k] = v
                }
            }
            val parsedOverrides = (data["versionOverrides"] as? List<*>)
                ?.mapNotNull { it as? Map<*, *> }
                ?.map { VersionFeatureOverride.fromMap(it) }
                .orEmpty()
            return AppPolicy(
                maintenanceMode = data["maintenanceMode"] as? Boolean ?: false,
                maintenanceMessage = data["maintenanceMessage"] as? String
                    ?: "LogicLab is temporarily under maintenance. Please check back soon.",
                enforcementMode = EnforcementMode.fromWire(data["enforcementMode"] as? String).wire,
                minVersionCode = (data["minVersionCode"] as? Number)?.toInt() ?: 0,
                updateMessage = data["updateMessage"] as? String
                    ?: "Please update LogicLab to continue using the app.",
                latestVersionName = (data["latestVersionName"] as? String).orEmpty().trim().take(32),
                latestVersionCode = (data["latestVersionCode"] as? Number)?.toInt()?.coerceIn(0, 1_000_000) ?: 0,
                updateUrl = (data["updateUrl"] as? String).orEmpty().trim().take(300),
                featureFlags = parsedFlags,
                versionOverrides = parsedOverrides,
                updatedByUid = data["updatedByUid"] as? String ?: "",
                createdAt = snap.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = snap.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }

        fun fromCacheJson(raw: String?): AppPolicy? {
            if (raw.isNullOrBlank()) return null
            return runCatching {
                val obj = JSONObject(raw)
                val flags = AppFeatureFlag.defaultFlagsMap().toMutableMap()
                val flagsObj = obj.optJSONObject("featureFlags")
                if (flagsObj != null) {
                    flagsObj.keys().forEach { k ->
                        flags[k] = flagsObj.optBoolean(k, true)
                    }
                }
                val overrides = mutableListOf<VersionFeatureOverride>()
                val arr = obj.optJSONArray("versionOverrides")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val dis = mutableListOf<String>()
                        val da = o.optJSONArray("disabledFeatures")
                        if (da != null) {
                            for (j in 0 until da.length()) {
                                val f = da.optString(j)
                                if (f.isNotBlank()) dis.add(f)
                            }
                        }
                        overrides.add(
                            VersionFeatureOverride(
                                matchType = o.optString("matchType", VersionMatchType.AT_MOST.wire),
                                versionCode = o.optInt("versionCode", 1),
                                disabledFeatures = dis,
                                note = o.optString("note", "")
                            )
                        )
                    }
                }
                AppPolicy(
                    maintenanceMode = obj.optBoolean("maintenanceMode", false),
                    maintenanceMessage = obj.optString("maintenanceMessage", ""),
                    enforcementMode = EnforcementMode.fromWire(obj.optString("enforcementMode")).wire,
                    minVersionCode = obj.optInt("minVersionCode", 0),
                    updateMessage = obj.optString("updateMessage", ""),
                    latestVersionName = obj.optString("latestVersionName", "").trim().take(32),
                    latestVersionCode = obj.optInt("latestVersionCode", 0).coerceIn(0, 1_000_000),
                    updateUrl = obj.optString("updateUrl", "").trim().take(300),
                    featureFlags = flags,
                    versionOverrides = overrides
                )
            }.getOrNull()
        }
    }
}

@Keep
@IgnoreExtraProperties
data class AccessRule(
    @DocumentId val id: String = "",
    val ruleType: String = RuleType.BLACKLIST.wire,
    val targetType: String = TargetType.DEVICE_ID.wire,
    val targetValue: String = "",
    val reason: String = "",
    val active: Boolean = true,
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun normalizedValue(): String = normalizeTargetValue(TargetType.fromWire(targetType), targetValue)

    fun matches(deviceId: String, email: String, username: String, versionCode: Int): Boolean {
        if (!active) return false
        val norm = normalizedValue()
        return when (TargetType.fromWire(targetType)) {
            TargetType.DEVICE_ID -> deviceId.isNotBlank() && deviceId.equals(norm, ignoreCase = true)
            TargetType.EMAIL -> email.isNotBlank() && email.trim().equals(norm, ignoreCase = true)
            TargetType.USERNAME -> username.isNotBlank() && username.trim().equals(norm, ignoreCase = true)
            TargetType.VERSION_CODE -> norm.toIntOrNull() == versionCode
        }
    }

    fun toCreateMap(adminUid: String): Map<String, Any> = mapOf(
        "ruleType" to RuleType.fromWire(ruleType).wire,
        "targetType" to TargetType.fromWire(targetType).wire,
        "targetValue" to normalizedValue().take(160),
        "reason" to reason.trim().take(240),
        "active" to active,
        "createdByUid" to adminUid,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "ruleType" to RuleType.fromWire(ruleType).wire,
        "targetType" to TargetType.fromWire(targetType).wire,
        "targetValue" to normalizedValue().take(160),
        "reason" to reason.trim().take(240),
        "active" to active,
        "updatedAt" to FieldValue.serverTimestamp()
    )

    companion object {
        fun fromSnapshot(snap: DocumentSnapshot): AccessRule? {
            if (!snap.exists()) return null
            val data = snap.data ?: return null
            return AccessRule(
                id = snap.id,
                ruleType = RuleType.fromWire(data["ruleType"] as? String).wire,
                targetType = TargetType.fromWire(data["targetType"] as? String).wire,
                targetValue = data["targetValue"] as? String ?: "",
                reason = data["reason"] as? String ?: "",
                active = data["active"] as? Boolean ?: true,
                createdByUid = data["createdByUid"] as? String ?: "",
                createdAt = snap.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = snap.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }

        fun toCacheJson(rules: List<AccessRule>): String {
            val arr = JSONArray()
            rules.forEach { r ->
                val obj = JSONObject()
                obj.put("id", r.id)
                obj.put("ruleType", r.ruleType)
                obj.put("targetType", r.targetType)
                obj.put("targetValue", r.targetValue)
                obj.put("reason", r.reason)
                obj.put("active", r.active)
                arr.put(obj)
            }
            return arr.toString()
        }

        fun fromCacheJson(raw: String?): List<AccessRule> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                val out = ArrayList<AccessRule>(arr.length())
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    out.add(
                        AccessRule(
                            id = o.optString("id", ""),
                            ruleType = RuleType.fromWire(o.optString("ruleType")).wire,
                            targetType = TargetType.fromWire(o.optString("targetType")).wire,
                            targetValue = o.optString("targetValue", ""),
                            reason = o.optString("reason", ""),
                            active = o.optBoolean("active", true)
                        )
                    )
                }
                out
            }.getOrDefault(emptyList())
        }
    }
}

@Keep
@IgnoreExtraProperties
data class DeviceRecord(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val email: String = "",
    val username: String = "",
    val versionName: String = "1.0",
    val versionCode: Int = 1,
    val platform: String = "Android",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val lastSeenAt: Timestamp? = null
) {
    companion object {
        fun fromSnapshot(snap: DocumentSnapshot): DeviceRecord? {
            if (!snap.exists()) return null
            val data = snap.data ?: return null
            return DeviceRecord(
                id = snap.id,
                ownerUid = data["ownerUid"] as? String ?: "",
                email = data["email"] as? String ?: "",
                username = data["username"] as? String ?: "",
                versionName = data["versionName"] as? String ?: "1.0",
                versionCode = (data["versionCode"] as? Number)?.toInt() ?: 1,
                platform = data["platform"] as? String ?: "Android",
                createdAt = snap.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                lastSeenAt = snap.getTimestamp("lastSeenAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class DevAdminRecord(
    @DocumentId val id: String = "",
    val email: String = "",
    val displayName: String = "",
    val addedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    companion object {
        fun fromSnapshot(snap: DocumentSnapshot): DevAdminRecord? {
            if (!snap.exists()) return null
            val data = snap.data ?: return null
            return DevAdminRecord(
                id = snap.id,
                email = data["email"] as? String ?: "",
                displayName = data["displayName"] as? String ?: "",
                addedByUid = data["addedByUid"] as? String ?: "",
                createdAt = snap.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

sealed interface AccessBlockReason {
    data object None : AccessBlockReason
    data class Maintenance(val message: String) : AccessBlockReason
    data class OutdatedVersion(val minVersionCode: Int, val message: String) : AccessBlockReason
    data class Blacklisted(val reason: String, val ruleId: String) : AccessBlockReason
    data class NotWhitelisted(val reason: String) : AccessBlockReason
}

fun isSafeUpdateUrl(rawUrl: String): Boolean {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty() || trimmed.length > 300) return false
    if (!trimmed.startsWith("https://", ignoreCase = true)) return false
    if (trimmed.any { it.isWhitespace() || it.isISOControl() }) return false
    return runCatching {
        val uri = java.net.URI(trimmed)
        uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
    }.getOrDefault(false)
}

data class EffectiveAppPolicy(
    val isDevAccount: Boolean = false,
    val blockReason: AccessBlockReason = AccessBlockReason.None,
    val disabledFeatures: Set<String> = emptySet(),
    val matchedWhitelist: Boolean = false,
    val syncedFromCloud: Boolean = false,
    val deviceId: String = "",
    val installedVersionCode: Int = 1,
    val installedVersionName: String = "1.0",
    val minVersionCode: Int = 0,
    val updateMessage: String = "",
    val latestVersionName: String = "",
    val latestVersionCode: Int = 0,
    val updateUrl: String = ""
) {
    val isBlocked: Boolean get() = blockReason !is AccessBlockReason.None

    val isForceUpdateRequired: Boolean
        get() = minVersionCode > 0 && installedVersionCode < minVersionCode

    val hasUpdateAvailable: Boolean
        get() = isForceUpdateRequired || (latestVersionCode > 0 && installedVersionCode < latestVersionCode)

    val safeUpdateUrl: String?
        get() = updateUrl.trim().takeIf { isSafeUpdateUrl(it) }

    val resolvedUpdateVersionLabel: String
        get() = when {
            latestVersionName.isNotBlank() -> {
                val clean = latestVersionName.trim().removePrefix("v").removePrefix("V")
                if (latestVersionCode > 0) "V$clean ($latestVersionCode)" else "V$clean"
            }
            latestVersionCode > 0 -> "code $latestVersionCode"
            minVersionCode > 0 -> "code $minVersionCode"
            else -> ""
        }

    fun isEnabled(flag: AppFeatureFlag): Boolean {
        if (isDevAccount) return true
        return flag.key !in disabledFeatures
    }
}

fun normalizeTargetValue(targetType: TargetType, raw: String): String {
    val trimmed = raw.trim()
    return when (targetType) {
        TargetType.DEVICE_ID -> trimmed.replace(Regex("[^a-zA-Z0-9_\\-]"), "").take(110)
        TargetType.EMAIL -> trimmed.lowercase().take(160)
        TargetType.USERNAME -> trimmed.lowercase().take(64)
        TargetType.VERSION_CODE -> trimmed.filter { it.isDigit() }.take(8)
    }
}

/**
 * Produces a Firestore-safe deterministic document ID matching `firestore.rules` regex checks.
 */
fun accessRuleDocId(targetType: TargetType, rawValue: String): String {
    val norm = normalizeTargetValue(targetType, rawValue)
    return when (targetType) {
        TargetType.DEVICE_ID -> "device_$norm"
        TargetType.VERSION_CODE -> "version_${norm.ifBlank { "0" }}"
        TargetType.USERNAME -> "username_${norm.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "user" }}"
        TargetType.EMAIL -> {
            val safe = norm.replace("@", "_at_").replace(".", "_dot_").replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            "email_${safe.take(115).ifBlank { "unknown" }}"
        }
    }
}

fun isBootstrapDevEmail(
    email: String?,
    isEmailVerified: Boolean,
    configuredDevEmail: String = BOOTSTRAP_DEV_EMAIL
): Boolean {
    val expected = configuredDevEmail.trim()
    val actual = email?.trim().orEmpty()
    return isEmailVerified && expected.isNotEmpty() && actual.equals(expected, ignoreCase = true)
}

/**
 * Pure deterministic policy evaluator shared by the app runtime and JVM unit tests.
 * Precedence:
 * 1. Verified Developer Bypass (prevents accidental lockout of the Dev Console)
 * 2. Whitelist Override (explicitly allows device/account/version)
 * 3. Blacklist Match (hard-blocks matching device/account/version)
 * 4. Whitelist-Only Enforcement (blocks everyone not matched by step 2)
 * 5. Minimum Version Gate (blocks older versionCode below policy.minVersionCode)
 * 6. Maintenance Mode (locks app with custom message)
 * 7. Global Feature Flags + Per-Version Disable Overrides
 */
object PolicyEvaluator {
    fun evaluate(
        policy: AppPolicy,
        rules: List<AccessRule>,
        deviceId: String,
        email: String,
        username: String,
        versionCode: Int,
        versionName: String,
        isDevAccount: Boolean,
        syncedFromCloud: Boolean
    ): EffectiveAppPolicy {
        if (isDevAccount) {
            return EffectiveAppPolicy(
                isDevAccount = true,
                blockReason = AccessBlockReason.None,
                disabledFeatures = emptySet(),
                matchedWhitelist = true,
                syncedFromCloud = syncedFromCloud,
                deviceId = deviceId,
                installedVersionCode = versionCode,
                installedVersionName = versionName,
                minVersionCode = policy.minVersionCode,
                updateMessage = policy.updateMessage,
                latestVersionName = policy.latestVersionName,
                latestVersionCode = policy.latestVersionCode,
                updateUrl = policy.updateUrl
            )
        }

        val matching = rules.filter { it.active && it.matches(deviceId, email, username, versionCode) }
        val whitelisted = matching.any { RuleType.fromWire(it.ruleType) == RuleType.WHITELIST }
        val blacklistMatch = matching.firstOrNull { RuleType.fromWire(it.ruleType) == RuleType.BLACKLIST }

        val blockReason = when {
            whitelisted -> AccessBlockReason.None
            blacklistMatch != null -> AccessBlockReason.Blacklisted(
                reason = blacklistMatch.reason.ifBlank { "This device or account has been restricted by the developer." },
                ruleId = blacklistMatch.id
            )
            EnforcementMode.fromWire(policy.enforcementMode) == EnforcementMode.WHITELIST_ONLY ->
                AccessBlockReason.NotWhitelisted(
                    reason = "Access is currently restricted to approved devices and accounts."
                )
            policy.minVersionCode > 0 && versionCode < policy.minVersionCode ->
                AccessBlockReason.OutdatedVersion(
                    minVersionCode = policy.minVersionCode,
                    message = policy.updateMessage.ifBlank { "Please update LogicLab to the latest version." }
                )
            policy.maintenanceMode ->
                AccessBlockReason.Maintenance(
                    message = policy.maintenanceMessage.ifBlank { "LogicLab is temporarily under maintenance." }
                )
            else -> AccessBlockReason.None
        }

        val disabled = mutableSetOf<String>()
        policy.featureFlags.forEach { (key, enabled) ->
            if (!enabled) disabled.add(key)
        }
        policy.versionOverrides.forEach { override ->
            if (override.matches(versionCode)) {
                disabled.addAll(override.disabledFeatures)
            }
        }

        return EffectiveAppPolicy(
            isDevAccount = false,
            blockReason = blockReason,
            disabledFeatures = disabled,
            matchedWhitelist = whitelisted,
            syncedFromCloud = syncedFromCloud,
            deviceId = deviceId,
            installedVersionCode = versionCode,
            installedVersionName = versionName,
            minVersionCode = policy.minVersionCode,
            updateMessage = policy.updateMessage,
            latestVersionName = policy.latestVersionName,
            latestVersionCode = policy.latestVersionCode,
            updateUrl = policy.updateUrl
        )
    }
}

val LocalEffectivePolicy = compositionLocalOf { EffectiveAppPolicy() }

fun featureDisabledToast(flag: AppFeatureFlag, isAr: Boolean): String =
    if (isAr) "تم تعطيل ميزة «${flag.labelAr}» من قِبل المطور"
    else "\"${flag.labelEn}\" is currently disabled by the developer"

