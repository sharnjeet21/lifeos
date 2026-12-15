package com.lifeos.feature.voice.di

import android.app.Application
import com.lifeos.feature.voice.engine.VoiceEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object VoiceModule {

    @Provides
    @Singleton
    fun provideVoiceEngine(
        application: Application,
        voiceCommandDao: com.lifeos.data.dao.VoiceCommandDao,
        voiceNoteDao: com.lifeos.data.dao.VoiceNoteDao,
        embeddingGenerator: com.lifeos.ml.embedding.EmbeddingGenerator
    ): VoiceEngine {
        return VoiceEngine(application, voiceCommandDao, voiceNoteDao, embeddingGenerator)
    }
}