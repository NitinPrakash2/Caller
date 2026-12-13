package com.smartcallid.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.unit.dp
import com.smartcallid.app.data.local.entity.CompanyEntity
import com.smartcallid.app.data.local.entity.CompanyNumberEntity
import com.smartcallid.app.data.model.NumberMatchType
import com.smartcallid.app.data.model.VerificationStatus
import com.smartcallid.app.ui.components.CompanyAvatar
import com.smartcallid.app.ui.components.VerificationBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyDetailScreen(
    company: CompanyEntity?,
    numbers: List<CompanyNumberEntity>,
    onBack: () -> Unit,
    onPickRingtone: (CompanyEntity) -> Unit,
    onClearRingtone: (Long) -> Unit,
    onPreviewRingtone: (String?) -> Unit,
    onStopPreview: () -> Unit,
    onToggleAlert: (Long, Boolean) -> Unit,
    onAddNumber: (Long, String, NumberMatchType, VerificationStatus, String) -> Unit,
    onDeleteNumber: (CompanyNumberEntity) -> Unit,
    onDeleteCompany: (CompanyEntity) -> Unit
) {
    var showAddNumberDialog by remember { mutableStateOf(false) }

    if (company == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Company not found")
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(company.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (!company.isBuiltIn) {
                        IconButton(onClick = {
                            onDeleteCompany(company)
                            onBack()
                        }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete Company")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddNumberDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Number")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Banner
            item {
                val baseColor = Color(company.brandColorHex)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(baseColor, baseColor.copy(alpha = 0.72f))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CompanyAvatar(
                            name = company.name,
                            colorHex = company.brandColorHex,
                            size = 60.dp
                        )
                        Column {
                            Text(
                                text = company.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = company.category,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Ringtone Assignment Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(
                                        text = "Custom Company Ringtone",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = company.ringtoneTitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Switch(
                                checked = company.customAlertEnabled,
                                onCheckedChange = { onToggleAlert(company.id, it) }
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onPickRingtone(company) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Choose Ringtone")
                            }

                            if (!company.ringtoneUri.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = { onPreviewRingtone(company.ringtoneUri) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Play")
                                }
                                IconButton(onClick = onStopPreview) {
                                    Icon(Icons.Rounded.Stop, contentDescription = "Stop Preview")
                                }
                            }
                        }

                        if (!company.ringtoneUri.isNullOrBlank()) {
                            TextButton(onClick = { onClearRingtone(company.id) }) {
                                Text("Reset to System Default")
                            }
                        }
                    }
                }
            }

            // Numbers & Prefix Rules Header
            item {
                Text(
                    text = "Associated Numbers & Rules (${numbers.size})",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (numbers.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Text(
                            text = "No numbers added yet. Tap + to add an official or delivery number.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(numbers, key = { it.id }) { num ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = num.phoneNumber,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${num.matchType.name} • ${num.sourceNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                VerificationBadge(status = num.verificationStatus)
                            }
                            IconButton(onClick = { onDeleteNumber(num) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Delete number",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddNumberDialog) {
        AddNumberDialog(
            companyName = company.name,
            onDismiss = { showAddNumberDialog = false },
            onConfirm = { number, matchType, status, note ->
                onAddNumber(company.id, number, matchType, status, note)
                showAddNumberDialog = false
            }
        )
    }
}

@Composable
private fun AddNumberDialog(
    companyName: String,
    onDismiss: () -> Unit,
    onConfirm: (String, NumberMatchType, VerificationStatus, String) -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("User Added") }
    var matchType by remember { mutableStateOf(NumberMatchType.EXACT) }
    var status by remember { mutableStateOf(VerificationStatus.VERIFIED) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Number for $companyName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number or Prefix") },
                    placeholder = { Text("e.g. 1800123456 or 0226950") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Match Rule", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = matchType == NumberMatchType.EXACT,
                        onClick = { matchType = NumberMatchType.EXACT },
                        label = { Text("Exact Number") }
                    )
                    FilterChip(
                        selected = matchType == NumberMatchType.PREFIX,
                        onClick = {
                            matchType = NumberMatchType.PREFIX
                            status = VerificationStatus.POSSIBLE_MATCH
                        },
                        label = { Text("Prefix Pool") }
                    )
                }

                if (matchType == NumberMatchType.EXACT) {
                    Text("Confidence Level", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = status == VerificationStatus.VERIFIED,
                            onClick = { status = VerificationStatus.VERIFIED },
                            label = { Text("Verified") }
                        )
                        FilterChip(
                            selected = status == VerificationStatus.POSSIBLE_MATCH,
                            onClick = { status = VerificationStatus.POSSIBLE_MATCH },
                            label = { Text("Possible Match") }
                        )
                    }
                } else {
                    Text(
                        text = "Prefix rules are always marked POSSIBLE MATCH to avoid false positives.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Source Note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(phone, matchType, status, note) },
                enabled = phone.filter { it.isDigit() }.length >= 4
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
