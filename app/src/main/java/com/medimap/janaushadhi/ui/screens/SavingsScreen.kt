package com.medimap.janaushadhi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.medimap.janaushadhi.ui.theme.*
import com.medimap.janaushadhi.viewmodel.PrescriptionItem
import com.medimap.janaushadhi.viewmodel.SearchViewModel

@Composable
fun SavingsScreen(viewModel: SearchViewModel = hiltViewModel()) {
    val prescription by viewModel.prescription.collectAsState()
    val totalBranded by viewModel.totalBrandedCost.collectAsState()
    val totalGeneric by viewModel.totalGenericCost.collectAsState()
    val totalSavings by viewModel.totalSavings.collectAsState()
    val savingsPct by viewModel.savingsPercent.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgGrey)
    ) {
        // Top bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Teal700)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "💊 My Prescription",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color.White, fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        "Savings Calculator",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TealLight)
                    )
                }
                if (prescription.isNotEmpty()) {
                    TextButton(onClick = viewModel::clearPrescription) {
                        Text("Clear All", color = TealLight)
                    }
                }
            }
        }

        if (prescription.isEmpty()) {
            // Empty state
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Filled.LocalPharmacy,
                    contentDescription = null,
                    tint = TealLight,
                    modifier = Modifier.size(80.dp)
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "No medicines added yet",
                    style = MaterialTheme.typography.titleMedium.copy(color = TextGrey)
                )
                Text(
                    "Search for medicines and tap '+' to add them here",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextGrey),
                    modifier = Modifier.padding(top = 4.dp, start = 32.dp, end = 32.dp)
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(prescription, key = { it.medicine.id }) { item ->
                    PrescriptionItemCard(
                        item = item,
                        onRemove = { viewModel.removeFromPrescription(item.medicine.id) }
                    )
                }

                // Summary card
                item {
                    Spacer(Modifier.height(8.dp))
                    SavingsSummaryCard(
                        totalBranded = totalBranded,
                        totalGeneric = totalGeneric,
                        totalSavings = totalSavings,
                        savingsPct = savingsPct
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrescriptionItemCard(item: PrescriptionItem, onRemove: () -> Unit) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { it == SwipeToDismissBoxValue.EndToStart }
    )
    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) onRemove()
    }

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Red600, RoundedCornerShape(12.dp))
                    .padding(end = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color.White)
            }
        }
    ) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        item.medicine.brandName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        item.medicine.genericName,
                        style = MaterialTheme.typography.bodyMedium.copy(color = Teal700)
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Branded: ₹${item.medicine.brandedPrice.toInt()}",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Red600)
                        )
                        Text(
                            "Generic: ₹${item.medicine.genericPrice.toInt()}",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Green600)
                        )
                    }
                }
                // Qty badge
                Surface(
                    color = Teal700.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        "x${item.quantity}",
                        style = MaterialTheme.typography.titleMedium.copy(color = Teal700),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Filled.RemoveCircleOutline,
                        contentDescription = "Remove",
                        tint = Red600
                    )
                }
            }
        }
    }
}

@Composable
fun SavingsSummaryCard(
    totalBranded: Double,
    totalGeneric: Double,
    totalSavings: Double,
    savingsPct: Int
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Teal700),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                "💰 Monthly Savings Summary",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White, fontWeight = FontWeight.Bold
                )
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SummaryCol("Branded Total", "₹${totalBranded.toInt()}", TealLight)
                SummaryCol("Generic Total", "₹${totalGeneric.toInt()}", Color.White)
            }
            Spacer(Modifier.height(14.dp))
            Surface(
                color = Amber700,
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Savings,
                        contentDescription = null,
                        tint = Color.White
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "You save ₹${totalSavings.toInt()} ($savingsPct% less!)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White, fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryCol(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium.copy(color = TealLight)
        )
        Text(
            value,
            style = MaterialTheme.typography.headlineMedium.copy(
                color = color, fontWeight = FontWeight.Bold
            )
        )
    }
}