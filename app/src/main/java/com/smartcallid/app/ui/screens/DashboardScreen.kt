package com.smartcallid.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartcallid.app.data.local.entity.CallLogEntity
import com.smartcallid.app.data.model.VerificationStatus
import com.smartcallid.app.domain.IdentificationResult
import com.smartcallid.app.ui.components.CompanyAvatar
import com.smartcallid.app.ui.components.VerificationBadge
import com.smartcallid.app.ui.theme.PossibleAmber
import com.smartcallid.app.ui.theme.VerifiedGreen

@Composable
fun DashboardScreen(
    isCallScreeningEnabled: Boolean,
    companyCount: Int,
    totalCalls: Int,
    verifiedCalls: Int,
    recentCalls: List<CallLogEntity>,
    simulationResult: IdentificationResult?,
    onRequestCallScreeningRole: () -> Unit,
    onSimulateNumber: (String) -> Unit,
    onPreviewRingtone: (String?) -> Unit,
    onViewAllActivity: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var testNumber by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Protection Card
        item {
            HeroProtectionCard(
                isActive = isCallScreeningEnabled,
                onActivateClick = onRequestCallScreeningRole,
                onPrivacyClick = onOpenSettings
            )
        }

        // Quick Metrics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    title = "Companies",
                    value = companyCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Screened",
                    value = totalCalls.toString(),
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Verified",
                    value = verifiedCalls.toString(),
                    accentColor = VerifiedGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Interactive Caller ID & Ringtone Tester
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneInTalk,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Test Caller ID & Ringtone",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Text(
                        text = "Enter any number or tap a sample below to test how SmartCall ID classifies and alerts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = testNumber,
                        onValueChange = { testNumber = it },
                        placeholder = { Text("e.g. 18002029898 or +91 9876543210") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            TextButton(
                                onClick = {
                                    if (testNumber.isNotBlank()) onSimulateNumber(testNumber)
                                }
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = "Identify")
                                Spacer(Modifier.width(4.dp))
                                Text("Check")
                            }
                        }
                    )

                    val samples = listOf(
                        "Amazon" to "180012001571",
                        "Flipkart" to "18002029898",
                        "Zepto Prefix" to "02269500123",
                        "Unknown" to "+919876543210"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(samples) { (label, num) ->
                            FilterChip(
                                selected = testNumber == num,
                                onClick = {
                                    testNumber = num
                                    onSimulateNumber(num)
                                },
                                label = { Text(label) }
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = simulationResult != null,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        simulationResult?.let { res ->
                            SimulationResultBox(
                                result = res,
                                onPreviewRingtone = { onPreviewRingtone(res.ringtoneUri) }
                            )
                        }
                    }
                }
            }
        }

        // Spoofing & Privacy Notice
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = PossibleAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Caller ID Spoofing Notice",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Matching a phone number is not absolute proof of caller identity because numbers can be spoofed. Never share OTPs or PINs on incoming calls.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Recent Activity Preview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Call Activity",
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(onClick = onViewAllActivity) {
                    Text("View All")
                }
            }
        }

        if (recentCalls.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "No calls screened yet. Enable Call Screening above or run a quick test.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(recentCalls.take(3), key = { it.id }) { log ->
                CallLogPreviewRow(log = log)
            }
        }
    }
}

@Composable
private fun HeroProtectionCard(
    isActive: Boolean,
    onActivateClick: () -> Unit,
    onPrivacyClick: () -> Unit
) {
    val gradient = if (isActive) {
        Brush.linearGradient(listOf(Color(0xFF0F766E), Color(0xFF0369A1)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF1E293B), Color(0xFF334155)))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(gradient)
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "100% On-Device • No Login",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                Icon(
                    imageVector = if (isActive) Icons.Rounded.CheckCircle else Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = if (isActive) Color(0xFF6EE7B7) else Color(0xFF94A3B8),
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = if (isActive) "Smart Call ID is Active" else "Call Screening Inactive",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )

            Text(
                text = if (isActive) {
                    "Incoming calls are checked locally against your verified company database with custom ringtone alerts."
                } else {
                    "Grant the Call Screening role so SmartCall ID can identify company calls without changing your Default Dialer."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!isActive) {
                    Button(
                        onClick = onActivateClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF0F172A)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Enable Call Screening", fontWeight = FontWeight.SemiBold)
                    }
                }
                TextButton(
                    onClick = onPrivacyClick,
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                ) {
                    Text("Permissions & Privacy")
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SimulationResultBox(
    result: IdentificationResult,
    onPreviewRingtone: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompanyAvatar(
                        name = result.companyName ?: "?",
                        colorHex = result.companyColorHex ?: 0xFF64748B,
                        size = 40.dp
                    )
                    Column {
                        Text(
                            text = result.companyName ?: "Unknown Caller",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = result.rawNumber,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                VerificationBadge(status = result.status)
            }

            if (!result.matchedSource.isNullOrBlank()) {
                Text(
                    text = "Source: ${result.matchedSource}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (result.status != VerificationStatus.UNKNOWN) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Ringtone: ${result.ringtoneTitle ?: "System Default"}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (!result.ringtoneUri.isNullOrBlank()) {
                        TextButton(onClick = onPreviewRingtone) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Preview")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CallLogPreviewRow(log: CallLogEntity) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                CompanyAvatar(
                    name = log.companyName ?: "?",
                    colorHex = log.companyColorHex ?: 0xFF64748B,
                    size = 42.dp
                )
                Column {
                    Text(
                        text = log.companyName ?: "Unknown Number",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = log.phoneNumber,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            VerificationBadge(status = log.verificationStatus)
        }
    }
}
