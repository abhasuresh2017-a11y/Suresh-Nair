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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SamajamTopHeader
import com.example.ui.state.tr
import com.example.ui.theme.KasavuGold
import com.example.ui.theme.KasavuGoldLight
import com.example.ui.theme.KeralaGreenContainer
import com.example.ui.theme.KeralaGreenDark
import com.example.ui.theme.KeralaGreenPrimary

@Composable
fun AboutSamajamScreen(
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            SamajamTopHeader(
                title = tr("About Keraleeya Samajam", "സമാജത്തെക്കുറിച്ച്"),
                subtitle = "Estd. 1963 • 60+ Years of Service",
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
            // Heritage Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0x33FFD700),
                        border = androidx.compose.foundation.BorderStroke(2.dp, KasavuGold),
                        modifier = Modifier.size(68.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = "🪔", fontSize = 32.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "KERALEEYA SAMAJAM (REGD.) DOMBIVLI",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = KeralaGreenDark
                    )
                    Text(
                        text = "കേരളീയ സമാജം (രജി.) ഡോംബിവ്‌ലി",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = KeralaGreenPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = KeralaGreenContainer
                    ) {
                        Text(
                            text = "ESTABLISHED 1963 • REGISTRATION NO. F-344 (THANE)",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0C4A2E),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = tr(
                            "Keraleeya Samajam (Regd.) Dombivli is one of the oldest and most prestigious socio-cultural and educational organizations in the Mumbai Metropolitan Region. Founded in 1963 by visionary Malayalee residents of Dombivli, the Samajam has grown into a vibrant institution catering to over 5,000+ member families while providing world-class education and community welfare services.",
                            "1963-ൽ ഡോംബിവ്‌ലിയിലെ ദീർഘദർശികളായ മലയാളി സമൂഹാംഗങ്ങൾ രൂപീകരിച്ച കേരളീയ സമാജം ഇന്ന് 5,000-ത്തിലധികം കുടുംബങ്ങളെ ഒരുമിപ്പിക്കുന്ന പ്രമുഖ സാമൂഹിക-സാംസ്കാരിക-വിദ്യാഭ്യാസ പ്രസ്ഥാനമാണ്. മോഡൽ സ്കൂൾ, മോഡൽ കോളേജ് എന്നിവയിലൂടെ ലക്ഷക്കണക്കിന് വിദ്യാർത്ഥികൾക്ക് വിദ്യാഭ്യാസം നൽകാനും ജീവകാരുണ്യ പ്രവർത്തനങ്ങളിൽ മുൻപന്തിയിൽ നിൽക്കാനും സമാജത്തിന് സാധിക്കുന്നു."
                        ),
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 20.sp
                    )
                }
            }

            // Educational Institutions
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = tr("Flagship Institutions", "പ്രധാന സ്ഥാപനങ്ങൾ"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = KeralaGreenPrimary
                    )

                    InstitutionItem(
                        name = "Model English School (State & CBSE Board)",
                        malayalam = "മോഡൽ ഇംഗ്ലീഷ് സ്കൂൾ",
                        location = "Pandurangwadi & Kumbharkhanpada, Dombivli East",
                        desc = "Premier institution offering KG to Std X with stellar academic records for over 50 years."
                    )

                    InstitutionItem(
                        name = "Model College of Science & Commerce",
                        malayalam = "മോഡൽ കോളേജ് ഓഫ് സയൻസ് & കൊമേഴ്‌സ്",
                        location = "MIDC Residential Area & Khambalpada",
                        desc = "NAAC 'A' Grade accredited degree & junior college affiliated with University of Mumbai."
                    )

                    InstitutionItem(
                        name = "Samajam Cultural Auditorium & Sabha Mandapam",
                        malayalam = "സമാജം കൾച്ചറൽ ഓഡിറ്റോറിയം",
                        location = "Manpada Road / Model School Premises",
                        desc = "Venue for Onam celebrations, Vishu, classical arts, theatre, and community meetings."
                    )
                }
            }

            // Samajam Community Activities
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = tr("Community & Welfare Activities", "സമൂഹിക ക്ഷേമ പ്രവർത്തനങ്ങൾ"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = KeralaGreenPrimary
                    )

                    Text(
                        text = "• Annual Grand Onam Festival & Cultural Week (ഓണാഘോഷം)\n• Vishu Kaineettam & Malayalam Bhasha Classes (മലയാളം പഠനം)\n• Medical Aid & Emergency Relief Fund for Needy Members\n• Annual Educational Scholarships & Merit Awards for Students\n• Blood Donation & Free Diagnostic Health Camps\n• Senior Citizens Forum (മുതിർന്ന പൗരന്മാരുടെ കൂട്ടായ്മ)",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun InstitutionItem(name: String, malayalam: String, location: String, desc: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = name, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(text = malayalam, fontSize = 12.sp, color = KeralaGreenPrimary, fontWeight = FontWeight.Medium)
            Text(text = "📍 $location", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
            Text(text = desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
        }
    }
}
