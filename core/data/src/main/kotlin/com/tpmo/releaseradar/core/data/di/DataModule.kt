package com.tpmo.releaseradar.core.data.di

import com.tpmo.releaseradar.core.data.network.RoomETagStore
import com.tpmo.releaseradar.core.data.repository.OfflineFirstReleaseRepository
import com.tpmo.releaseradar.core.domain.parser.ChangelogTagParser
import com.tpmo.releaseradar.core.domain.repository.ReleaseRepository
import com.tpmo.releaseradar.core.network.interceptor.ETagStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataBindingsModule {
    @Binds
    @Singleton
    abstract fun bindETagStore(impl: RoomETagStore): ETagStore

    @Binds
    @Singleton
    abstract fun bindReleaseRepository(impl: OfflineFirstReleaseRepository): ReleaseRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun provideChangelogTagParser(): ChangelogTagParser = ChangelogTagParser()
}
