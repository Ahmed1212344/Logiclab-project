package com.legendAhmed.logiclab.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SyncLock
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.BuildConfig
import com.legendAhmed.logiclab.core.localization.LocalAppStrings
import com.legendAhmed.logiclab.ui.theme.OnlineGreen
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont

private data class ReleaseFeatureItem(
    val tag: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accent: Color
)

/**
 * Full-screen showcase highlighting all new features introduced in Logic LAB V3.8
 * (Authentication, Google Account & Cloud Sync update).
 */
@Composable
fun WhatsNewScreen(
    pal: Pal,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val s = LocalAppStrings.current
    val isAr = s.isArabic
    val cardShape = RoundedCornerShape(8.dp)

    val features = if (isAr) {
        listOf(
            ReleaseFeatureItem(
                tag = "AUTH",
                title = "تسجيل الدخول عبر Google والتحقق التلقائي",
                description = "تسجيل دخول فوري بحساب Google عبر Credential Manager و Firebase Auth مع تسجيل خروج آمن ونظيف من الإعدادات.",
                icon = Icons.Default.VerifiedUser,
                accent = pal.primary
            ),
            ReleaseFeatureItem(
                tag = "MIGRATE",
                title = "ترحيل الحسابات المحلية القديمة",
                description = "شاشة مخصصة للتحقق من الحسابات المحلية السابقة وربطها بحساب Google موثّق مع الحفاظ الكامل على المشاريع والأدوار.",
                icon = Icons.Default.SyncLock,
                accent = OnlineGreen
            ),
            ReleaseFeatureItem(
                tag = "SYNC",
                title = "مزامنة سحابية فورية عبر الأجهزة",
                description = "مزامنة ثنائية الاتجاه للملف الشخصي، اللقب، أيقونة الصورة، المظهر، اللغة، الشبكة، المشاريع، والفرق مع زر مزامنة يدوي وحالة مباشرة في الإعدادات.",
                icon = Icons.Default.CloudSync,
                accent = pal.primary
            ),
            ReleaseFeatureItem(
                tag = "SHARE",
                title = "رموز مشاركة واستيراد سحابية (8 أحرف)",
                description = "تصدير الدوائر برمز سحابي (XXXX-XXXX) لاستيرادها على أي جهاز آخر، مع حفظ احتياطي محلي ومهلات زمنية واضحة.",
                icon = Icons.Default.Share,
                accent = OnlineGreen
            ),
            ReleaseFeatureItem(
                tag = "TEAMS",
                title = "فرق العمل والدردشة السحابية المباشرة",
                description = "إنشاء الفرق والانضمام عبر رمز الدعوة وتحديث الأدوار وإدارة الحظر ومزامنة رسائل الفريق لحظياً عبر الأجهزة.",
                icon = Icons.Default.Groups,
                accent = pal.primary
            ),
            ReleaseFeatureItem(
                tag = "CLOUD OPS",
                title = "فحص التحديثات ولوحة تحكم المطور",
                description = "التحقق من التحديثات من الإعدادات، وبوابة الصيانة والتحديث الإلزامي، ولوحة المطور السحابية لإدارة الميزات والأجهزة وقواعد الوصول.",
                icon = Icons.Default.AdminPanelSettings,
                accent = pal.primary
            )
        )
    } else {
        listOf(
            ReleaseFeatureItem(
                tag = "AUTH",
                title = "Google Sign-In & Credential Manager",
                description = "One-tap Google authentication via Jetpack Credential Manager & Firebase Auth, automatic session restore, and clean Google Sign-Out from Settings.",
                icon = Icons.Default.VerifiedUser,
                accent = pal.primary
            ),
            ReleaseFeatureItem(
                tag = "MIGRATE",
                title = "Legacy Local Account Migration",
                description = "Dedicated verification screen upgrades pre-V3.8 local User & Organization accounts to verified Google accounts with all projects and roles preserved.",
                icon = Icons.Default.SyncLock,
                accent = OnlineGreen
            ),
            ReleaseFeatureItem(
                tag = "SYNC",
                title = "Cross-Device Cloud Sync",
                description = "Real-time Firestore sync across devices for profile, nickname, avatar icon, accent palette, theme, language, canvas grid, saved projects, and teams—with live status & manual Sync in Settings.",
                icon = Icons.Default.CloudSync,
                accent = pal.primary
            ),
            ReleaseFeatureItem(
                tag = "SHARE",
                title = "Cloud 8-Char Share & Import Codes",
                description = "Export circuits to cloud-backed XXXX-XXXX codes and import them from any signed-in device, with automatic local fallback and clear error reporting.",
                icon = Icons.Default.Share,
                accent = OnlineGreen
            ),
            ReleaseFeatureItem(
                tag = "TEAMS",
                title = "Cloud Teams & Real-Time Chat",
                description = "Cross-device team creation, invite-key enrollment, role moderation, ban enforcement, and synchronized team chat messages.",
                icon = Icons.Default.Groups,
                accent = pal.primary
            ),
            ReleaseFeatureItem(
                tag = "CLOUD OPS",
                title = "Update Checker & Developer Console",
                description = "In-app Check for Updates (V${BuildConfig.VERSION_NAME} / ${BuildConfig.VERSION_CODE}), maintenance & force-update access gates, and role-gated Developer Console for feature flags and access rules.",
                icon = Icons.Default.AdminPanelSettings,
                accent = pal.primary
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pal.bg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(pal.topBar)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("whats_new_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = s.backDesc,
                        tint = pal.ink
                    )
                }
                Spacer(Modifier.width(4.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (isAr) "ما الجديد في Logic LAB" else "What's New in Logic LAB",
                        color = pal.ink,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isAr) "تحديث المصادقة وحساب Google والسحابة" else "Authentication, Google Account & Cloud Updated",
                        color = pal.sub,
                        fontSize = 11.5.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(pal.primary.copy(alpha = 0.14f))
                        .border(1.dp, pal.primary.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "V${BuildConfig.VERSION_NAME}",
                        color = pal.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = TechMonoFont
                    )
                }
                Spacer(Modifier.width(8.dp))
            }
            HorizontalDivider(thickness = 1.dp, color = pal.border)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero release banner
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(pal.card)
                        .border(1.dp, pal.primary.copy(alpha = 0.55f), cardShape)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(pal.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Logic LAB V${BuildConfig.VERSION_NAME}",
                                color = pal.ink,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) "البناء ${BuildConfig.VERSION_CODE} · الإصدارات السابقة: V3.7 · V3.5.2 · V3.5 · V2.4"
                                else "Build ${BuildConfig.VERSION_CODE} · Previous: V3.7 · V3.5.2 · V3.5 · V2.4",
                                color = pal.sub,
                                fontSize = 11.sp,
                                fontFamily = if (isAr) null else TechMonoFont
                            )
                        }
                    }
                    Text(
                        text = if (isAr) {
                            "يربط هذا الإصدار Logic Lab بحساب Google و Cloud Firestore للمزامنة الفورية عبر الأجهزة ومشاركة رموز الدوائر والفرق السحابية وضوابط الوصول الآمنة."
                        } else {
                            "This release connects Logic Lab to Google Account authentication and Cloud Firestore for seamless cross-device sync, cloud circuit share codes, synchronized teams, and secure remote controls."
                        },
                        color = pal.sub,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }

                // Feature cards
                features.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .background(pal.card)
                            .border(1.dp, pal.border, cardShape)
                            .padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(item.accent.copy(alpha = 0.14f))
                                .border(1.dp, item.accent.copy(alpha = 0.4f), RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = item.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = item.tag,
                                    color = item.accent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = TechMonoFont,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(item.accent.copy(alpha = 0.12f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                                Text(
                                    text = item.title,
                                    color = pal.ink,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Text(
                                text = item.description,
                                color = pal.sub,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                // In-place upgrade note card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(pal.card)
                        .border(1.dp, pal.border, cardShape)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.SystemUpdate,
                        contentDescription = null,
                        tint = pal.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (isAr) {
                            "الترقية المباشرة تحفظ جميع مشاريعك المحلية، كما يقوم تسجيل الدخول عبر Google بمزامنتها تلقائياً عبر أجهزتك."
                        } else {
                            "In-place APK upgrades preserve all local projects, and signing in with Google automatically syncs them across your devices."
                        },
                        color = pal.sub,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                    shape = cardShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("whats_new_done_button")
                ) {
                    Text(
                        text = if (isAr) "تم · العودة" else "Done · Back",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
