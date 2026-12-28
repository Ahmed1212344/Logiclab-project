package com.legendAhmed.logiclab.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legendAhmed.logiclab.R
import com.legendAhmed.logiclab.core.localization.LocalAppStrings
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont

@Composable
fun SplashScreen(
    pal: Pal,
    onToggleLanguage: () -> Unit,
    onNewCircuit: () -> Unit,
    onOpenProject: () -> Unit,
    onOpenIcLibrary: () -> Unit,
    onExplore: () -> Unit,
    onOpenWhatsNew: () -> Unit = {}
) {
    val s = LocalAppStrings.current
    val cardShape = RoundedCornerShape(6.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pal.bg)
    ) {
        // Flat CAD Top App Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(pal.topBar)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(cardShape)
                        .background(colorResource(R.color.ic_launcher_background))
                        .border(1.dp, pal.border, cardShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.mipmap.ic_launcher_foreground),
                        contentDescription = s.appName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = 1.25f, scaleY = 1.25f)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        s.appName,
                        color = pal.ink,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        s.appSubtitle,
                        color = pal.sub,
                        fontSize = 11.5.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(cardShape)
                        .background(pal.card)
                        .border(1.dp, pal.border, cardShape)
                        .clickable(onClick = onToggleLanguage)
                        .padding(horizontal = 10.dp)
                        .testTag("splash_lang_toggle_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        s.quickLangBadge,
                        color = pal.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(6.dp))
                TextButton(
                    onClick = onExplore,
                    shape = cardShape,
                    modifier = Modifier.testTag("splash_skip_button")
                ) {
                    Text(s.skip, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            HorizontalDivider(thickness = 1.dp, color = pal.border)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Flat Overview Block
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(pal.card)
                    .border(1.dp, pal.border, cardShape)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    s.workbenchTag,
                    color = pal.primary,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (s.isArabic) null else TechMonoFont,
                    letterSpacing = 1.sp
                )
                Text(
                    s.workbenchDesc,
                    color = pal.sub,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }

            // Direct Workspace Actions
            Button(
                onClick = onNewCircuit,
                colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                shape = cardShape,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("welcome_new_circuit_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(s.newCircuit, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenProject,
                    border = BorderStroke(1.dp, pal.border),
                    shape = cardShape,
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = pal.card),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("welcome_open_project_button")
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, tint = pal.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.openProject, color = pal.ink, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onOpenIcLibrary,
                    border = BorderStroke(1.dp, pal.border),
                    shape = cardShape,
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = pal.card),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("welcome_ic_library_button")
                ) {
                    Icon(Icons.Default.Memory, contentDescription = null, tint = pal.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.icLibrary, color = pal.ink, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            OutlinedButton(
                onClick = onOpenWhatsNew,
                border = BorderStroke(1.dp, pal.primary.copy(alpha = 0.55f)),
                shape = cardShape,
                colors = ButtonDefaults.outlinedButtonColors(containerColor = pal.card),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("splash_whats_new_button")
            ) {
                Text(
                    text = "V3.8",
                    color = pal.primary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = TechMonoFont
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (s.isArabic) "ما الجديد: حساب Google والمزامنة السحابية"
                    else "What's New: Google Account & Cloud Sync",
                    color = pal.ink,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Technical Capability Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HighlightBadge(s.badge74xx, Icons.Default.Memory, pal, Modifier.weight(1f))
                HighlightBadge(s.badgeNodal, Icons.Default.Build, pal, Modifier.weight(1f))
                HighlightBadge(s.badgeTruthTables, Icons.Default.CheckCircle, pal, Modifier.weight(1f))
            }

            Spacer(Modifier.height(4.dp))

            // Guide Steps
            Text(
                s.quickGuide,
                color = pal.ink,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                s.quickGuideSub,
                color = pal.sub,
                fontSize = 12.5.sp
            )

            TutorialStepCard(
                step = "01",
                title = s.guide1Title,
                description = s.guide1Desc,
                icon = Icons.Default.Lock,
                pal = pal
            )
            TutorialStepCard(
                step = "02",
                title = s.guide2Title,
                description = s.guide2Desc,
                icon = Icons.Default.FolderOpen,
                pal = pal
            )
            TutorialStepCard(
                step = "03",
                title = s.guide3Title,
                description = s.guide3Desc,
                icon = Icons.Default.Memory,
                pal = pal
            )
            TutorialStepCard(
                step = "04",
                title = s.guide4Title,
                description = s.guide4Desc,
                icon = Icons.Default.Share,
                pal = pal
            )

            Spacer(Modifier.height(6.dp))

            // Primary navigation to Login screen
            Button(
                onClick = onExplore,
                colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                shape = cardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("explore_button")
            ) {
                Text(
                    s.explore,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = s.explore,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun HighlightBadge(label: String, icon: ImageVector, pal: Pal, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(6.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(pal.card)
            .border(1.dp, pal.border, shape)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = pal.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, color = pal.ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun TutorialStepCard(
    step: String,
    title: String,
    description: String,
    icon: ImageVector,
    pal: Pal
) {
    val shape = RoundedCornerShape(6.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(pal.card)
            .border(1.dp, pal.border, shape)
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(pal.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                step,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = TechMonoFont
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = pal.primary, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text(title, color = pal.ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
            Text(description, color = pal.sub, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}
