package com.workswithoutsignal.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitDao {
    @Query("SELECT * FROM visits WHERE date(createdAt / 1000, 'unixepoch', 'localtime') = date('now','localtime') ORDER BY createdAt DESC")
    fun observeToday(): Flow<List<VisitEntity>>

    @Query("SELECT * FROM visits WHERE synced = 1 ORDER BY createdAt DESC")
    fun observeSynced(): Flow<List<VisitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(visit: VisitEntity)

    @Query("DELETE FROM visits WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM visits WHERE synced = 0 ORDER BY createdAt")
    suspend fun getPending(): List<VisitEntity>

    @Query("UPDATE visits SET synced = 1 WHERE id = :id")
    suspend fun markSynced(id: String)
}
