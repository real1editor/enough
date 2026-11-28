package com.real1editor.enough.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackedAppDao {

    @Query("SELECT * FROM tracked_apps ORDER BY appName ASC")
    fun observeAll(): Flow<List<TrackedAppEntity>>

    @Query("SELECT * FROM tracked_apps WHERE packageName = :packageName")
    suspend fun get(packageName: String): TrackedAppEntity?

    @Upsert
    suspend fun upsert(entity: TrackedAppEntity)

    @Query("DELETE FROM tracked_apps WHERE packageName = :packageName")
    suspend fun delete(packageName: String)

    @Query(
        "UPDATE tracked_apps SET elapsedSecondsToday = elapsedSecondsToday + :seconds " +
            "WHERE packageName = :packageName",
    )
    suspend fun addElapsed(packageName: String, seconds: Long)

    @Query(
        "UPDATE tracked_apps SET elapsedSecondsToday = 0, lastResetDate = :today " +
            "WHERE lastResetDate != :today",
    )
    suspend fun resetIfNeeded(today: String)

    @Query(
        "UPDATE tracked_apps SET cooldownUnlockTimestamp = :unlockAtMillis " +
            "WHERE packageName = :packageName",
    )
    suspend fun setCooldown(packageName: String, unlockAtMillis: Long)
}
