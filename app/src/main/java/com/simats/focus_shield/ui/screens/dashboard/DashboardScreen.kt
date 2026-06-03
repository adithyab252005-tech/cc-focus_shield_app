package com.simats.focus_shield.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.focus_shield.ui.theme.*
import com.simats.focus_shield.viewmodel.DashboardViewModel

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToFocus: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToAICoach: () -> Unit,
    onNavigateToSettings: () -> Unit = {}
) {
    val userName by viewModel.userName.collectAsState()
    val focusScore by viewModel.focusScore.collectAsState()
    val focusStreak by viewModel.focusStreak.collectAsState()
    val deviceScreenTimeHours by viewModel.deviceScreenTimeHours.collectAsState()
    val isTimerActive by viewModel.isTimerActive.collectAsState()
    val timeRemainingSec by viewModel.timeRemainingSec.collectAsState()
    val activeCategory by viewModel.activeCategory.collectAsState()
    val hasUsagePermission by viewModel.hasUsagePermission.collectAsState()
    val aiInsights by viewModel.aiInsights.collectAsState()

    val context = androidx.compose.ui.platform.LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                viewModel.checkPermissionAndFetch()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                currentRoute = "Home",
                onNavigateToHome = {},
                onNavigateToFocus = onNavigateToFocus,
                onNavigateToAICoach = onNavigateToAICoach,
                onNavigateToAnalytics = onNavigateToAnalytics,
                onNavigateToProfile = onNavigateToProfile
            )
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(BgDarkTop, BgDarkBottom)
                    )
                )
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                contentPadding = PaddingValues(top = 24.dp, bottom = 24.dp)
            ) {
                // Top App Bar Area
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0xFF4EEBFE), Color(0xFFA671FE))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🛡️", fontSize = 20.sp)
                        }
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Notification dot
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(FocusCyan))
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.05f))
                                    .clickable { onNavigateToSettings() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings", tint = TextSecondary, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFA671FE).copy(alpha = 0.2f))
                                    .clickable { onNavigateToProfile() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Person, contentDescription = "Profile", tint = Color(0xFFA671FE), modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                // Welcome Section
                item {
                    Text(
                        text = "Welcome back, $userName",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val dayStr = if (focusStreak == 1) "day" else "days"
                    Text(
                        text = "You're on a $focusStreak-$dayStr focus streak. Let's keep the momentum going!",
                        fontSize = 14.sp,
                        color = TextSecondary,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }

                // Stats Grid (2x2)
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard(
                            modifier = Modifier.weight(1f),
                            icon = "🎯",
                            iconBg = FocusCyan,
                            title = "$focusScore",
                            subtitle = "Focus Score",
                            badgeText = "+12%",
                            badgeColor = Color(0xFF00C853)
                        )
                        StatCard(
                            modifier = Modifier.weight(1f),
                            icon = "⚡",
                            iconBg = Color(0xFFFF4081),
                            title = "$focusStreak days",
                            subtitle = "Focus Streak",
                            badgeText = "Best!",
                            badgeColor = Color(0xFF00C853)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard(
                            modifier = Modifier.weight(1f).clickable {
                                if (!hasUsagePermission) {
                                    context.startActivity(android.content.Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS))
                                }
                            },
                            icon = "📱",
                            iconBg = Color(0xFF00E676),
                            title = if (hasUsagePermission) String.format("%.1fh", deviceScreenTimeHours) else "Grant",
                            subtitle = "Screen Time",
                            badgeText = if (hasUsagePermission) "Today" else "Req Perm",
                            badgeColor = Color(0xFF00C853)
                        )
                        StatCard(
                            modifier = Modifier.weight(1f),
                            icon = "⚠️",
                            iconBg = Color(0xFFFF9100),
                            title = "Low",
                            subtitle = "Focus Risk",
                            badgeText = "Stable",
                            badgeColor = Color(0xFF00C853)
                        )
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }

                // Active Focus Session
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isTimerActive) "Active Focus Session" else "Ready to Focus",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "View Details",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FocusCyan,
                            modifier = Modifier.clickable { onNavigateToFocus() }.padding(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(ObsidianSurface)
                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
                            .padding(top = 24.dp, bottom = 32.dp, start = 24.dp, end = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // Circular Timer
                            Box(
                                modifier = Modifier.size(160.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    progress = { if (isTimerActive) 0.5f else 0f },
                                    modifier = Modifier.fillMaxSize(),
                                    color = FocusCyan,
                                    trackColor = Color.White.copy(alpha = 0.1f),
                                    strokeWidth = 8.dp
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    val timeText = if (isTimerActive) String.format("%02d:%02d", timeRemainingSec / 60, timeRemainingSec % 60) else "00:00"
                                    Text(timeText, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text(if (isTimerActive) "Active" else "Ready", fontSize = 12.sp, color = TextSecondary)
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            // Play Button
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(FocusCyan, Color(0xFFA671FE))
                                        )
                                    )
                                    .clickable { onNavigateToFocus() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(32.dp))
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(if (isTimerActive) activeCategory else "Start a new session", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
                
                // AI Insights
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AI Insights",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "View All",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFA671FE),
                            modifier = Modifier.clickable { onNavigateToAnalytics() }.padding(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(ObsidianSurface)
                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (aiInsights.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = FocusCyan)
                            }
                        } else {
                            aiInsights.forEach { insight ->
                                val parsedColor = try {
                                    Color(android.graphics.Color.parseColor(insight.iconColorHex))
                                } catch (e: Exception) {
                                    FocusCyan
                                }
                                InsightRow(
                                    icon = insight.icon, 
                                    iconColor = parsedColor, 
                                    title = insight.title, 
                                    desc = insight.description
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
                
                // Quick Actions
                item {
                    Text(
                        text = "Quick Actions",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionCard(modifier = Modifier.weight(1f).clickable { onNavigateToFocus() }, icon = "▶️", iconBg = FocusCyan, title = "Start Focus Session")
                        QuickActionCard(modifier = Modifier.weight(1f).clickable { onNavigateToAICoach() }, icon = "🧠", iconBg = Color(0xFFFF4081), title = "AI Productivity Coach")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionCard(modifier = Modifier.weight(1f).clickable { onNavigateToAnalytics() }, icon = "📈", iconBg = Color(0xFF00E676), title = "Screen Time Analytics")
                        QuickActionCard(modifier = Modifier.weight(1f).clickable { onNavigateToProfile() }, icon = "👤", iconBg = Color(0xFFFF9100), title = "View Profile")
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(modifier: Modifier = Modifier, icon: String, iconBg: Color, title: String, subtitle: String, badgeText: String, badgeColor: Color) {
    Box(
        modifier = modifier
            .height(140.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianSurface)
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(iconBg.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(icon, fontSize = 16.sp)
                }
                
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(badgeColor.copy(alpha = 0.15f)).padding(horizontal = 6.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(badgeText, color = badgeColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(subtitle, fontSize = 12.sp, color = TextSecondary)
        }
    }
}

@Composable
fun InsightRow(icon: String, iconColor: Color, title: String, desc: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(iconColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(desc, fontSize = 12.sp, color = TextSecondary, lineHeight = 16.sp)
        }
    }
}

@Composable
fun QuickActionCard(modifier: Modifier = Modifier, icon: String, iconBg: Color, title: String) {
    Box(
        modifier = modifier
            .height(110.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianSurface)
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        contentAlignment = Alignment.TopStart
    ) {
        Column {
            Box(
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(title, fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun BottomNavigationBar(
    currentRoute: String,
    onNavigateToHome: () -> Unit,
    onNavigateToFocus: () -> Unit,
    onNavigateToAICoach: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0F111A)) // Darkest background for nav
            .padding(vertical = 12.dp, horizontal = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(icon = "🛡️", label = "Home", isSelected = currentRoute == "Home", onClick = onNavigateToHome)
            NavItem(icon = "▶️", label = "Focus", isSelected = currentRoute == "Focus", onClick = onNavigateToFocus)
            NavItem(icon = "🧠", label = "AI Coach", isSelected = currentRoute == "AICoach", onClick = onNavigateToAICoach)
            NavItem(icon = "📈", label = "Analytics", isSelected = currentRoute == "Analytics", onClick = onNavigateToAnalytics)
            NavItem(icon = "👤", label = "Profile", isSelected = currentRoute == "Profile", onClick = onNavigateToProfile)
        }
    }
}

@Composable
fun NavItem(icon: String, label: String, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(icon, fontSize = 20.sp, modifier = Modifier.padding(bottom = 4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            color = if (isSelected) FocusCyan else TextSecondary,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
