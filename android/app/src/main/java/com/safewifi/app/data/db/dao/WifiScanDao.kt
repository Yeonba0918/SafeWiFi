package com.safewifi.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.safewifi.app.data.db.entities.WifiScanResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WifiScanDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<WifiScanResultEntity>)

    @Query("SELECT * FROM wifi_scan_results WHERE scanSessionId = :sessionId ORDER BY rssi DESC")
    fun observeBySession(sessionId: Long): Flow<List<WifiScanResultEntity>>

    @Query("SELECT * FROM wifi_scan_results WHERE scanSessionId = :sessionId ORDER BY rssi DESC")
    suspend fun getBySession(sessionId: Long): List<WifiScanResultEntity>

    @Query("SELECT DISTINCT scanSessionId FROM wifi_scan_results ORDER BY scanSessionId DESC")
    fun observeSessionIds(): Flow<List<Long>>
}
