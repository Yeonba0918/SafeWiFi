package com.safewifi.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.safewifi.app.data.db.entities.RiskCheckEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RiskCheckDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<RiskCheckEntity>)

    @Query("SELECT * FROM risk_checks WHERE scanSessionId = :sessionId ORDER BY riskScore DESC")
    fun observeBySession(sessionId: Long): Flow<List<RiskCheckEntity>>

    @Query("SELECT * FROM risk_checks WHERE scanSessionId = :sessionId ORDER BY riskScore DESC")
    suspend fun getBySession(sessionId: Long): List<RiskCheckEntity>

    @Query("SELECT * FROM risk_checks ORDER BY checkedAt DESC")
    fun observeAll(): Flow<List<RiskCheckEntity>>

    @Query("DELETE FROM risk_checks WHERE scanSessionId = :scanSessionId")
    suspend fun deleteBySession(scanSessionId: Long)

    @Query("DELETE FROM risk_checks")
    suspend fun deleteAll()
}
