package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SamajamTopHeader
import com.example.ui.components.SeniorFriendlyButton
import com.example.ui.state.tr
import com.example.ui.theme.KeralaGreenContainer
import com.example.ui.theme.KeralaGreenPrimary

@Composable
fun ContactSamajamScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            SamajamTopHeader(
                title = tr("Contact Samajam Office", "സമാജം ഓഫീസ് വിലാസം"),
                subtitle = "Helpdesk & Office Timings",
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
            // Main Address Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = KeralaGreenPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = tr("Registered Office & Campus", "രജിസ്റ്റേർഡ് ഓഫീസ്"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }

                    Text(
                        text = """
                        KERALEEYA SAMAJAM (REGD.) DOMBIVLI
                        Model English School Campus,
                        Pandurangwadi, Manpada Road,
                        Dombivli (East) – 421 201,
                        District: Thane, Maharashtra, India.
                        """.trimIndent(),
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 20.sp
                    )

                    HorizontalDivider()

                    // Office Timings
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = tr("Office Hours", "ഓഫീസ് സമയം"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = "Morning: 10:00 AM – 01:00 PM\nEvening: 05:00 PM – 08:30 PM\n(Tuesday to Sunday | Monday Closed)",
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // Quick Contact Buttons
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
                        text = tr("Quick Direct Contact", "നേരിട്ട് ബന്ധപ്പെടുക"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    SeniorFriendlyButton(
                        text = "Call Samajam Office (0251-2861234)",
                        icon = Icons.Default.Phone,
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:02512861234")
                            }
                            context.startActivity(intent)
                        }
                    )

                    SeniorFriendlyButton(
                        text = "WhatsApp Membership Desk",
                        icon = Icons.Default.Chat,
                        isPrimary = false,
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse("https://wa.me/919820123456?text=Namaskaram,%20Keraleeya%20Samajam%20Membership%20Query")
                            }
                            context.startActivity(intent)
                        }
                    )

                    SeniorFriendlyButton(
                        text = "Email: office@keraleeyasamajamdombivli.com",
                        icon = Icons.Default.Email,
                        isPrimary = false,
                        onClick = {
                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:office@keraleeyasamajamdombivli.com")
                                putExtra(Intent.EXTRA_SUBJECT, "Membership Inquiry - Keraleeya Samajam Dombivli")
                            }
                            context.startActivity(intent)
                        }
                    )
                }
            }
        }
    }
}
