package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Member
import com.example.ui.components.SamajamTopHeader
import com.example.ui.components.SeniorFriendlyButton
import com.example.ui.state.SamajamViewModel
import com.example.ui.state.tr
import com.example.ui.theme.KeralaGreenContainer
import com.example.ui.theme.KeralaGreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminExcelExportScreen(
    samajamViewModel: SamajamViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val allMembers by samajamViewModel.allMembers.collectAsState()
    val scrollState = rememberScrollState()

    var exportFilterMode by remember { mutableStateOf("All") } // "All", "Active", "Area", "Category"
    var selectedArea by remember { mutableStateOf("Manpada Road") }
    var selectedCategory by remember { mutableStateOf("Life Member") }

    val filteredList = remember(allMembers, exportFilterMode, selectedArea, selectedCategory) {
        when (exportFilterMode) {
            "Active" -> allMembers.filter { it.membershipStatus.equals("Active", ignoreCase = true) }
            "Area" -> allMembers.filter { it.area.equals(selectedArea, ignoreCase = true) }
            "Category" -> allMembers.filter { it.membershipCategory.equals(selectedCategory, ignoreCase = true) }
            else -> allMembers
        }
    }

    Scaffold(
        topBar = {
            SamajamTopHeader(
                title = tr("Database Export (.xlsx / .csv)", "ഡാറ്റാബേസ് എക്സ്പോർട്ട്"),
                subtitle = "Export Official Samajam Membership Records",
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
            // Filter Selection Card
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
                        text = tr("Select Export Filter Criteria", "എക്സ്പോർട്ട് ഫിൽട്ടർ തിരഞ്ഞെടുക്കുക"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = exportFilterMode == "All",
                            onClick = { exportFilterMode = "All" },
                            label = { Text("All (${allMembers.size})", fontSize = 11.5.sp) }
                        )
                        FilterChip(
                            selected = exportFilterMode == "Active",
                            onClick = { exportFilterMode = "Active" },
                            label = { Text("Active Only", fontSize = 11.5.sp) }
                        )
                        FilterChip(
                            selected = exportFilterMode == "Area",
                            onClick = { exportFilterMode = "Area" },
                            label = { Text("By Area", fontSize = 11.5.sp) }
                        )
                        FilterChip(
                            selected = exportFilterMode == "Category",
                            onClick = { exportFilterMode = "Category" },
                            label = { Text("By Category", fontSize = 11.5.sp) }
                        )
                    }

                    if (exportFilterMode == "Area") {
                        val areas = listOf("Manpada Road", "MIDC Residential", "Ayre Road", "Tilak Road", "Vishnu Nagar", "Pandurangwadi", "Thakurli East")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            areas.take(3).forEach { area ->
                                FilterChip(
                                    selected = selectedArea == area,
                                    onClick = { selectedArea = area },
                                    label = { Text(area, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    if (exportFilterMode == "Category") {
                        val categories = listOf("Life Member", "Patron Member", "Ordinary Member", "Senior Citizen Life Member")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categories.take(2).forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            }

            // Export Summary Box
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = KeralaGreenContainer)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Records Selected for Export:",
                            fontSize = 13.sp,
                            color = Color(0xFF136A3E)
                        )
                        Text(
                            text = "${filteredList.size} Member Profiles",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0C4A2E)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.FileDownload,
                        contentDescription = null,
                        tint = KeralaGreenPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            // Export Preview Table Snippet
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Data Preview (First 4 Records)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    filteredList.take(4).forEach { m ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "${m.membershipNo} - ${m.fullName}", fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                            Text(text = "${m.area} (${m.bloodGroup})", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Action Button
            SeniorFriendlyButton(
                text = "Export & Share CSV (${filteredList.size} Records)",
                icon = Icons.Default.Share,
                enabled = filteredList.isNotEmpty(),
                onClick = {
                    val csvData = samajamViewModel.generateExportCsv(filteredList)
                    val shareIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        type = "text/csv"
                        putExtra(
                            Intent.EXTRA_SUBJECT,
                            "Keraleeya Samajam Dombivli - Membership Export (${filteredList.size} Records)"
                        )
                        putExtra(Intent.EXTRA_TEXT, csvData)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Export Membership CSV"))
                }
            )
        }
    }
}
