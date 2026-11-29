package com.novatech.terratech.monitoring.infrastructure.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.novatech.terratech.monitoring.infrastructure.local.entity.SatelliteImageRow

@Dao
interface SatelliteImageDao {
    @Query("SELECT * FROM satellite_images WHERE fieldId = :fieldId ORDER BY capturedAt DESC LIMIT 1")
    suspend fun findLatestImage(fieldId: Int): SatelliteImageRow?

    @Query("SELECT * FROM satellite_images WHERE fieldId = :fieldId AND capturedAt LIKE :datePrefix || '%' ORDER BY capturedAt DESC LIMIT 1")
    suspend fun findImageByDate(fieldId: Int, datePrefix: String): SatelliteImageRow?

    @Upsert
    suspend fun putImage(row: SatelliteImageRow)

    @Query("DELETE FROM satellite_images")
    suspend fun clearSatelliteImages()
}
