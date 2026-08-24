package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.example.data.model.AdminRole
import com.example.data.model.AdminUser
import com.example.data.model.Member
import com.example.ui.components.CategoryBadge
import com.example.ui.components.SamajamTopHeader
import com.example.ui.components.StatusBadge
import com.example.ui.state.SamajamViewModel
import com.example.ui.state.tr
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMemberListScreen(
    adminUser: AdminUser,
    samajamViewModel: SamajamViewModel,
    onSelectMemberToView: (Member) -> Unit,
    onBack: () -> Unit
) {
    val filteredMembers by samajamViewModel.filteredMembers.collectAsState()
    val searchQuery by samajamViewModel.searchQuery.collectAsState()
    val filterArea by samajamViewModel.filterArea.collectAsState()
    val filterCategory by samajamViewModel.filterCategory.collectAsState()
    val filterStatus by samajamViewModel.filterStatus.collectAsState()
    val filterMissingMobile by samajamViewModel.filterMissingMobile.collectAsState()
    val filterMissingEmail by samajamViewModel.filterMissingEmail.collectAsState()
    val filterIncompleteProfile by samajamViewModel.filterIncompleteProfile.collectAsState()
    val showArchivedOnly by samajamViewModel.showArchivedOnly.collectAsState()

    var memberToEditDirectly by remember { mutableStateOf<Member?>(null) }
    var isCreatingNewMember by remember { mutableStateOf(false) }
    var memberToDeletePermanently by remember { mutableStateOf<Member?>(null) }

    val areaOptions = listOf("All", "Manpada Road", "MIDC Residential", "Ayre Road", "Tilak Road", "Vishnu Nagar", "Pandurangwadi", "Thakurli East")
    val categoryOptions = listOf("All", "Life Member", "Patron Member", "Ordinary Member", "Senior Citizen Life Member")

    Scaffold(
        topBar = {
            SamajamTopHeader(
                title = tr("Member Directory", "അംഗത്വ ഡയറക്ടറി"),
                subtitle = "${filteredMembers.size} Records Found",
                onBack = onBack
            )
        },
        floatingActionButton = {
            if (adminUser.role.canEditMembers) {
                FloatingActionButton(
                    onClick = { isCreatingNewMember = true },
                    containerColor = KeralaGreenPrimary,
                    contentColor = Color.White
                ) {
                    Icon(imageVector = Icons.Default.PersonAdd, contentDescription = "Add New Member")
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Input Field
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { samajamViewModel.searchQuery.value = it },
                        placeholder = { Text(tr("Search by Name, No, Mobile, Area, Pincode...", "പേര്, നമ്പർ, മൊബൈൽ, സ്ഥലം...")) },
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search") },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { samajamViewModel.searchQuery.value = "" }) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Area Filter Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(areaOptions) { area ->
                            FilterChip(
                                selected = filterArea == area,
                                onClick = { samajamViewModel.filterArea.value = area },
                                label = { Text(area, fontSize = 11.5.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Quick Toggle Chips (Missing phone, Incomplete profile, Archived)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            FilterChip(
                                selected = filterMissingMobile,
                                onClick = { samajamViewModel.filterMissingMobile.value = !filterMissingMobile },
                                label = { Text("Missing Mobile (${if (filterMissingMobile) "ON" else "OFF"})", fontSize = 11.sp) }
                            )
                        }
                        item {
                            FilterChip(
                                selected = filterIncompleteProfile,
                                onClick = { samajamViewModel.filterIncompleteProfile.value = !filterIncompleteProfile },
                                label = { Text("Incomplete (<90%)", fontSize = 11.sp) }
                            )
                        }
                        item {
                            FilterChip(
                                selected = showArchivedOnly,
                                onClick = { samajamViewModel.showArchivedOnly.value = !showArchivedOnly },
                                label = { Text("Archived Members", fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }

            // Member Cards List
            if (filteredMembers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = tr("No members match current search / filters", "അംഗങ്ങൾ കണ്ടെത്താനായില്ല"),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredMembers, key = { it.id }) { member ->
                        AdminMemberCard(
                            member = member,
                            adminUser = adminUser,
                            onView = { onSelectMemberToView(member) },
                            onEdit = { memberToEditDirectly = member },
                            onArchive = { samajamViewModel.archiveMember(member.id, member.membershipNo, adminUser) },
                            onRestore = { samajamViewModel.unarchiveMember(member.id, member.membershipNo, adminUser) },
                            onPermanentDelete = { memberToDeletePermanently = member }
                        )
                    }
                }
            }
        }
    }

    // Direct Edit / Add Member Dialog
    if (memberToEditDirectly != null || isCreatingNewMember) {
        val editingMember = memberToEditDirectly ?: Member(
            membershipNo = "KSD-LM-${(1000..9999).random()}",
            memberId = "MID-${(10000..99999).random()}",
            fullName = "",
            mobile = "",
            area = "Manpada Road",
            dombivliZone = "Dombivli East",
            pincode = "421201",
            membershipCategory = "Life Member",
            joiningDate = "01/01/2026",
            membershipStatus = "Active",
            profileCompletion = 70
        )

        AdminEditMemberDialog(
            member = editingMember,
            isNew = isCreatingNewMember,
            onDismiss = {
                memberToEditDirectly = null
                isCreatingNewMember = false
            },
            onSave = { updated ->
                samajamViewModel.saveMember(updated, adminUser, isNew = isCreatingNewMember) {
                    memberToEditDirectly = null
                    isCreatingNewMember = false
                }
            }
        )
    }

    // Permanent Delete Confirmation (Super Admin Only)
    if (memberToDeletePermanently != null) {
        val target = memberToDeletePermanently!!
        AlertDialog(
            onDismissRequest = { memberToDeletePermanently = null },
            title = { Text(tr("Permanent Delete Confirmation", "സ്ഥിരമായി നീക്കം ചെയ്യുക")) },
            text = {
                Text(
                    "Are you sure you want to permanently delete member record for '${target.fullName}' (${target.membershipNo})?\n\nThis action cannot be undone and will delete all associated family members."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        samajamViewModel.permanentDeleteMember(target.id, target.membershipNo, adminUser)
                        memberToDeletePermanently = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Permanent Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { memberToDeletePermanently = null }) {
                    Text(tr("Cancel", "റദ്ദാക്കുക"))
                }
            }
        )
    }
}

@Composable
private fun AdminMemberCard(
    member: Member,
    adminUser: AdminUser,
    onView: () -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onRestore: () -> Unit,
    onPermanentDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onView),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (member.isArchived) Color(0xFFF5F5F5) else MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (member.isArchived) Color.LightGray else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = KeralaGreenContainer,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = KeralaGreenPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = member.fullName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (member.malayalamName.isNotBlank()) {
                            Text(
                                text = member.malayalamName,
                                fontSize = 12.5.sp,
                                color = KeralaGreenPrimary
                            )
                        }
                        Text(
                            text = "${member.membershipNo} • ${member.area} (${member.dombivliZone})",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                StatusBadge(status = if (member.isArchived) "Archived" else member.membershipStatus)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Details row: Mobile, Category, Blood Group
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryBadge(category = member.membershipCategory)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        tint = if (member.mobile.isBlank()) Color.Red else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = member.mobile.ifBlank { "NO MOBILE" },
                        fontSize = 12.sp,
                        color = if (member.mobile.isBlank()) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (member.mobile.isBlank()) FontWeight.Bold else FontWeight.Normal
                    )
                }

                Text(
                    text = "Blood: ${member.bloodGroup}",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            // Admin Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (adminUser.role.canEditMembers) {
                    TextButton(onClick = onEdit) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr("Edit", "മാറ്റുക"), fontSize = 12.5.sp)
                    }
                }

                if (adminUser.role.canApprove) {
                    if (member.isArchived) {
                        TextButton(onClick = onRestore) {
                            Icon(imageVector = Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Restore", fontSize = 12.5.sp)
                        }
                    } else {
                        TextButton(onClick = onArchive) {
                            Icon(imageVector = Icons.Default.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Archive", fontSize = 12.5.sp)
                        }
                    }
                }

                if (adminUser.role == AdminRole.SUPER_ADMIN) {
                    IconButton(onClick = onPermanentDelete) {
                        Icon(imageVector = Icons.Default.DeleteForever, contentDescription = "Permanent Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminEditMemberDialog(
    member: Member,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (Member) -> Unit
) {
    var fullName by remember { mutableStateOf(member.fullName) }
    var malayalamName by remember { mutableStateOf(member.malayalamName) }
    var membershipNo by remember { mutableStateOf(member.membershipNo) }
    var mobile by remember { mutableStateOf(member.mobile) }
    var email by remember { mutableStateOf(member.email) }
    var address by remember { mutableStateOf(member.address) }
    var area by remember { mutableStateOf(member.area) }
    var dombivliZone by remember { mutableStateOf(member.dombivliZone) }
    var pincode by remember { mutableStateOf(member.pincode) }
    var nativePlace by remember { mutableStateOf(member.nativePlace) }
    var nativeDistrict by remember { mutableStateOf(member.nativeDistrict) }
    var category by remember { mutableStateOf(member.membershipCategory) }
    var status by remember { mutableStateOf(member.membershipStatus) }
    var bloodGroup by remember { mutableStateOf(member.bloodGroup) }
    var remarks by remember { mutableStateOf(member.remarks) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isNew) tr("Add New Member", "പുതിയ അംഗത്തെ ചേർക്കുക") else tr("Direct Edit Member Record", "അംഗത്വ വിവരങ്ങൾ എഡിറ്റ് ചെയ്യുക"),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name (English) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = malayalamName,
                    onValueChange = { malayalamName = it },
                    label = { Text("Name in Malayalam (മലയാളത്തിൽ)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = membershipNo,
                        onValueChange = { membershipNo = it.uppercase() },
                        label = { Text("Membership No *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { mobile = it },
                        label = { Text("Mobile *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = area,
                        onValueChange = { area = it },
                        label = { Text("Area / Locality") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = pincode,
                        onValueChange = { pincode = it },
                        label = { Text("PIN Code") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Residential Address") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = nativeDistrict,
                        onValueChange = { nativeDistrict = it },
                        label = { Text("Native District") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bloodGroup,
                        onValueChange = { bloodGroup = it },
                        label = { Text("Blood Group") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Administrative Remarks / Audit Note") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (fullName.isNotBlank() && membershipNo.isNotBlank()) {
                        onSave(
                            member.copy(
                                fullName = fullName.trim(),
                                malayalamName = malayalamName.trim(),
                                membershipNo = membershipNo.trim(),
                                mobile = mobile.trim(),
                                email = email.trim(),
                                address = address.trim(),
                                area = area.trim(),
                                dombivliZone = dombivliZone.trim(),
                                pincode = pincode.trim(),
                                nativeDistrict = nativeDistrict.trim(),
                                bloodGroup = bloodGroup.trim(),
                                remarks = remarks.trim()
                            )
                        )
                    }
                },
                enabled = fullName.isNotBlank() && membershipNo.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = KeralaGreenPrimary)
            ) {
                Text(tr("Save to Database", "സേവ് ചെയ്യുക"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Cancel", "റദ്ദാക്കുക"))
            }
        }
    )
}
