package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.data.model.AdminUser
import com.example.data.model.UpdateRequest
import com.example.ui.components.SamajamTopHeader
import com.example.ui.state.SamajamViewModel
import com.example.ui.state.tr
import com.example.ui.theme.KeralaGreenContainer
import com.example.ui.theme.KeralaGreenDark
import com.example.ui.theme.KeralaGreenPrimary
import com.example.ui.theme.KeralaTerracotta
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AdminApprovalScreen(
    adminUser: AdminUser,
    samajamViewModel: SamajamViewModel,
    onBack: () -> Unit
) {
    val pendingUpdates by samajamViewModel.pendingUpdates.collectAsState()
    val allUpdates by samajamViewModel.allUpdates.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0: Pending, 1: All History
    var requestToReject by remember { mutableStateOf<UpdateRequest?>(null) }
    var requestToClarify by remember { mutableStateOf<UpdateRequest?>(null) }

    val displayedList = if (selectedTab == 0) pendingUpdates else allUpdates
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    Scaffold(
        topBar = {
            SamajamTopHeader(
                title = tr("Update Verification Queue", "അപേക്ഷകൾ പരിശോധിക്കുക"),
                subtitle = "${pendingUpdates.size} Updates Awaiting Approval",
                onBack = onBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Tab Selector
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = KeralaGreenPrimary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = "Pending Approvals (${pendingUpdates.size})",
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            text = "All Requests History (${allUpdates.size})",
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }

            if (displayedList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.CheckCircleOutline,
                            contentDescription = null,
                            tint = KeralaGreenPrimary,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = tr("No pending update requests in queue", "തീർപ്പുകൽപ്പിക്കാത്ത അപേക്ഷകളില്ല"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = tr("All member-submitted profile updates have been verified.", "എല്ലാ അപേക്ഷകളും പരിശോധിച്ചു കഴിഞ്ഞു."),
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(displayedList, key = { it.id }) { req ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // Header: Member & Status
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = req.memberName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = req.membershipNo,
                                            fontSize = 12.5.sp,
                                            color = KeralaGreenPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = when (req.status) {
                                            "APPROVED" -> Color(0xFFE8F5E9)
                                            "REJECTED" -> Color(0xFFFFEBEE)
                                            "NEEDS_CLARIFICATION" -> Color(0xFFFFF3E0)
                                            else -> Color(0xFFFFF8E1)
                                        }
                                    ) {
                                        Text(
                                            text = req.status,
                                            color = when (req.status) {
                                                "APPROVED" -> Color(0xFF2E7D32)
                                                "REJECTED" -> Color(0xFFC62828)
                                                "NEEDS_CLARIFICATION" -> Color(0xFFE65100)
                                                else -> Color(0xFFF57F17)
                                            },
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Field Comparison Box (Old vs New)
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "FIELD: ${req.fieldDisplayName.uppercase()}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Spacer(modifier = Modifier.height(6.dp))

                                        // Old Value
                                        Row(verticalAlignment = Alignment.Top) {
                                            Text(
                                                text = "Current Value: ",
                                                fontSize = 12.sp,
                                                color = Color(0xFF757575),
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = req.oldValue.ifBlank { "(Empty / None)" },
                                                fontSize = 12.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        // New Value
                                        Row(
                                            verticalAlignment = Alignment.Top,
                                            modifier = Modifier.padding(top = 4.dp)
                                        ) {
                                            Text(
                                                text = "Requested Value: ",
                                                fontSize = 12.sp,
                                                color = KeralaGreenDark,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = req.newValue,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = KeralaGreenPrimary
                                            )
                                        }
                                    }
                                }

                                if (req.reasonOrCorrection.isNotBlank()) {
                                    Text(
                                        text = "Member's Reason: \"${req.reasonOrCorrection}\"",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }

                                Text(
                                    text = "Submitted on: ${dateFormat.format(Date(req.requestDate))}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.padding(top = 4.dp)
                                )

                                if (req.reviewedBy.isNotBlank()) {
                                    Text(
                                        text = "Reviewed by: ${req.reviewedBy} • Remarks: ${req.adminRemarks}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }

                                // Action Buttons for Pending Requests
                                if (req.status == "PENDING" && adminUser.role.canApprove) {
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                samajamViewModel.approveUpdateRequest(
                                                    request = req,
                                                    adminUser = adminUser,
                                                    remarks = "Verified & Approved by ${adminUser.fullName}"
                                                )
                                            },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = KeralaGreenPrimary),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Approve & Update", fontSize = 12.sp)
                                        }

                                        OutlinedButton(
                                            onClick = { requestToClarify = req },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Clarify", fontSize = 12.sp)
                                        }

                                        OutlinedButton(
                                            onClick = { requestToReject = req },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Reject", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Rejection Remarks Dialog
    if (requestToReject != null) {
        var remarks by remember { mutableStateOf("Address proof or documentation required.") }
        AlertDialog(
            onDismissRequest = { requestToReject = null },
            title = { Text("Reject Update Request") },
            text = {
                Column {
                    Text("Please provide the official reason for rejecting this change request:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = remarks,
                        onValueChange = { remarks = it },
                        label = { Text("Rejection Remarks") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        samajamViewModel.rejectUpdateRequest(requestToReject!!, adminUser, remarks)
                        requestToReject = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Confirm Reject")
                }
            },
            dismissButton = {
                TextButton(onClick = { requestToReject = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Clarification Dialog
    if (requestToClarify != null) {
        var clarifyNotes by remember { mutableStateOf("Please submit supporting ID copy at Samajam office.") }
        AlertDialog(
            onDismissRequest = { requestToClarify = null },
            title = { Text("Request Clarification from Member") },
            text = {
                Column {
                    Text("Enter instructions or clarification needed from member:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = clarifyNotes,
                        onValueChange = { clarifyNotes = it },
                        label = { Text("Clarification Note") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        samajamViewModel.requestClarification(requestToClarify!!, adminUser, clarifyNotes)
                        requestToClarify = null
                    }
                ) {
                    Text("Send Request")
                }
            },
            dismissButton = {
                TextButton(onClick = { requestToClarify = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
