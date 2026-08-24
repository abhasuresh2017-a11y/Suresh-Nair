package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Member
import com.example.ui.components.DigitalMembershipCard
import com.example.ui.components.SamajamTopHeader
import com.example.ui.state.tr
import com.example.ui.theme.KasavuGold
import com.example.ui.theme.KeralaGreenPrimary

@Composable
fun DigitalCardScreen(
    member: Member,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            SamajamTopHeader(
                title = tr("Digital Membership Card", "ഡിജിറ്റൽ തിരിച്ചറിയൽ കാർഡ്"),
                subtitle = "Official Keraleeya Samajam Identity",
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Main Digital Card View
            DigitalMembershipCard(
                member = member,
                showActions = true
            )

            // Usage & Validity Instructions Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = KeralaGreenPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = tr("Official Member Privileges & Usage", "ഔദ്യോഗിക ഉപയോഗ നിർദ്ദേശങ്ങൾ"),
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    UsageBullet(
                        titleEn = "Annual General Body Meetings (AGM)",
                        titleMl = "വാർഷിക പൊതുയോഗം (AGM)",
                        descEn = "Present this digital card or QR code at registration counters for entry and voting."
                    )

                    UsageBullet(
                        titleEn = "Model English School & Junior College",
                        titleMl = "മോഡൽ സ്കൂൾ & ജൂനിയർ കോളേജ്",
                        descEn = "Eligible for Samajam member quota and community educational initiatives."
                    )

                    UsageBullet(
                        titleEn = "Cultural Festivals & Community Hall",
                        titleMl = "ഓണം, വിഷു & സമാജം ഹാൾ ബുക്കിംഗ്",
                        descEn = "Member concessional tariff for Samajam auditorium booking and cultural fest passes."
                    )
                }
            }
        }
    }
}

@Composable
private fun UsageBullet(
    titleEn: String,
    titleMl: String,
    descEn: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "•",
            color = KeralaGreenPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(end = 8.dp)
        )
        Column {
            Text(
                text = "$titleEn ($titleMl)",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = descEn,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )
        }
    }
}
