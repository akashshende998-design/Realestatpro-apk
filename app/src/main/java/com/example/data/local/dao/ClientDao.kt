package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.ClientEntity
import com.example.data.local.model.ClientType
import kotlinx.coroutines.flow.Flow

@Dao
interface ClientDao {

  @Query("SELECT * FROM clients ORDER BY updatedAt DESC")
  fun getAllClients(): Flow<List<ClientEntity>>

  @Query("SELECT * FROM clients WHERE clientType = :clientType ORDER BY updatedAt DESC")
  fun getClientsByType(clientType: ClientType): Flow<List<ClientEntity>>

  @Query(
    """
    SELECT * FROM clients
    WHERE fullName LIKE '%' || :query || '%'
       OR phone LIKE '%' || :query || '%'
       OR email LIKE '%' || :query || '%'
       OR preferredLocation LIKE '%' || :query || '%'
       OR notes LIKE '%' || :query || '%'
    ORDER BY updatedAt DESC
    """
  )
  fun searchClients(query: String): Flow<List<ClientEntity>>

  @Query("SELECT * FROM clients WHERE id = :id")
  fun getClientById(id: Long): Flow<ClientEntity?>

  @Query("SELECT COUNT(*) FROM clients")
  fun getClientCount(): Flow<Int>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertClient(client: ClientEntity): Long

  @Update
  suspend fun updateClient(client: ClientEntity)

  @Delete
  suspend fun deleteClient(client: ClientEntity)

  @Query("DELETE FROM clients WHERE id = :id")
  suspend fun deleteClientById(id: Long)
}
