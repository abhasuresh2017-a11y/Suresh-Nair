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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Member
import com.example.data.model.UpdateRequest
import com.example.ui.components.CategoryBadge
import com.example.ui.components.LanguageSwitchPill
import com.example.ui.components.StatusBadge
import com.example.ui.state.tr
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MemberDashboardScreen(
    member: Member,
    memberUpdateRequests: List<UpdateRequest>,
    onNavigateToProfile: () -> Unit,
    onNavigateToUpdateProfile: () -> Unit,
    onNavigateToFamilyDetails: () -> Unit,
    onNavigateToCard: () -> Unit,
    onNavigateToPhotoUpdate: () -> Unit,
    onNavigateToContactUpdate: () -> Unit,
    onNavigateToCorrection: () -> Unit,
    onNavigateToContactSamajam: () -> Unit,
    onLogout: () -> Unit
) {
    val scrollState = rememberScrollState()
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val lastUpdatedDateStr = remember(member.lastUpdated) {
        dateFormat.format(Date(member.lastUpdated))
    }

    // Initials for clean minimalist avatar pill
    val initials = remember(member.fullName) {
        val parts = member.fullName.trim().split(" ").filter { it.isNotBlank() }
        when {
            parts.size >= 2 -> "${parts[0].firstOrNull() ?: 'K'}${parts[1].firstOrNull() ?: 'S'}".uppercase()
            parts.size == 1 -> "${parts[0].take(2)}".uppercase()
            else -> "KS"
        }
    }

    Scaffold(
        topBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
                color = CleanSurface
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "KERALEEYA SAMAJAM",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                                color = CleanPrimary
                            )
                            Text(
                                text = "Regd. Dombivli • Estd. 1963",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = CleanTextSecondary.copy(alpha = 0.8f)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LanguageSwitchPill()
                            Spacer(modifier = Modifier.width(10.dp))
                            Surface(
                                shape = CircleShape,
                                color = CleanPrimaryContainer,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = initials,
                                        color = CleanOnPrimaryContainer,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = CleanOutlineVariant, thickness = 1.dp)
                }
            }
        },
        containerColor = CleanBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Clean Minimalism Hero Profile Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = CleanSurface,
                border = BorderStroke(1.dp, CleanOutline),
                shadowElevation = 0.5.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${tr("Welcome back", "സ്വാഗതം")},",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = CleanTextSecondary
                            )
                            Text(
                                text = member.fullName,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CleanTextPrimary
                            )
                            if (member.malayalamName.isNotBlank()) {
                                Text(
                                    text = member.malayalamName,
                                    fontSize = 13.5.sp,
                                    color = CleanPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(
                                text = member.membershipNo,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                color = CleanPrimary,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            StatusBadge(status = member.membershipStatus)
                            Spacer(modifier = Modifier.height(6.dp))
                            CategoryBadge(category = member.membershipCategory)
                        }
                    }

                    HorizontalDivider(color = CleanSurfaceVariant, thickness = 1.dp)

                    // Profile Completion Bar
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = tr("Profile Completion", "പ്രൊഫൈൽ പൂർണ്ണത"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = CleanTextSecondary
                            )
                            Text(
                                text = "${member.profileCompletion}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CleanPrimary
                            )
                        }

                        LinearProgressIndicator(
                            progress = { member.profileCompletion / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CleanPrimary,
                            trackColor = Color(0xFFE6E0E9)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${tr("Native", "സ്വദേശം")}: ${member.nativePlace.ifBlank { "Kerala" }}, ${member.nativeDistrict}",
                            fontSize = 11.5.sp,
                            color = CleanTextSecondary
                        )
                        Text(
                            text = "${tr("Updated", "പുതുക്കിയത്")}: $lastUpdatedDateStr",
                            fontSize = 11.5.sp,
                            color = CleanTextSecondary
                        )
                    }
                }
            }

            // Quick Actions Title
            Text(
                text = tr("MEMBER SERVICES", "അംഗത്വ സേവനങ്ങൾ"),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = CleanTextSecondary,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
            )

            // Minimalist 2-Column Action Grid
            val actions = listOf(
                DashboardActionItem("View\nMembership", "അംഗത്വം\nകാണുക", Icons.Default.Person, onNavigateToProfile, isFeatured = false),
                DashboardActionItem("Update\nProfile", "പ്രൊഫൈൽ\nപുതുക്കുക", Icons.Default.Edit, onNavigateToUpdateProfile, isFeatured = false),
                DashboardActionItem("Family\nDetails", "കുടുംബ\nവിവരങ്ങൾ", Icons.Default.People, onNavigateToFamilyDetails, isFeatured = false),
                DashboardActionItem("Membership\nCard", "ഡിജിറ്റൽ\nകാർഡ്", Icons.Default.Badge, onNavigateToCard, isFeatured = true), // Featured purple card
                DashboardActionItem("Update\nPhoto", "ഫോട്ടോ\nമാറ്റുക", Icons.Default.CameraAlt, onNavigateToPhotoUpdate, isFeatured = false),
                DashboardActionItem("Update\nContact", "മൊബൈൽ/ഇമെയിൽ\nമാറ്റുക", Icons.Default.ContactPhone, onNavigateToContactUpdate, isFeatured = false),
                DashboardActionItem("Submit\nCorrection", "തിരുത്തൽ\nനൽകുക", Icons.Default.Email, onNavigateToCorrection, isFeatured = false),
                DashboardActionItem("Contact\nSamajam", "സമാജം\nഓഫീസ്", Icons.Default.SupportAgent, onNavigateToContactSamajam, isFeatured = false)
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                for (i in actions.indices step 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CleanActionCard(
                            item = actions[i],
                            modifier = Modifier.weight(1f)
                        )
                        if (i + 1 < actions.size) {
                            CleanActionCard(
                                item = actions[i + 1],
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Pending Update Requests Section
            if (memberUpdateRequests.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = tr("RECENT CORRECTION REQUESTS", "സമർപ്പിച്ച അപേക്ഷകൾ"),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanTextSecondary,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )

                memberUpdateRequests.take(3).forEach { req ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = CleanSurface,
                        border = BorderStroke(1.dp, CleanOutline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = req.fieldDisplayName,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = CleanTextPrimary
                                )
                                StatusBadge(status = req.status)
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Requested New Value: ${req.newValue}",
                                fontSize = 12.5.sp,
                                color = CleanTextSecondary
                            )

                            if (req.adminRemarks.isNotBlank()) {
                                Text(
                                    text = "Admin Note: ${req.adminRemarks}",
                                    fontSize = 12.sp,
                                    color = CleanPrimary,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Logout Button
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, CleanOutline),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CleanSurface,
                    contentColor = CleanTextSecondary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = "Logout",
                    tint = CleanTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("Logout from Member Session", "ലോഗ് ഔട്ട് ചെയ്യുക"),
                    color = CleanTextSecondary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

private data class DashboardActionItem(
    val titleEn: String,
    val titleMl: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val isFeatured: Boolean = false
)

@Composable
private fun CleanActionCard(
    item: DashboardActionItem,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(118.dp)
            .clickable(onClick = item.onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (item.isFeatured) CleanPrimary else CleanSurface,
        border = BorderStroke(
            1.dp,
            if (item.isFeatured) CleanPrimary else CleanOutline
        ),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = if (item.isFeatured) Color.White.copy(alpha = 0.2f) else CleanPrimaryLight,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = if (item.isFeatured) Color.White else CleanPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = tr(item.titleEn, item.titleMl),
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp,
                color = if (item.isFeatured) Color.White else CleanTextPrimary,
                textAlign = TextAlign.Center,
                lineHeight = 15.sp
            )
        }
    }
}

