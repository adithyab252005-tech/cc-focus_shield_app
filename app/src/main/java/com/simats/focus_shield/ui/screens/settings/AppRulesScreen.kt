package com.simats.focus_shield.ui.screens.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.simats.focus_shield.data.local.entity.BlockedAppRuleEntity
import com.simats.focus_shield.ui.theme.BgDarkBottom
import com.simats.focus_shield.ui.theme.BgDarkTop
import com.simats.focus_shield.ui.theme.CoralRed
import com.simats.focus_shield.ui.theme.FocusCyan
import com.simats.focus_shield.ui.theme.ObsidianSurface
import com.simats.focus_shield.ui.theme.TextPrimary
import com.simats.focus_shield.ui.theme.TextSecondary
import com.simats.focus_shield.viewmodel.AppRulesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRulesScreen(
    viewModel: AppRulesViewModel,
    onNavigateBack: () -> Unit
) {
    val activeRules by viewModel.activeRules.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var ruleToEdit by remember { mutableStateOf<BlockedAppRuleEntity?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = Brush.verticalGradient(colors = listOf(BgDarkTop, BgDarkBottom)))
    ) {
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            TopAppBar(
                title = { Text("App Limits", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )

            if (activeRules.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                    Text("No apps restricted. Add an app to set a limit.", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().weight(1f).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(activeRules) { rule ->
                        RuleItem(
                            rule = rule,
                            onDelete = { viewModel.removeRule(rule) },
                            onEdit = { 
                                ruleToEdit = rule
                                viewModel.loadInstalledApps()
                                showAddDialog = true 
                            }
                        )
                    }
                }
            }
        }
        
        FloatingActionButton(
            onClick = { 
                ruleToEdit = null
                viewModel.loadInstalledApps()
                showAddDialog = true 
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = FocusCyan,
            contentColor = BgDarkTop
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Rule")
        }
    }

    if (showAddDialog) {
        AddRuleDialog(
            viewModel = viewModel,
            initialRule = ruleToEdit,
            onDismiss = { 
                showAddDialog = false 
                ruleToEdit = null
            },
            onSave = { packageName, appName, limit ->
                viewModel.addRule(packageName, appName, limit)
                showAddDialog = false
                ruleToEdit = null
            }
        )
    }
}

@Composable
fun RuleItem(rule: BlockedAppRuleEntity, onDelete: () -> Unit, onEdit: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianSurface, RoundedCornerShape(12.dp))
            .clickable { onEdit() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(rule.appName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Limit: ${rule.dailyLimitMins} mins/day", color = CoralRed, fontSize = 12.sp)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextSecondary)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRuleDialog(
    viewModel: AppRulesViewModel,
    initialRule: BlockedAppRuleEntity? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, Int) -> Unit
) {
    val installedApps by viewModel.installedApps.collectAsState()
    val isLoading by viewModel.isLoadingApps.collectAsState()
    
    var selectedPackage by remember { mutableStateOf<String?>(initialRule?.packageName) }
    var selectedAppName by remember { mutableStateOf<String?>(initialRule?.appName) }
    var limitMins by remember { mutableStateOf(initialRule?.dailyLimitMins ?: 30) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredApps = remember(searchQuery, installedApps) {
        if (searchQuery.isBlank()) installedApps
        else installedApps.filter { it.appName.contains(searchQuery, ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (selectedPackage == null) "Select App" else "Set Daily Limit", color = TextPrimary) },
        text = {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = FocusCyan)
                }
            } else if (selectedPackage == null) {
                Column {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        placeholder = { Text("Search apps...", color = TextSecondary) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = TextSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = FocusCyan,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                        )
                    )
                    
                    LazyColumn(modifier = Modifier.height(300.dp)) {
                        items(filteredApps) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { 
                                        selectedPackage = app.packageName
                                        selectedAppName = app.appName
                                    }
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                app.iconDrawable?.let { drawable ->
                                    Image(
                                        bitmap = drawable.toBitmap().asImageBitmap(),
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(app.appName, color = TextPrimary, fontSize = 16.sp)
                            }
                        }
                    }
                }
            } else {
                Column {
                    Text("Selected: $selectedAppName", color = TextPrimary, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Daily Limit: $limitMins minutes", color = TextSecondary)
                    Slider(
                        value = limitMins.toFloat(),
                        onValueChange = { limitMins = it.toInt() },
                        valueRange = 1f..120f,
                        steps = 119,
                        colors = SliderDefaults.colors(
                            thumbColor = FocusCyan,
                            activeTrackColor = FocusCyan
                        )
                    )
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("1m", color = TextSecondary, fontSize = 12.sp)
                        Text("120m", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            if (selectedPackage != null) {
                TextButton(onClick = { onSave(selectedPackage!!, selectedAppName!!, limitMins) }) {
                    Text("Save Rule", color = FocusCyan, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
        containerColor = ObsidianSurface
    )
}
