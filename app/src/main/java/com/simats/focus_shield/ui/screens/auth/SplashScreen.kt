package com.simats.focus_shield.ui.screens.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.focus_shield.ui.theme.FocusCyan
import com.simats.focus_shield.ui.theme.ObsidianBg
import com.simats.focus_shield.ui.theme.ShieldBlue
import com.simats.focus_shield.ui.theme.TextPrimary
import com.simats.focus_shield.ui.theme.TextSecondary
import com.simats.focus_shield.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    viewModel: AuthViewModel,
    onNavigateToDashboard: () -> Unit,
    onNavigateToOnboarding: () -> Unit
) {
    val token = viewModel.sessionToken.collectAsState()

    // Splash Glowing Fade-In Anim
    val scale = remember { Animatable(0.3f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(key1 = true) {
        viewModel.clearErrors()
        // Run animation sequences
        alpha.animateTo(1f, animationSpec = tween(1200))
        scale.animateTo(1f, animationSpec = tween(800))
        
        delay(1500) // Delay to display brand identity
        
        if (!token.value.isNullOrBlank()) {
            onNavigateToDashboard()
        } else {
            onNavigateToOnboarding()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.alpha(alpha.value)
        ) {
            // Premium Vector Shield Draw
            Box(
                modifier = Modifier.size(150.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    val shieldPath = Path().apply {
                        moveTo(width * 0.5f, height * 0.1f)
                        cubicTo(
                            width * 0.85f, height * 0.1f,
                            width * 0.9f, height * 0.15f,
                            width * 0.9f, height * 0.45f
                        )
                        cubicTo(
                            width * 0.9f, height * 0.75f,
                            width * 0.65f, height * 0.95f,
                            width * 0.5f, height * 0.95f
                        )
                        cubicTo(
                            width * 0.35f, height * 0.95f,
                            width * 0.1f, height * 0.75f,
                            width * 0.1f, height * 0.45f
                        )
                        cubicTo(
                            width * 0.1f, height * 0.15f,
                            width * 0.15f, height * 0.1f,
                            width * 0.5f, height * 0.1f
                        )
                        close()
                    }

                    // Neon Cyan Glow Path background
                    drawPath(
                        path = shieldPath,
                        brush = Brush.linearGradient(
                            colors = listOf(FocusCyan, ShieldBlue),
                            start = Offset(0f, 0f),
                            end = Offset(width, height)
                        ),
                        style = Stroke(width = 8f)
                    )

                    // Shield Core Inner Core Fill
                    drawPath(
                        path = shieldPath,
                        brush = Brush.radialGradient(
                            colors = listOf(FocusCyan.copy(alpha = 0.15f), Color.Transparent),
                            center = Offset(width * 0.5f, height * 0.5f),
                            radius = width * 0.4f
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "FOCUS SHIELD",
                color = TextPrimary,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 4.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Secure your focus, protect your flow",
                color = TextSecondary,
                fontSize = 14.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
