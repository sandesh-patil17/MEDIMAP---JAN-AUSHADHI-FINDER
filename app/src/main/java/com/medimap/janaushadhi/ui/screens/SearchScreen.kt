package com.medimap.janaushadhi.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.medimap.janaushadhi.data.local.entities.MedicineEntity
import com.medimap.janaushadhi.ui.theme.*
import com.medimap.janaushadhi.viewmodel.SearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onMedicineClick: (Int) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val query by viewModel.searchQuery.collectAsState()
    val medicines by viewModel.medicines.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgGrey)
    ) {
        // ── Top Bar ──────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Teal700)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Column {
                Text(
                    "🏥 MediMap",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White, fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    "Jan-Aushadhi Generic Finder",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TealLight)
                )
            }
        }

        // ── Search Bar ───────────────────────────────────────────────────────
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            placeholder = { Text("Search medicine (e.g. Crocin, Paracetamol…)") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Teal700) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Clear")
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Teal700,
                unfocusedBorderColor = TealLight,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        // ── Category Filter Chips ─────────────────────────────────────────────
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { viewModel.onCategorySelected(null) },
                    label = { Text("All") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Teal700,
                        selectedLabelColor = Color.White
                    )
                )
            }
            items(categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { viewModel.onCategorySelected(if (selectedCategory == cat) null else cat) },
                    label = { Text(cat) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Teal700,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        // ── Results count ────────────────────────────────────────────────────
        Text(
            "${medicines.size} medicines found",
            style = MaterialTheme.typography.bodyMedium.copy(color = TextGrey),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
        )

        // ── Medicine List ────────────────────────────────────────────────────
        if (medicines.isEmpty()) {
            EmptyState(query)
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(medicines, key = { it.id }) { medicine ->
                    MedicineCard(
                        medicine = medicine,
                        onClick = { onMedicineClick(medicine.id) },
                        onAddToPrescription = { viewModel.addToPrescription(medicine) }
                    )
                }
            }
        }
    }
}

@Composable
fun MedicineCard(
    medicine: MedicineEntity,
    onClick: () -> Unit,
    onAddToPrescription: () -> Unit
) {
    val savings = medicine.brandedPrice - medicine.genericPrice
    val savingsPct = if (medicine.brandedPrice > 0)
        ((savings / medicine.brandedPrice) * 100).toInt() else 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        medicine.brandName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold, color = TextDark
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        medicine.genericName,
                        style = MaterialTheme.typography.bodyMedium.copy(color = Teal700),
                        maxLines = 1
                    )
                }
                // Savings badge
                if (savingsPct > 0) {
                    Surface(
                        color = Green600,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            "Save $savingsPct%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White, fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Category + dosage
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CategoryChip(medicine.category)
                if (medicine.dosageStrength.isNotEmpty()) {
                    Surface(
                        color = BgGrey, shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            medicine.dosageStrength,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextGrey),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = TealLight.copy(alpha = 0.5f))
            Spacer(Modifier.height(8.dp))

            // Price row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    PriceLabel("Branded", "₹${medicine.brandedPrice.toInt()}", Red600)
                    PriceLabel("Generic", "₹${medicine.genericPrice.toInt()}", Green600)
                    if (savings > 0) PriceLabel("Save", "₹${savings.toInt()}", Amber700)
                }
                IconButton(
                    onClick = onAddToPrescription,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Teal700)
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = "Add to prescription",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PriceLabel(label: String, price: String, color: Color) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = TextGrey))
        Text(price, style = MaterialTheme.typography.titleMedium.copy(
            color = color, fontWeight = FontWeight.Bold
        ))
    }
}

@Composable
fun CategoryChip(category: String) {
    val color = when (category) {
        "Analgesic"        -> Color(0xFF1565C0)
        "Antibiotic"       -> Color(0xFF6A1B9A)
        "Antihypertensive" -> Color(0xFFAD1457)
        "Antidiabetic"     -> Color(0xFF00838F)
        "Antacid"          -> Color(0xFF558B2F)
        "Vitamin"          -> Color(0xFFF57F17)
        "Antiallergic"     -> Color(0xFF4E342E)
        "Cholesterol"      -> Color(0xFF004D40)
        "Thyroid"          -> Color(0xFF37474F)
        "Respiratory"      -> Color(0xFF0277BD)
        "Dermatology"      -> Color(0xFF880E4F)
        else               -> Teal700
    }
    Surface(color = color.copy(alpha = 0.12f), shape = RoundedCornerShape(4.dp)) {
        Text(
            category,
            style = MaterialTheme.typography.labelSmall.copy(
                color = color, fontWeight = FontWeight.SemiBold
            ),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun EmptyState(query: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Filled.SearchOff,
            contentDescription = null,
            tint = TealLight,
            modifier = Modifier.size(72.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            if (query.isBlank()) "Search for any medicine above"
            else "No results for \"$query\"",
            style = MaterialTheme.typography.titleMedium.copy(color = TextGrey)
        )
        if (query.isNotBlank()) {
            Text(
                "Try checking the spelling or use the generic name",
                style = MaterialTheme.typography.bodyMedium.copy(color = TextGrey),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
