package com.medimap.janaushadhi.data.repository

import com.medimap.janaushadhi.data.local.dao.ReminderDao
import com.medimap.janaushadhi.data.local.entities.ReminderEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderRepository @Inject constructor(
    private val reminderDao: ReminderDao
) {
    fun getAllReminders(): Flow<List<ReminderEntity>> = reminderDao.getAllReminders()

    suspend fun addReminder(reminder: ReminderEntity) = reminderDao.insert(reminder)

    suspend fun deleteReminder(id: Int) = reminderDao.deleteById(id)
}
