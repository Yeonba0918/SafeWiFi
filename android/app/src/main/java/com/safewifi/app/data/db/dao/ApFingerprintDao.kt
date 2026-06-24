package com.safewifi.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.safewifi.app.data.db.entities.ApFingerprintEntity

@Dao
interface ApFingerprintDao {
    @Query("SELECT * FROM ap_fingerprints ORDER BY createdAt DESC")
    suspend fun getAll(): List<ApFingerprintEntity>

    @Query("SELECT * FROM ap_fingerprints WHERE ssid = :ssid ORDER BY trusted DESC, createdAt DESC")
    suspend fun getBySsid(ssid: String): List<ApFingerprintEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ApFingerprintEntity>)
}
