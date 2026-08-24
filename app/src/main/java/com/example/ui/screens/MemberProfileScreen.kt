package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Member
import com.example.ui.components.CategoryBadge
import com.example.ui.components.SamajamTopHeader
import com.example.ui.components.SeniorFriendlyButton
import com.example.ui.components.StatusBadge
import com.example.ui.state.tr
import com.example.ui.theme.KeralaGreenContainer
import com.example.ui.theme.KeralaGreenPrimary

@Composable
fun MemberProfileScreen(
    member: Member,
    familyMembersCount: Int,
    onNavigateToEdit: () -> Unit,
    onNavigateToFamily: () -> Unit,
    onNavigateToCard: () -> Unit,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            SamajamTopHeader(
                title = tr("Membership Profile", "അംഗത്വ പ്രൊഫൈൽ"),
                subtitle = member.membershipNo,
                onBack = onBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Header Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape),
                        color = KeralaGreenContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Photo",
                                tint = KeralaGreenPrimary,
                                modifier = Modifier.size(50.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = member.fullName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (member.malayalamName.isNotBlank()) {
                        Text(
                            text = member.malayalamName,
                            fontSize = 15.sp,
                            color = KeralaGreenPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryBadge(category = member.membershipCategory)
                        StatusBadge(status = member.membershipStatus)
                    }
                }
            }

            // Section 1: Official Membership Identifiers
            ProfileSectionCard(title = tr("OFFICIAL MEMBERSHIP DETAILS", "ഔദ്യോഗിക അംഗത്വ വിവരങ്ങൾ")) {
                ProfileFieldRow("Membership Number", "അംഗത്വ നമ്പർ", member.membershipNo, Icons.Default.Badge, isHighlight = true)
                ProfileFieldRow("Member ID / RFID", "മെമ്പർ ഐഡി", member.memberId, Icons.Default.QrCode)
                ProfileFieldRow("Membership Category", "അംഗത്വ വിഭാഗം", member.membershipCategory, Icons.Default.Category)
                ProfileFieldRow("Joining Date", "ചേർന്ന തീയതി", member.joiningDate, Icons.Default.Event)
                ProfileFieldRow("Membership Status", "അംഗത്വ നില", member.membershipStatus, Icons.Default.CheckCircle)
                ProfileFieldRow("Renewal / Payment", "പേയ്‌മെന്റ് നില", member.renewalPaymentStatus, Icons.Default.Payments)
            }

            // Section 2: Personal & Contact Information
            ProfileSectionCard(title = tr("PERSONAL & CONTACT INFORMATION", "വ്യക്തിഗത വിവരങ്ങൾ & ഫോൺ")) {
                ProfileFieldRow("Date of Birth", "ജനന തീയതി", member.dob.ifBlank { "Not provided" }, Icons.Default.Cake)
                ProfileFieldRow("Gender", "ലിംഗം", member.gender, Icons.Default.PersonOutline)
                ProfileFieldRow("Blood Group", "രക്തഗ്രൂപ്പ്", member.bloodGroup, Icons.Default.Bloodtype, isRed = true)
                ProfileFieldRow("Mobile Number", "മൊബൈൽ നമ്പർ", member.mobile, Icons.Default.Phone)
                ProfileFieldRow("WhatsApp Number", "വാട്ട്‌സ്ആപ്പ്", member.whatsapp.ifBlank { member.mobile }, Icons.Default.Chat)
                ProfileFieldRow("Email Address", "ഇമെയിൽ വിലാസം", member.email.ifBlank { "Not provided" }, Icons.Default.Email)
                ProfileFieldRow("Occupation / Profession", "തൊഴിൽ", member.occupation.ifBlank { "Not specified" }, Icons.Default.Work)
            }

            // Section 3: Dombivli Residential Address
            ProfileSectionCard(title = tr("DOMBIVLI RESIDENTIAL ADDRESS", "ഡോംബിവ്‌ലി താമസ വിലാസം")) {
                ProfileFieldRow("Address", "വിലാസം", member.address, Icons.Default.Home)
                ProfileFieldRow("Area / Locality", "പ്രദേശം", member.area, Icons.Default.LocationCity)
                ProfileFieldRow("Dombivli Zone", "മേഖല", member.dombivliZone, Icons.Default.Explore)
                ProfileFieldRow("PIN Code", "പിൻ കോഡ്", member.pincode, Icons.Default.PinDrop)
            }

            // Section 4: Kerala Native Place & Roots
            ProfileSectionCard(title = tr("KERALA NATIVE ROOTS", "കേരളത്തിലെ സ്വദേശം")) {
                ProfileFieldRow("Native Place (സ്വദേശം)", "സ്വദേശം", member.nativePlace.ifBlank { "Not provided" }, Icons.Default.Place)
                ProfileFieldRow("Native District (ജില്ല)", "ജില്ല", member.nativeDistrict, Icons.Default.Map)
                ProfileFieldRow("Kerala Address", "കേരളത്തിലെ വിലാസം", member.keralaAddress.ifBlank { "Not provided" }, Icons.Default.House)
            }

            // Section 5: Family & Spouse Details
            ProfileSectionCard(title = tr("FAMILY & SPOUSE DETAILS", "കുടുംബ വിവരങ്ങൾ")) {
                ProfileFieldRow("Spouse Name", "ഭാര്യ/ഭർത്താവിന്റെ പേര്", member.spouseName.ifBlank { "None / Not provided" }, Icons.Default.Favorite)
                ProfileFieldRow("Spouse Membership No", "പങ്കാളിയുടെ അംഗത്വ നമ്പർ", member.spouseMembershipNo.ifBlank { "None" }, Icons.Default.CardMembership)
                ProfileFieldRow("Family Members Registered", "കുടുംബാംഗങ്ങളുടെ എണ്ണം", "$familyMembersCount Members", Icons.Default.FamilyRestroom)
            }

            if (member.remarks.isNotBlank()) {
                ProfileSectionCard(title = tr("REMARKS & NOTES", "സമാജം കുറിപ്പുകൾ")) {
                    Text(
                        text = member.remarks,
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 19.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SeniorFriendlyButton(
                    text = tr("Request Profile Update", "വിവരങ്ങൾ മാറ്റാൻ അപേക്ഷിക്കുക"),
                    icon = Icons.Default.Edit,
                    onClick = onNavigateToEdit,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onNavigateToFamily,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.FamilyRestroom, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("Family List", "കുടുംബാംഗങ്ങൾ"))
                }

                OutlinedButton(
                    onClick = onNavigateToCard,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("View Card", "ഡിജിറ്റൽ കാർഡ്"))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ProfileSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        Text(
            text = title,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.outline,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                content = content
            )
        }
    }
}

@Composable
private fun ProfileFieldRow(
    labelEn: String,
    labelMl: String,
    value: String,
    icon: ImageVector,
    isHighlight: Boolean = false,
    isRed: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isRed) Color(0xFFD32F2F) else if (isHighlight) KeralaGreenPrimary else MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(20.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tr(labelEn, labelMl),
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontSize = 14.5.sp,
                fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Medium,
                color = if (isRed) Color(0xFFD32F2F) else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
