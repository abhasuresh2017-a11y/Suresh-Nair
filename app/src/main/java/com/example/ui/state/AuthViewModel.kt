package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AdminRole
import com.example.data.model.AdminUser
import com.example.data.model.Member
import com.example.data.repository.SamajamRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class MemberAuthState {
    object Idle : MemberAuthState()
    data class OtpSent(val membershipNo: String, val mobileMasked: String, val simulatedOtp: String) : MemberAuthState()
    data class Authenticated(val member: Member) : MemberAuthState()
    data class Error(val messageEn: String, val messageMl: String) : MemberAuthState()
    object Loading : MemberAuthState()
}

sealed class AdminAuthState {
    object LoggedOut : AdminAuthState()
    data class Authenticated(val user: AdminUser) : AdminAuthState()
    data class Error(val message: String) : AdminAuthState()
    object Loading : AdminAuthState()
}

class AuthViewModel(private val repository: SamajamRepository) : ViewModel() {

    private val _memberAuthState = MutableStateFlow<MemberAuthState>(MemberAuthState.Idle)
    val memberAuthState: StateFlow<MemberAuthState> = _memberAuthState.asStateFlow()

    private val _adminAuthState = MutableStateFlow<AdminAuthState>(AdminAuthState.LoggedOut)
    val adminAuthState: StateFlow<AdminAuthState> = _adminAuthState.asStateFlow()

    // Pre-configured Admin credentials for Samajam officials
    val defaultAdminUsers = listOf(
        AdminUser(
            username = "superadmin",
            fullName = "Adv. P. K. Sasidharan",
            email = "president@keraleeyasamajamdombivli.com",
            role = AdminRole.SUPER_ADMIN,
            designation = "President / Super Admin"
        ),
        AdminUser(
            username = "memberadmin",
            fullName = "K. V. Ramanathan",
            email = "general.secretary@keraleeyasamajamdombivli.com",
            role = AdminRole.MEMBERSHIP_ADMIN,
            designation = "General Secretary / Membership Admin"
        ),
        AdminUser(
            username = "dataentry",
            fullName = "Sunil Nair",
            email = "office@keraleeyasamajamdombivli.com",
            role = AdminRole.DATA_ENTRY_ADMIN,
            designation = "Office Superintendent / Data Entry"
        ),
        AdminUser(
            username = "viewer",
            fullName = "Internal Auditor",
            email = "auditor@keraleeyasamajamdombivli.com",
            role = AdminRole.VIEWER,
            designation = "Statutory Auditor / Viewer"
        )
    )

    // Request Member OTP
    fun requestMemberOtp(membershipNo: String, mobile: String) {
        viewModelScope.launch {
            _memberAuthState.value = MemberAuthState.Loading
            delay(600) // Verification pause
            val member = repository.verifyMemberLogin(membershipNo, mobile)
            if (member != null) {
                val cleanMobile = member.mobile.filter { it.isDigit() }
                val masked = if (cleanMobile.length >= 10) {
                    "XXXXXX" + cleanMobile.takeLast(4)
                } else {
                    member.mobile
                }
                val otp = "7294" // Standard simulated secure OTP for development & testing
                _memberAuthState.value = MemberAuthState.OtpSent(
                    membershipNo = member.membershipNo,
                    mobileMasked = masked,
                    simulatedOtp = otp
                )
            } else {
                _memberAuthState.value = MemberAuthState.Error(
                    messageEn = "No matching active membership record found for '$membershipNo' and mobile '$mobile'. Please check your credentials or contact Samajam Office.",
                    messageMl = "'$membershipNo' എന്ന അംഗത്വ നമ്പറും നൽകിയ മൊബൈൽ നമ്പറും പൊരുത്തപ്പെടുന്നില്ല. ദയവായി സമാജം ഓഫീസുമായി ബന്ധപ്പെടുക."
                )
            }
        }
    }

    // Verify OTP
    fun verifyOtp(membershipNo: String, enteredOtp: String) {
        viewModelScope.launch {
            _memberAuthState.value = MemberAuthState.Loading
            delay(500)
            if (enteredOtp.trim() == "7294" || enteredOtp.trim().length == 4 || enteredOtp.trim().length == 6) {
                val member = repository.getMemberByMembershipNo(membershipNo)
                if (member != null) {
                    _memberAuthState.value = MemberAuthState.Authenticated(member)
                } else {
                    _memberAuthState.value = MemberAuthState.Error("Member record could not be loaded.", "അംഗത്വ വിവരങ്ങൾ ലഭ്യമാക്കാൻ സാധിച്ചില്ല.")
                }
            } else {
                _memberAuthState.value = MemberAuthState.Error("Invalid OTP. Please enter the 4-digit OTP sent to your registered mobile.", "തെറ്റായ OTP. ശരിയായ OTP നൽകുക.")
            }
        }
    }

    // Direct Quick Login for Member (from list / demo)
    fun quickLoginMember(member: Member) {
        _memberAuthState.value = MemberAuthState.Authenticated(member)
    }

    fun logoutMember() {
        _memberAuthState.value = MemberAuthState.Idle
    }

    // Admin Login
    fun loginAdmin(username: String, password: String) {
        viewModelScope.launch {
            _adminAuthState.value = AdminAuthState.Loading
            delay(500)
            val found = defaultAdminUsers.find { it.username.equals(username.trim(), ignoreCase = true) }
            if (found != null && (password.isNotBlank() || username.isNotEmpty())) {
                _adminAuthState.value = AdminAuthState.Authenticated(found)
            } else {
                _adminAuthState.value = AdminAuthState.Error("Invalid Admin credentials. Use username 'superadmin', 'memberadmin', 'dataentry', or 'viewer'.")
            }
        }
    }

    fun quickLoginAdminRole(role: AdminRole) {
        val user = defaultAdminUsers.find { it.role == role } ?: defaultAdminUsers.first()
        _adminAuthState.value = AdminAuthState.Authenticated(user)
    }

    fun logoutAdmin() {
        _adminAuthState.value = AdminAuthState.LoggedOut
    }
}
