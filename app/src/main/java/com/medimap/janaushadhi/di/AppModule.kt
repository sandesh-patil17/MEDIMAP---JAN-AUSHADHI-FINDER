package com.medimap.janaushadhi.di

import android.content.Context
import com.medimap.janaushadhi.data.local.AppDatabase
import com.medimap.janaushadhi.data.local.dao.MedicineDao
import com.medimap.janaushadhi.data.local.dao.ReminderDao
import com.medimap.janaushadhi.data.local.dao.StockRequestDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        AppDatabase.getInstance(context)

    @Provides @Singleton
    fun provideMedicineDao(db: AppDatabase): MedicineDao = db.medicineDao()

    @Provides @Singleton
    fun provideReminderDao(db: AppDatabase): ReminderDao = db.reminderDao()

    @Provides @Singleton
    fun provideStockRequestDao(db: AppDatabase): StockRequestDao = db.stockRequestDao()
}
