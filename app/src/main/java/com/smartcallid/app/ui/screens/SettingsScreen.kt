package com.smartcallid.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhoneEnabled
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartcallid.app.data.preferences.ThemeMode
import com.smartcallid.app.data.preferences.UserPreferences
import com.smartcallid.app.ui.theme.VerifiedGreen

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    isCallScreeningEnabled: Boolean,
    isPhoneStateGranted: Boolean,
    isNotificationGranted: Boolean,
    onRequestCallScreeningRole: () -> Unit,
    onRequestPhoneStatePermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onToggleCustomRingtone: (Boolean) -> Unit,
    onToggleRespectRingerMode: (Boolean) -> Unit,
    onToggleCustomVibration: (Boolean) -> Unit,
    onToggleCallerNotification: (Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Privacy & Settings",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Full control over permissions, ringtone behavior, and appearance.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Permissions Section
        item {
            Text(
                text = "Permissions (Transparent & Minimal)",
                style = MaterialTheme.typography.titleMedium
            )
        }

        item {
            PermissionRowCard(
                icon = Icons.Rounded.Security,
                title = "Call Screening Role",
                explanation = "Allows identifying incoming company numbers without replacing your Default Dialer.",
                granted = isCallScreeningEnabled,
                onRequest = onRequestCallScreeningRole
            )
        }

        item {
            PermissionRowCard(
                icon = Icons.Rounded.PhoneEnabled,
                title = "Phone State (Ringtone Stop)",
                explanation = "Only used to detect when you answer or end a call so custom ringtone playback stops immediately.",
                granted = isPhoneStateGranted,
                onRequest = onRequestPhoneStatePermission
            )
        }

        item {
            PermissionRowCard(
                icon = Icons.Rounded.NotificationsActive,
                title = "Caller ID Notifications",
                explanation = "Shows a heads-up banner with the company name and VERIFIED / POSSIBLE MATCH badge.",
                granted = isNotificationGranted,
                onRequest = onRequestNotificationPermission
            )
        }

        // Ringtone & Audio Behavior
        item {
            Text(
                text = "Ringtone Engine",
                style = MaterialTheme.typography.titleMedium
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingToggleRow(
                        title = "Enable Company Ringtones",
                        subtitle = "Silences system ringer for matched companies and plays your assigned ringtone.",
                        checked = preferences.customRingtoneEnabled,
                        onCheckedChange = onToggleCustomRingtone
                    )
                    SettingToggleRow(
                        title = "Respect Silent / Vibrate Mode",
                        subtitle = "Never plays audio when your phone is on Silent or Vibrate.",
                        checked = preferences.respectSystemRingerMode,
                        onCheckedChange = onToggleRespectRingerMode
                    )
                    SettingToggleRow(
                        title = "Custom Vibration Pattern",
                        subtitle = "Vibrates during company calls when custom ringtone replaces system ringer.",
                        checked = preferences.customVibrationEnabled,
                        onCheckedChange = onToggleCustomVibration
                    )
                    SettingToggleRow(
                        title = "Heads-up Caller ID Banner",
                        subtitle = "Displays verification badge notification when a call arrives.",
                        checked = preferences.callerNotificationEnabled,
                        onCheckedChange = onToggleCallerNotification
                    )
                }
            }
        }

        // Theme Selector
        item {
            Text(
                text = "Appearance",
                style = MaterialTheme.typography.titleMedium
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val options = listOf(
                        Triple(ThemeMode.SYSTEM, "System", Icons.Rounded.BrightnessAuto),
                        Triple(ThemeMode.LIGHT, "Light", Icons.Rounded.LightMode),
                        Triple(ThemeMode.DARK, "Dark", Icons.Rounded.DarkMode)
                    )
                    options.forEach { (mode, label, icon) ->
                        val selected = preferences.themeMode == mode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onThemeChange(mode) },
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                Color.Transparent
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Privacy Guarantee Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Privacy Guarantee",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "• No account, phone number, email, or OTP required.\n• Zero contact book access and zero cloud uploads.\n• All company rules and call logs stay strictly on your device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionRowCard(
    icon: ImageVector,
    title: String,
    explanation: String,
    granted: Boolean,
    onRequest: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (granted) VerifiedGreen else MaterialTheme.colorScheme.primary
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (granted) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Granted",
                    tint = VerifiedGreen
                )
            } else {
                Button(onClick = onRequest, shape = RoundedCornerShape(12.dp)) {
                    Text("Allow")
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
