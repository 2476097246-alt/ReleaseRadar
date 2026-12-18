package com.tpmo.releaseradar.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.tpmo.releaseradar.core.database.dao.HttpETagDao
import com.tpmo.releaseradar.core.database.dao.ReleaseDao
import com.tpmo.releaseradar.core.database.dao.WatchedRepoDao
import com.tpmo.releaseradar.core.database.entity.HttpETagEntity
import com.tpmo.releaseradar.core.database.entity.ReleaseEntity
import com.tpmo.releaseradar.core.database.entity.WatchedRepoEntity

@Database(
    entities = [
        WatchedRepoEntity::class,
        ReleaseEntity::class,
        HttpETagEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class ReleaseRadarDatabase : RoomDatabase() {
    abstract fun watchedRepoDao(): WatchedRepoDao

    abstract fun releaseDao(): ReleaseDao

    abstract fun httpETagDao(): HttpETagDao
}
