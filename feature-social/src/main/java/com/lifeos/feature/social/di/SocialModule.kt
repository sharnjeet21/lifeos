package com.lifeos.feature.social.di

import com.lifeos.data.repository.ContactsRepository
import com.lifeos.feature.social.engine.SocialEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SocialModule {

    @Provides
    @Singleton
    fun provideSocialEngine(
        context: android.content.Context,
        contactDao: com.lifeos.data.dao.ContactDao,
        interactionDao: com.lifeos.data.dao.InteractionDao,
        scoreDao: com.lifeos.data.dao.RelationshipScoreDao,
        specialDateDao: com.lifeos.data.dao.SpecialDateDao,
        insightDao: com.lifeos.data.dao.SocialInsightDao,
        groupDao: com.lifeos.data.dao.ContactGroupDao,
        contactsRepository: ContactsRepository
    ): SocialEngine {
        return SocialEngine(
            context = context,
            contactDao = contactDao,
            interactionDao = interactionDao,
            scoreDao = scoreDao,
            specialDateDao = specialDateDao,
            insightDao = insightDao,
            groupDao = groupDao,
            contactsRepository = contactsRepository
        )
    }
}