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
import com.example.data.model.Member
import com.example.ui.components.SamajamTopHeader
import com.example.ui.components.SeniorFriendlyButton
import com.example.ui.state.SamajamViewModel
import com.example.ui.state.tr
import com.example.ui.theme.KasavuGold
import com.example.ui.theme.KeralaGreenContainer
import com.example.ui.theme.KeralaGreenPrimary

data class EditableFieldOption(
    val key: String,
    val nameEn: String,
    val nameMl: String,
    val currentValue: (Member) -> String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateProfileScreen(
    member: Member,
    samajamViewModel: SamajamViewModel,
    preSelectedFieldKey: String? = null,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()

    val fieldOptions = remember {
        listOf(
            EditableFieldOption("mobile", "Mobile Number", "മൊബൈൽ നമ്പർ") { it.mobile },
            EditableFieldOption("whatsapp", "WhatsApp Number", "വാട്ട്‌സ്ആപ്പ് നമ്പർ") { it.whatsapp },
            EditableFieldOption("email", "Email Address", "ഇമെയിൽ വിലാസം") { it.email },
            EditableFieldOption("address", "Residential Address", "താമസ വിലാസം") { it.address },
            EditableFieldOption("area", "Area / Locality", "പ്രദേശം") { it.area },
            EditableFieldOption("pincode", "PIN Code", "പിൻ കോഡ്") { it.pincode },
            EditableFieldOption("malayalamName", "Name in Malayalam", "മലയാളത്തിലുള്ള പേര്") { it.malayalamName },
            EditableFieldOption("nativePlace", "Native Place in Kerala", "കേരളത്തിലെ സ്വദേശം") { it.nativePlace },
            EditableFieldOption("nativeDistrict", "Native District", "സ്വദേശ ജില്ല") { it.nativeDistrict },
            EditableFieldOption("keralaAddress", "Kerala Address", "കേരളത്തിലെ വിലാസം") { it.keralaAddress },
            EditableFieldOption("occupation", "Occupation", "തൊഴിൽ") { it.occupation },
            EditableFieldOption("bloodGroup", "Blood Group", "രക്തഗ്രൂപ്പ്") { it.bloodGroup },
            EditableFieldOption("spouseName", "Spouse Name", "പങ്കാളിയുടെ പേര്") { it.spouseName },
            EditableFieldOption("spouseMembershipNo", "Spouse Membership No", "പങ്കാളിയുടെ അംഗത്വ നമ്പർ") { it.spouseMembershipNo },
            EditableFieldOption("dob", "Date of Birth", "ജനന തീയതി") { it.dob },
            EditableFieldOption("photoUri", "Member Photograph / Avatar", "ഫോട്ടോ ലിങ്ക് / വിവരണം") { it.photoUri }
        )
    }

    var selectedOption by remember {
        mutableStateOf(
            fieldOptions.find { it.key.equals(preSelectedFieldKey, ignoreCase = true) } ?: fieldOptions[0]
        )
    }

    var newValueInput by remember(selectedOption) {
        mutableStateOf(selectedOption.currentValue(member))
    }

    var reasonInput by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var submitStatusMessage by remember { mutableStateOf<String?>(null) }
    var isExpandedDropdown by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            SamajamTopHeader(
                title = tr("Submit Profile Correction", "വിവരങ്ങൾ തിരുത്താൻ അപേക്ഷിക്കുക"),
                subtitle = tr("Pending Administrator Verification", "ഭരണസമിതി പരിശോധനക്ക്"),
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
            // Security Notice Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFE8F5E9),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA5D6A7))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = KeralaGreenPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = tr("Verification Policy", "സ്ഥിരീകരണ നയം"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = Color(0xFF1B5E20)
                        )
                        Text(
                            text = tr(
                                "To protect membership integrity, submitted updates do not overwrite the master database immediately. An Administrator will verify and approve your request with full audit tracking.",
                                "അംഗത്വ ഡാറ്റയുടെ സുരക്ഷിതത്വത്തിനായി, നിങ്ങൾ നൽകുന്ന വിവരങ്ങൾ സമാജം അഡ്മിനിസ്ട്രേറ്റർ പരിശോധിച്ച് അംഗീകരിച്ച ശേഷം മാത്രമേ മാസ്റ്റർ ഡാറ്റാബേസിൽ മാറ്റപ്പെടുകയുള്ളൂ."
                            ),
                            fontSize = 12.5.sp,
                            color = Color(0xFF2E7D32),
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            // Correction Form Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = tr("Select Field to Update", "മാറ്റേണ്ട വിവരം തിരഞ്ഞെടുക്കുക"),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Dropdown for Selecting Field
                    ExposedDropdownMenuBox(
                        expanded = isExpandedDropdown,
                        onExpandedChange = { isExpandedDropdown = !isExpandedDropdown }
                    ) {
                        OutlinedTextField(
                            value = tr(selectedOption.nameEn, selectedOption.nameMl),
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpandedDropdown) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = isExpandedDropdown,
                            onDismissRequest = { isExpandedDropdown = false }
                        ) {
                            fieldOptions.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(tr(opt.nameEn, opt.nameMl)) },
                                    onClick = {
                                        selectedOption = opt
                                        isExpandedDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    // Existing Master Value Display
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = tr("Current Database Value:", "നിലവിലെ വിവരങ്ങൾ:"),
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = selectedOption.currentValue(member).ifBlank { "(Empty / Not provided)" },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    // New Value Input Field
                    OutlinedTextField(
                        value = newValueInput,
                        onValueChange = { newValueInput = it },
                        label = { Text(tr("New Corrected Value", "പുതിയ ശരിയായ വിവരം")) },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null)
                        },
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Reason or Supporting Remark
                    OutlinedTextField(
                        value = reasonInput,
                        onValueChange = { reasonInput = it },
                        label = { Text(tr("Reason for Correction (e.g. Shifted flat, new phone)", "കാരണം / കുറിപ്പ്")) },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Comment, contentDescription = null)
                        },
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (submitStatusMessage != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFE8F5E9),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA5D6A7))
                        ) {
                            Text(
                                text = submitStatusMessage ?: "",
                                color = Color(0xFF2E7D32),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    SeniorFriendlyButton(
                        text = tr("Submit to Samajam Office", "സമാജം ഓഫീസിലേക്ക് അപേക്ഷിക്കുക"),
                        icon = Icons.Default.Send,
                        enabled = newValueInput.isNotBlank() && !isSubmitting,
                        onClick = {
                            isSubmitting = true
                            samajamViewModel.submitUpdateRequest(
                                member = member,
                                fieldName = selectedOption.key,
                                fieldDisplayName = selectedOption.nameEn,
                                oldValue = selectedOption.currentValue(member),
                                newValue = newValueInput.trim(),
                                reason = reasonInput.trim()
                            ) { success, msg ->
                                isSubmitting = false
                                submitStatusMessage = msg
                                if (success) {
                                    reasonInput = ""
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
