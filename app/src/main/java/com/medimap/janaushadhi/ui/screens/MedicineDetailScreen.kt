package com.medimap.janaushadhi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.medimap.janaushadhi.data.local.entities.MedicineEntity
import com.medimap.janaushadhi.ui.theme.*
import com.medimap.janaushadhi.viewmodel.SearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineDetailScreen(
    medicineId: Int,
    onBack: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    var medicine by remember { mutableStateOf<MedicineEntity?>(null) }
    var added by remember { mutableStateOf(false) }

    LaunchedEffect(medicineId) {
        // Find from current list
        viewModel.medicines.collect { list ->
            medicine = list.find { it.id == medicineId }
        }
    }

    val med = medicine ?: run {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Teal700)
        }
        return
    }

    val savings = med.brandedPrice - med.genericPrice
    val savingsPct = if (med.brandedPrice > 0)
        ((savings / med.brandedPrice) * 100).toInt() else 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(med.brandName, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Teal700,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BgGrey)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        med.brandName,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold, color = TextDark
                        )
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        med.genericName,
                        style = MaterialTheme.typography.titleMedium.copy(color = Teal700)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CategoryChip(med.category)
                        if (med.dosageStrength.isNotEmpty()) {
                            Surface(color = BgGrey, shape = RoundedCornerShape(4.dp)) {
                                Text(
                                    med.dosageStrength,
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextGrey),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Price Comparison Card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "💰 Price Comparison",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold, color = TextDark
                        )
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        PriceBox("Branded", "₹${med.brandedPrice.toInt()}", Red600, "MRP")
                        // VS divider
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Spacer(Modifier.height(16.dp))
                            Text("vs", style = MaterialTheme.typography.bodyMedium.copy(color = TextGrey))
                        }
                        PriceBox("Generic", "₹${med.genericPrice.toInt()}", Green600, "Jan-Aushadhi")
                    }

                    if (savings > 0) {
                        Spacer(Modifier.height(14.dp))
                        Surface(
                            color = Amber700.copy(alpha = 0.1f),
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
                                    tint = Amber700,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "You save ₹${savings.toInt()} ($savingsPct% cheaper!)",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = Amber700, fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Medicine Info Card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "ℹ️ Medicine Information",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold, color = TextDark
                        )
                    )
                    Spacer(Modifier.height(12.dp))
                    InfoRow("Active Salt", med.salt)
                    InfoRow("Category", med.category)
                    if (med.dosageStrength.isNotEmpty())
                        InfoRow("Dosage Strength", med.dosageStrength)
                    if (med.manufacturer.isNotEmpty())
                        InfoRow("Manufacturer", med.manufacturer)
                }
            }

            // Quality disclaimer
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Teal700.copy(alpha = 0.08f)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(14.dp)) {
                    Icon(
                        Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = Teal700,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            "Generic ≠ Low Quality",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Teal700, fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            "Jan-Aushadhi medicines contain the same active ingredient (${med.salt}) at the same dosage. They are tested by PMBJP and approved by CDSCO.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Teal900)
                        )
                    }
                }
            }

            // Add to prescription button
            Button(
                onClick = {
                    viewModel.addToPrescription(med)
                    added = true
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (added) Green600 else Teal700)
            ) {
                Icon(
                    if (added) Icons.Filled.CheckCircle else Icons.Filled.AddShoppingCart,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(if (added) "Added to Prescription!" else "Add to My Prescription")
            }
        }
    }
}

@Composable
fun PriceBox(label: String, price: String, color: Color, sublabel: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = TextGrey))
        Text(
            price,
            style = MaterialTheme.typography.headlineMedium.copy(
                color = color, fontWeight = FontWeight.Bold
            )
        )
        Text(sublabel, style = MaterialTheme.typography.labelSmall.copy(color = color))
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = TextGrey))
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = TextDark, fontWeight = FontWeight.SemiBold
            )
        )
    }
}
