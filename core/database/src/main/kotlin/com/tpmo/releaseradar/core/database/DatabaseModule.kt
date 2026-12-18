package com.tpmo.releaseradar.core.database.di

import android.content.Context
import androidx.room.Room
import com.tpmo.releaseradar.core.database.ReleaseRadarDatabase
import com.tpmo.releaseradar.core.database.dao.HttpETagDao
import com.tpmo.releaseradar.core.database.dao.ReleaseDao
import com.tpmo.releaseradar.core.database.dao.WatchedRepoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    private const val DATABASE_NAME = "release_radar.db"

    @Provides
    @Singleton
    fun provideReleaseRadarDatabase(
        @ApplicationContext context: Context,
    ): ReleaseRadarDatabase =
        Room.databaseBuilder(
            context,
            ReleaseRadarDatabase::class.java,
            DATABASE_NAME,
        ).build()

    @Provides
    fun provideWatchedRepoDao(database: ReleaseRadarDatabase): WatchedRepoDao = database.watchedRepoDao()

    @Provides
    fun provideReleaseDao(database: ReleaseRadarDatabase): ReleaseDao = database.releaseDao()

    @Provides
    fun provideHttpETagDao(database: ReleaseRadarDatabase): HttpETagDao = database.httpETagDao()
}
