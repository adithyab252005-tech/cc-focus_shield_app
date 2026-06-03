package com.simats.focus_shield.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.focus_shield.ui.theme.*
import com.simats.focus_shield.viewmodel.DashboardViewModel

@Composable
fun ProfileScreen(
    viewModel: DashboardViewModel,
    onNavigateBack: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    val userName by viewModel.userName.collectAsState()
    val userEmail by viewModel.userEmail.collectAsState()
    val focusScore by viewModel.focusScore.collectAsState()
    val focusStreak by viewModel.focusStreak.collectAsState()
    val sessionsCompleted by viewModel.sessionsCompleted.collectAsState()
    val totalTimeHours by viewModel.totalTimeHours.collectAsState()
    val memberSince by viewModel.memberSinceFormatted.collectAsState()
    val recentActivities by viewModel.recentActivities.collectAsState()
    
    val focusMasterLevel = (focusScore / 10) + 1
    val leaderboardRank = when {
        focusScore >= 90 -> "Top 1%"
        focusScore >= 70 -> "Top 5%"
        focusScore >= 50 -> "Top 10%"
        focusScore >= 30 -> "Top 25%"
        else -> "Top 50%"
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(BgDarkTop, BgDarkBottom)
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().systemBarsPadding(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Profile",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Transparent)
                            .clickable { onSettingsClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = TextSecondary, modifier = Modifier.size(20.dp))
                    }
                }
            }

            // Top Profile Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(top = 40.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(ObsidianSurface)
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Top gradient background for the card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(Color(0xFF00838F), Color(0xFF4A148C))
                                    )
                                )
                        )
                        
                        // Profile Avatar
                        Box(
                            modifier = Modifier
                                .offset(y = (-40).dp)
                                .size(100.dp)
                        ) {
                            // Avatar circle
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(Color(0xFF4EEBFE), Color(0xFFA671FE))
                                        )
                                    )
                                    .border(4.dp, ObsidianSurface, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Avatar",
                                    tint = Color.Black,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                            // Shield badge
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF00E676))
                                    .border(2.dp, ObsidianSurface, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🛡️", fontSize = 12.sp)
                            }
                        }

                        // Profile Info
                        Column(
                            modifier = Modifier.offset(y = (-24).dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(userName, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(userEmail.ifEmpty { "Focus User" }, fontSize = 14.sp, color = TextSecondary)
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Badges
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFF006064).copy(alpha = 0.5f))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("Pro Member", color = Color(0xFF00BCD4), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFF311B92).copy(alpha = 0.5f))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("$focusStreak-Day Streak 🔥", color = Color(0xFFA671FE), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(32.dp))
                            
                            // 3 Stats
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                ProfileStatItem("$focusScore", "Focus Score")
                                ProfileStatItem("$sessionsCompleted", "Sessions")
                                ProfileStatItem(String.format("%.1fh", totalTimeHours), "Total Time")
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Achievements section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(ObsidianSurface)
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Achievements",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AchievementCard(
                            modifier = Modifier.weight(1f),
                            icon = "🔥", title = "Focus Streak", subtitle = "$focusStreak days", bgColor = Color(0xFF2D1E15)
                        )
                        AchievementCard(
                            modifier = Modifier.weight(1f),
                            icon = "⭐", title = "Focus Master", subtitle = "Level $focusMasterLevel", bgColor = Color(0xFF102A36)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AchievementCard(
                            modifier = Modifier.weight(1f),
                            icon = "🎯", title = "Sessions", subtitle = "$sessionsCompleted total", bgColor = Color(0xFF112826)
                        )
                        AchievementCard(
                            modifier = Modifier.weight(1f),
                            icon = "🏆", title = leaderboardRank, subtitle = "Leaderboard", bgColor = Color(0xFF261834)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Stats Cards
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProfileListCard(icon = "🛡️", value = String.format("%.1fh", totalTimeHours), label = "Total Focus Time")
                    ProfileListCard(icon = "⚡", value = String.format("%.1f", if (focusStreak > 0) sessionsCompleted.toFloat() / focusStreak else 0f), label = "Avg Daily Sessions")
                    ProfileListCard(icon = "🎯", value = "$focusScore/100", label = "Focus Score")
                    ProfileListCard(icon = "📅", value = memberSince, label = "Member Since")
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Recent Activity
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(ObsidianSurface)
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Recent Activity",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    recentActivities.forEach { activity ->
                        RecentActivityItem(
                            icon = activity.icon, 
                            title = activity.title, 
                            time = activity.time, 
                            iconBgColor = Color(android.graphics.Color.parseColor(activity.iconBgHex))
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }

            // Logout Button
            item {
                Spacer(modifier = Modifier.height(32.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                ) {
                    Button(
                        onClick = onLogoutClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralRed)
                    ) {
                        Text("Logout", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileStatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 12.sp, color = TextSecondary)
    }
}

@Composable
fun AchievementCard(modifier: Modifier = Modifier, icon: String, title: String, subtitle: String, bgColor: Color) {
    Box(
        modifier = modifier
            .height(130.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()) {
            Text(icon, fontSize = 32.sp)
            Spacer(modifier = Modifier.weight(1f))
            Text(title, fontSize = 12.sp, color = TextSecondary.copy(alpha = 0.7f), fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, fontSize = 14.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ProfileListCard(icon: String, value: String, label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianSurface)
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF1E212B)),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, fontSize = 20.sp)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, fontSize = 13.sp, color = TextSecondary)
        }
    }
}

@Composable
fun RecentActivityItem(icon: String, title: String, time: String, iconBgColor: Color = Color.Transparent) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF1E212B)),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(time, fontSize = 12.sp, color = TextSecondary)
        }
    }
}
