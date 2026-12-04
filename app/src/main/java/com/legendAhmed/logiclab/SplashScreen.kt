package com.legendAhmed.logiclab

import android.widget.ImageView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.legendAhmed.logiclab.ui.theme.Pal

@Composable
fun SplashScreen(pal: Pal, onExplore: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val pulse = rememberInfiniteTransition(label = "splash_pulse")
    val iconScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "icon_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pal.bg)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = onExplore,
                modifier = Modifier.testTag("splash_skip_button")
            ) {
                Text("Skip", color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        // 1. App Icon & Description Hero Card
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { -24 }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(pal.brand)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .scale(iconScale)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(2.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        factory = { ctx ->
                            ImageView(ctx).apply {
                                setImageResource(R.mipmap.ic_launcher)
                                scaleType = ImageView.ScaleType.CENTER_CROP
                            }
                        },
                        modifier = Modifier
                            .size(78.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    "Logic Lab",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Interactive Digital & Analog Circuit Simulator",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Build real 14-pin 74xx logic circuits, test feedback latches, generate live truth tables, and simulate analog voltage and current with resistors, diodes, and transistors—all directly on your device.",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Feature highlights strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HighlightBadge("74xx ICs", Icons.Default.Memory, pal, Modifier.weight(1f))
            HighlightBadge("Nodal Analog", Icons.Default.Build, pal, Modifier.weight(1f))
            HighlightBadge("Truth Tables", Icons.Default.CheckCircle, pal, Modifier.weight(1f))
        }

        Spacer(Modifier.height(22.dp))

        // 2. Step-by-step Tutorial Section
        Text(
            "How to Get Started",
            color = pal.ink,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Scroll through this quick guide before exploring your workspace.",
            color = pal.sub,
            fontSize = 13.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))

        TutorialStepCard(
            step = "1",
            title = "Sign In or Create an Account",
            description = "Pick User or Organization role, verify your email with OTP, and sign in with your username or email. Organization owners can provision Emp# accounts and control all permissions in Settings.",
            icon = Icons.Default.Lock,
            pal = pal
        )
        Spacer(Modifier.height(12.dp))
        TutorialStepCard(
            step = "2",
            title = "Create or Import a Project",
            description = "Tap '+ New project' to start on an empty canvas, pick a ready-made lesson template, or tap '+ Import project' to load a circuit using an 8-character key (XXXX-XXXX) or a local file.",
            icon = Icons.Default.FolderOpen,
            pal = pal
        )
        Spacer(Modifier.height(12.dp))
        TutorialStepCard(
            step = "3",
            title = "Wire, Copy & Simulate",
            description = "Use Move to drag components and flip switches, Pan to draw wires between pins, and hold any component to Copy or hold empty space to Paste. Tap Table for instant truth tables.",
            icon = Icons.Default.Memory,
            pal = pal
        )
        Spacer(Modifier.height(12.dp))
        TutorialStepCard(
            step = "4",
            title = "Customize & Share Anywhere",
            description = "Tap your profile badge to switch color palettes, Light/Dark mode, or choose between In-App and External device storage. Use Share in the editor to export with a key or file.",
            icon = Icons.Default.Share,
            pal = pal
        )

        Spacer(Modifier.height(24.dp))

        // End of Splash CTA: Explore
        Button(
            onClick = onExplore,
            colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("explore_button")
        ) {
            Text(
                "Explore",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Explore Logic Lab",
                tint = Color.White
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun HighlightBadge(label: String, icon: ImageVector, pal: Pal, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(pal.card)
            .border(1.dp, pal.grid, shape)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = pal.primary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(6.dp))
        Text(label, color = pal.ink, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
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
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(pal.card)
            .border(1.dp, pal.grid, shape)
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(pal.brand),
            contentAlignment = Alignment.Center
        ) {
            Text(step, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = pal.primary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(title, color = pal.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(5.dp))
            Text(description, color = pal.sub, fontSize = 12.5.sp, lineHeight = 18.sp)
        }
    }
}
