package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.data.model.AdminRole
import com.example.data.model.AdminUser
import com.example.ui.components.SamajamTopHeader
import com.example.ui.components.SeniorFriendlyButton
import com.example.ui.state.AdminAuthState
import com.example.ui.state.AuthViewModel
import com.example.ui.state.tr
import com.example.ui.theme.KeralaGreenPrimary
import com.example.ui.theme.KeralaTerracotta

@Composable
fun AdminLoginScreen(
    authViewModel: AuthViewModel,
    onLoginSuccess: (AdminUser) -> Unit,
    onBack: () -> Unit
) {
    val adminAuthState by authViewModel.adminAuthState.collectAsState()
    var usernameInput by remember { mutableStateOf("superadmin") }
    var passwordInput by remember { mutableStateOf("admin123") }

    LaunchedEffect(adminAuthState) {
        if (adminAuthState is AdminAuthState.Authenticated) {
            onLoginSuccess((adminAuthState as AdminAuthState.Authenticated).user)
        }
    }

    Scaffold(
        topBar = {
            SamajamTopHeader(
                title = tr("Administrator Portal", "ഭരണസമിതി പോർട്ടൽ"),
                subtitle = "Authorized Personnel & Office Staff",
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = KeralaTerracotta,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = tr("Admin Authentication", "ഭരണസമിതി ലോഗിൻ"),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Role-Based Access Control",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = { usernameInput = it },
                        label = { Text("Username") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Password / Security Key") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    SeniorFriendlyButton(
                        text = tr("Login to Admin Panel", "ലോഗിൻ ചെയ്യുക"),
                        icon = Icons.Default.Login,
                        onClick = {
                            authViewModel.loginAdmin(usernameInput, passwordInput)
                        }
                    )
                }
            }

            // Quick Role Switcher for instant testing of permissions
            Text(
                text = tr("QUICK LOGIN AS TEST SAMAJAM OFFICIAL", "ടെസ്റ്റ് അഡ്മിൻ റോളുകൾ (ടാപ്പ് ചെയ്യുക)"),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.outline,
                letterSpacing = 0.8.sp
            )

            authViewModel.defaultAdminUsers.forEach { user ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            authViewModel.quickLoginAdminRole(user.role)
                        },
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
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = user.fullName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = when (user.role) {
                                        AdminRole.SUPER_ADMIN -> Color(0xFFFFEBEE)
                                        AdminRole.MEMBERSHIP_ADMIN -> Color(0xFFE8F5E9)
                                        AdminRole.DATA_ENTRY_ADMIN -> Color(0xFFFFF3E0)
                                        AdminRole.VIEWER -> Color(0xFFECEFF1)
                                    }
                                ) {
                                    Text(
                                        text = user.role.roleTitle,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when (user.role) {
                                            AdminRole.SUPER_ADMIN -> Color(0xFFC62828)
                                            AdminRole.MEMBERSHIP_ADMIN -> Color(0xFF2E7D32)
                                            AdminRole.DATA_ENTRY_ADMIN -> Color(0xFFE65100)
                                            AdminRole.VIEWER -> Color(0xFF37474F)
                                        },
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = user.designation,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Login",
                            tint = KeralaGreenPrimary
                        )
                    }
                }
            }
        }
    }
}
