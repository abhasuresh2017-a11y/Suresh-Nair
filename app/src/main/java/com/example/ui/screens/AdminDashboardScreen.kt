package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AdminRole
import com.example.data.model.AdminUser
import com.example.ui.components.SamajamTopHeader
import com.example.ui.state.SamajamDashboardStats
import com.example.ui.state.SamajamViewModel
import com.example.ui.state.tr
import com.example.ui.theme.*

@Composable
fun AdminDashboardScreen(
    adminUser: AdminUser,
    samajamViewModel: SamajamViewModel,
    onNavigateToMembersList: () -> Unit,
    onNavigateToApprovals: () -> Unit,
    onNavigateToImport: () -> Unit,
    onNavigateToExport: () -> Unit,
    onNavigateToSync: () -> Unit,
    onNavigateToAuditLog: () -> Unit,
    onLogout: () -> Unit
) {
    val stats by samajamViewModel.stats.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            SamajamTopHeader(
                title = tr("Admin Control Center", "ഭരണസമിതി പാനൽ"),
                subtitle = "${adminUser.fullName} (${adminUser.role.roleTitle})",
                onBack = onLogout
            )
        },
        containerColor = CleanBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Admin Identity Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CleanSurface,
                border = BorderStroke(1.dp, CleanOutline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = CleanPrimaryContainer,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = null,
                                    tint = CleanPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = adminUser.fullName,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = CleanTextPrimary
                            )
                            Text(
                                text = adminUser.designation,
                                fontSize = 12.sp,
                                color = CleanTextSecondary
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onLogout,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CleanOutline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CleanSurface,
                            contentColor = CleanTextSecondary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(tr("Logout", "പുറത്തുകടക്കുക"), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // High-Level Statistical Counters
            Text(
                text = tr("MEMBERSHIP OVERVIEW & HEALTH", "അംഗത്വ സ്ഥിതിവിവരക്കണക്കുകൾ"),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = CleanTextSecondary,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(start = 4.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = tr("Total Members", "ആകെ അംഗങ്ങൾ"),
                    value = "${stats.totalMembers}",
                    icon = Icons.Default.Groups,
                    color = CleanPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = tr("Active Members", "സജീവ അംഗങ്ങൾ"),
                    value = "${stats.activeMembers}",
                    icon = Icons.Default.CheckCircle,
                    color = Color(0xFF2E7D32),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = tr("Pending Approvals", "അംഗീകാരം കാത്തിരിക്കുന്നവ"),
                    value = "${stats.pendingUpdates}",
                    icon = Icons.Default.HourglassTop,
                    color = if (stats.pendingUpdates > 0) Color(0xFFE65100) else Color(0xFF757575),
                    badge = if (stats.pendingUpdates > 0) "ACTION REQ" else null,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = tr("Incomplete Profiles", "പൂർത്തിയാകാത്തവ"),
                    value = "${stats.incompleteProfiles}",
                    icon = Icons.Default.WarningAmber,
                    color = Color(0xFFD84315),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = tr("Missing Mobile", "മൊബൈൽ നമ്പർ ഇല്ലാത്തവ"),
                    value = "${stats.missingMobile}",
                    icon = Icons.Default.PhoneMissed,
                    color = Color(0xFFC2185B),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = tr("Life Members", "ലൈഫ് മെമ്പർമാർ"),
                    value = "${stats.lifeMembers}",
                    icon = Icons.Default.WorkspacePremium,
                    color = CleanPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Management Navigation Modules
            Text(
                text = tr("ADMINISTRATION MODULES", "ഭരണ നിർവഹണ വിഭാഗങ്ങൾ"),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = CleanTextSecondary,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )

            // 1. Member Directory & Management
            AdminActionRow(
                titleEn = "Manage Member Database",
                titleMl = "അംഗത്വ ലിസ്റ്റ് & എഡിറ്റിംഗ്",
                descEn = "Search, filter by area/category, direct edits, and archive management",
                icon = Icons.Default.People,
                badge = "${stats.totalMembers} Records",
                accentColor = CleanPrimary,
                onClick = onNavigateToMembersList
            )

            // 2. Pending Approvals Queue
            AdminActionRow(
                titleEn = "Pending Update Approvals Queue",
                titleMl = "അംഗങ്ങളുടെ അപേക്ഷകൾ പരിശോധിക്കുക",
                descEn = "Verify member-submitted changes with before/after comparison",
                icon = Icons.Default.FactCheck,
                badge = if (stats.pendingUpdates > 0) "${stats.pendingUpdates} PENDING" else "ALL CLEAR",
                accentColor = if (stats.pendingUpdates > 0) Color(0xFFE65100) else CleanPrimary,
                onClick = onNavigateToApprovals
            )

            // 3. Excel / CSV Import Engine
            AdminActionRow(
                titleEn = "Excel / CSV Data Import Engine",
                titleMl = "എക്സൽ / CSV ഇമ്പോർട്ട്",
                descEn = "Bulk import existing members with duplicate detection & validation",
                icon = Icons.Default.UploadFile,
                badge = "WITH DUPLICATE CHECK",
                accentColor = CleanSecondary,
                onClick = onNavigateToImport
            )

            // 4. Excel / CSV Export Generator
            AdminActionRow(
                titleEn = "Export Database (.xlsx / .csv)",
                titleMl = "ഡാറ്റാബേസ് എക്സ്പോർട്ട്",
                descEn = "Export all members or filtered subsets by Area, Zone, or Category",
                icon = Icons.Default.Download,
                badge = "EXCEL / CSV",
                accentColor = Color(0xFF2E7D32),
                onClick = onNavigateToExport
            )

            // 5. Website REST API Sync
            AdminActionRow(
                titleEn = "Official Website REST API Sync",
                titleMl = "വെബ്‌സൈറ്റ് സിങ്ക് & API",
                descEn = "Synchronize with Samajam official website & master database",
                icon = Icons.Default.Sync,
                badge = "ONLINE",
                accentColor = CleanPrimary,
                onClick = onNavigateToSync
            )

            // 6. Audit Logs
            AdminActionRow(
                titleEn = "Audit Trail & System Logs",
                titleMl = "ഓഡിറ്റ് ലോഗുകൾ",
                descEn = "Complete history of all profile modifications, approvers, and dates",
                icon = Icons.Default.History,
                badge = "IMMUTABLE",
                accentColor = CleanTextSecondary,
                onClick = onNavigateToAuditLog
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    badge: String? = null
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = CleanSurface,
        border = BorderStroke(1.dp, CleanOutline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = color.copy(alpha = 0.12f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (badge != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = color.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = badge,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = color,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = CleanTextPrimary
            )

            Text(
                text = title,
                fontSize = 11.5.sp,
                color = CleanTextSecondary,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun AdminActionRow(
    titleEn: String,
    titleMl: String,
    descEn: String,
    icon: ImageVector,
    badge: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = CleanSurface,
        border = BorderStroke(1.dp, CleanOutline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.12f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(titleEn, titleMl),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = CleanTextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accentColor.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = badge,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = descEn,
                    fontSize = 12.sp,
                    color = CleanTextSecondary,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = CleanOutline
            )
        }
    }
}

