package com.medimap.janaushadhi.data.repository

import com.medimap.janaushadhi.data.local.dao.StockRequestDao
import com.medimap.janaushadhi.data.local.entities.JanAushadhiStore
import com.medimap.janaushadhi.data.local.entities.StockRequestEntity
import com.medimap.janaushadhi.data.local.entities.StoreDatabase
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.*

@Singleton
class StoreRepository @Inject constructor(
    private val stockRequestDao: StockRequestDao
) {
    fun getAllStores(): List<JanAushadhiStore> = StoreDatabase.stores

    fun getNearbyStores(
        userLat: Double,
        userLng: Double,
        radiusKm: Double = 10.0
    ): List<JanAushadhiStore> {
        return StoreDatabase.stores
            .map { store ->
                val dist = haversine(userLat, userLng, store.latitude, store.longitude)
                store to dist
            }
            .filter { (_, dist) -> dist <= radiusKm }
            .sortedBy { (_, dist) -> dist }
            .map { (store, _) -> store }
    }

    fun getStoresWithDistance(
        userLat: Double,
        userLng: Double
    ): List<Pair<JanAushadhiStore, Double>> {
        return StoreDatabase.stores
            .map { store ->
                val dist = haversine(userLat, userLng, store.latitude, store.longitude)
                store to dist
            }
            .sortedBy { (_, dist) -> dist }
    }

    suspend fun submitStockRequest(request: StockRequestEntity) =
        stockRequestDao.insert(request)

    fun getAllStockRequests(): Flow<List<StockRequestEntity>> =
        stockRequestDao.getAllRequests()

    private fun haversine(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return R * c
    }
}