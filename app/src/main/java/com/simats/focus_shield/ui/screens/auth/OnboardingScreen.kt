package com.simats.focus_shield.ui.screens.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.focus_shield.ui.components.GradientButton
import com.simats.focus_shield.ui.theme.BgDarkBottom
import com.simats.focus_shield.ui.theme.BgDarkTop
import com.simats.focus_shield.ui.theme.FocusCyan
import com.simats.focus_shield.ui.theme.IconBgCyan
import com.simats.focus_shield.ui.theme.IconBgGreen
import com.simats.focus_shield.ui.theme.IconBgOrange
import com.simats.focus_shield.ui.theme.IconBgPink
import com.simats.focus_shield.ui.theme.TextPrimary
import com.simats.focus_shield.ui.theme.TextSecondary

data class OnboardingPage(
    val title: String,
    val description: String,
    val iconString: String,
    val iconBgColor: Color
)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun OnboardingScreen(
    onNavigateToLogin: () -> Unit
) {
    val pages = remember {
        listOf(
            OnboardingPage(
                title = "Deep Work Productivity",
                description = "Enter distraction-free focus sessions powered by AI to maximize your productivity and achieve flow state.",
                iconString = "🛡️",
                iconBgColor = IconBgCyan
            ),
            OnboardingPage(
                title = "AI Distraction Blocking",
                description = "Intelligent algorithms predict and block distractions before they break your focus, learning from your patterns.",
                iconString = "🧠",
                iconBgColor = IconBgPink
            ),
            OnboardingPage(
                title = "Smart Productivity\nInsights",
                description = "Get personalized AI-driven analytics and recommendations to optimize your workflow and energy levels.",
                iconString = "📈",
                iconBgColor = IconBgGreen
            ),
            OnboardingPage(
                title = "Cross-Platform Ecosystem",
                description = "Seamlessly sync your focus data across mobile, desktop, and browser for a unified productivity experience.",
                iconString = "📱",
                iconBgColor = IconBgOrange
            )
        )
    }

    var currentPageIndex by remember { mutableStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(BgDarkTop, BgDarkBottom)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            
            Spacer(modifier = Modifier.height(40.dp)) // Top padding

            // Animating Content Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = pages[currentPageIndex],
                    transitionSpec = {
                        fadeIn(animationSpec = tween(500)) with fadeOut(animationSpec = tween(500))
                    },
                    label = "slide_anim"
                ) { page ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Icon Box
                        Box(
                            modifier = Modifier
                                .size(180.dp)
                                .clip(RoundedCornerShape(40.dp))
                                .background(page.iconBgColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = page.iconString,
                                fontSize = 80.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(48.dp))

                        Text(
                            text = page.title,
                            color = TextPrimary,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = 36.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = page.description,
                            color = TextSecondary,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 24.sp,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            // Indicators & Buttons Bottom Area
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Slider Dots Indicator
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    pages.forEachIndexed { index, _ ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(6.dp)
                                .width(if (currentPageIndex == index) 32.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (currentPageIndex == index) FocusCyan else Color.White.copy(alpha = 0.2f)
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(25.dp)
                            )
                            .clickable { onNavigateToLogin() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Skip",
                            color = TextSecondary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    GradientButton(
                        text = if (currentPageIndex == pages.size - 1) "Get Started >" else "Continue >",
                        onClick = {
                            if (currentPageIndex < pages.size - 1) {
                                currentPageIndex++
                            } else {
                                onNavigateToLogin()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
