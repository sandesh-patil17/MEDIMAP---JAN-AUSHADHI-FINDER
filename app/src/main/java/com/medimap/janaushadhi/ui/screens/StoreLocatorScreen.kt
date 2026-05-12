package com.medimap.janaushadhi.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.medimap.janaushadhi.data.local.entities.JanAushadhiStore
import com.medimap.janaushadhi.data.local.entities.StockRequestEntity
import com.medimap.janaushadhi.ui.theme.*
import com.medimap.janaushadhi.viewmodel.StoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreLocatorScreen(viewModel: StoreViewModel = hiltViewModel()) {
    val storesWithDist by viewModel.storesWithDistance.collectAsState()
    val stockRequestSent by viewModel.stockRequestSent.collectAsState()

    var selectedStore by remember { mutableStateOf<JanAushadhiStore?>(null) }
    var showStockDialog by remember { mutableStateOf(false) }
    var showRequestSentDialog by remember { mutableStateOf(false) }

    // Default camera = Bengaluru
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(12.9716, 77.5946), 11f)
    }

    LaunchedEffect(stockRequestSent) {
        if (stockRequestSent) {
            showStockDialog = false
            showRequestSentDialog = true
            viewModel.resetStockRequest()
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(BgGrey)) {
        // Top bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Teal700)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column {
                Text(
                    "📍 Store Locator",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White, fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    "Jan-Aushadhi Kendras near you",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TealLight)
                )
            }
        }

        // Google Map
        GoogleMap(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            cameraPositionState = cameraPositionState,
            uiSettings = MapUiSettings(zoomControlsEnabled = true, myLocationButtonEnabled = false)
        ) {
            storesWithDist.forEach { (store, dist) ->
                val pos = LatLng(store.latitude, store.longitude)
                Marker(
                    state = MarkerState(position = pos),
                    title = store.name,
                    snippet = "${String.format("%.1f", dist)} km · ${if (store.isOpenNow) "Open" else "Closed"}",
                    icon = BitmapDescriptorFactory.defaultMarker(
                        if (store.isOpenNow) BitmapDescriptorFactory.HUE_GREEN
                        else BitmapDescriptorFactory.HUE_RED
                    ),
                    onClick = { selectedStore = store; false }
                )
            }
        }

        // Store list header
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.List, contentDescription = null, tint = Teal700, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                "${storesWithDist.size} Kendras found",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(storesWithDist, key = { it.first.id }) { (store, dist) ->
                StoreCard(
                    store = store,
                    distanceKm = dist,
                    onStockRequest = { selectedStore = store; showStockDialog = true }
                )
            }
        }
    }

    // Stock request dialog
    if (showStockDialog && selectedStore != null) {
        StockRequestDialog(
            store = selectedStore!!,
            onDismiss = { showStockDialog = false },
            onSubmit = { medicine, contact ->
                viewModel.submitStockRequest(selectedStore!!.name, medicine, contact)
            }
        )
    }

    if (showRequestSentDialog) {
        AlertDialog(
            onDismissRequest = { showRequestSentDialog = false },
            icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Green600) },
            title = { Text("Request Sent!") },
            text = { Text("Your stock inquiry has been recorded. The store may contact you within 24 hours.") },
            confirmButton = {
                TextButton(onClick = { showRequestSentDialog = false }) { Text("OK") }
            }
        )
    }
}

@Composable
fun StoreCard(
    store: JanAushadhiStore,
    distanceKm: Double,
    onStockRequest: () -> Unit
) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        store.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        store.address,
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextGrey),
                        maxLines = 2
                    )
                }
                // Open/Closed badge
                Surface(
                    color = if (store.isOpenNow) Green600 else Red600,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        if (store.isOpenNow) "Open" else "Closed",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White, fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.NearMe, contentDescription = null, tint = Teal700, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${String.format("%.1f", distanceKm)} km",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Teal700, fontWeight = FontWeight.SemiBold)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = TextGrey, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        store.openHours,
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextGrey)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val ctx = LocalContext.current
                Button(
                    onClick = {
                        val uri = Uri.parse("geo:${store.latitude},${store.longitude}?q=${Uri.encode(store.name)}")
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        intent.setPackage("com.google.android.apps.maps")
                        ctx.startActivity(intent)
                    },
                    modifier = Modifier.weight(1f).height(38.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal700),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Directions", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(
                    onClick = onStockRequest,
                    modifier = Modifier.weight(1f).height(38.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Teal700),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Filled.Inventory2, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Check Stock", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun StockRequestDialog(
    store: JanAushadhiStore,
    onDismiss: () -> Unit,
    onSubmit: (medicine: String, contact: String) -> Unit
) {
    var medicineName by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Stock Inquiry") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Store: ${store.name}",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Teal700)
                )
                OutlinedTextField(
                    value = medicineName,
                    onValueChange = { medicineName = it },
                    label = { Text("Medicine Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contact,
                    onValueChange = { if (it.length <= 15) contact = it },
                    label = { Text("Your Phone (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error.isNotEmpty()) {
                    Text(error, color = Red600, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (medicineName.isBlank()) { error = "Please enter medicine name"; return@Button }
                    onSubmit(medicineName.trim(), contact.trim())
                },
                colors = ButtonDefaults.buttonColors(containerColor = Teal700)
            ) { Text("Submit") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}


