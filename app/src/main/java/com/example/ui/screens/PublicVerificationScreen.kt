package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.example.ui.components.CategoryBadge
import com.example.ui.components.SamajamTopHeader
import com.example.ui.components.SeniorFriendlyButton
import com.example.ui.components.StatusBadge
import com.example.ui.state.SamajamViewModel
import com.example.ui.state.tr
import com.example.ui.theme.KasavuGold
import com.example.ui.theme.KeralaGreenContainer
import com.example.ui.theme.KeralaGreenDark
import com.example.ui.theme.KeralaGreenPrimary

@Composable
fun PublicVerificationScreen(
    samajamViewModel: SamajamViewModel,
    onBack: () -> Unit
) {
    val verificationResult by samajamViewModel.verificationResult.collectAsState()
    var searchInput by remember { mutableStateOf("KSD-LM-1042") }
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            SamajamTopHeader(
                title = tr("Official Membership Verification", "അംഗത്വ പരിശോധന"),
                subtitle = "Public Digital Verification Portal",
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
            // Search Input Box
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = tr("Verify Keraleeya Samajam Dombivli Membership", "സമാജം അംഗത്വം പരിശോധിക്കുക"),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = tr(
                            "Enter the official Membership Number (e.g. KSD-LM-1042) or QR verification string to verify authenticity.",
                            "അംഗത്വ നമ്പറോ ക്യുആർ കോഡ് വിവരങ്ങളോ നൽകി പരിശോധിക്കുക."
                        ),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = searchInput,
                        onValueChange = { searchInput = it.uppercase() },
                        label = { Text(tr("Membership Number / QR String", "അംഗത്വ നമ്പർ")) },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = null)
                        },
                        trailingIcon = {
                            if (searchInput.isNotEmpty()) {
                                IconButton(onClick = { searchInput = "" }) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    SeniorFriendlyButton(
                        text = tr("Verify Membership Now", "ഇപ്പോൾ പരിശോധിക്കുക"),
                        icon = Icons.Default.CheckCircle,
                        enabled = searchInput.isNotBlank(),
                        onClick = {
                            samajamViewModel.verifyMembership(searchInput)
                        }
                    )
                }
            }

            // Quick Samples Pill Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Try:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline
                )
                listOf("KSD-LM-1042", "KSD-PM-2089", "KSD-LM-3011").forEach { sampleNo ->
                    SuggestionChip(
                        onClick = {
                            searchInput = sampleNo
                            samajamViewModel.verifyMembership(sampleNo)
                        },
                        label = { Text(sampleNo, fontSize = 11.5.sp) }
                    )
                }
            }

            // Result Display
            if (verificationResult.isSearched) {
                if (verificationResult.isValid) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(2.dp, KeralaGreenPrimary)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Verified Official Stamp
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFE8F5E9),
                                border = androidx.compose.foundation.BorderStroke(2.dp, KeralaGreenPrimary),
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verified",
                                        tint = KeralaGreenPrimary,
                                        modifier = Modifier.size(40.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "OFFICIALLY VERIFIED MEMBER",
                                color = KeralaGreenDark,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Keraleeya Samajam (Regd.) Dombivli",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )

                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                VerificationRow("Full Name", verificationResult.memberName)
                                if (verificationResult.malayalamName.isNotBlank()) {
                                    VerificationRow("Malayalam Name", verificationResult.malayalamName)
                                }
                                VerificationRow("Membership No", verificationResult.membershipNo)
                                VerificationRow("Category", verificationResult.membershipCategory)
                                VerificationRow("Status", verificationResult.membershipStatus)
                                VerificationRow("Member Since", verificationResult.joiningYear)
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF1F8E9),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = KeralaGreenPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = tr(
                                            "Privacy Note: Contact & residential details are protected under Samajam data privacy rules.",
                                            "സ്വകാര്യതാ നയം: അംഗങ്ങളുടെ ഫോൺ നമ്പറും വിലാസവും പബ്ലിക് വെരിഫിക്കേഷനിൽ മറയ്ക്കപ്പെട്ടിരിക്കുന്നു."
                                        ),
                                        fontSize = 11.5.sp,
                                        color = Color(0xFF33691E)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFE57373))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = "Invalid",
                                tint = Color(0xFFC62828),
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "VERIFICATION FAILED",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC62828)
                            )
                            Text(
                                text = verificationResult.message,
                                fontSize = 13.sp,
                                color = Color(0xFFB71C1C),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerificationRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
