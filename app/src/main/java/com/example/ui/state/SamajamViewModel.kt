package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.export.ExcelCsvManager
import com.example.data.export.ImportValidationResult
import com.example.data.model.*
import com.example.data.repository.SamajamRepository
import com.example.data.sync.WebsiteSyncService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SamajamDashboardStats(
    val totalMembers: Int = 0,
    val activeMembers: Int = 0,
    val inactiveMembers: Int = 0,
    val pendingUpdates: Int = 0,
    val missingMobile: Int = 0,
    val missingEmail: Int = 0,
    val incompleteProfiles: Int = 0,
    val lifeMembers: Int = 0,
    val patronMembers: Int = 0,
    val ordinaryMembers: Int = 0,
    val seniorCitizenMembers: Int = 0,
    val areaWiseStats: Map<String, Int> = emptyMap(),
    val districtWiseStats: Map<String, Int> = emptyMap(),
    val genderStats: Map<String, Int> = emptyMap()
)

data class PublicVerificationResult(
    val isSearched: Boolean = false,
    val isValid: Boolean = false,
    val memberName: String = "",
    val malayalamName: String = "",
    val membershipNo: String = "",
    val membershipCategory: String = "",
    val membershipStatus: String = "",
    val joiningYear: String = "",
    val message: String = ""
)

class SamajamViewModel(
    private val repository: SamajamRepository,
    val syncService: WebsiteSyncService = WebsiteSyncService()
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.initializeIfEmpty()
        }
    }

    val allMembers: StateFlow<List<Member>> = repository.allActiveMembers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMembersWithArchived: StateFlow<List<Member>> = repository.allMembersIncludingArchived
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingUpdates: StateFlow<List<UpdateRequest>> = repository.pendingUpdateRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUpdates: StateFlow<List<UpdateRequest>> = repository.allUpdateRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLog>> = repository.allAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search and Filter State for Admin Member List
    val searchQuery = MutableStateFlow("")
    val filterArea = MutableStateFlow("All")
    val filterCategory = MutableStateFlow("All")
    val filterStatus = MutableStateFlow("All")
    val filterMissingMobile = MutableStateFlow(false)
    val filterMissingEmail = MutableStateFlow(false)
    val filterIncompleteProfile = MutableStateFlow(false)
    val showArchivedOnly = MutableStateFlow(false)

    // Filtered Members Stream
    val filteredMembers: StateFlow<List<Member>> = combine(
        allMembersWithArchived,
        searchQuery,
        filterArea,
        filterCategory,
        filterStatus,
        filterMissingMobile,
        filterMissingEmail,
        filterIncompleteProfile,
        showArchivedOnly
    ) { params ->
        val members = params[0] as List<Member>
        val query = (params[1] as String).trim().lowercase()
        val area = params[2] as String
        val category = params[3] as String
        val status = params[4] as String
        val missingMob = params[5] as Boolean
        val missingMail = params[6] as Boolean
        val incomplete = params[7] as Boolean
        val archivedOnly = params[8] as Boolean

        members.filter { m ->
            if (archivedOnly) {
                if (!m.isArchived) return@filter false
            } else {
                if (m.isArchived) return@filter false
            }

            // Search query across name, no, phone, email, area, etc.
            if (query.isNotBlank()) {
                val matches = m.membershipNo.lowercase().contains(query) ||
                        m.fullName.lowercase().contains(query) ||
                        m.malayalamName.contains(query) ||
                        m.mobile.contains(query) ||
                        m.email.lowercase().contains(query) ||
                        m.area.lowercase().contains(query) ||
                        m.pincode.contains(query) ||
                        m.nativePlace.lowercase().contains(query) ||
                        m.nativeDistrict.lowercase().contains(query) ||
                        m.occupation.lowercase().contains(query)
                if (!matches) return@filter false
            }

            if (area != "All" && !m.area.equals(area, ignoreCase = true)) return@filter false
            if (category != "All" && !m.membershipCategory.equals(category, ignoreCase = true)) return@filter false
            if (status != "All" && !m.membershipStatus.equals(status, ignoreCase = true)) return@filter false
            if (missingMob && m.mobile.filter { it.isDigit() }.length >= 10) return@filter false
            if (missingMail && m.email.isNotBlank()) return@filter false
            if (incomplete && m.profileCompletion >= 90) return@filter false

            true
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dashboard Statistics
    val stats: StateFlow<SamajamDashboardStats> = combine(
        allMembers,
        pendingUpdates
    ) { members, updates ->
        val total = members.size
        val active = members.count { it.membershipStatus.equals("Active", ignoreCase = true) }
        val inactive = members.count { !it.membershipStatus.equals("Active", ignoreCase = true) }
        val missingMob = members.count { it.mobile.filter { c -> c.isDigit() }.length < 10 }
        val missingMail = members.count { it.email.isBlank() }
        val incomplete = members.count { it.profileCompletion < 90 }

        val life = members.count { it.membershipCategory.contains("Life", ignoreCase = true) && !it.membershipCategory.contains("Senior", ignoreCase = true) }
        val patron = members.count { it.membershipCategory.contains("Patron", ignoreCase = true) }
        val ordinary = members.count { it.membershipCategory.contains("Ordinary", ignoreCase = true) }
        val senior = members.count { it.membershipCategory.contains("Senior", ignoreCase = true) }

        val areaMap = members.groupingBy { it.area.ifBlank { "Other Areas" } }.eachCount()
        val districtMap = members.groupingBy { it.nativeDistrict.ifBlank { "Kerala (Other)" } }.eachCount()
        val genderMap = members.groupingBy { it.gender }.eachCount()

        SamajamDashboardStats(
            totalMembers = total,
            activeMembers = active,
            inactiveMembers = inactive,
            pendingUpdates = updates.size,
            missingMobile = missingMob,
            missingEmail = missingMail,
            incompleteProfiles = incomplete,
            lifeMembers = life,
            patronMembers = patron,
            ordinaryMembers = ordinary,
            seniorCitizenMembers = senior,
            areaWiseStats = areaMap,
            districtWiseStats = districtMap,
            genderStats = genderMap
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SamajamDashboardStats())

    // Public Verification State
    private val _verificationResult = MutableStateFlow(PublicVerificationResult())
    val verificationResult: StateFlow<PublicVerificationResult> = _verificationResult.asStateFlow()

    fun verifyMembership(query: String) {
        viewModelScope.launch {
            val clean = query.trim().uppercase()
            if (clean.isBlank()) {
                _verificationResult.value = PublicVerificationResult(
                    isSearched = true,
                    isValid = false,
                    message = "Please enter a valid Membership Number or scan QR code."
                )
                return@launch
            }

            // Support parsing QR Code payloads (e.g. KSD:VERIFY:KSD-LM-1042:SureshKumarNair)
            val extractedNo = if (clean.startsWith("KSD:VERIFY:")) {
                clean.split(":").getOrElse(2) { clean }
            } else if (clean.contains("membership_no=")) {
                clean.substringAfter("membership_no=").substringBefore("&")
            } else {
                clean
            }

            val member = repository.getMemberByMembershipNo(extractedNo)
            if (member != null && !member.isArchived) {
                val joinYear = member.joiningDate.takeLast(4).ifBlank { "2000" }
                _verificationResult.value = PublicVerificationResult(
                    isSearched = true,
                    isValid = true,
                    memberName = member.fullName,
                    malayalamName = member.malayalamName,
                    membershipNo = member.membershipNo,
                    membershipCategory = member.membershipCategory,
                    membershipStatus = member.membershipStatus,
                    joiningYear = joinYear,
                    message = "Verified Official Membership of Keraleeya Samajam (Regd.) Dombivli"
                )
            } else {
                _verificationResult.value = PublicVerificationResult(
                    isSearched = true,
                    isValid = false,
                    message = "No active membership found for '$clean'. Please contact Samajam Office for verification."
                )
            }
        }
    }

    fun clearVerification() {
        _verificationResult.value = PublicVerificationResult()
    }

    // Member update requests
    fun getUpdateRequestsForMember(membershipNo: String): Flow<List<UpdateRequest>> {
        return repository.getUpdateRequestsForMember(membershipNo)
    }

    // Member profile update request submission
    fun submitUpdateRequest(
        member: Member,
        fieldName: String,
        fieldDisplayName: String,
        oldValue: String,
        newValue: String,
        reason: String,
        onComplete: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.submitUpdateRequest(
                    member = member,
                    fieldName = fieldName,
                    fieldDisplayName = fieldDisplayName,
                    oldValue = oldValue,
                    newValue = newValue,
                    reason = reason
                )
                onComplete(true, "Your update request for $fieldDisplayName has been submitted for Administrator verification.")
            } catch (e: Exception) {
                onComplete(false, "Failed to submit request: ${e.localizedMessage}")
            }
        }
    }

    // Admin Review Actions
    fun approveUpdateRequest(request: UpdateRequest, adminUser: AdminUser, remarks: String = "") {
        viewModelScope.launch {
            repository.approveUpdateRequest(request, adminUser, remarks)
        }
    }

    fun rejectUpdateRequest(request: UpdateRequest, adminUser: AdminUser, remarks: String) {
        viewModelScope.launch {
            repository.rejectUpdateRequest(request, adminUser, remarks)
        }
    }

    fun requestClarification(request: UpdateRequest, adminUser: AdminUser, notes: String) {
        viewModelScope.launch {
            repository.requestClarification(request, adminUser, notes)
        }
    }

    // Family Member operations
    fun getFamilyMembers(membershipNo: String): Flow<List<FamilyMember>> {
        return repository.getFamilyMembers(membershipNo)
    }

    fun addFamilyMember(familyMember: FamilyMember, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.addFamilyMember(familyMember)
            onComplete()
        }
    }

    fun deleteFamilyMember(familyMember: FamilyMember) {
        viewModelScope.launch {
            repository.deleteFamilyMember(familyMember)
        }
    }

    // Direct Admin Save Member
    fun saveMember(member: Member, adminUser: AdminUser, isNew: Boolean = false, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.saveMemberDirectly(member, adminUser, isNew)
            onComplete()
        }
    }

    fun archiveMember(id: Long, membershipNo: String, adminUser: AdminUser) {
        viewModelScope.launch {
            repository.archiveMember(id, membershipNo, adminUser)
        }
    }

    fun unarchiveMember(id: Long, membershipNo: String, adminUser: AdminUser) {
        viewModelScope.launch {
            repository.unarchiveMember(id, membershipNo, adminUser)
        }
    }

    fun permanentDeleteMember(id: Long, membershipNo: String, adminUser: AdminUser) {
        viewModelScope.launch {
            repository.permanentDeleteMember(id, membershipNo, adminUser)
        }
    }

    // Excel / CSV Import State
    private val _importResult = MutableStateFlow<ImportValidationResult?>(null)
    val importResult: StateFlow<ImportValidationResult?> = _importResult.asStateFlow()

    fun previewCsvImport(csvContent: String) {
        val existing = allMembers.value
        val result = ExcelCsvManager.parseAndValidateCsv(csvContent, existing)
        _importResult.value = result
    }

    fun clearImportPreview() {
        _importResult.value = null
    }

    fun commitImport(adminUser: AdminUser, onComplete: (Int) -> Unit) {
        val res = _importResult.value ?: return
        if (res.validMembers.isEmpty()) return

        viewModelScope.launch {
            val count = repository.insertBulkMembers(res.validMembers, adminUser)
            _importResult.value = null
            onComplete(count)
        }
    }

    // Excel Export Generator
    fun generateExportCsv(membersToExport: List<Member>): String {
        return ExcelCsvManager.exportMembersToCsv(membersToExport)
    }

    // Sync with Website REST API
    fun syncWithWebsite(onComplete: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val members = allMembers.value
            val updates = pendingUpdates.value
            val result = syncService.performSync(members, updates)
            onComplete(result.success, result.message)
        }
    }
}
