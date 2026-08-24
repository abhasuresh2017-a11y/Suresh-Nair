package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.SamajamDatabase
import com.example.data.model.AdminUser
import com.example.data.model.FamilyMember
import com.example.data.model.Member
import com.example.data.model.UpdateRequest
import com.example.data.repository.SamajamRepository
import com.example.ui.screens.*
import com.example.ui.state.*
import com.example.ui.theme.MyApplicationTheme

sealed class AppDestination {
    object Home : AppDestination()
    object MemberLogin : AppDestination()
    data class MemberDashboard(val member: Member) : AppDestination()
    data class MemberProfile(val member: Member) : AppDestination()
    data class UpdateProfile(val member: Member, val preselectedField: String? = null) : AppDestination()
    data class FamilyDetails(val member: Member) : AppDestination()
    data class DigitalCard(val member: Member) : AppDestination()
    object PublicVerification : AppDestination()
    object AboutSamajam : AppDestination()
    object ContactSamajam : AppDestination()
    object AdminLogin : AppDestination()
    data class AdminDashboard(val adminUser: AdminUser) : AppDestination()
    data class AdminMemberList(val adminUser: AdminUser) : AppDestination()
    data class AdminApprovals(val adminUser: AdminUser) : AppDestination()
    data class AdminImport(val adminUser: AdminUser) : AppDestination()
    data class AdminExport(val adminUser: AdminUser) : AppDestination()
    data class AdminSync(val adminUser: AdminUser) : AppDestination()
    data class AdminAudit(val adminUser: AdminUser) : AppDestination()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = SamajamDatabase.getDatabase(applicationContext)
        val repository = SamajamRepository(
            memberDao = db.memberDao(),
            familyMemberDao = db.familyMemberDao(),
            updateRequestDao = db.updateRequestDao(),
            auditLogDao = db.auditLogDao()
        )

        setContent {
            val appLanguage by LanguageManager.currentLanguage.collectAsState()

            CompositionLocalProvider(LocalAppLanguage provides appLanguage) {
                MyApplicationTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        val authViewModel: AuthViewModel = remember { AuthViewModel(repository) }
                        val samajamViewModel: SamajamViewModel = remember { SamajamViewModel(repository) }

                        SamajamApp(
                            authViewModel = authViewModel,
                            samajamViewModel = samajamViewModel
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SamajamApp(
    authViewModel: AuthViewModel,
    samajamViewModel: SamajamViewModel
) {
    var currentScreen by remember { mutableStateOf<AppDestination>(AppDestination.Home) }
    val allMembers by samajamViewModel.allMembers.collectAsState()
    val memberAuthState by authViewModel.memberAuthState.collectAsState()
    val adminAuthState by authViewModel.adminAuthState.collectAsState()

    // Keep logged-in member in sync if database updates
    val loggedInMember = (memberAuthState as? MemberAuthState.Authenticated)?.member?.let { currentAuthMember ->
        allMembers.find { it.membershipNo == currentAuthMember.membershipNo } ?: currentAuthMember
    }

    val memberUpdateRequests by produceState<List<UpdateRequest>>(initialValue = emptyList(), key1 = loggedInMember) {
        if (loggedInMember != null) {
            samajamViewModel.getUpdateRequestsForMember(loggedInMember.membershipNo).collect {
                value = it
            }
        } else {
            value = emptyList()
        }
    }

    val familyMembersList by produceState<List<FamilyMember>>(initialValue = emptyList(), key1 = loggedInMember) {
        if (loggedInMember != null) {
            samajamViewModel.getFamilyMembers(loggedInMember.membershipNo).collect {
                value = it
            }
        } else {
            value = emptyList()
        }
    }

    // Back Handler Navigation
    BackHandler(enabled = currentScreen !is AppDestination.Home) {
        currentScreen = when (val screen = currentScreen) {
            is AppDestination.MemberDashboard -> AppDestination.Home
            is AppDestination.MemberProfile -> AppDestination.MemberDashboard(screen.member)
            is AppDestination.UpdateProfile -> AppDestination.MemberDashboard(screen.member)
            is AppDestination.FamilyDetails -> AppDestination.MemberDashboard(screen.member)
            is AppDestination.DigitalCard -> AppDestination.MemberDashboard(screen.member)
            is AppDestination.AdminDashboard -> AppDestination.Home
            is AppDestination.AdminMemberList -> AppDestination.AdminDashboard(screen.adminUser)
            is AppDestination.AdminApprovals -> AppDestination.AdminDashboard(screen.adminUser)
            is AppDestination.AdminImport -> AppDestination.AdminDashboard(screen.adminUser)
            is AppDestination.AdminExport -> AppDestination.AdminDashboard(screen.adminUser)
            is AppDestination.AdminSync -> AppDestination.AdminDashboard(screen.adminUser)
            is AppDestination.AdminAudit -> AppDestination.AdminDashboard(screen.adminUser)
            else -> AppDestination.Home
        }
    }

    when (val screen = currentScreen) {
        is AppDestination.Home -> {
            HomeScreen(
                onNavigateToMemberLogin = {
                    if (loggedInMember != null) {
                        currentScreen = AppDestination.MemberDashboard(loggedInMember)
                    } else {
                        currentScreen = AppDestination.MemberLogin
                    }
                },
                onNavigateToVerification = { currentScreen = AppDestination.PublicVerification },
                onNavigateToAbout = { currentScreen = AppDestination.AboutSamajam },
                onNavigateToContact = { currentScreen = AppDestination.ContactSamajam },
                onNavigateToAdminLogin = {
                    val adminUser = (adminAuthState as? AdminAuthState.Authenticated)?.user
                    if (adminUser != null) {
                        currentScreen = AppDestination.AdminDashboard(adminUser)
                    } else {
                        currentScreen = AppDestination.AdminLogin
                    }
                },
                totalMembersCount = allMembers.size
            )
        }

        is AppDestination.MemberLogin -> {
            MemberLoginScreen(
                authViewModel = authViewModel,
                membersList = allMembers,
                onLoginSuccess = { member ->
                    currentScreen = AppDestination.MemberDashboard(member)
                },
                onBack = { currentScreen = AppDestination.Home }
            )
        }

        is AppDestination.MemberDashboard -> {
            val activeMember = loggedInMember ?: screen.member
            MemberDashboardScreen(
                member = activeMember,
                memberUpdateRequests = memberUpdateRequests,
                onNavigateToProfile = { currentScreen = AppDestination.MemberProfile(activeMember) },
                onNavigateToUpdateProfile = { currentScreen = AppDestination.UpdateProfile(activeMember) },
                onNavigateToFamilyDetails = { currentScreen = AppDestination.FamilyDetails(activeMember) },
                onNavigateToCard = { currentScreen = AppDestination.DigitalCard(activeMember) },
                onNavigateToPhotoUpdate = { currentScreen = AppDestination.UpdateProfile(activeMember, "photoUri") },
                onNavigateToContactUpdate = { currentScreen = AppDestination.UpdateProfile(activeMember, "mobile") },
                onNavigateToCorrection = { currentScreen = AppDestination.UpdateProfile(activeMember) },
                onNavigateToContactSamajam = { currentScreen = AppDestination.ContactSamajam },
                onLogout = {
                    authViewModel.logoutMember()
                    currentScreen = AppDestination.Home
                }
            )
        }

        is AppDestination.MemberProfile -> {
            val activeMember = loggedInMember ?: screen.member
            MemberProfileScreen(
                member = activeMember,
                familyMembersCount = familyMembersList.size,
                onNavigateToEdit = { currentScreen = AppDestination.UpdateProfile(activeMember) },
                onNavigateToFamily = { currentScreen = AppDestination.FamilyDetails(activeMember) },
                onNavigateToCard = { currentScreen = AppDestination.DigitalCard(activeMember) },
                onBack = { currentScreen = AppDestination.MemberDashboard(activeMember) }
            )
        }

        is AppDestination.UpdateProfile -> {
            val activeMember = loggedInMember ?: screen.member
            UpdateProfileScreen(
                member = activeMember,
                samajamViewModel = samajamViewModel,
                preSelectedFieldKey = screen.preselectedField,
                onBack = { currentScreen = AppDestination.MemberDashboard(activeMember) }
            )
        }

        is AppDestination.FamilyDetails -> {
            val activeMember = loggedInMember ?: screen.member
            FamilyDetailsScreen(
                member = activeMember,
                samajamViewModel = samajamViewModel,
                onBack = { currentScreen = AppDestination.MemberDashboard(activeMember) }
            )
        }

        is AppDestination.DigitalCard -> {
            val activeMember = loggedInMember ?: screen.member
            DigitalCardScreen(
                member = activeMember,
                onBack = { currentScreen = AppDestination.MemberDashboard(activeMember) }
            )
        }

        is AppDestination.PublicVerification -> {
            PublicVerificationScreen(
                samajamViewModel = samajamViewModel,
                onBack = { currentScreen = AppDestination.Home }
            )
        }

        is AppDestination.AboutSamajam -> {
            AboutSamajamScreen(
                onBack = { currentScreen = AppDestination.Home }
            )
        }

        is AppDestination.ContactSamajam -> {
            ContactSamajamScreen(
                onBack = { currentScreen = AppDestination.Home }
            )
        }

        is AppDestination.AdminLogin -> {
            AdminLoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = { user ->
                    currentScreen = AppDestination.AdminDashboard(user)
                },
                onBack = { currentScreen = AppDestination.Home }
            )
        }

        is AppDestination.AdminDashboard -> {
            AdminDashboardScreen(
                adminUser = screen.adminUser,
                samajamViewModel = samajamViewModel,
                onNavigateToMembersList = { currentScreen = AppDestination.AdminMemberList(screen.adminUser) },
                onNavigateToApprovals = { currentScreen = AppDestination.AdminApprovals(screen.adminUser) },
                onNavigateToImport = { currentScreen = AppDestination.AdminImport(screen.adminUser) },
                onNavigateToExport = { currentScreen = AppDestination.AdminExport(screen.adminUser) },
                onNavigateToSync = { currentScreen = AppDestination.AdminSync(screen.adminUser) },
                onNavigateToAuditLog = { currentScreen = AppDestination.AdminAudit(screen.adminUser) },
                onLogout = {
                    authViewModel.logoutAdmin()
                    currentScreen = AppDestination.Home
                }
            )
        }

        is AppDestination.AdminMemberList -> {
            AdminMemberListScreen(
                adminUser = screen.adminUser,
                samajamViewModel = samajamViewModel,
                onSelectMemberToView = { selectedMember ->
                    currentScreen = AppDestination.MemberProfile(selectedMember)
                },
                onBack = { currentScreen = AppDestination.AdminDashboard(screen.adminUser) }
            )
        }

        is AppDestination.AdminApprovals -> {
            AdminApprovalScreen(
                adminUser = screen.adminUser,
                samajamViewModel = samajamViewModel,
                onBack = { currentScreen = AppDestination.AdminDashboard(screen.adminUser) }
            )
        }

        is AppDestination.AdminImport -> {
            AdminExcelImportScreen(
                adminUser = screen.adminUser,
                samajamViewModel = samajamViewModel,
                onBack = { currentScreen = AppDestination.AdminDashboard(screen.adminUser) }
            )
        }

        is AppDestination.AdminExport -> {
            AdminExcelExportScreen(
                samajamViewModel = samajamViewModel,
                onBack = { currentScreen = AppDestination.AdminDashboard(screen.adminUser) }
            )
        }

        is AppDestination.AdminSync -> {
            AdminWebsiteSyncScreen(
                samajamViewModel = samajamViewModel,
                onBack = { currentScreen = AppDestination.AdminDashboard(screen.adminUser) }
            )
        }

        is AppDestination.AdminAudit -> {
            AdminAuditLogScreen(
                samajamViewModel = samajamViewModel,
                onBack = { currentScreen = AppDestination.AdminDashboard(screen.adminUser) }
            )
        }
    }
}
