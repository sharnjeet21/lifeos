package com.lifeos.feature.travel.di

import com.lifeos.feature.travel.engine.TravelEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TravelModule {

    @Provides
    @Singleton
    fun provideTravelEngine(
        context: android.content.Context,
        tripDao: com.lifeos.data.dao.TripDao,
        itineraryDao: com.lifeos.data.dao.ItineraryItemDao,
        packingDao: com.lifeos.data.dao.PackingListDao,
        expenseDao: com.lifeos.data.dao.ExpenseDao,
        documentDao: com.lifeos.data.dao.TravelDocumentDao,
        mapRegionDao: com.lifeos.data.dao.MapRegionDao,
        companionDao: com.lifeos.data.dao.TravelCompanionDao
    ): TravelEngine {
        return TravelEngine(
            context = context,
            tripDao = tripDao,
            itineraryDao = itineraryDao,
            packingDao = packingDao,
            expenseDao = expenseDao,
            documentDao = documentDao,
            mapRegionDao = mapRegionDao,
            companionDao = companionDao
        )
    }
}