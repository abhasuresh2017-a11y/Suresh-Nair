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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.LanguageSwitchPill
import com.example.ui.state.tr
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    onNavigateToMemberLogin: () -> Unit,
    onNavigateToVerification: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToContact: () -> Unit,
    onNavigateToAdminLogin: () -> Unit,
    totalMembersCount: Int = 8
) {
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = CleanBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
        ) {
            // Clean Minimalist Brand Header
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
                color = CleanSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    // Top language bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = CleanPrimaryLight,
                            border = BorderStroke(1.dp, CleanOutline.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "ESTD. 1963 • REGD. NO. F-344",
                                color = CleanPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        LanguageSwitchPill()
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CleanPrimaryContainer,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "🏛️",
                                    fontSize = 28.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                text = "KERALEEYA SAMAJAM",
                                color = CleanPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )

                            Text(
                                text = "DOMBIVLI",
                                color = CleanTextPrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )

                            Text(
                                text = "കേരളീയ സമാജം (രജി.) ഡോംബിവ്‌ലി",
                                color = CleanTextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = tr("Official Membership & Community Management Portal", "അംഗത്വ മാനേജ്‌മെന്റ് പോർട്ടൽ"),
                        color = CleanTextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }

            HorizontalDivider(color = CleanOutlineVariant, thickness = 1.dp)

            // Quick Stats Banner (Clean Minimalist Style)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                shape = RoundedCornerShape(18.dp),
                color = CleanSurface,
                border = BorderStroke(1.dp, CleanOutline)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = CleanPrimaryLight,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Groups,
                                    contentDescription = null,
                                    tint = CleanPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = tr("Registered Community Members", "രജിസ്റ്റർ ചെയ്ത അംഗങ്ങൾ"),
                                fontSize = 12.sp,
                                color = CleanTextSecondary
                            )
                            Text(
                                text = "$totalMembersCount+ Members in Database",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = CleanTextPrimary
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = StatusActiveBg,
                        border = BorderStroke(1.dp, StatusActiveBorder)
                    ) {
                        Text(
                            text = "LIVE",
                            color = StatusActiveText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Primary Navigation Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = tr("MEMBER SERVICES", "അംഗത്വ സേവനങ്ങൾ"),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanTextSecondary,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                )

                // 1. Member Login Card (Featured Primary)
                HomePortalCard(
                    titleEn = "Member Login",
                    titleMl = "അംഗ ലോഗിൻ",
                    subtitleEn = "Access your digital card, view profile, & update family details",
                    subtitleMl = "ഡിജിറ്റൽ കാർഡ് കാണുക, പ്രൊഫൈൽ & കുടുംബ വിവരങ്ങൾ തിരുത്തുക",
                    icon = Icons.Default.AccountCircle,
                    badge = "OTP LOGIN",
                    isFeatured = true,
                    onClick = onNavigateToMemberLogin
                )

                // 2. Public Membership Verification
                HomePortalCard(
                    titleEn = "Membership Verification",
                    titleMl = "അംഗത്വ പരിശോധന",
                    subtitleEn = "Scan QR code or search Membership Number for official validity",
                    subtitleMl = "ക്യുആർ കോഡ് സ്കാൻ ചെയ്യുക അല്ലെങ്കിൽ അംഗത്വ നമ്പർ പരിശോധിക്കുക",
                    icon = Icons.Default.QrCodeScanner,
                    badge = "PUBLIC / QR",
                    isFeatured = false,
                    onClick = onNavigateToVerification
                )

                // 3. Update & Corrections
                HomePortalCard(
                    titleEn = "Profile Corrections & Updates",
                    titleMl = "വിവരങ്ങൾ പുതുക്കുക",
                    subtitleEn = "Submit updates for address, phone, blood group with admin audit",
                    subtitleMl = "വിലാസം, ഫോൺ നമ്പർ, ഫോട്ടോ എന്നിവ മാറ്റാൻ അപേക്ഷിക്കുക",
                    icon = Icons.Default.EditNote,
                    badge = "SECURE AUDIT",
                    isFeatured = false,
                    onClick = onNavigateToMemberLogin
                )

                Text(
                    text = tr("SAMAJAM INFORMATION & ADMINISTRATION", "സമാജം വിവരങ്ങളും ഭരണവും"),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanTextSecondary,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                )

                // 4. About Samajam & Institutions
                HomePortalCard(
                    titleEn = "About Keraleeya Samajam",
                    titleMl = "സമാജത്തെക്കുറിച്ച്",
                    subtitleEn = "60+ years of history, Model English School, Jr College & Welfare",
                    subtitleMl = "60 വർഷത്തെ സേവന പാരമ്പര്യം, മോഡൽ സ്കൂൾ & ജീവകാരുണ്യം",
                    icon = Icons.Default.AccountBalance,
                    badge = "SINCE 1963",
                    isFeatured = false,
                    onClick = onNavigateToAbout
                )

                // 5. Contact Samajam
                HomePortalCard(
                    titleEn = "Contact Samajam Office",
                    titleMl = "സമാജം ഓഫീസുമായി ബന്ധപ്പെടുക",
                    subtitleEn = "Office timings, phone numbers, email & location map",
                    subtitleMl = "ഓഫീസ് സമയം, ഫോൺ നമ്പറുകൾ, ഇമെയിൽ, ലൊക്കേഷൻ",
                    icon = Icons.Default.Call,
                    badge = "DOMBIVLI (E)",
                    isFeatured = false,
                    onClick = onNavigateToContact
                )

                // 6. Admin Panel Portal
                HomePortalCard(
                    titleEn = "Administrator Panel",
                    titleMl = "ഭരണസമിതി പാനൽ",
                    subtitleEn = "Manage members, verify updates, Excel import/export & reports",
                    subtitleMl = "അംഗങ്ങളെ മാനേജ് ചെയ്യുക, എക്സൽ ഇമ്പോർട്ട്/എക്സ്പോർട്ട്, റിപ്പോർട്ടുകൾ",
                    icon = Icons.Default.AdminPanelSettings,
                    badge = "ADMIN ONLY",
                    isFeatured = false,
                    accentColor = CleanTertiary,
                    onClick = onNavigateToAdminLogin
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun HomePortalCard(
    titleEn: String,
    titleMl: String,
    subtitleEn: String,
    subtitleMl: String,
    icon: ImageVector,
    badge: String,
    isFeatured: Boolean = false,
    accentColor: Color = CleanPrimary,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (isFeatured) CleanPrimary else CleanSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isFeatured) CleanPrimary else CleanOutline
        ),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (isFeatured) Color.White.copy(alpha = 0.2f) else CleanPrimaryLight,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isFeatured) Color.White else accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = tr(titleEn, titleMl),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isFeatured) Color.White else CleanTextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isFeatured) Color.White.copy(alpha = 0.2f) else CleanPrimaryLight
                    ) {
                        Text(
                            text = badge,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isFeatured) Color.White else CleanPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = tr(subtitleEn, subtitleMl),
                    fontSize = 12.sp,
                    color = if (isFeatured) Color.White.copy(alpha = 0.85f) else CleanTextSecondary,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Navigate",
                tint = if (isFeatured) Color.White.copy(alpha = 0.7f) else CleanOutline
            )
        }
    }
}

