package com.medimap.janaushadhi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medimap.janaushadhi.data.local.entities.JanAushadhiStore
import com.medimap.janaushadhi.data.local.entities.StockRequestEntity
import com.medimap.janaushadhi.data.repository.StoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoreViewModel @Inject constructor(
    private val repository: StoreRepository
) : ViewModel() {

    // Default to Bengaluru centre if location not available
    private val _userLat = MutableStateFlow(12.9716)
    private val _userLng = MutableStateFlow(77.5946)

    val storesWithDistance: StateFlow<List<Pair<JanAushadhiStore, Double>>> =
        combine(_userLat, _userLng) { lat, lng ->
            repository.getStoresWithDistance(lat, lng)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _stockRequestSent = MutableStateFlow(false)
    val stockRequestSent: StateFlow<Boolean> = _stockRequestSent.asStateFlow()

    fun updateUserLocation(lat: Double, lng: Double) {
        _userLat.value = lat
        _userLng.value = lng
    }

    fun submitStockRequest(medicineName: String, storeName: String, contact: String) {
        viewModelScope.launch {
            repository.submitStockRequest(
                StockRequestEntity(
                    medicineName = medicineName,
                    storeName = storeName,
                    userContact = contact
                )
            )
            _stockRequestSent.value = true
        }
    }

    fun resetStockRequest() { _stockRequestSent.value = false }
}
