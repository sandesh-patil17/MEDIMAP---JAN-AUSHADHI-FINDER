package com.medimap.janaushadhi.data.repository

import com.medimap.janaushadhi.data.local.AppDatabase
import com.medimap.janaushadhi.data.local.dao.MedicineDao
import com.medimap.janaushadhi.data.local.entities.MedicineEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MedicineRepository @Inject constructor(
    private val medicineDao: MedicineDao
) {
    fun getAllMedicines(): Flow<List<MedicineEntity>> = medicineDao.getAllMedicines()

    fun searchMedicines(query: String): Flow<List<MedicineEntity>> =
        if (query.isBlank()) medicineDao.getAllMedicines()
        else medicineDao.searchMedicines(query.trim())

    suspend fun getMedicineById(id: Int): MedicineEntity? = medicineDao.getMedicineById(id)

    fun getAllCategories(): Flow<List<String>> = medicineDao.getAllCategories()

    fun getMedicinesByCategory(category: String): Flow<List<MedicineEntity>> =
        medicineDao.getMedicinesByCategory(category)

    suspend fun getCount(): Int = medicineDao.getCount()

    suspend fun seedIfEmpty(medicines: List<MedicineEntity>) {
        if (medicineDao.getCount() == 0) {
            medicineDao.insertAll(medicines)
        }
    }

    // Fuzzy search using Levenshtein distance for client-side fuzzy matching
    fun fuzzySearch(query: String, medicines: List<MedicineEntity>): List<MedicineEntity> {
        if (query.isBlank()) return medicines
        val q = query.lowercase()
        return medicines.filter { med ->
            val targets = listOf(
                med.brandName.lowercase(),
                med.genericName.lowercase(),
                med.salt.lowercase()
            )
            targets.any { target ->
                target.contains(q) || levenshtein(q, target.take(q.length + 3)) <= 2
            }
        }.sortedBy { med ->
            // Sort exact prefix matches first
            if (med.brandName.lowercase().startsWith(q)) 0
            else if (med.brandName.lowercase().contains(q)) 1
            else 2
        }
    }

    private fun levenshtein(a: String, b: String): Int {
        val m = a.length; val n = b.length
        val dp = Array(m + 1) { IntArray(n + 1) }
        for (i in 0..m) dp[i][0] = i
        for (j in 0..n) dp[0][j] = j
        for (i in 1..m) for (j in 1..n) {
            dp[i][j] = if (a[i-1] == b[j-1]) dp[i-1][j-1]
            else 1 + minOf(dp[i-1][j], dp[i][j-1], dp[i-1][j-1])
        }
        return dp[m][n]
    }
}
