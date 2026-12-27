package com.legendAhmed.logiclab

import com.legendAhmed.logiclab.core.model.GUEST_MAX_PROJECTS
import com.legendAhmed.logiclab.core.model.LoginResult
import com.legendAhmed.logiclab.core.model.UserAccount
import com.legendAhmed.logiclab.core.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountMigrationTest {

    @Test
    fun legacyLocalAccountRequiresMigration() {
        val legacy = UserAccount(
            username = "old_user",
            email = "old@example.com",
            password = "hash",
            role = UserRole.USER
        )
        assertTrue(legacy.isLegacyUnverified())

        val uidOnlyUnverified = legacy.copy(firebaseUid = "uid_123", emailVerified = false)
        assertTrue(uidOnlyUnverified.isLegacyUnverified())

        val verifiedWithoutUid = legacy.copy(firebaseUid = "", emailVerified = true)
        assertTrue(verifiedWithoutUid.isLegacyUnverified())
    }

    @Test
    fun verifiedFirebaseLinkedAccountDoesNotRequireMigration() {
        val verified = UserAccount(
            username = "modern_user",
            email = "modern@example.com",
            password = "hash",
            role = UserRole.USER,
            firebaseUid = "uid_verified_1",
            emailVerified = true,
            authProvider = "firebase_linked"
        )
        assertFalse(verified.isLegacyUnverified())
    }

    @Test
    fun migrationRequiredResultCarriesOriginalAccount() {
        val acct = UserAccount(username = "legacy_org", email = "org@example.com", password = "hash", role = UserRole.ORGANIZATION)
        val result: LoginResult = LoginResult.MigrationRequired(acct)
        assertTrue(result is LoginResult.MigrationRequired)
        assertEquals("legacy_org", (result as LoginResult.MigrationRequired).account.username)
        assertEquals(2, GUEST_MAX_PROJECTS)
    }

    @Test
    fun displayNamePrefersCustomNicknameThenGoogleThenUsername() {
        val base = UserAccount(username = "ahmed_user", email = "a@example.com", password = "hash")
        assertEquals("ahmed_user", base.displayName(null))
        assertEquals("Ahmed Google", base.displayName("Ahmed Google"))
        assertEquals("Legend", base.copy(nickname = "Legend").displayName("Ahmed Google"))
    }
}
