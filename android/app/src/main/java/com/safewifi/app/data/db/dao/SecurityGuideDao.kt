package com.safewifi.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.safewifi.app.data.db.entities.SecurityGuideEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SecurityGuideDao {
    @Query("SELECT * FROM security_guides ORDER BY category ASC, title ASC")
    fun observeAll(): Flow<List<SecurityGuideEntity>>

    @Query("SELECT COUNT(*) FROM security_guides")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SecurityGuideEntity>)
}
