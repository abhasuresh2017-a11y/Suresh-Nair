package com.example.data.model

enum class AdminRole(val roleTitle: String, val level: Int) {
    SUPER_ADMIN("Super Admin", 1),
    MEMBERSHIP_ADMIN("Membership Admin", 2),
    DATA_ENTRY_ADMIN("Data Entry Admin", 3),
    VIEWER("Viewer (Read-Only)", 4);

    val canApprove: Boolean get() = this == SUPER_ADMIN || this == MEMBERSHIP_ADMIN
    val canEditMembers: Boolean get() = this == SUPER_ADMIN || this == MEMBERSHIP_ADMIN || this == DATA_ENTRY_ADMIN
}

data class AdminUser(
    val username: String,
    val fullName: String,
    val email: String,
    val role: AdminRole,
    val designation: String
) {
    val canApproveUpdates: Boolean get() = role.canApprove
    val canEditMembers: Boolean get() = role.canEditMembers
    val canImportData: Boolean get() = role != AdminRole.VIEWER
    val canExportData: Boolean get() = role != AdminRole.VIEWER
    val canArchiveMembers: Boolean get() = role == AdminRole.SUPER_ADMIN || role == AdminRole.MEMBERSHIP_ADMIN
    val canPermanentDelete: Boolean get() = role == AdminRole.SUPER_ADMIN
    val canRestoreDatabase: Boolean get() = role == AdminRole.SUPER_ADMIN
    val canManageAdmins: Boolean get() = role == AdminRole.SUPER_ADMIN
}
