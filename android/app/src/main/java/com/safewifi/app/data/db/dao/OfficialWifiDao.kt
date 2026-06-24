package com.safewifi.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.safewifi.app.data.db.entities.OfficialWifiEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OfficialWifiDao {
    @Query("SELECT * FROM official_wifi ORDER BY ssid ASC")
    fun observeAll(): Flow<List<OfficialWifiEntity>>

    @Query("SELECT * FROM official_wifi ORDER BY ssid ASC")
    suspend fun getAll(): List<OfficialWifiEntity>

    @Query("SELECT * FROM official_wifi WHERE ssid LIKE '%' || :query || '%' OR locationName LIKE '%' || :query || '%' ORDER BY ssid ASC")
    fun search(query: String): Flow<List<OfficialWifiEntity>>

    @Query("SELECT COUNT(*) FROM official_wifi")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<OfficialWifiEntity>)
}
