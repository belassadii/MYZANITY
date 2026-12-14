package com.example.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ExpenseEntity
import com.example.ui.components.CashFlowBarChart
import com.example.ui.components.ChartSlice
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SpendingDonutChart
import com.example.ui.components.envelopeIconForKey
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatShortDate
import com.example.ui.viewmodel.MizaniyatiUiState

@Composable
fun ReportsScreen(
    uiState: MizaniyatiUiState,
    onDeleteExpense: (ExpenseEntity) -> Unit
) {
    val currency = uiState.preferences.currencyCode
    var selectedEnvelopeFilter by remember { mutableLongStateOf(0L) }
    var searchQuery by remember { mutableStateOf("") }

    val envelopeMap = remember(uiState.envelopes) { uiState.envelopes.associateBy { it.id } }

    val chartSlices = remember(uiState.envelopeSummaries) {
        uiState.envelopeSummaries.map {
            ChartSlice(
                label = it.envelope.name,
                value = it.spent,
                color = Color(it.envelope.colorHex)
            )
        }
    }

    val filteredExpenses = remember(uiState.expenses, selectedEnvelopeFilter, searchQuery) {
        uiState.expenses.filter { exp ->
            val envOk = selectedEnvelopeFilter == 0L || exp.envelopeId == selectedEnvelopeFilter
            val queryOk = searchQuery.isBlank() ||
                exp.title.contains(searchQuery, ignoreCase = true) ||
                exp.note.contains(searchQuery, ignoreCase = true)
            envOk && queryOk
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Reports & Insights",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = "Visual breakdown of cash flow, envelope spending, and ledger history.",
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
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Monthly Cash Flow",
                            style = MaterialTheme.typography.titleMedium
                        )
                        CashFlowBarChart(
                            income = uiState.totalIncome,
                            allocated = uiState.totalAllocated,
                            spent = uiState.totalSpent,
                            saved = uiState.totalSaved,
                            currencyCode = currency
                        )
                    }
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
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Spending by Envelope",
                            style = MaterialTheme.typography.titleMedium
                        )
                        SpendingDonutChart(
                            slices = chartSlices,
                            totalLabel = "Total Spent",
                            currencyCode = currency
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Transaction Ledger",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    placeholder = { Text("Search expenses or notes...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedEnvelopeFilter == 0L,
                            onClick = { selectedEnvelopeFilter = 0L },
                            label = { Text("All") }
                        )
                    }
                    items(uiState.envelopes, key = { it.id }) { env ->
                        FilterChip(
                            selected = selectedEnvelopeFilter == env.id,
                            onClick = { selectedEnvelopeFilter = env.id },
                            label = { Text(env.name) }
                        )
                    }
                }
            }

            if (filteredExpenses.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.Analytics,
                        title = "No matching transactions",
                        subtitle = "Log an expense or adjust your filter to see breakdown details."
                    )
                }
            } else {
                items(filteredExpenses, key = { it.id }) { expense ->
                    val env = envelopeMap[expense.envelopeId]
                    val accent = env?.let { Color(it.colorHex) } ?: MaterialTheme.colorScheme.primary
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = accent.copy(alpha = 0.14f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = envelopeIconForKey(env?.iconKey ?: "shopping"),
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = expense.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${env?.name ?: "General"} • ${expense.paymentMethod} • ${formatShortDate(expense.dateMillis)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "-${formatCurrency(expense.amount, currency)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { onDeleteExpense(expense) }) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Delete expense"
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
