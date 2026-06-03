package com.simats.focus_shield.ui.screens.focus

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import android.provider.Settings
import android.text.TextUtils
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.simats.focus_shield.ui.theme.*
import com.simats.focus_shield.viewmodel.FocusViewModel

@Composable
fun FocusTimerScreen(
    viewModel: FocusViewModel,
    onLogout: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateBack: () -> Unit = {}
) {
    fun isAccessibilityServiceEnabled(context: android.content.Context): Boolean {
        val enabledServices = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        if (enabledServices.isNullOrEmpty()) return false
        val colonSplitter = TextUtils.SimpleStringSplitter(':')
        colonSplitter.setString(enabledServices)
        while (colonSplitter.hasNext()) {
            val componentName = colonSplitter.next()
            if (componentName.equals("${context.packageName}/com.simats.focus_shield.services.FocusAccessibilityService", ignoreCase = true)) {
                return true
            }
        }
        return false
    }
    val history by viewModel.focusHistory.collectAsState()
    val isTimerActive by viewModel.isTimerActive.collectAsState()
    val isTimerPaused by viewModel.isTimerPaused.collectAsState()
    val timeRemainingSec by viewModel.timeRemainingSec.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    
    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
    val today = sdf.format(java.util.Date())
    val sessionsToday = history.count { sdf.format(java.util.Date(it.startTime)) == today }
    val focusStreak = history.map { sdf.format(java.util.Date(it.startTime)) }.distinct().size
    val totalTimeHours = history.sumOf { it.duration } / 60.0f

    var selectedDuration by remember { mutableStateOf(60) }
    var isCustomSelected by remember { mutableStateOf(false) }
    var customDurationText by remember { mutableStateOf("") }
    var sessionTotalSeconds by remember { mutableStateOf(3600) }
    var showAccessibilityPrompt by remember { mutableStateOf(false) }

    val finalDuration = if (isCustomSelected) customDurationText.toIntOrNull()?.coerceIn(5, 180) ?: 25 else selectedDuration

    if (showAccessibilityPrompt) {
        AlertDialog(
            onDismissRequest = { showAccessibilityPrompt = false },
            title = { Text("App Blocker Setup") },
            text = { Text("To block distracting apps during your focus sessions, Focus Shield needs Accessibility permissions.\n\nWhen Settings opens, tap 'Downloaded apps' or 'Installed services', find Focus Shield, and toggle it ON.") },
            confirmButton = {
                TextButton(onClick = {
                    showAccessibilityPrompt = false
                    val intent = android.content.Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    val componentName = android.content.ComponentName(context.packageName, "com.simats.focus_shield.services.FocusAccessibilityService").flattenToString()
                    intent.putExtra(":settings:fragment_args_key", componentName)
                    intent.putExtra(":settings:show_fragment_args", android.os.Bundle().apply { putString(":settings:fragment_args_key", componentName) })
                    context.startActivity(intent)
                }) {
                    Text("Open Settings", color = FocusCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showAccessibilityPrompt = false 
                    sessionTotalSeconds = finalDuration * 60
                    viewModel.startFocus(context, finalDuration, "Deep Work")
                }) {
                    Text("Start without Blocker", color = TextSecondary)
                }
            },
            containerColor = ObsidianSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary
        )
    }

    val durations = listOf(25, 45, 60, 90)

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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Smart Focus Mode",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }

            // Main Timer Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(ObsidianSurface)
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
                        .padding(vertical = 32.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Circular Timer
                        Box(
                            modifier = Modifier.size(240.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                // Background track
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.05f),
                                    radius = size.minDimension / 2 - 8.dp.toPx(),
                                    style = Stroke(width = 12.dp.toPx())
                                )
                                // Active arc
                                val progress = if (isTimerActive || isTimerPaused) {
                                    if (sessionTotalSeconds > 0) timeRemainingSec.toFloat() / sessionTotalSeconds.toFloat() else 0f
                                } else 1f
                                drawArc(
                                    brush = Brush.sweepGradient(listOf(FocusCyan, Color(0xFFA671FE), FocusCyan)),
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress,
                                    useCenter = false,
                                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                val displayMinutes = if (isTimerActive || isTimerPaused) timeRemainingSec / 60 else finalDuration
                                val displaySeconds = if (isTimerActive || isTimerPaused) timeRemainingSec % 60 else 0
                                Text(
                                    text = String.format("%d:%02d", displayMinutes, displaySeconds),
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Light,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (isTimerActive && !isTimerPaused) "Deep Work" else if (isTimerPaused) "Paused" else "Ready",
                                    fontSize = 14.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Controls Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isTimerActive || isTimerPaused) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF4081))
                                        .clickable { viewModel.abandonFocus(context) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Stop,
                                        contentDescription = "Stop",
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(32.dp))
                            }

                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(FocusCyan, Color(0xFFA671FE))
                                        )
                                    )
                                    .clickable { 
                                        if (isTimerActive && !isTimerPaused) {
                                            viewModel.pauseFocus(context)
                                        } else if (isTimerPaused) {
                                            viewModel.resumeFocus(context)
                                        } else {
                                            if (!isAccessibilityServiceEnabled(context)) {
                                                showAccessibilityPrompt = true
                                            } else {
                                                sessionTotalSeconds = finalDuration * 60
                                                viewModel.startFocus(context, finalDuration, "Deep Work")
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                val icon = if (isTimerActive && !isTimerPaused) Icons.Default.Pause else Icons.Default.PlayArrow
                                Icon(
                                    imageVector = icon,
                                    contentDescription = "Play/Pause",
                                    tint = Color.Black,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Stats Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            FocusStatItem(icon = "🎯", value = "$sessionsToday", label = "Sessions Today")
                            FocusStatItem(icon = "⚡", value = "$focusStreak", label = "Focus Streak")
                            FocusStatItem(icon = "🧠", value = String.format("%.1fh", totalTimeHours), label = "Total Time")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Duration Selection
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) {
                    Text(
                        text = "Duration",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    durations.forEach { duration ->
                        val isSelected = !isCustomSelected && selectedDuration == duration
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) Color.White.copy(alpha = 0.05f) else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (isSelected) FocusCyan else Color.White.copy(alpha = 0.1f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { isCustomSelected = false; selectedDuration = duration },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$duration minutes",
                                fontSize = 16.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) TextPrimary else TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Custom Option Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isCustomSelected) 100.dp else 56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isCustomSelected) Color.White.copy(alpha = 0.05f) else Color.Transparent)
                            .border(
                                1.dp,
                                if (isCustomSelected) FocusCyan else Color.White.copy(alpha = 0.1f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { isCustomSelected = true },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCustomSelected) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Text("Custom (5-180 mins)", fontSize = 12.sp, color = TextSecondary)
                                Spacer(modifier = Modifier.height(4.dp))
                                androidx.compose.foundation.text.BasicTextField(
                                    value = customDurationText,
                                    onValueChange = { if (it.length <= 3) customDurationText = it.filter { char -> char.isDigit() } },
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                                    textStyle = androidx.compose.ui.text.TextStyle(color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center),
                                    modifier = Modifier.width(80.dp).background(Color.White.copy(alpha=0.1f), RoundedCornerShape(8.dp)).padding(8.dp)
                                )
                            }
                        } else {
                            Text(
                                text = "Custom",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal,
                                color = TextSecondary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }


            // Blocked Apps Display
            item {
                val activeRules by viewModel.activeRules.collectAsState()
                val packageManager = context.packageManager

                if (activeRules.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                    ) {
                        Text(
                            text = "Apps Blocked During Focus",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Column {
                            for (i in activeRules.indices step 2) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    val rule1 = activeRules[i]
                                    val icon1 = try { packageManager.getApplicationIcon(rule1.packageName) } catch (e: Exception) { null }
                                    BlockedAppChip(modifier = Modifier.weight(1f), name = rule1.appName, icon = icon1)
                                    
                                    if (i + 1 < activeRules.size) {
                                        val rule2 = activeRules[i+1]
                                        val icon2 = try { packageManager.getApplicationIcon(rule2.packageName) } catch (e: Exception) { null }
                                        BlockedAppChip(modifier = Modifier.weight(1f), name = rule2.appName, icon = icon2)
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // AI Suggestion
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(ObsidianSurface)
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                        .padding(20.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0xFFFF4081), Color(0xFFA671FE))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🧠", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "AI Suggestion",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Based on your energy levels, a 60-minute session is optimal right now. You typically perform best at this time of day.",
                            fontSize = 13.sp,
                            color = TextSecondary,
                            lineHeight = 20.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun FocusStatItem(icon: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = TextSecondary,
            modifier = Modifier.width(60.dp),
            maxLines = 2,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun BlockedAppChip(modifier: Modifier = Modifier, name: String, icon: android.graphics.drawable.Drawable?) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            androidx.compose.foundation.Image(
                bitmap = icon.toBitmap().asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        } else {
            Text("📱", fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = name,
            fontSize = 14.sp,
            color = TextSecondary,
            fontWeight = FontWeight.Medium
        )
    }
}
