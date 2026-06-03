package com.simats.focus_shield.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.focus_shield.ui.theme.BgDarkTop
import com.simats.focus_shield.ui.theme.BgDarkBottom
import com.simats.focus_shield.ui.theme.ObsidianSurface
import com.simats.focus_shield.ui.theme.TextPrimary
import com.simats.focus_shield.ui.theme.TextSecondary
import com.simats.focus_shield.viewmodel.SettingsViewModel
import androidx.compose.ui.graphics.Brush

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit = {},
    onNavigateToAppRules: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val isSyncEnabled by viewModel.isSyncEnabled.collectAsState()
    val isShieldActive by viewModel.isShieldActive.collectAsState()
    val bypassPledge by viewModel.bypassPledge.collectAsState()

    var showAboutDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showPledgeDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = Brush.verticalGradient(colors = listOf(BgDarkTop, BgDarkBottom)))
    ) {
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            // App Bar
            TopAppBar(
                title = { Text("Settings", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Account Section
                item {
                    SettingsSectionTitle("Account")
                    SettingsItem(
                        icon = Icons.Default.Person,
                        title = "Edit Profile",
                        subtitle = "Change your name and email",
                        onClick = { showEditProfileDialog = true }
                    )
                    SettingsItem(
                        icon = Icons.Default.Lock,
                        title = "Change Password",
                        subtitle = "Update your security credentials",
                        onClick = { /* Nothing to do on click since it's just visual for now */ }
                    )
                }

                // Preferences Section
                item {
                    SettingsSectionTitle("Preferences")
                    SettingsSwitchItem(
                        icon = Icons.Default.Notifications,
                        title = "Dark Mode",
                        subtitle = "Enable dark theme across the app",
                        checked = isDarkMode,
                        onCheckedChange = { viewModel.toggleDarkMode(it) }
                    )
                    SettingsItem(
                        icon = Icons.Default.Lock,
                        title = "App Rules & Limits",
                        subtitle = "Configure which apps to block and their daily limits",
                        onClick = onNavigateToAppRules
                    )
                    SettingsItem(
                        icon = Icons.Default.Edit,
                        title = "Bypass Pledge Sentence",
                        subtitle = "Set the sentence required to unlock apps",
                        onClick = { showPledgeDialog = true }
                    )
                }

                // Support & About Section
                item {
                    SettingsSectionTitle("Support & About")
                    SettingsItem(
                        icon = Icons.Default.Info,
                        title = "About Focus Shield",
                        subtitle = "Version 1.0.0",
                        onClick = { showAboutDialog = true }
                    )
                }
                
                item {
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = onLogoutClick,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                    ) {
                        Text("Sign Out", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About Focus Shield", color = TextPrimary) },
            text = { Text("Focus Shield helps you block distractions and achieve your goals using AI coaching and strict focus modes.", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("OK", color = Color(0xFF00E676))
                }
            },
            containerColor = ObsidianSurface
        )
    }
    
    if (showEditProfileDialog) {
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Edit Profile", color = TextPrimary) },
            text = { Text("Profile editing will be available in a future update.", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("OK", color = Color(0xFF00E676))
                }
            },
            containerColor = ObsidianSurface
        )
    }

    if (showPledgeDialog) {
        var tempPledge by remember { mutableStateOf(bypassPledge) }
        val suggestions = listOf(
            "I am choosing to break my limit",
            "I am a loser for giving up",
            "I lack discipline today",
            "I am destroying my future"
        )
        AlertDialog(
            onDismissRequest = { showPledgeDialog = false },
            title = { Text("Bypass Pledge Sentence", color = TextPrimary) },
            text = {
                Column {
                    Text("Choose a sentence or type your own. You will have to type this exactly to bypass a block.", color = TextSecondary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    suggestions.forEach { suggestion ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { tempPledge = suggestion }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = tempPledge == suggestion,
                                onClick = { tempPledge = suggestion },
                                colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF00E676), unselectedColor = TextSecondary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(suggestion, color = TextPrimary, fontSize = 14.sp)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = tempPledge,
                        onValueChange = { tempPledge = it },
                        label = { Text("Custom Pledge", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00E676),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (tempPledge.isNotBlank()) {
                        viewModel.updateBypassPledge(tempPledge.trim())
                    }
                    showPledgeDialog = false
                }) {
                    Text("Save", color = Color(0xFF00E676))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPledgeDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = ObsidianSurface
        )
    }
}

@Composable
fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        color = Color(0xFF00BCD4), // FocusCyan
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        modifier = Modifier.padding(bottom = 8.dp, top = 8.dp)
    )
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = TextSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = TextSecondary, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF00E676),
                uncheckedThumbColor = Color.LightGray,
                uncheckedTrackColor = Color(0xFF424242)
            )
        )
    }
}
