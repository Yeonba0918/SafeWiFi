package com.safewifi.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.safewifi.app.data.db.dao.ApFingerprintDao
import com.safewifi.app.data.db.dao.OfficialWifiDao
import com.safewifi.app.data.db.dao.RiskCheckDao
import com.safewifi.app.data.db.dao.SecurityGuideDao
import com.safewifi.app.data.db.dao.WifiScanDao
import com.safewifi.app.data.db.entities.ApFingerprintEntity
import com.safewifi.app.data.db.entities.OfficialWifiEntity
import com.safewifi.app.data.db.entities.RiskCheckEntity
import com.safewifi.app.data.db.entities.SecurityGuideEntity
import com.safewifi.app.data.db.entities.WifiScanResultEntity

@Database(
    entities = [
        OfficialWifiEntity::class,
        WifiScanResultEntity::class,
        ApFingerprintEntity::class,
        RiskCheckEntity::class,
        SecurityGuideEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class SafeWifiDatabase : RoomDatabase() {
    abstract fun officialWifiDao(): OfficialWifiDao
    abstract fun wifiScanDao(): WifiScanDao
    abstract fun apFingerprintDao(): ApFingerprintDao
    abstract fun riskCheckDao(): RiskCheckDao
    abstract fun securityGuideDao(): SecurityGuideDao

    companion object {
        @Volatile private var instance: SafeWifiDatabase? = null

        fun create(context: Context): SafeWifiDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SafeWifiDatabase::class.java,
                    "safe_wifi.db"
                ).build().also { instance = it }
            }
        }
    }
}
