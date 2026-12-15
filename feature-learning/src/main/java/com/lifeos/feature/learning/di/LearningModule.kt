package com.lifeos.feature.learning.di

import com.lifeos.feature.learning.engine.LearningEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LearningModule {

    @Provides
    @Singleton
    fun provideLearningEngine(
        context: android.content.Context,
        flashcardDao: com.lifeos.data.dao.FlashcardDao,
        deckDao: com.lifeos.data.dao.DeckDao,
        reviewResultDao: com.lifeos.data.dao.ReviewResultDao,
        fsrsStateDao: com.lifeos.data.dao.FSRSStateDao,
        skillNodeDao: com.lifeos.data.dao.SkillNodeDao,
        skillTreeDao: com.lifeos.data.dao.SkillTreeDao,
        skillProgressDao: com.lifeos.data.dao.SkillProgressDao,
        learningSessionDao: com.lifeos.data.dao.LearningSessionDao
    ): LearningEngine {
        return LearningEngine(
            context = context,
            flashcardDao = flashcardDao,
            deckDao = deckDao,
            reviewResultDao = reviewResultDao,
            fsrsStateDao = fsrsStateDao,
            skillNodeDao = skillNodeDao,
            skillTreeDao = skillTreeDao,
            skillProgressDao = skillProgressDao,
            learningSessionDao = learningSessionDao
        )
    }
}