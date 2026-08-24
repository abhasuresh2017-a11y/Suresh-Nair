package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "members")
data class Member(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val membershipNo: String, // e.g., KSD-LM-1042
    val memberId: String,     // e.g., MID-2024-1042
    val fullName: String,
    val malayalamName: String = "",
    val photoUri: String = "",
    val dob: String = "",     // DD/MM/YYYY
    val gender: String = "Male", // Male, Female, Other
    val mobile: String,
    val whatsapp: String = "",
    val email: String = "",
    val address: String = "",
    val area: String = "",    // Manpada Road, MIDC, Ayre Road, etc.
    val dombivliZone: String = "Dombivli East", // Dombivli East, Dombivli West, Thakurli, Kalyan
    val pincode: String = "421201",
    val nativePlace: String = "",
    val nativeDistrict: String = "Ernakulam",
    val keralaAddress: String = "",
    val occupation: String = "",
    val bloodGroup: String = "O+ve",
    val spouseName: String = "",
    val spouseMembershipNo: String = "",
    val membershipCategory: String = "Life Member", // Life Member, Patron Member, Ordinary Member, Senior Citizen Life Member, Associate Member
    val joiningDate: String = "01/01/2000",
    val membershipStatus: String = "Active", // Active, Inactive, Suspended, Archived
    val renewalPaymentStatus: String = "Paid / Life", // Paid / Life, Pending Renewal, Due (2026-2027), Exempted
    val remarks: String = "",
    val profileCompletion: Int = 85,
    val lastUpdated: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false
)

@Entity(tableName = "family_members")
data class FamilyMember(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val membershipNo: String,
    val name: String,
    val malayalamName: String = "",
    val relation: String, // Spouse, Son, Daughter, Father, Mother, Brother, Sister
    val dob: String = "",
    val bloodGroup: String = "",
    val occupation: String = "",
    val mobile: String = ""
)

@Entity(tableName = "update_requests")
data class UpdateRequest(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val membershipNo: String,
    val memberName: String,
    val fieldName: String,
    val fieldDisplayName: String,
    val oldValue: String,
    val newValue: String,
    val reasonOrCorrection: String = "",
    val requestDate: Long = System.currentTimeMillis(),
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED, NEEDS_CLARIFICATION
    val reviewedBy: String = "",
    val adminRemarks: String = "",
    val reviewedAt: Long = 0L
)

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val membershipNo: String,
    val action: String, // PROFILE_UPDATE_APPROVED, PROFILE_UPDATE_REJECTED, MEMBER_CREATED, EXCEL_IMPORT, ARCHIVED, MANUAL_UPDATE
    val fieldName: String = "",
    val oldValue: String = "",
    val newValue: String = "",
    val performedBy: String,
    val timestamp: Long = System.currentTimeMillis(),
    val details: String = ""
)
