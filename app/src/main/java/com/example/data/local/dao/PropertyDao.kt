package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.PropertyEntity
import com.example.data.local.model.PropertyStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyDao {

  @Query("SELECT * FROM properties ORDER BY updatedAt DESC")
  fun getAllProperties(): Flow<List<PropertyEntity>>

  @Query("SELECT * FROM properties WHERE status = :status ORDER BY updatedAt DESC")
  fun getPropertiesByStatus(status: PropertyStatus): Flow<List<PropertyEntity>>

  @Query(
    """
    SELECT * FROM properties
    WHERE title LIKE '%' || :query || '%'
       OR address LIKE '%' || :query || '%'
       OR city LIKE '%' || :query || '%'
       OR notes LIKE '%' || :query || '%'
    ORDER BY updatedAt DESC
    """
  )
  fun searchProperties(query: String): Flow<List<PropertyEntity>>

  @Query("SELECT * FROM properties WHERE id = :id")
  fun getPropertyById(id: Long): Flow<PropertyEntity?>

  @Query("SELECT COUNT(*) FROM properties")
  fun getPropertyCount(): Flow<Int>

  @Query("SELECT SUM(price) FROM properties WHERE status IN ('AVAILABLE', 'UNDER_OFFER')")
  fun getActiveListingValue(): Flow<Double?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProperty(property: PropertyEntity): Long

  @Update
  suspend fun updateProperty(property: PropertyEntity)

  @Query("UPDATE properties SET status = :status, updatedAt = :updatedAt WHERE id = :id")
  suspend fun updatePropertyStatus(
    id: Long,
    status: PropertyStatus,
    updatedAt: Long = System.currentTimeMillis(),
  )

  @Delete
  suspend fun deleteProperty(property: PropertyEntity)

  @Query("DELETE FROM properties WHERE id = :id")
  suspend fun deletePropertyById(id: Long)
}
