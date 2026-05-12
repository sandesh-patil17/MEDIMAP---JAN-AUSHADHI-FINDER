package com.medimap.janaushadhi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medimap.janaushadhi.data.local.AppDatabase
import com.medimap.janaushadhi.data.local.entities.MedicineEntity
import com.medimap.janaushadhi.data.repository.MedicineRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PrescriptionItem(
    val medicine: MedicineEntity,
    val quantity: Int = 1
)

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: MedicineRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _allMedicines = MutableStateFlow<List<MedicineEntity>>(emptyList())

    val medicines: StateFlow<List<MedicineEntity>> = combine(
        _searchQuery.debounce(200),
        _selectedCategory,
        _allMedicines
    ) { query, category, all ->
        val fuzzy = if (query.isBlank()) all else repository.fuzzySearch(query, all)
        if (category == null) fuzzy else fuzzy.filter { it.category == category }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<String>> = repository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Prescription / Savings calculator
    private val _prescription = MutableStateFlow<List<PrescriptionItem>>(emptyList())
    val prescription: StateFlow<List<PrescriptionItem>> = _prescription.asStateFlow()

    val totalBrandedCost: StateFlow<Double> = _prescription.map { items ->
        items.sumOf { it.medicine.brandedPrice * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalGenericCost: StateFlow<Double> = _prescription.map { items ->
        items.sumOf { it.medicine.genericPrice * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalSavings: StateFlow<Double> = combine(totalBrandedCost, totalGenericCost) { b, g -> b - g }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val savingsPercent: StateFlow<Int> = combine(totalBrandedCost, totalSavings) { b, s ->
        if (b > 0) ((s / b) * 100).toInt() else 0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        viewModelScope.launch {
            repository.seedIfEmpty(AppDatabase.SEED_MEDICINES)
            repository.getAllMedicines().collect { _allMedicines.value = it }
        }
    }

    fun onSearchQueryChange(query: String) { _searchQuery.value = query }

    fun onCategorySelected(category: String?) { _selectedCategory.value = category }

    fun addToPrescription(medicine: MedicineEntity) {
        val current = _prescription.value.toMutableList()
        val existing = current.indexOfFirst { it.medicine.id == medicine.id }
        if (existing >= 0) {
            current[existing] = current[existing].copy(quantity = current[existing].quantity + 1)
        } else {
            current.add(PrescriptionItem(medicine))
        }
        _prescription.value = current
    }

    fun removeFromPrescription(medicineId: Int) {
        _prescription.value = _prescription.value.filter { it.medicine.id != medicineId }
    }

    fun clearPrescription() { _prescription.value = emptyList() }
}
