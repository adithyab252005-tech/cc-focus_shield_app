package com.simats.focus_shield.ui.screens.focus

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.focus_shield.services.FocusTimerService
import com.simats.focus_shield.ui.theme.CoralRed
import com.simats.focus_shield.ui.theme.FocusCyan
import com.simats.focus_shield.ui.theme.ObsidianBg
import com.simats.focus_shield.ui.theme.ObsidianSurface
import com.simats.focus_shield.ui.theme.ShieldBlue
import com.simats.focus_shield.ui.theme.TextPrimary
import com.simats.focus_shield.ui.theme.TextSecondary
import com.simats.focus_shield.ui.theme.Focus_shieldTheme

class BlockOverlayActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val blockedAppName = intent.getStringExtra("BLOCKED_APP_NAME") ?: "Addictive App"
        val blockedPackageName = intent.getStringExtra("BLOCKED_PACKAGE_NAME") ?: ""
        val blockReason = intent.getStringExtra("BLOCK_REASON") ?: "Focus Session Active"

        setContent {
            Focus_shieldTheme {
                BlockOverlayScreen(
                    appName = blockedAppName,
                    blockReason = blockReason,
                    onReturn = {
                        // Takes the user back to the launcher home screen
                        val startMain = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_HOME)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        startActivity(startMain)
                        finish()
                    },
                    onAbandon = {
                        // Send action abandon command to Service
                        val serviceIntent = Intent(this@BlockOverlayActivity, FocusTimerService::class.java).apply {
                            action = FocusTimerService.ACTION_ABANDON
                        }
                        startService(serviceIntent)
                        finish()
                    },
                    onBypass = { durationMins ->
                        if (blockedPackageName.isNotEmpty()) {
                            val expiry = System.currentTimeMillis() + durationMins * 60 * 1000L
                            com.simats.focus_shield.services.FocusAccessibilityService.setBypassExpiry(this@BlockOverlayActivity, blockedPackageName, expiry)
                            val launchIntent = packageManager.getLaunchIntentForPackage(blockedPackageName)
                            if (launchIntent != null) {
                                startActivity(launchIntent)
                            }
                            finish()
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun BlockOverlayScreen(
    appName: String,
    blockReason: String,
    onReturn: () -> Unit,
    onAbandon: () -> Unit,
    onBypass: (Int) -> Unit
) {
    val timeRemainingSec by FocusTimerService.timeRemainingSec.collectAsState()
    val activeCategory by FocusTimerService.activeCategory.collectAsState()

    val minutes = timeRemainingSec / 60
    val seconds = timeRemainingSec % 60
    val formattedTime = String.format("%02d:%02d", minutes, seconds)

    var showFriction by remember { mutableStateOf(false) }
    var frictionCountdown by remember { mutableStateOf(10) }
    var pledgeText by remember { mutableStateOf("") }
    var selectedDuration by remember { mutableStateOf(15) }
    var isCustom by remember { mutableStateOf(false) }
    var customDurationText by remember { mutableStateOf("") }
    
    val context = androidx.compose.ui.platform.LocalContext.current
    val dataStoreManager = remember(context) { com.simats.focus_shield.data.local.DataStoreManager(context) }
    val targetPledge by dataStoreManager.bypassPledge.collectAsState(initial = "I am choosing to break my limit")

    LaunchedEffect(showFriction) {
        if (showFriction) {
            while (frictionCountdown > 0) {
                delay(1000L)
                frictionCountdown--
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Intercept Glowing Badge
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(CoralRed.copy(alpha = 0.15f), shape = RoundedCornerShape(24.dp))
                    .border(width = 2.dp, color = CoralRed, shape = RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🔒",
                    fontSize = 44.sp
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "FLOW SHIELD ACTIVE",
                color = CoralRed,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "$appName is Locked",
                color = TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (blockReason == "Focus Session Active") {
                Text(
                    text = "You are currently in a deep focus session [$activeCategory]. Protect your progress and stay dedicated to your flow state.",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(48.dp))

                // Glowing Lockdown Live Countdown Timer
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianSurface, shape = RoundedCornerShape(20.dp))
                        .border(width = 1.dp, color = Color.White.copy(alpha = 0.05f), shape = RoundedCornerShape(20.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "REMAINING FOCUS TIME",
                        color = FocusCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = formattedTime,
                        color = TextPrimary,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp
                    )
                }

                Spacer(modifier = Modifier.height(48.dp))
            } else {
                Text(
                    text = "You have exceeded your 30 minute daily allowance for this app. Take a break to protect your dopamine levels.",
                    color = CoralRed,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    lineHeight = 20.sp
                )
                
                Spacer(modifier = Modifier.height(24.dp))

                if (!showFriction) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 15, 30).forEach { mins ->
                            val isSelected = selectedDuration == mins && !isCustom
                            Button(
                                onClick = { selectedDuration = mins; isCustom = false },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = if (isSelected) FocusCyan else ObsidianSurface)
                            ) { Text("${mins}m", color = if (isSelected) ObsidianBg else TextPrimary) }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { isCustom = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = if (isCustom) FocusCyan else ObsidianSurface)
                        ) { Text("Custom", color = if (isCustom) ObsidianBg else TextPrimary) }
                        
                        if (isCustom) {
                            androidx.compose.foundation.text.BasicTextField(
                                value = customDurationText,
                                onValueChange = { if (it.length <= 3) customDurationText = it.filter { c -> c.isDigit() } },
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                                textStyle = androidx.compose.ui.text.TextStyle(color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .background(Color.White.copy(alpha=0.1f), RoundedCornerShape(20.dp))
                                    .padding(vertical = 10.dp),
                                decorationBox = { innerTextField ->
                                    Box(contentAlignment = Alignment.Center) {
                                        if (customDurationText.isEmpty()) {
                                            Text("mins", color = TextSecondary.copy(alpha = 0.5f), fontSize = 16.sp)
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { showFriction = true },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralRed)
                    ) { Text("Bypass Limit", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ObsidianSurface, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Are you acting out of habit or intention?", color = TextPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("To unlock, type exactly:", color = TextSecondary, fontSize = 12.sp)
                        Text("\"$targetPledge\"", color = FocusCyan, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
                        
                        androidx.compose.material3.OutlinedTextField(
                            value = pledgeText,
                            onValueChange = { pledgeText = it },
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = FocusCyan,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        )
                        
                        if (frictionCountdown > 0) {
                            Text("Wait ${frictionCountdown}s...", color = CoralRed, fontWeight = FontWeight.Bold)
                        } else {
                            val isPledgeCorrect = pledgeText.trim().equals(targetPledge, ignoreCase = true)
                            val finalDuration = if (isCustom) customDurationText.toIntOrNull()?.coerceAtLeast(1) ?: 5 else selectedDuration
                            Button(
                                onClick = { onBypass(finalDuration) },
                                enabled = isPledgeCorrect,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isPledgeCorrect) FocusCyan else ObsidianSurface,
                                    disabledContainerColor = ObsidianSurface
                                )
                            ) { Text(if (isPledgeCorrect) "Confirm Unlock" else "Type pledge to unlock", color = if (isPledgeCorrect) ObsidianBg else TextSecondary) }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Option Actions
            if (blockReason == "Focus Session Active" || !showFriction) {
                Button(
                    onClick = onReturn,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ShieldBlue,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        text = "RETURN TO FLOW",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            if (blockReason == "Focus Session Active") {
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Abandon Focus Session",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable { onAbandon() }
                        .padding(8.dp)
                )
            }
        }
    }
}
