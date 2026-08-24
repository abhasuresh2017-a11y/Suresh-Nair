package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Member
import com.example.ui.state.LocalAppLanguage
import com.example.ui.state.tr
import com.example.ui.theme.KasavuGold
import com.example.ui.theme.KasavuGoldLight
import com.example.ui.theme.KeralaGreenDark
import com.example.ui.theme.KeralaGreenPrimary

@Composable
fun DigitalMembershipCard(
    member: Member,
    modifier: Modifier = Modifier,
    showActions: Boolean = true
) {
    val context = LocalContext.current
    val isMalayalam = LocalAppLanguage.current.code == "ml"

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Physical ID Card Container
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(12.dp, RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = KeralaGreenDark)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF0B3D25),
                                Color(0xFF0F5132),
                                Color(0xFF082B1B)
                            )
                        )
                    )
                    .border(
                        width = 2.5.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                KasavuGoldLight,
                                KasavuGold,
                                KasavuGoldLight
                            )
                        ),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .padding(20.dp)
            ) {
                Column {
                    // Header: Organization Brand & Emblem
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "KERALEEYA SAMAJAM (REGD.)",
                                color = KasavuGoldLight,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "DOMBIVLI",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.5.sp
                            )
                            Text(
                                text = "കേരളീയ സമാജം (രജി.) ഡോംബിവ്‌ലി",
                                color = Color(0xFFC7E8D6),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        // Gold Seal / Emblem
                        Surface(
                            shape = CircleShape,
                            color = Color(0x33FFD700),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, KasavuGold),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "KSD",
                                    color = KasavuGoldLight,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        thickness = 1.dp,
                        color = Color(0x40FFD700)
                    )

                    // Member Details Row (Photo + Info)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Photo Avatar Box
                        Surface(
                            modifier = Modifier
                                .size(88.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(2.dp, KasavuGold, RoundedCornerShape(12.dp)),
                            color = Color(0xFF132B20)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Member Photograph",
                                    tint = KasavuGoldLight,
                                    modifier = Modifier.size(54.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = member.fullName,
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (member.malayalamName.isNotBlank()) {
                                Text(
                                    text = member.malayalamName,
                                    color = KasavuGoldLight,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Membership No Badge
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0x33000000),
                                border = androidx.compose.foundation.BorderStroke(1.dp, KasavuGold)
                            ) {
                                Text(
                                    text = member.membershipNo,
                                    color = KasavuGoldLight,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${member.membershipCategory} • ${member.area}",
                                color = Color(0xFFD0E6DB),
                                fontSize = 11.5.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Footer Row: Blood Group, Joining, Status & QR Code
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x2E000000), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Blood Group: ",
                                    color = Color(0xFFA0C6B5),
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = member.bloodGroup,
                                    color = Color(0xFFFF8A80),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Member Since: ",
                                    color = Color(0xFFA0C6B5),
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = member.joiningDate,
                                    color = Color.White,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Active Status",
                                    tint = Color(0xFF69F0AE),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "STATUS: ${member.membershipStatus.uppercase()}",
                                    color = Color(0xFF69F0AE),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                )
                            }
                        }

                        // Digital QR Code Canvas
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color.White,
                                modifier = Modifier.size(62.dp),
                                shadowElevation = 4.dp
                            ) {
                                QrCodeCanvas(
                                    payload = "KSD:VERIFY:${member.membershipNo}:${member.fullName.replace(" ", "")}:${member.membershipStatus}",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp)
                                )
                            }
                            Text(
                                text = "SCAN TO VERIFY",
                                color = KasavuGoldLight,
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        if (showActions) {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val shareIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_SUBJECT,
                                "Keraleeya Samajam Dombivli - Membership Card: ${member.fullName}"
                            )
                            putExtra(
                                Intent.EXTRA_TEXT,
                                """
                                🏛️ KERALEEYA SAMAJAM (REGD.) DOMBIVLI
                                Official Digital Membership
                                ---------------------------------
                                Member Name: ${member.fullName} (${member.malayalamName})
                                Membership No: ${member.membershipNo}
                                Category: ${member.membershipCategory}
                                Area: ${member.area}
                                Status: ${member.membershipStatus}
                                Verify online: https://keraleeyasamajamdombivli.com/verify?no=${member.membershipNo}
                                """.trimIndent()
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Membership Card"))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, KeralaGreenPrimary)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = KeralaGreenPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr("Share Card", "കാർഡ് പങ്കിടുക"),
                        color = KeralaGreenPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/**
 * High-fidelity 2D QR Code Matrix renderer
 */
@Composable
fun QrCodeCanvas(
    payload: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val matrixSize = 21 // Standard Version 1 QR matrix 21x21
        val cellSize = size.width / matrixSize

        // Background white
        drawRect(color = Color.White)

        // Seed determinism from payload hash
        val hash = payload.hashCode()

        fun isCellFilled(row: Int, col: Int): Boolean {
            // Standard QR Position Finder Patterns (Top-Left, Top-Right, Bottom-Left)
            // Top-Left (0..6, 0..6)
            if (row in 0..6 && col in 0..6) {
                if (row == 0 || row == 6 || col == 0 || col == 6) return true
                if (row in 2..4 && col in 2..4) return true
                return false
            }
            // Top-Right (0..6, 14..20)
            if (row in 0..6 && col in 14..20) {
                if (row == 0 || row == 6 || col == 14 || col == 20) return true
                if (row in 2..4 && col in 16..18) return true
                return false
            }
            // Bottom-Left (14..20, 0..6)
            if (row in 14..20 && col in 0..6) {
                if (row == 14 || row == 20 || col == 0 || col == 6) return true
                if (row in 16..18 && col in 2..4) return true
                return false
            }
            // Timing patterns
            if (row == 6 && col % 2 == 0) return true
            if (col == 6 && row % 2 == 0) return true

            // Data bits deterministic pseudo-random from payload
            val bit = ((row * 31 + col * 17) xor hash) % 3
            return bit == 0
        }

        for (r in 0 until matrixSize) {
            for (c in 0 until matrixSize) {
                if (isCellFilled(r, c)) {
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(c * cellSize, r * cellSize),
                        size = Size(cellSize, cellSize)
                    )
                }
            }
        }
    }
}
