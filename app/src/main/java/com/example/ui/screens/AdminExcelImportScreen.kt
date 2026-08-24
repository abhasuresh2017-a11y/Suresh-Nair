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
import com.example.data.export.ExcelCsvManager
import com.example.data.model.AdminUser
import com.example.ui.components.SamajamTopHeader
import com.example.ui.components.SeniorFriendlyButton
import com.example.ui.state.SamajamViewModel
import com.example.ui.state.tr
import com.example.ui.theme.KeralaGreenContainer
import com.example.ui.theme.KeralaGreenPrimary

@Composable
fun AdminExcelImportScreen(
    adminUser: AdminUser,
    samajamViewModel: SamajamViewModel,
    onBack: () -> Unit
) {
    val importResult by samajamViewModel.importResult.collectAsState()
    var csvText by remember { mutableStateOf("") }
    var importSuccessMessage by remember { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            SamajamTopHeader(
                title = tr("Excel / CSV Import Engine", "എക്സൽ ഇമ്പോർട്ട്"),
                subtitle = "Bulk Member Onboarding & Validation",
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
            // Instructions Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = tr("Official Excel Template & Guidelines", "എക്സൽ ഫോർമാറ്റ് നിർദ്ദേശങ്ങൾ"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Headers: Membership_No, Member_ID, Full_Name, Malayalam_Name, DOB, Gender, Mobile, WhatsApp, Email, Address, Area, Dombivli_Zone, PIN, Native_Place, District, Kerala_Address, Occupation, Blood_Group, Spouse_Name, Spouse_Membership_No, Membership_Category, Joining_Date, Membership_Status, Renewal_Date, Remarks",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                csvText = ExcelCsvManager.getCsvTemplate()
                                samajamViewModel.previewCsvImport(csvText)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Load Sample CSV", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                csvText = ""
                                samajamViewModel.clearImportPreview()
                                importSuccessMessage = null
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Clear", fontSize = 12.sp)
                        }
                    }
                }
            }

            // CSV Content Input Box
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = tr("Paste CSV Data or Load File", "CSV ഡാറ്റ ഇവിടെ പേസ്റ്റ് ചെയ്യുക"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = csvText,
                        onValueChange = {
                            csvText = it
                            if (it.isNotBlank()) {
                                samajamViewModel.previewCsvImport(it)
                            } else {
                                samajamViewModel.clearImportPreview()
                            }
                        },
                        placeholder = { Text("Paste CSV formatted lines here...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (csvText.isNotBlank()) {
                                samajamViewModel.previewCsvImport(csvText)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KeralaGreenPrimary)
                    ) {
                        Icon(imageVector = Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tr("Validate & Check Duplicates", "ഡ്യൂപ്ലിക്കേറ്റ് പരിശോധിക്കുക"))
                    }
                }
            }

            // Validation Results Box
            if (importResult != null) {
                val res = importResult!!
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, if (res.validMembers.isNotEmpty()) KeralaGreenPrimary else MaterialTheme.colorScheme.error)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = tr("Import Validation Summary", "പരിശോധനാ ഫലം"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Rows Detected:", fontSize = 13.sp)
                            Text("${res.totalRows}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Valid Records Ready to Insert:", fontSize = 13.sp, color = Color(0xFF2E7D32))
                            Text("${res.validMembers.size}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF2E7D32))
                        }

                        if (res.duplicateMembershipNos.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFFEBEE),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "Duplicate Membership Numbers Detected (${res.duplicateMembershipNos.size}):",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color(0xFFC62828)
                                    )
                                    res.duplicateMembershipNos.take(3).forEach { d ->
                                        Text(text = "• $d", fontSize = 11.sp, color = Color(0xFFB71C1C))
                                    }
                                }
                            }
                        }

                        if (res.duplicateMobiles.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFFF3E0),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "Duplicate Mobiles Detected (${res.duplicateMobiles.size}):",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color(0xFFE65100)
                                    )
                                    res.duplicateMobiles.take(2).forEach { d ->
                                        Text(text = "• $d", fontSize = 11.sp, color = Color(0xFFBF360C))
                                    }
                                }
                            }
                        }

                        if (res.errorRows.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFFEBEE),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "Validation Errors (${res.errorRows.size}):",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color(0xFFC62828)
                                    )
                                    res.errorRows.take(3).forEach { err ->
                                        Text(text = "• $err", fontSize = 11.sp, color = Color(0xFFB71C1C))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        SeniorFriendlyButton(
                            text = "Commit ${res.validMembers.size} Valid Members to Database",
                            icon = Icons.Default.Save,
                            enabled = res.validMembers.isNotEmpty(),
                            onClick = {
                                samajamViewModel.commitImport(adminUser) { count ->
                                    importSuccessMessage = "Successfully imported $count member records into Keraleeya Samajam database with full audit logging."
                                    csvText = ""
                                }
                            }
                        )
                    }
                }
            }

            if (importSuccessMessage != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFE8F5E9),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA5D6A7)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = importSuccessMessage ?: "",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1B5E20)
                        )
                    }
                }
            }
        }
    }
}
