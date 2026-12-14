package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SavingsGoalEntity
import com.example.ui.components.AnimatedEnvelopeProgressBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.envelopeIconForKey
import com.example.ui.components.formatCurrency
import com.example.ui.theme.PositiveEmerald
import com.example.ui.viewmodel.MizaniyatiUiState

private val GoalIcons = listOf("shield", "flight", "home", "education", "savings")

@Composable
fun SavingsGoalsScreen(
    uiState: MizaniyatiUiState,
    onSaveGoal: (existing: SavingsGoalEntity?, title: String, target: Double, saved: Double, iconKey: String, colorHex: Long) -> Unit,
    onContribute: (SavingsGoalEntity, Double) -> Unit,
    onDeleteGoal: (SavingsGoalEntity) -> Unit
) {
    val currency = uiState.preferences.currencyCode
    var showCreateDialog by remember { mutableStateOf(false) }
    var contributeTarget by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets.statusBars,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier.testTag("add_goal_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Savings Goal")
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
                    Text(
                        text = "Savings & Goals",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }

                item {
                    Card(
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Image(
                                painter = painterResource(id = R.drawable.img_savings_banner),
                                contentDescription = "Savings growth illustration",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(145.dp)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Total Saved Offline",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = formatCurrency(uiState.totalSaved, currency),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = PositiveEmerald
                                    )
                                }
                                Text(
                                    text = "${uiState.savingsGoals.size} Active Goals",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                if (uiState.savingsGoals.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.Savings,
                            title = "Start your first savings goal",
                            subtitle = "Build an emergency cushion, travel fund, or appliance reserve."
                        )
                    }
                } else {
                    items(uiState.savingsGoals, key = { it.id }) { goal ->
                        val accent = Color(goal.colorHex)
                        val pct = if (goal.targetAmount > 0) {
                            ((goal.savedAmount / goal.targetAmount) * 100).toInt().coerceAtMost(100)
                        } else 0
                        val remaining = (goal.targetAmount - goal.savedAmount).coerceAtLeast(0.0)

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
                                        color = accent.copy(alpha = 0.15f),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = envelopeIconForKey(goal.iconKey),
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
                                            text = goal.title,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "${formatCurrency(goal.savedAmount, currency)} of ${formatCurrency(goal.targetAmount, currency)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "$pct%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                    IconButton(onClick = { onDeleteGoal(goal) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete goal")
                                    }
                                }

                                AnimatedEnvelopeProgressBar(
                                    spent = goal.savedAmount,
                                    allocated = goal.targetAmount,
                                    accentColor = accent
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (remaining <= 0.0) "Goal reached!" else "${formatCurrency(remaining, currency)} to go",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (remaining <= 0.0) PositiveEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FilledTonalButton(
                                        onClick = { contributeTarget = goal }
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Text(" Add Funds")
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

    if (showCreateDialog) {
        CreateGoalDialog(
            currencyCode = currency,
            onDismiss = { showCreateDialog = false },
            onSave = { title, target, saved, iconKey ->
                onSaveGoal(null, title, target, saved, iconKey, 0xFF0D6E52L)
                showCreateDialog = false
            }
        )
    }

    contributeTarget?.let { goal ->
        ContributeGoalDialog(
            goal = goal,
            currencyCode = currency,
            onDismiss = { contributeTarget = null },
            onConfirm = { amount ->
                onContribute(goal, amount)
                contributeTarget = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateGoalDialog(
    currencyCode: String,
    onDismiss: () -> Unit,
    onSave: (String, Double, Double, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("") }
    var initialText by remember { mutableStateOf("0") }
    var iconKey by remember { mutableStateOf("shield") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Savings Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Goal Name") },
                    placeholder = { Text("e.g., Emergency Cushion") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("goal_title_input")
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { s -> if (s.all { it.isDigit() || it == '.' }) targetText = s },
                    label = { Text("Target Amount ($currencyCode)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("goal_target_input")
                )
                OutlinedTextField(
                    value = initialText,
                    onValueChange = { s -> if (s.all { it.isDigit() || it == '.' }) initialText = s },
                    label = { Text("Initial Saved ($currencyCode)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GoalIcons.forEach { key ->
                        FilterChip(
                            selected = iconKey == key,
                            onClick = { iconKey = key },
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
            }
        },
        confirmButton = {
            val target = targetText.toDoubleOrNull() ?: 0.0
            Button(
                onClick = { onSave(title, target, initialText.toDoubleOrNull() ?: 0.0, iconKey) },
                enabled = title.isNotBlank() && target > 0.0,
                modifier = Modifier.testTag("save_goal_button")
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ContributeGoalDialog(
    goal: SavingsGoalEntity,
    currencyCode: String,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var amountText by remember { mutableStateOf("500") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Funds to ${goal.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { s -> if (s.all { it.isDigit() || it == '.' }) amountText = s },
                    label = { Text("Contribution ($currencyCode)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("100", "250", "500", "1000").forEach { preset ->
                        AssistChip(
                            onClick = { amountText = preset },
                            label = { Text("+$preset") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            val amt = amountText.toDoubleOrNull() ?: 0.0
            Button(onClick = { onConfirm(amt) }, enabled = amt > 0.0) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
