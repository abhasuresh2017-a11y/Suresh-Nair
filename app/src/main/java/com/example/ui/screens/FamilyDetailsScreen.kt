package com.example.ui.screens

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
import com.example.data.model.FamilyMember
import com.example.data.model.Member
import com.example.ui.components.SamajamTopHeader
import com.example.ui.components.SeniorFriendlyButton
import com.example.ui.state.SamajamViewModel
import com.example.ui.state.tr
import com.example.ui.theme.KeralaGreenContainer
import com.example.ui.theme.KeralaGreenPrimary

@Composable
fun FamilyDetailsScreen(
    member: Member,
    samajamViewModel: SamajamViewModel,
    onBack: () -> Unit
) {
    val familyMembers by samajamViewModel.getFamilyMembers(member.membershipNo)
        .collectAsState(initial = emptyList())

    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            SamajamTopHeader(
                title = tr("Family Members", "കുടുംബാംഗങ്ങൾ"),
                subtitle = "${member.fullName} (${member.membershipNo})",
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = KeralaGreenPrimary,
                contentColor = Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Family Member")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Header summary
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = KeralaGreenContainer)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.FamilyRestroom,
                        contentDescription = null,
                        tint = KeralaGreenPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = tr("Registered Family Unit", "രജിസ്റ്റർ ചെയ്ത കുടുംബം"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color(0xFF0C4A2E)
                        )
                        Text(
                            text = "${familyMembers.size} ${tr("family members associated with", "കുടുംബാംഗങ്ങൾ")} ${member.membershipNo}",
                            fontSize = 12.5.sp,
                            color = Color(0xFF136A3E)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (familyMembers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.PeopleOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = tr("No family members added yet", "കുടുംബാംഗങ്ങൾ ചേർത്തിട്ടില്ല"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = tr("Tap + to register spouse, children or parents", "+ ബട്ടൺ ക്ലിക്ക് ചെയ്ത് കുടുംബാംഗങ്ങളെ ചേർക്കുക"),
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(familyMembers, key = { it.id }) { fam ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = KeralaGreenContainer,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = when (fam.relation.lowercase()) {
                                                    "spouse", "wife", "husband" -> Icons.Default.Favorite
                                                    "son", "daughter" -> Icons.Default.ChildCare
                                                    else -> Icons.Default.Person
                                                },
                                                contentDescription = null,
                                                tint = KeralaGreenPrimary,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Text(
                                            text = fam.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (fam.malayalamName.isNotBlank()) {
                                            Text(
                                                text = fam.malayalamName,
                                                fontSize = 12.5.sp,
                                                color = KeralaGreenPrimary
                                            )
                                        }
                                        Text(
                                            text = "${fam.relation} • DOB: ${fam.dob.ifBlank { "N/A" }} • Blood: ${fam.bloodGroup.ifBlank { "N/A" }}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                        if (fam.mobile.isNotBlank()) {
                                            Text(
                                                text = "Mobile: ${fam.mobile}",
                                                fontSize = 11.5.sp,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = { samajamViewModel.deleteFamilyMember(fam) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddFamilyMemberDialog(
            membershipNo = member.membershipNo,
            onDismiss = { showAddDialog = false },
            onAdd = { newFam ->
                samajamViewModel.addFamilyMember(newFam) {
                    showAddDialog = false
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddFamilyMemberDialog(
    membershipNo: String,
    onDismiss: () -> Unit,
    onAdd: (FamilyMember) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var malayalamName by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("Spouse") }
    var dob by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("O+ve") }
    var occupation by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }

    val relationOptions = listOf("Spouse", "Son", "Daughter", "Father", "Mother", "Brother", "Sister")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = tr("Add Family Member", "കുടുംബാംഗത്തെ ചേർക്കുക"),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(tr("Full Name (English)", "പൂർണ്ണ പേര്")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = malayalamName,
                    onValueChange = { malayalamName = it },
                    label = { Text(tr("Name in Malayalam", "മലയാളത്തിലുള്ള പേര്")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Relation Selector
                Text(
                    text = tr("Relationship to Member", "ബന്ധം"),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    relationOptions.take(4).forEach { rel ->
                        FilterChip(
                            selected = relation == rel,
                            onClick = { relation = rel },
                            label = { Text(rel, fontSize = 11.sp) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = dob,
                        onValueChange = { dob = it },
                        label = { Text(tr("DOB (DD/MM/YYYY)", "ജനന തീയതി")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bloodGroup,
                        onValueChange = { bloodGroup = it },
                        label = { Text(tr("Blood Group", "രക്തഗ്രൂപ്പ്")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = occupation,
                    onValueChange = { occupation = it },
                    label = { Text(tr("Occupation / Student", "തൊഴിൽ / വിദ്യാഭ്യാസം")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it },
                    label = { Text(tr("Mobile (Optional)", "മൊബൈൽ")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(
                            FamilyMember(
                                membershipNo = membershipNo,
                                name = name.trim(),
                                malayalamName = malayalamName.trim(),
                                relation = relation,
                                dob = dob.trim(),
                                bloodGroup = bloodGroup.trim(),
                                occupation = occupation.trim(),
                                mobile = mobile.trim()
                            )
                        )
                    }
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = KeralaGreenPrimary)
            ) {
                Text(tr("Add Member", "ചേർക്കുക"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Cancel", "റദ്ദാക്കുക"))
            }
        }
    )
}
