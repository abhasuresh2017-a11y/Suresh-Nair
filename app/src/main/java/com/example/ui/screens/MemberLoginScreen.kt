package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Member
import com.example.ui.components.SamajamTopHeader
import com.example.ui.components.SeniorFriendlyButton
import com.example.ui.state.AuthViewModel
import com.example.ui.state.MemberAuthState
import com.example.ui.state.tr
import com.example.ui.theme.KasavuGold
import com.example.ui.theme.KeralaGreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberLoginScreen(
    authViewModel: AuthViewModel,
    membersList: List<Member>,
    onLoginSuccess: (Member) -> Unit,
    onBack: () -> Unit
) {
    val authState by authViewModel.memberAuthState.collectAsState()

    var membershipNoInput by remember { mutableStateOf("KSD-LM-1042") }
    var mobileInput by remember { mutableStateOf("9820123456") }
    var otpInput by remember { mutableStateOf("7294") }

    LaunchedEffect(authState) {
        if (authState is MemberAuthState.Authenticated) {
            onLoginSuccess((authState as MemberAuthState.Authenticated).member)
        }
    }

    Scaffold(
        topBar = {
            SamajamTopHeader(
                title = tr("Member Login", "അംഗ ലോഗിൻ"),
                subtitle = tr("OTP Verification", "ഒ.ടി.പി പരിശോധന"),
                onBack = onBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            when (val state = authState) {
                is MemberAuthState.OtpSent -> {
                    // Step 2: Enter OTP Screen
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = tr("Enter Verification Code (OTP)", "പരിശോധന കോഡ് നൽകുക"),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = tr(
                                    "A 4-digit verification code has been sent to registered mobile ${state.mobileMasked} for Membership ${state.membershipNo}.",
                                    "${state.membershipNo} എന്ന അംഗത്വത്തിന്റെ രജിസ്റ്റർ ചെയ്ത മൊബൈൽ ${state.mobileMasked} ലേക്ക് 4 അക്ക OTP അയച്ചിട്ടുണ്ട്."
                                ),
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            // Helper hint showing simulated OTP
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFFF8E1),
                                border = androidx.compose.foundation.BorderStroke(1.dp, KasavuGold)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = Color(0xFFB8860B),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "OTP Generated: ${state.simulatedOtp}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF7A5900)
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = otpInput,
                                onValueChange = { if (it.length <= 6) otpInput = it },
                                label = { Text(tr("4-Digit OTP", "4 അക്ക OTP")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            SeniorFriendlyButton(
                                text = tr("Verify & Login", "പരിശോധിച്ച് ലോഗിൻ ചെയ്യുക"),
                                icon = Icons.Default.Check,
                                onClick = {
                                    authViewModel.verifyOtp(state.membershipNo, otpInput)
                                }
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            TextButton(
                                onClick = { authViewModel.logoutMember() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(tr("← Change Membership Number", "← അംഗത്വ നമ്പർ മാറ്റുക"))
                            }
                        }
                    }
                }

                else -> {
                    // Step 1: Membership No + Mobile Input
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = tr("Member Identification", "അംഗത്വ തിരിച്ചറിയൽ"),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = tr(
                                    "Enter your registered Membership Number and Mobile Number to receive an OTP.",
                                    "നിങ്ങളുടെ അംഗത്വ നമ്പറും രജിസ്റ്റർ ചെയ്ത മൊബൈൽ നമ്പറും നൽകുക."
                                ),
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                            )

                            OutlinedTextField(
                                value = membershipNoInput,
                                onValueChange = { membershipNoInput = it.uppercase() },
                                label = { Text(tr("Membership Number (e.g. KSD-LM-1042)", "അംഗത്വ നമ്പർ")) },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Default.Badge, contentDescription = null)
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedTextField(
                                value = mobileInput,
                                onValueChange = { mobileInput = it },
                                label = { Text(tr("Registered Mobile Number", "രജിസ്റ്റർ ചെയ്ത മൊബൈൽ")) },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Default.Phone, contentDescription = null)
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            if (state is MemberAuthState.Error) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 14.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFFFEBEE),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFCDD2))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ErrorOutline,
                                            contentDescription = null,
                                            tint = Color(0xFFC62828),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = tr(state.messageEn, state.messageMl),
                                            color = Color(0xFFC62828),
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            SeniorFriendlyButton(
                                text = tr("Send OTP to Mobile", "മൊബൈലിലേക്ക് OTP അയക്കുക"),
                                icon = Icons.Default.Send,
                                enabled = membershipNoInput.isNotBlank() && mobileInput.isNotBlank(),
                                onClick = {
                                    authViewModel.requestMemberOtp(membershipNoInput, mobileInput)
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Demo / Quick Login Helper for Testing Different Members
                    Text(
                        text = tr("QUICK LOGIN AS SAMPLE MEMBER (TAP TO TEST)", "ഡെമോ അംഗങ്ങൾ (പരിശോധിക്കാൻ ക്ലിക്ക് ചെയ്യുക)"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline,
                        letterSpacing = 0.8.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    membersList.take(4).forEach { member ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    membershipNoInput = member.membershipNo
                                    mobileInput = member.mobile
                                    authViewModel.quickLoginMember(member)
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "${member.fullName} (${member.membershipNo})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "${member.membershipCategory} • ${member.area}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.Login,
                                    contentDescription = "Login",
                                    tint = KeralaGreenPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
