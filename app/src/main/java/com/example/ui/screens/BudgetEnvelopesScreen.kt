package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.BudgetEnvelopeEntity
import com.example.ui.components.AnimatedEnvelopeProgressBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.envelopeIconForKey
import com.example.ui.components.formatCurrency
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.PositiveEmerald
import com.example.ui.viewmodel.MizaniyatiUiState

private val EnvelopeIcons = listOf("groceries", "home", "bolt", "car", "restaurant", "health", "shopping", "education", "savings")
private val EnvelopeColors = listOf(
    0xFF0D6E52L,
    0xFF255B73L,
    0xFFB56D1BL,
    0xFFA44A3FL,
    0xFF4F5D75L,
    0xFF5D7052L,
    0xFF6B4E71L
)

@Composable
fun BudgetEnvelopesScreen(
    uiState: MizaniyatiUiState,
    onSaveEnvelope: (existing: BudgetEnvelopeEntity?, name: String, allocated: Double, iconKey: String, colorHex: Long) -> Unit,
    onDeleteEnvelope: (BudgetEnvelopeEntity) -> Unit,
    onAddExpenseForEnvelope: (Long) -> Unit
) {
    val currency = uiState.preferences.currencyCode
    var editingEnvelope by remember { mutableStateOf<BudgetEnvelopeEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets.statusBars,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingEnvelope = null
                    showEditor = true
                },
                modifier = Modifier.testTag("add_envelope_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Envelope")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Budget Envelopes",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            text = "Assign every dirham or dollar before you spend it.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        shape = MaterialTheme.shapes.extraLarge,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Allocated",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatCurrency(uiState.totalAllocated, currency),
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Spent",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatCurrency(uiState.totalSpent, currency),
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Unallocated",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatCurrency(uiState.unallocatedIncome, currency),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (uiState.unallocatedIncome < 0) DangerCrimson else PositiveEmerald
                                )
                            }
                        }
                    }
                }

                if (uiState.envelopeSummaries.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.AccountBalanceWallet,
                            title = "No envelopes yet",
                            subtitle = "Create categories like Groceries, Housing, Utilities, or Dining Out."
                        )
                    }
                } else {
                    items(uiState.envelopeSummaries, key = { it.envelope.id }) { summary ->
                        val env = summary.envelope
                        val accent = Color(env.colorHex)
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = accent.copy(alpha = 0.16f),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = envelopeIconForKey(env.iconKey),
                                                contentDescription = null,
                                                tint = accent
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 12.dp)
                                    ) {
                                        Text(
                                            text = env.name,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "${summary.transactionCount} transactions • ${formatCurrency(summary.spent, currency)} spent",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = {
                                        editingEnvelope = env
                                        showEditor = true
                                    }) {
                                        Icon(Icons.Outlined.Edit, contentDescription = "Edit envelope")
                                    }
                                    IconButton(onClick = { onDeleteEnvelope(env) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete envelope")
                                    }
                                }

                                AnimatedEnvelopeProgressBar(
                                    spent = summary.spent,
                                    allocated = env.allocatedAmount,
                                    accentColor = accent
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = if (summary.remaining >= 0) {
                                                "${formatCurrency(summary.remaining, currency)} remaining"
                                            } else {
                                                "Over by ${formatCurrency(-summary.remaining, currency)}"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (summary.remaining < 0) DangerCrimson else PositiveEmerald
                                        )
                                        Text(
                                            text = "Budget: ${formatCurrency(env.allocatedAmount, currency)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    FilledTonalButton(
                                        onClick = { onAddExpenseForEnvelope(env.id) }
                                    ) {
                                        Icon(
                                            Icons.Default.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(" Spend", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(76.dp)) }
            }
        }
    }

    if (showEditor) {
        EnvelopeEditorDialog(
            currencyCode = currency,
            existing = editingEnvelope,
            onDismiss = { showEditor = false },
            onSave = { name, amount, iconKey, colorHex ->
                onSaveEnvelope(editingEnvelope, name, amount, iconKey, colorHex)
                showEditor = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EnvelopeEditorDialog(
    currencyCode: String,
    existing: BudgetEnvelopeEntity?,
    onDismiss: () -> Unit,
    onSave: (String, Double, String, Long) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var amountText by remember { mutableStateOf(existing?.allocatedAmount?.toInt()?.toString() ?: "") }
    var selectedIcon by remember { mutableStateOf(existing?.iconKey ?: "groceries") }
    var selectedColor by remember { mutableLongStateOf(existing?.colorHex ?: EnvelopeColors.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "New Budget Envelope" else "Edit Envelope") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Envelope Name") },
                    placeholder = { Text("e.g., Groceries") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("envelope_name_input")
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { s -> if (s.all { it.isDigit() || it == '.' }) amountText = s },
                    label = { Text("Monthly Limit ($currencyCode)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("envelope_amount_input")
                )
                Text("Icon", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EnvelopeIcons.forEach { key ->
                        FilterChip(
                            selected = selectedIcon == key,
                            onClick = { selectedIcon = key },
                            label = {
                                Icon(
                                    imageVector = envelopeIconForKey(key),
                                    contentDescription = key,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                }
                Text("Color", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    EnvelopeColors.forEach { hex ->
                        val active = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (active) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            val amount = amountText.toDoubleOrNull() ?: 0.0
            Button(
                onClick = { onSave(name.ifBlank { "Envelope" }, amount, selectedIcon, selectedColor) },
                enabled = name.isNotBlank() && amount > 0.0,
                modifier = Modifier.testTag("save_envelope_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
