package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingCart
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.HouseholdItemEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.formatCurrency
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.PositiveEmerald
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.MizaniyatiUiState
import kotlinx.coroutines.launch

private val HouseholdCategories = listOf("All", "Pantry", "Cleaning", "Personal Care", "Utilities", "Home")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HouseholdItemsScreen(
    uiState: MizaniyatiUiState,
    onBack: () -> Unit,
    onOpenShoppingList: () -> Unit,
    onSaveItem: (HouseholdItemEntity?, String, String, String, String, Double, Boolean) -> Unit,
    onCycleStock: (HouseholdItemEntity) -> Unit,
    onSendToShoppingList: (HouseholdItemEntity) -> Unit,
    onDeleteItem: (HouseholdItemEntity) -> Unit
) {
    val currency = uiState.preferences.currencyCode
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var statusFilter by remember { mutableStateOf("ALL") }
    var showAddDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val filtered = remember(uiState.householdItems, query, selectedCategory, statusFilter) {
        uiState.householdItems.filter { item ->
            val matchesQuery = query.isBlank() || item.name.contains(query, ignoreCase = true)
            val matchesCategory = selectedCategory == "All" || item.category == selectedCategory
            val matchesStatus = statusFilter == "ALL" || item.stockStatus == statusFilter
            matchesQuery && matchesCategory && matchesStatus
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Household Items") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("household_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = onOpenShoppingList,
                        modifier = Modifier.testTag("household_open_shopping_button")
                    ) {
                        Icon(Icons.Outlined.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(" List")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("add_household_item_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Household Item")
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
                    val outCount = uiState.householdItems.count { it.stockStatus == "OUT" }
                    val lowCount = uiState.householdItems.count { it.stockStatus == "LOW" }
                    val inCount = uiState.householdItems.count { it.stockStatus == "IN_STOCK" }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StockFilterPill(
                            label = "Out ($outCount)",
                            selected = statusFilter == "OUT",
                            onClick = { statusFilter = if (statusFilter == "OUT") "ALL" else "OUT" },
                            modifier = Modifier.weight(1f)
                        )
                        StockFilterPill(
                            label = "Low ($lowCount)",
                            selected = statusFilter == "LOW",
                            onClick = { statusFilter = if (statusFilter == "LOW") "ALL" else "LOW" },
                            modifier = Modifier.weight(1f)
                        )
                        StockFilterPill(
                            label = "In Stock ($inCount)",
                            selected = statusFilter == "IN_STOCK",
                            onClick = { statusFilter = if (statusFilter == "IN_STOCK") "ALL" else "IN_STOCK" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        placeholder = { Text("Search pantry & home supplies...") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HouseholdCategories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.Inventory2,
                            title = "No matching household items",
                            subtitle = "Track staples like olive oil, detergent, and coffee to spot shortages early."
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { item ->
                        val (statusLabel, statusColor) = when (item.stockStatus) {
                            "OUT" -> "Out of Stock" to DangerCrimson
                            "LOW" -> "Running Low" to WarningAmber
                            else -> "In Stock" to PositiveEmerald
                        }
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(text = item.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${item.category} • ${item.quantityLabel} • Est. ${formatCurrency(item.estimatedPrice, currency)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Surface(
                                        onClick = { onCycleStock(item) },
                                        shape = RoundedCornerShape(50),
                                        color = statusColor.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "$statusLabel (tap to change)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = statusColor,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        onSendToShoppingList(item)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Added ${item.name} to Monthly Shopping List")
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AddShoppingCart,
                                        contentDescription = "Add to Shopping List",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { onDeleteItem(item) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Delete household item"
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }

    if (showAddDialog) {
        AddHouseholdItemDialog(
            currencyCode = currency,
            onDismiss = { showAddDialog = false },
            onSave = { name, cat, qty, status, price ->
                onSaveItem(null, name, cat, qty, status, price, true)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun StockFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddHouseholdItemDialog(
    currencyCode: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Pantry") }
    var quantityLabel by remember { mutableStateOf("1 pack") }
    var stockStatus by remember { mutableStateOf("LOW") }
    var priceText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Household Item") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("household_name_input")
                )
                OutlinedTextField(
                    value = quantityLabel,
                    onValueChange = { quantityLabel = it },
                    label = { Text("Unit / Quantity") },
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
                    HouseholdCategories.drop(1).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("IN_STOCK" to "In Stock", "LOW" to "Low", "OUT" to "Out").forEach { (code, label) ->
                        FilterChip(
                            selected = stockStatus == code,
                            onClick = { stockStatus = code },
                            label = { Text(label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name,
                        category,
                        quantityLabel.ifBlank { "1 unit" },
                        stockStatus,
                        priceText.toDoubleOrNull() ?: 0.0
                    )
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("save_household_item_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
