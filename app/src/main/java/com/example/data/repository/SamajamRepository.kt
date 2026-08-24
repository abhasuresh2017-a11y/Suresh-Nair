package com.example.data.repository

import com.example.data.local.*
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class SamajamRepository(
    private val memberDao: MemberDao,
    private val familyMemberDao: FamilyMemberDao,
    private val updateRequestDao: UpdateRequestDao,
    private val auditLogDao: AuditLogDao
) {
    val allActiveMembers: Flow<List<Member>> = memberDao.getAllActiveMembers()
    val allMembersIncludingArchived: Flow<List<Member>> = memberDao.getAllMembersIncludingArchived()
    val pendingUpdateRequests: Flow<List<UpdateRequest>> = updateRequestDao.getPendingUpdateRequests()
    val allUpdateRequests: Flow<List<UpdateRequest>> = updateRequestDao.getAllUpdateRequests()
    val allAuditLogs: Flow<List<AuditLog>> = auditLogDao.getAllAuditLogs()

    suspend fun initializeIfEmpty() = withContext(Dispatchers.IO) {
        val existing = memberDao.getAllActiveMembers().first()
        if (existing.isEmpty()) {
            memberDao.insertMembers(SampleDataGenerator.getInitialMembers())
            familyMemberDao.insertFamilyMembers(SampleDataGenerator.getInitialFamilyMembers())
            updateRequestDao.insertUpdateRequests(SampleDataGenerator.getInitialUpdateRequests())
            auditLogDao.insertAuditLogs(SampleDataGenerator.getInitialAuditLogs())
        }
    }

    suspend fun getMemberById(id: Long): Member? = withContext(Dispatchers.IO) {
        memberDao.getMemberById(id)
    }

    suspend fun getMemberByMembershipNo(membershipNo: String): Member? = withContext(Dispatchers.IO) {
        memberDao.getMemberByMembershipNo(membershipNo.trim().uppercase())
    }

    fun getMemberByMembershipNoFlow(membershipNo: String): Flow<Member?> {
        return memberDao.getMemberByMembershipNoFlow(membershipNo.trim().uppercase())
    }

    suspend fun verifyMemberLogin(membershipNo: String, mobile: String): Member? = withContext(Dispatchers.IO) {
        val cleanNo = membershipNo.trim().uppercase()
        val cleanMobile = mobile.trim().filter { it.isDigit() }.takeLast(10)
        
        // Check direct match
        val direct = memberDao.verifyMemberLogin(cleanNo, cleanMobile)
        if (direct != null) return@withContext direct
        
        // Check finding by membershipNo, then verify last 4 digits of mobile
        val byNo = memberDao.getMemberByMembershipNo(cleanNo)
        if (byNo != null) {
            val memberMobile = byNo.mobile.filter { it.isDigit() }
            if (memberMobile.endsWith(cleanMobile) || cleanMobile.endsWith(memberMobile.takeLast(4))) {
                return@withContext byNo
            }
        }
        null
    }

    fun getFamilyMembers(membershipNo: String): Flow<List<FamilyMember>> {
        return familyMemberDao.getFamilyMembersFor(membershipNo.trim().uppercase())
    }

    suspend fun addFamilyMember(familyMember: FamilyMember) = withContext(Dispatchers.IO) {
        familyMemberDao.insertFamilyMember(familyMember)
        auditLogDao.insertAuditLog(
            AuditLog(
                membershipNo = familyMember.membershipNo,
                action = "FAMILY_MEMBER_ADDED",
                fieldName = "Family",
                newValue = "${familyMember.name} (${familyMember.relation})",
                performedBy = "Member",
                details = "Added family member: ${familyMember.name}"
            )
        )
    }

    suspend fun deleteFamilyMember(familyMember: FamilyMember) = withContext(Dispatchers.IO) {
        familyMemberDao.deleteFamilyMember(familyMember)
    }

    fun getUpdateRequestsForMember(membershipNo: String): Flow<List<UpdateRequest>> {
        return updateRequestDao.getUpdateRequestsForMember(membershipNo.trim().uppercase())
    }

    // Member submits a change request (Does NOT immediately overwrite master record)
    suspend fun submitUpdateRequest(
        member: Member,
        fieldName: String,
        fieldDisplayName: String,
        oldValue: String,
        newValue: String,
        reason: String
    ): Long = withContext(Dispatchers.IO) {
        val request = UpdateRequest(
            membershipNo = member.membershipNo,
            memberName = member.fullName,
            fieldName = fieldName,
            fieldDisplayName = fieldDisplayName,
            oldValue = oldValue,
            newValue = newValue,
            reasonOrCorrection = reason,
            requestDate = System.currentTimeMillis(),
            status = "PENDING"
        )
        val reqId = updateRequestDao.insertUpdateRequest(request)
        auditLogDao.insertAuditLog(
            AuditLog(
                membershipNo = member.membershipNo,
                action = "PROFILE_UPDATE_SUBMITTED",
                fieldName = fieldDisplayName,
                oldValue = oldValue,
                newValue = newValue,
                performedBy = "Member (${member.membershipNo})",
                details = "Submitted change for $fieldDisplayName. Reason: $reason"
            )
        )
        reqId
    }

    // Admin approves update request -> Master record updated + Audit log added
    suspend fun approveUpdateRequest(
        request: UpdateRequest,
        adminUser: AdminUser,
        adminRemarks: String = ""
    ) = withContext(Dispatchers.IO) {
        val member = memberDao.getMemberByMembershipNo(request.membershipNo)
        if (member != null) {
            val updatedMember = when (request.fieldName.lowercase()) {
                "fullname", "full_name", "name" -> member.copy(fullName = request.newValue)
                "malayalamname", "malayalam_name" -> member.copy(malayalamName = request.newValue)
                "mobile" -> member.copy(mobile = request.newValue)
                "whatsapp" -> member.copy(whatsapp = request.newValue)
                "email" -> member.copy(email = request.newValue)
                "address" -> member.copy(address = request.newValue)
                "area" -> member.copy(area = request.newValue)
                "dombivlizone", "dombivli_zone" -> member.copy(dombivliZone = request.newValue)
                "pincode", "pin" -> member.copy(pincode = request.newValue)
                "nativeplace", "native_place" -> member.copy(nativePlace = request.newValue)
                "nativedistrict", "native_district" -> member.copy(nativeDistrict = request.newValue)
                "keralaaddress", "kerala_address" -> member.copy(keralaAddress = request.newValue)
                "occupation" -> member.copy(occupation = request.newValue)
                "bloodgroup", "blood_group" -> member.copy(bloodGroup = request.newValue)
                "spousename", "spouse_name" -> member.copy(spouseName = request.newValue)
                "spousemembershipno" -> member.copy(spouseMembershipNo = request.newValue)
                "photouri", "photo" -> member.copy(photoUri = request.newValue)
                "dob" -> member.copy(dob = request.newValue)
                "gender" -> member.copy(gender = request.newValue)
                else -> member
            }.copy(lastUpdated = System.currentTimeMillis())

            memberDao.updateMember(updatedMember)
        }

        updateRequestDao.updateStatus(
            id = request.id,
            status = "APPROVED",
            reviewedBy = "${adminUser.fullName} (${adminUser.role.roleTitle})",
            adminRemarks = adminRemarks.ifBlank { "Approved by Administrator" },
            reviewedAt = System.currentTimeMillis()
        )

        auditLogDao.insertAuditLog(
            AuditLog(
                membershipNo = request.membershipNo,
                action = "PROFILE_UPDATE_APPROVED",
                fieldName = request.fieldDisplayName,
                oldValue = request.oldValue,
                newValue = request.newValue,
                performedBy = "${adminUser.fullName} (${adminUser.role.roleTitle})",
                details = "Approved update for ${request.fieldDisplayName}. $adminRemarks"
            )
        )
    }

    suspend fun rejectUpdateRequest(
        request: UpdateRequest,
        adminUser: AdminUser,
        remarks: String
    ) = withContext(Dispatchers.IO) {
        updateRequestDao.updateStatus(
            id = request.id,
            status = "REJECTED",
            reviewedBy = "${adminUser.fullName} (${adminUser.role.roleTitle})",
            adminRemarks = remarks.ifBlank { "Rejected by Administrator" },
            reviewedAt = System.currentTimeMillis()
        )

        auditLogDao.insertAuditLog(
            AuditLog(
                membershipNo = request.membershipNo,
                action = "PROFILE_UPDATE_REJECTED",
                fieldName = request.fieldDisplayName,
                oldValue = request.oldValue,
                newValue = request.newValue,
                performedBy = "${adminUser.fullName} (${adminUser.role.roleTitle})",
                details = "Rejected update for ${request.fieldDisplayName}. Reason: $remarks"
            )
        )
    }

    suspend fun requestClarification(
        request: UpdateRequest,
        adminUser: AdminUser,
        clarificationNote: String
    ) = withContext(Dispatchers.IO) {
        updateRequestDao.updateStatus(
            id = request.id,
            status = "NEEDS_CLARIFICATION",
            reviewedBy = "${adminUser.fullName} (${adminUser.role.roleTitle})",
            adminRemarks = clarificationNote,
            reviewedAt = System.currentTimeMillis()
        )
    }

    // Direct Admin Save/Edit Member
    suspend fun saveMemberDirectly(member: Member, adminUser: AdminUser, isNew: Boolean = false) = withContext(Dispatchers.IO) {
        if (isNew || member.id == 0L) {
            val id = memberDao.insertMember(member.copy(lastUpdated = System.currentTimeMillis()))
            auditLogDao.insertAuditLog(
                AuditLog(
                    membershipNo = member.membershipNo,
                    action = "MEMBER_CREATED",
                    performedBy = "${adminUser.fullName} (${adminUser.role.roleTitle})",
                    details = "Created new member record for ${member.fullName}"
                )
            )
            id
        } else {
            memberDao.updateMember(member.copy(lastUpdated = System.currentTimeMillis()))
            auditLogDao.insertAuditLog(
                AuditLog(
                    membershipNo = member.membershipNo,
                    action = "MANUAL_UPDATE",
                    performedBy = "${adminUser.fullName} (${adminUser.role.roleTitle})",
                    details = "Updated member record for ${member.fullName}"
                )
            )
            member.id
        }
    }

    suspend fun archiveMember(id: Long, membershipNo: String, adminUser: AdminUser) = withContext(Dispatchers.IO) {
        memberDao.archiveMember(id)
        auditLogDao.insertAuditLog(
            AuditLog(
                membershipNo = membershipNo,
                action = "MEMBER_ARCHIVED",
                performedBy = "${adminUser.fullName} (${adminUser.role.roleTitle})",
                details = "Member deactivated and moved to archive (delete protection)"
            )
        )
    }

    suspend fun unarchiveMember(id: Long, membershipNo: String, adminUser: AdminUser) = withContext(Dispatchers.IO) {
        memberDao.unarchiveMember(id)
        auditLogDao.insertAuditLog(
            AuditLog(
                membershipNo = membershipNo,
                action = "MEMBER_RESTORED",
                performedBy = "${adminUser.fullName} (${adminUser.role.roleTitle})",
                details = "Member unarchived and reactivated"
            )
        )
    }

    suspend fun permanentDeleteMember(id: Long, membershipNo: String, adminUser: AdminUser) = withContext(Dispatchers.IO) {
        if (adminUser.role == AdminRole.SUPER_ADMIN) {
            memberDao.deleteMemberById(id)
            familyMemberDao.deleteFamilyForMember(membershipNo)
            auditLogDao.insertAuditLog(
                AuditLog(
                    membershipNo = membershipNo,
                    action = "PERMANENT_DELETED",
                    performedBy = "${adminUser.fullName} (SUPER_ADMIN)",
                    details = "Member permanently deleted from database"
                )
            )
        }
    }

    suspend fun insertBulkMembers(members: List<Member>, adminUser: AdminUser): Int = withContext(Dispatchers.IO) {
        memberDao.insertMembers(members)
        auditLogDao.insertAuditLog(
            AuditLog(
                membershipNo = "BULK_IMPORT",
                action = "EXCEL_IMPORT",
                performedBy = "${adminUser.fullName} (${adminUser.role.roleTitle})",
                details = "Imported ${members.size} member records via Excel/CSV import"
            )
        )
        members.size
    }
}
