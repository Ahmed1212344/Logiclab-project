package com.legendAhmed.logiclab

import com.legendAhmed.logiclab.core.model.AccessBlockReason
import com.legendAhmed.logiclab.core.model.AccessRule
import com.legendAhmed.logiclab.core.model.AppFeatureFlag
import com.legendAhmed.logiclab.core.model.AppPolicy
import com.legendAhmed.logiclab.core.model.EnforcementMode
import com.legendAhmed.logiclab.core.model.PolicyEvaluator
import com.legendAhmed.logiclab.core.model.RuleType
import com.legendAhmed.logiclab.core.model.TargetType
import com.legendAhmed.logiclab.core.model.VersionFeatureOverride
import com.legendAhmed.logiclab.core.model.VersionMatchType
import com.legendAhmed.logiclab.core.model.EffectiveAppPolicy
import com.legendAhmed.logiclab.core.model.accessRuleDocId
import com.legendAhmed.logiclab.core.model.isBootstrapDevEmail
import com.legendAhmed.logiclab.core.model.isSafeUpdateUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PolicyEvaluatorTest {

    @Test
    fun devAccountAlwaysBypassesBlocksAndDisabledFlags() {
        val policy = AppPolicy(
            maintenanceMode = true,
            enforcementMode = EnforcementMode.WHITELIST_ONLY.wire,
            minVersionCode = 999,
            featureFlags = AppFeatureFlag.entries.associate { it.key to false }
        )
        val blacklist = listOf(
            AccessRule(
                id = "device_d_test",
                ruleType = RuleType.BLACKLIST.wire,
                targetType = TargetType.DEVICE_ID.wire,
                targetValue = "d_test",
                active = true
            )
        )
        val result = PolicyEvaluator.evaluate(
            policy = policy,
            rules = blacklist,
            deviceId = "d_test",
            email = "dev@example.com",
            username = "ahmed",
            versionCode = 1,
            versionName = "1.0",
            isDevAccount = true,
            syncedFromCloud = true
        )
        assertTrue(result.isDevAccount)
        assertFalse(result.isBlocked)
        assertTrue(result.isEnabled(AppFeatureFlag.FULL_MODE))
        assertTrue(result.isEnabled(AppFeatureFlag.PROJECTS_CREATE))
    }

    @Test
    fun whitelistOverridesBlacklistMaintenanceAndMinVersion() {
        val policy = AppPolicy(
            maintenanceMode = true,
            enforcementMode = EnforcementMode.WHITELIST_ONLY.wire,
            minVersionCode = 50
        )
        val rules = listOf(
            AccessRule(
                id = "device_d_abc",
                ruleType = RuleType.BLACKLIST.wire,
                targetType = TargetType.DEVICE_ID.wire,
                targetValue = "d_abc",
                reason = "Old ban",
                active = true
            ),
            AccessRule(
                id = "email_vip_at_example_dot_com",
                ruleType = RuleType.WHITELIST.wire,
                targetType = TargetType.EMAIL.wire,
                targetValue = "vip@example.com",
                active = true
            )
        )
        val result = PolicyEvaluator.evaluate(
            policy = policy,
            rules = rules,
            deviceId = "d_abc",
            email = "VIP@example.com",
            username = "vip",
            versionCode = 2,
            versionName = "1.0",
            isDevAccount = false,
            syncedFromCloud = true
        )
        assertFalse(result.isBlocked)
        assertTrue(result.matchedWhitelist)
    }

    @Test
    fun blacklistByVersionCodeBlocksMatchingPhone() {
        val policy = AppPolicy()
        val rules = listOf(
            AccessRule(
                id = "version_3",
                ruleType = RuleType.BLACKLIST.wire,
                targetType = TargetType.VERSION_CODE.wire,
                targetValue = "3",
                reason = "Broken release",
                active = true
            )
        )
        val blocked = PolicyEvaluator.evaluate(
            policy = policy,
            rules = rules,
            deviceId = "d_123",
            email = "u@example.com",
            username = "alice",
            versionCode = 3,
            versionName = "1.3",
            isDevAccount = false,
            syncedFromCloud = true
        )
        assertTrue(blocked.blockReason is AccessBlockReason.Blacklisted)
        assertEquals("Broken release", (blocked.blockReason as AccessBlockReason.Blacklisted).reason)

        val allowed = PolicyEvaluator.evaluate(
            policy = policy,
            rules = rules,
            deviceId = "d_123",
            email = "u@example.com",
            username = "alice",
            versionCode = 4,
            versionName = "1.4",
            isDevAccount = false,
            syncedFromCloud = true
        )
        assertFalse(allowed.isBlocked)
    }

    @Test
    fun whitelistOnlyModeBlocksUnlistedUsers() {
        val policy = AppPolicy(enforcementMode = EnforcementMode.WHITELIST_ONLY.wire)
        val result = PolicyEvaluator.evaluate(
            policy = policy,
            rules = emptyList(),
            deviceId = "d_unknown",
            email = "stranger@example.com",
            username = "stranger",
            versionCode = 5,
            versionName = "1.5",
            isDevAccount = false,
            syncedFromCloud = true
        )
        assertTrue(result.blockReason is AccessBlockReason.NotWhitelisted)
    }

    @Test
    fun versionOverridesDisableFeaturesOnlyForOlderVersions() {
        val policy = AppPolicy(
            featureFlags = AppFeatureFlag.defaultFlagsMap().toMutableMap().apply {
                put(AppFeatureFlag.TEAMS_CHAT.key, false)
            },
            versionOverrides = listOf(
                VersionFeatureOverride(
                    matchType = VersionMatchType.AT_MOST.wire,
                    versionCode = 3,
                    disabledFeatures = listOf(AppFeatureFlag.FULL_MODE.key, AppFeatureFlag.SHARE_EXPORT_KEY.key)
                ),
                VersionFeatureOverride(
                    matchType = VersionMatchType.EXACT.wire,
                    versionCode = 5,
                    disabledFeatures = listOf(AppFeatureFlag.PROJECTS_RENAME.key)
                )
            )
        )
        val oldVer = PolicyEvaluator.evaluate(policy, emptyList(), "d1", "a@b.com", "a", 2, "1.0", false, true)
        assertFalse(oldVer.isEnabled(AppFeatureFlag.TEAMS_CHAT))
        assertFalse(oldVer.isEnabled(AppFeatureFlag.FULL_MODE))
        assertFalse(oldVer.isEnabled(AppFeatureFlag.SHARE_EXPORT_KEY))
        assertTrue(oldVer.isEnabled(AppFeatureFlag.PROJECTS_RENAME))

        val exactVer = PolicyEvaluator.evaluate(policy, emptyList(), "d1", "a@b.com", "a", 5, "1.5", false, true)
        assertFalse(exactVer.isEnabled(AppFeatureFlag.TEAMS_CHAT))
        assertTrue(exactVer.isEnabled(AppFeatureFlag.FULL_MODE))
        assertFalse(exactVer.isEnabled(AppFeatureFlag.PROJECTS_RENAME))
    }

    @Test
    fun minVersionGateAndMaintenanceOrder() {
        val policy = AppPolicy(minVersionCode = 10, maintenanceMode = true, updateMessage = "Upgrade now")
        val outdated = PolicyEvaluator.evaluate(policy, emptyList(), "d1", "a@b.com", "a", 9, "1.0", false, true)
        assertTrue(outdated.blockReason is AccessBlockReason.OutdatedVersion)

        val maint = PolicyEvaluator.evaluate(policy, emptyList(), "d1", "a@b.com", "a", 10, "2.0", false, true)
        assertTrue(maint.blockReason is AccessBlockReason.Maintenance)
    }

    @Test
    fun deterministicRuleDocIdsAndBootstrapDevCheck() {
        assertEquals("device_d_1234abcd", accessRuleDocId(TargetType.DEVICE_ID, "d_1234abcd"))
        assertEquals("version_7", accessRuleDocId(TargetType.VERSION_CODE, "v7"))
        assertEquals("username_ahmed_ali", accessRuleDocId(TargetType.USERNAME, "  Ahmed Ali "))
        assertEquals("email_dev_at_example_dot_com", accessRuleDocId(TargetType.EMAIL, "Dev@example.com"))

        assertTrue(isBootstrapDevEmail("dev@example.com", isEmailVerified = true, configuredDevEmail = "dev@example.com"))
        assertTrue(isBootstrapDevEmail("DEV@EXAMPLE.COM", isEmailVerified = true, configuredDevEmail = "dev@example.com"))
        assertFalse(isBootstrapDevEmail("dev@example.com", isEmailVerified = false, configuredDevEmail = "dev@example.com"))
        assertFalse(isBootstrapDevEmail("other@example.com", isEmailVerified = true, configuredDevEmail = "dev@example.com"))
        assertFalse(isBootstrapDevEmail("", isEmailVerified = true, configuredDevEmail = ""))
        assertFalse(isBootstrapDevEmail("dev@example.com", isEmailVerified = true, configuredDevEmail = ""))
    }

    @Test
    fun updateUrlValidationAcceptsOnlySafeHttpsUrls() {
        assertTrue(isSafeUpdateUrl("https://github.com/legendAhmed/logiclab/releases/latest"))
        assertTrue(isSafeUpdateUrl("  https://example.com/app.apk  "))
        assertFalse(isSafeUpdateUrl(""))
        assertFalse(isSafeUpdateUrl("http://github.com/legendAhmed/logiclab/releases/latest"))
        assertFalse(isSafeUpdateUrl("javascript:alert(1)"))
        assertFalse(isSafeUpdateUrl("file:///sdcard/app.apk"))
        assertFalse(isSafeUpdateUrl("intent://github.com/foo#Intent;end"))
        assertFalse(isSafeUpdateUrl("https://"))
        assertFalse(isSafeUpdateUrl("https://example.com/" + "a".repeat(300)))
    }

    @Test
    fun effectivePolicyExposesUpdateMetadataAndAvailability() {
        val policy = AppPolicy(
            minVersionCode = 30800,
            latestVersionName = "3.9",
            latestVersionCode = 30900,
            updateUrl = "https://github.com/legendAhmed/logiclab/releases/latest",
            updateMessage = "New gates added"
        )
        val outdated = PolicyEvaluator.evaluate(
            policy = policy,
            rules = emptyList(),
            deviceId = "d1",
            email = "a@b.com",
            username = "a",
            versionCode = 30700,
            versionName = "3.7",
            isDevAccount = false,
            syncedFromCloud = true
        )
        assertTrue(outdated.isForceUpdateRequired)
        assertTrue(outdated.hasUpdateAvailable)
        assertEquals("V3.9 (30900)", outdated.resolvedUpdateVersionLabel)
        assertEquals("https://github.com/legendAhmed/logiclab/releases/latest", outdated.safeUpdateUrl)

        val optionalUpdate = PolicyEvaluator.evaluate(
            policy = policy,
            rules = emptyList(),
            deviceId = "d1",
            email = "a@b.com",
            username = "a",
            versionCode = 30800,
            versionName = "3.8",
            isDevAccount = false,
            syncedFromCloud = true
        )
        assertFalse(optionalUpdate.isForceUpdateRequired)
        assertTrue(optionalUpdate.hasUpdateAvailable)

        val upToDate = PolicyEvaluator.evaluate(
            policy = policy,
            rules = emptyList(),
            deviceId = "d1",
            email = "a@b.com",
            username = "a",
            versionCode = 30900,
            versionName = "3.9",
            isDevAccount = false,
            syncedFromCloud = true
        )
        assertFalse(upToDate.hasUpdateAvailable)
    }
}
