package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.ShoppingListItemEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.formatCurrency
import com.example.ui.theme.PositiveEmerald
import com.example.ui.viewmodel.MizaniyatiUiState

private val ShoppingCategories = listOf("Produce", "Pantry", "Dairy", "Cleaning", "Personal Care", "Other")

@Composable
fun ShoppingListScreen(
    uiState: MizaniyatiUiState,
    onOpenHousehold: () -> Unit,
    onAddShoppingItem: (name: String, category: String, quantity: String, estimatedPrice: Double) -> Unit,
    onToggleChecked: (ShoppingListItemEntity) -> Unit,
    onDeleteItem: (ShoppingListItemEntity) -> Unit,
    onCheckoutChecked: (targetEnvelopeId: Long, paymentMethod: String) -> Unit
) {
    val currency = uiState.preferences.currencyCode
    var filterTab by remember { mutableStateOf("ALL") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showCheckoutDialog by remember { mutableStateOf(false) }

    val groceriesRemaining = remember(uiState.envelopeSummaries) {
        uiState.envelopeSummaries.firstOrNull {
            it.envelope.iconKey == "groceries" || it.envelope.name.contains("Grocer", ignoreCase = true)
        }?.remaining
    }

    val displayedItems = remember(uiState.shoppingItems, filterTab) {
        when (filterTab) {
            "TO_BUY" -> uiState.shoppingItems.filter { !it.isChecked }
            "CHECKED" -> uiState.shoppingItems.filter { it.isChecked }
            else -> uiState.shoppingItems
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.statusBars,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("add_shopping_item_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Shopping Item")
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Monthly Shopping List",
                                style = MaterialTheme.typography.headlineLarge
                            )
                            Text(
                                text = "Check off items as you shop, then log one clean expense.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenHousehold,
                            modifier = Modifier.testTag("shopping_open_household_button")
                        ) {
                            Icon(
                                Icons.Outlined.Inventory2,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(" Pantry")
                        }
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        shape = MaterialTheme.shapes.extraLarge,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Estimated Cart",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = formatCurrency(uiState.shoppingEstimatedTotal, currency),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Checked",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "${uiState.shoppingCheckedCount} / ${uiState.shoppingItems.size}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            if (groceriesRemaining != null) {
                                Text(
                                    text = "Groceries envelope remaining: ${formatCurrency(groceriesRemaining, currency)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                if (uiState.shoppingCheckedCount > 0 && uiState.envelopes.isNotEmpty()) {
                    item {
                        Button(
                            onClick = { showCheckoutDialog = true },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("checkout_shopping_button")
                        ) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null)
                            Text(
                                text = "  Log ${uiState.shoppingCheckedCount} Checked Items as Expense",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = filterTab == "ALL",
                            onClick = { filterTab = "ALL" },
                            label = { Text("All (${uiState.shoppingItems.size})") }
                        )
                        FilterChip(
                            selected = filterTab == "TO_BUY",
                            onClick = { filterTab = "TO_BUY" },
                            label = { Text("To Buy") }
                        )
                        FilterChip(
                            selected = filterTab == "CHECKED",
                            onClick = { filterTab = "CHECKED" },
                            label = { Text("Checked (${uiState.shoppingCheckedCount})") }
                        )
                    }
                }

                if (displayedItems.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.ShoppingCart,
                            title = "Your shopping list is clear",
                            subtitle = "Add groceries here or send low items directly from Household Items."
                        )
                    }
                } else {
                    items(displayedItems, key = { it.id }) { item ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (item.isChecked) {
                                    MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                }
                            ),
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = item.isChecked,
                                    onCheckedChange = { onToggleChecked(item) }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Text(
                                        text = "${item.category} • ${item.quantityLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = formatCurrency(item.actualPrice ?: item.estimatedPrice, currency),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (item.isChecked) PositiveEmerald else MaterialTheme.colorScheme.onSurface
                                )
                                IconButton(onClick = { onDeleteItem(item) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Remove shopping item"
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(76.dp)) }
            }
        }
    }

    if (showAddDialog) {
        AddShoppingItemDialog(
            currencyCode = currency,
            onDismiss = { showAddDialog = false },
            onSave = { name, cat, qty, price ->
                onAddShoppingItem(name, cat, qty, price)
                showAddDialog = false
            }
        )
    }

    if (showCheckoutDialog && uiState.envelopes.isNotEmpty()) {
        val checkedItems = uiState.shoppingItems.filter { it.isChecked }
        val checkedTotal = checkedItems.sumOf { it.actualPrice ?: it.estimatedPrice }
        val defaultEnvId = uiState.envelopes.firstOrNull {
            it.iconKey == "groceries" || it.name.contains("Grocer", ignoreCase = true)
        }?.id ?: uiState.envelopes.first().id

        CheckoutShoppingDialog(
            itemCount = checkedItems.size,
            totalFormatted = formatCurrency(checkedTotal, currency),
            envelopes = uiState.envelopes,
            defaultEnvelopeId = defaultEnvId,
            onDismiss = { showCheckoutDialog = false },
            onConfirm = { envId, method ->
                onCheckoutChecked(envId, method)
                showCheckoutDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddShoppingItemDialog(
    currencyCode: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Pantry") }
    var quantity by remember { mutableStateOf("1 unit") }
    var priceText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to Shopping List") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("shopping_name_input")
                )
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Quantity") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { s -> if (s.all { it.isDigit() || it == '.' }) priceText = s },
                    label = { Text("Estimated Price ($currencyCode)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ShoppingCategories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(name, category, quantity, priceText.toDoubleOrNull() ?: 0.0)
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("save_shopping_item_button")
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CheckoutShoppingDialog(
    itemCount: Int,
    totalFormatted: String,
    envelopes: List<com.example.data.local.BudgetEnvelopeEntity>,
    defaultEnvelopeId: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long, String) -> Unit
) {
    var selectedEnvelopeId by remember { mutableLongStateOf(defaultEnvelopeId) }
    var paymentMethod by remember { mutableStateOf("Card") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Shopping Expense") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Convert $itemCount checked items ($totalFormatted) into an expense and restock linked household items.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text("Deduct from Envelope", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    envelopes.forEach { env ->
                        FilterChip(
                            selected = selectedEnvelopeId == env.id,
                            onClick = { selectedEnvelopeId = env.id },
                            label = { Text(env.name) }
                        )
                    }
                }
                Text("Payment Method", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Cash", "Card", "Bank Transfer").forEach { method ->
                        FilterChip(
                            selected = paymentMethod == method,
                            onClick = { paymentMethod = method },
                            label = { Text(method) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(selectedEnvelopeId, paymentMethod) }) {
                Text("Confirm & Log")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
