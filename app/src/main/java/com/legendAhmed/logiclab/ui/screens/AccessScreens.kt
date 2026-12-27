package com.legendAhmed.logiclab.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseUser
import com.legendAhmed.logiclab.core.localization.LocalAppStrings
import com.legendAhmed.logiclab.core.model.AccessBlockReason
import com.legendAhmed.logiclab.core.model.isSafeUpdateUrl
import com.legendAhmed.logiclab.data.GoogleSignInButton
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.LampOn
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont

/**
 * Interactive Google Sign-In gate required for cloud-synced remote controls and dev admin access.
 */
@Composable
fun GoogleAuthGateScreen(
    pal: Pal,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    onAuthSuccess: (FirebaseUser) -> Unit
) {
    val s = LocalAppStrings.current
    val isAr = s.isArabic
    val shape = RoundedCornerShape(8.dp)
    var authError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pal.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onToggleLanguage,
                border = BorderStroke(1.dp, pal.border),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.testTag("auth_gate_lang_toggle")
            ) {
                Text(s.quickLangBadge, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Spacer(Modifier.width(4.dp))
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("auth_gate_theme_toggle")
            ) {
                Icon(
                    imageVector = if (pal.dark) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = s.toggleThemeDesc,
                    tint = pal.ink
                )
            }
        }

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .clip(shape)
                    .background(pal.card)
                    .border(1.dp, pal.border, shape)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(pal.primary.copy(alpha = 0.14f))
                        .border(1.dp, pal.primary, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = pal.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = if (isAr) "تسجيل الدخول إلى LogicLab" else "Sign in to LogicLab",
                    color = pal.ink,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isAr) {
                        "سجّل الدخول بحساب Google لمزامنة إعدادات الميزات والتحقق من حالة جهازك والوصول إلى لوحة المطوّر للحسابات المصرح لها."
                    } else {
                        "Sign in with Google to sync live feature controls, verify device access, and unlock the Developer Console for authorized accounts."
                    },
                    color = pal.sub,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(22.dp))
                GoogleSignInButton(
                    label = if (isAr) "المتابعة باستخدام Google" else "Sign in with Google",
                    pal = pal,
                    onAuthSuccess = { user ->
                        authError = null
                        onAuthSuccess(user)
                    },
                    onAuthError = { msg -> authError = msg }
                )
                if (!authError.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = authError!!,
                        color = Danger,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(Danger.copy(alpha = 0.1f))
                            .border(1.dp, Danger.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .padding(10.dp)
                    )
                }
            }
        }
    }
}

/**
 * Full-screen restriction barrier displayed when a device/account/version is blocked,
 * outdated, or in maintenance mode.
 */
@Composable
fun AccessRestrictedScreen(
    reason: AccessBlockReason,
    deviceId: String,
    versionName: String,
    versionCode: Int,
    updateUrl: String = "",
    pal: Pal,
    onRetry: () -> Unit,
    onSignOut: () -> Unit
) {
    val s = LocalAppStrings.current
    val isAr = s.isArabic
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val shape = RoundedCornerShape(8.dp)

    val (icon, accent, title, message) = when (reason) {
        is AccessBlockReason.Maintenance -> Quad(
            Icons.Default.Build,
            LampOn,
            if (isAr) "التطبيق قيد الصيانة" else "Maintenance Mode",
            reason.message
        )
        is AccessBlockReason.OutdatedVersion -> Quad(
            Icons.Default.SystemUpdate,
            LampOn,
            if (isAr) "يلزم تحديث التطبيق" else "Update Required",
            "${reason.message}\n" + if (isAr) {
                "الحد الأدنى للإصدار: ${reason.minVersionCode}"
            } else {
                "Minimum version code: ${reason.minVersionCode}"
            }
        )
        is AccessBlockReason.Blacklisted -> Quad(
            Icons.Default.Block,
            Danger,
            if (isAr) "تم تقييد الوصول" else "Access Restricted",
            reason.reason
        )
        is AccessBlockReason.NotWhitelisted -> Quad(
            Icons.Default.Lock,
            Danger,
            if (isAr) "غير مصرح لهذا الجهاز" else "Not on Whitelist",
            reason.reason
        )
        AccessBlockReason.None -> Quad(Icons.Default.Lock, pal.primary, "", "")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pal.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .clip(shape)
                .background(pal.card)
                .border(1.dp, accent.copy(alpha = 0.65f), shape)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .border(1.dp, accent, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(32.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(title, color = pal.ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(
                text = message,
                color = pal.sub,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(pal.bg)
                    .border(1.dp, pal.border, RoundedCornerShape(6.dp))
                    .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (isAr) "معرّف الجهاز" else "Device Install ID",
                        color = pal.sub,
                        fontSize = 11.sp
                    )
                    Text(
                        deviceId,
                        color = pal.ink,
                        fontSize = 12.5.sp,
                        fontFamily = TechMonoFont,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "v$versionName ($versionCode)",
                        color = pal.sub,
                        fontSize = 11.sp,
                        fontFamily = TechMonoFont
                    )
                }
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(deviceId))
                        Toast.makeText(
                            ctx,
                            if (isAr) "تم نسخ معرّف الجهاز" else "Copied device ID",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.testTag("restricted_copy_device_id")
                ) {
                    Icon(
                        Icons.Default.ContentCopy,
                        contentDescription = if (isAr) "نسخ معرّف الجهاز" else "Copy device ID",
                        tint = pal.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            val safeUrl = updateUrl.trim().takeIf { isSafeUpdateUrl(it) }
            if (reason is AccessBlockReason.OutdatedVersion && safeUrl != null) {
                Button(
                    onClick = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            ctx.startActivity(intent)
                        }.onFailure {
                            Toast.makeText(
                                ctx,
                                if (isAr) "تعذّر فتح المتصفح لرابط التحديث" else "Could not open browser for update link",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LampOn, contentColor = Color(0xFF1A1400)),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("restricted_download_update")
                ) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isAr) "تنزيل التحديث (GitHub)" else "Download Update (GitHub)",
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(10.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onSignOut,
                    border = BorderStroke(1.dp, pal.border),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("restricted_sign_out")
                ) {
                    Text(if (isAr) "تبديل الحساب" else "Sign Out", color = pal.ink, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = pal.primary, contentColor = Color.White),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("restricted_retry")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isAr) "تحديث" else "Retry", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Forced migration screen shown for any pre-Firebase local account.
 * Users must verify and link a Firebase Google account to regain access
 * while preserving all local projects, role, organization, teams, and settings.
 */
@Composable
fun LegacyMigrationScreen(
    username: String,
    existingEmail: String,
    roleLabel: String,
    projectCount: Int,
    pal: Pal,
    errorMessage: String?,
    currentVerifiedEmail: String? = null,
    onUseCurrentGoogleAccount: (() -> Unit)? = null,
    onAuthVerified: (FirebaseUser) -> Unit,
    onAuthError: (String) -> Unit,
    onSignOutAccount: () -> Unit,
    onContinueAsGuest: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val s = LocalAppStrings.current
    val isAr = s.isArabic
    val shape = RoundedCornerShape(8.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pal.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onToggleLanguage,
                border = BorderStroke(1.dp, pal.border),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.height(48.dp).testTag("migration_lang_toggle")
            ) {
                Text(s.quickLangBadge, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Spacer(Modifier.width(4.dp))
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("migration_theme_toggle")
            ) {
                Icon(
                    imageVector = if (pal.dark) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = s.toggleThemeDesc,
                    tint = pal.ink
                )
            }
        }

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .clip(shape)
                    .background(pal.card)
                    .border(1.dp, LampOn.copy(alpha = 0.7f), shape)
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(LampOn.copy(alpha = 0.14f))
                        .border(1.dp, LampOn, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = LampOn,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = if (isAr) "ترحيل الحساب المحلي مطلوب" else "Account Verification Required",
                    color = pal.ink,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isAr) {
                        "تم إنشاء هذا الحساب قبل تفعيل Firebase. اربط حساب Google موثّق للاستمرار مع الاحتفاظ بجميع مشاريعك وفرقك وإعداداتك كما هي."
                    } else {
                        "This local account was created before Firebase verification. Link a verified Google account to continue—all your local projects, role, teams, and settings will be preserved."
                    },
                    color = pal.sub,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(pal.bg)
                        .border(1.dp, pal.border, RoundedCornerShape(6.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isAr) "اسم المستخدم" else "Local Account", color = pal.sub, fontSize = 11.5.sp)
                        Text(username, color = pal.ink, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, fontFamily = TechMonoFont)
                    }
                    if (existingEmail.isNotBlank()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isAr) "البريد السابق" else "Old Email", color = pal.sub, fontSize = 11.5.sp)
                            Text(existingEmail, color = pal.ink, fontSize = 12.sp, fontFamily = TechMonoFont)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isAr) "الدور" else "Role", color = pal.sub, fontSize = 11.5.sp)
                        Text(roleLabel, color = pal.primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isAr) "المشاريع المحفوظة" else "Saved Projects", color = pal.sub, fontSize = 11.5.sp)
                        Text(
                            projectCount.toString(),
                            color = pal.ink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = TechMonoFont
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                if (!currentVerifiedEmail.isNullOrBlank() && onUseCurrentGoogleAccount != null) {
                    Button(
                        onClick = onUseCurrentGoogleAccount,
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = pal.primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("migration_use_current_google_button")
                    ) {
                        Text(
                            text = if (isAr) {
                                "الربط والمتابعة بـ $currentVerifiedEmail"
                            } else {
                                "Link & Continue as $currentVerifiedEmail"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }
                GoogleSignInButton(
                    label = if (!currentVerifiedEmail.isNullOrBlank()) {
                        if (isAr) "اختيار حساب Google آخر" else "Choose Another Google Account"
                    } else {
                        if (isAr) "توثيق وترحيل عبر Google (Firebase)" else "Verify & Migrate with Google"
                    },
                    pal = pal,
                    onAuthSuccess = onAuthVerified,
                    onAuthError = onAuthError
                )
                if (!errorMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = errorMessage,
                        color = Danger,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(Danger.copy(alpha = 0.1f))
                            .border(1.dp, Danger.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .padding(10.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSignOutAccount,
                        border = BorderStroke(1.dp, pal.border),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("migration_sign_out_button")
                    ) {
                        Text(
                            if (isAr) "تبديل الحساب" else "Switch Account",
                            color = pal.ink,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    OutlinedButton(
                        onClick = onContinueAsGuest,
                        border = BorderStroke(1.dp, pal.border),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("migration_guest_button")
                    ) {
                        Text(
                            if (isAr) "متابعة كضيف" else "Guest Mode",
                            color = pal.primary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
