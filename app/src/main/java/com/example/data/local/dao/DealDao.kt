package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.local.entity.DealEntity
import com.example.data.local.entity.DealWithDetails
import com.example.data.local.model.DealStage
import kotlinx.coroutines.flow.Flow

@Dao
interface DealDao {

  @Transaction
  @Query("SELECT * FROM deals ORDER BY updatedAt DESC")
  fun getAllDealsWithDetails(): Flow<List<DealWithDetails>>

  @Transaction
  @Query("SELECT * FROM deals WHERE stage = :stage ORDER BY updatedAt DESC")
  fun getDealsByStageWithDetails(stage: DealStage): Flow<List<DealWithDetails>>

  @Transaction
  @Query("SELECT * FROM deals WHERE propertyId = :propertyId ORDER BY updatedAt DESC")
  fun getDealsForProperty(propertyId: Long): Flow<List<DealWithDetails>>

  @Transaction
  @Query("SELECT * FROM deals WHERE clientId = :clientId ORDER BY updatedAt DESC")
  fun getDealsForClient(clientId: Long): Flow<List<DealWithDetails>>

  @Query("SELECT * FROM deals WHERE id = :id")
  fun getDealById(id: Long): Flow<DealEntity?>

  @Query("SELECT COUNT(*) FROM deals WHERE stage NOT IN ('CLOSED_WON', 'CLOSED_LOST')")
  fun getActiveDealCount(): Flow<Int>

  @Query("SELECT SUM(dealValue) FROM deals WHERE stage NOT IN ('CLOSED_WON', 'CLOSED_LOST')")
  fun getActivePipelineValue(): Flow<Double?>

  @Query("SELECT SUM(dealValue) FROM deals WHERE stage = 'CLOSED_WON'")
  fun getClosedWonValue(): Flow<Double?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertDeal(deal: DealEntity): Long

  @Update
  suspend fun updateDeal(deal: DealEntity)

  @Query("UPDATE deals SET stage = :stage, updatedAt = :updatedAt WHERE id = :id")
  suspend fun updateDealStage(
    id: Long,
    stage: DealStage,
    updatedAt: Long = System.currentTimeMillis(),
  )

  @Delete
  suspend fun deleteDeal(deal: DealEntity)

  @Query("DELETE FROM deals WHERE id = :id")
  suspend fun deleteDealById(id: Long)
}
