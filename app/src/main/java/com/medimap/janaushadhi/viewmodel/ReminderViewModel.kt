package com.medimap.janaushadhi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medimap.janaushadhi.data.local.entities.ReminderEntity
import com.medimap.janaushadhi.data.repository.ReminderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReminderViewModel @Inject constructor(
    private val repository: ReminderRepository
) : ViewModel() {

    val reminders: StateFlow<List<ReminderEntity>> = repository.getAllReminders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addReminder(medicineName: String, refillDate: Long, quantity: Int, note: String) {
        viewModelScope.launch {
            repository.addReminder(
                ReminderEntity(
                    medicineName = medicineName,
                    refillDate = refillDate,
                    quantity = quantity,
                    note = note
                )
            )
        }
    }

    fun deleteReminder(id: Int) {
        viewModelScope.launch { repository.deleteReminder(id) }
    }
}
