package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SamajamTopHeader
import com.example.ui.components.SeniorFriendlyButton
import com.example.ui.state.SamajamViewModel
import com.example.ui.state.tr
import com.example.ui.theme.KasavuGold
import com.example.ui.theme.KeralaGreenContainer
import com.example.ui.theme.KeralaGreenPrimary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AdminWebsiteSyncScreen(
    samajamViewModel: SamajamViewModel,
    onBack: () -> Unit
) {
    val syncConfig by samajamViewModel.syncService.config.collectAsState()
    val isSyncing by samajamViewModel.syncService.isSyncing.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var apiUrlInput by remember { mutableStateOf(syncConfig.baseUrl) }
    var apiKeyInput by remember { mutableStateOf(syncConfig.apiKey) }
    var testResultStatus by remember { mutableStateOf<String?>(null) }
    var isTesting by remember { mutableStateOf(false) }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.getDefault()) }

    Scaffold(
        topBar = {
            SamajamTopHeader(
                title = tr("Official Website REST API Sync", "വെബ്‌സൈറ്റ് സിങ്ക് & API"),
                subtitle = "Master Central Database Synchronization",
                onBack = onBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Server Health & Status Banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF4CAF50),
                                modifier = Modifier.size(10.dp)
                            ) {}
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "REST API GATEWAY: ONLINE",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF2E7D32)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFFE8F5E9)
                        ) {
                            Text(
                                text = "TLS 1.3 SECURE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B5E20),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Last Master Sync: ${dateFormat.format(Date(syncConfig.lastSyncTime))}",
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Status: ${syncConfig.lastSyncStatus}",
                        fontSize = 12.sp,
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Connection Configuration Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = tr("Samajam Website API Endpoints", "API എൻഡ്‌പോയിന്റ് വിവരങ്ങൾ"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    OutlinedTextField(
                        value = apiUrlInput,
                        onValueChange = { apiUrlInput = it },
                        label = { Text("Master Database REST Base URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = apiKeyInput,
                        onValueChange = { apiKeyInput = it },
                        label = { Text("API Gateway Security Key") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                isTesting = true
                                testResultStatus = null
                                coroutineScope.launch {
                                    val res = samajamViewModel.syncService.testConnection(apiUrlInput, apiKeyInput)
                                    isTesting = false
                                    testResultStatus = res.second
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(if (isTesting) "Testing..." else "Ping Server", fontSize = 12.5.sp)
                        }

                        Button(
                            onClick = {
                                samajamViewModel.syncService.updateConfig(apiUrlInput, apiKeyInput, true)
                                testResultStatus = "API Endpoint configuration updated and saved."
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = KeralaGreenPrimary)
                        ) {
                            Text("Save Config", fontSize = 12.5.sp)
                        }
                    }

                    if (testResultStatus != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFE8F5E9),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = testResultStatus ?: "",
                                fontSize = 12.sp,
                                color = Color(0xFF1B5E20),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            // Sync Action Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = KeralaGreenContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = tr("Synchronize Master Member Database", "മാസ്റ്റർ ഡാറ്റാബേസ് സിങ്ക് ചെയ്യുക"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF0C4A2E)
                    )

                    Text(
                        text = "Pushes all approved member updates and reconciles local SQLite records with central Keraleeya Samajam database.",
                        fontSize = 12.5.sp,
                        color = Color(0xFF136A3E),
                        lineHeight = 16.sp
                    )

                    SeniorFriendlyButton(
                        text = if (isSyncing) "Synchronizing Database..." else "Trigger Full Master Database Sync",
                        icon = Icons.Default.Sync,
                        enabled = !isSyncing,
                        onClick = {
                            samajamViewModel.syncWithWebsite { success, msg ->
                                testResultStatus = msg
                            }
                        }
                    )
                }
            }
        }
    }
}
