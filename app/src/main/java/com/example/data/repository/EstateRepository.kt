package com.example.data.repository

import android.content.Context
import com.example.data.local.EstateDatabase
import com.example.data.local.dao.ClientDao
import com.example.data.local.dao.DealDao
import com.example.data.local.dao.PropertyDao
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.DealEntity
import com.example.data.local.entity.DealWithDetails
import com.example.data.local.entity.PropertyEntity
import com.example.data.local.model.ClientType
import com.example.data.local.model.DealStage
import com.example.data.local.model.PropertyStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class EstateMetrics(
  val propertyCount: Int = 0,
  val clientCount: Int = 0,
  val activeDealCount: Int = 0,
  val activeListingValue: Double = 0.0,
  val activePipelineValue: Double = 0.0,
  val closedWonValue: Double = 0.0,
)

class EstateRepository(
  private val propertyDao: PropertyDao,
  private val clientDao: ClientDao,
  private val dealDao: DealDao,
) {

  val allProperties: Flow<List<PropertyEntity>> = propertyDao.getAllProperties()
  val allClients: Flow<List<ClientEntity>> = clientDao.getAllClients()
  val allDealsWithDetails: Flow<List<DealWithDetails>> = dealDao.getAllDealsWithDetails()

  private val entityCounts = combine(
    propertyDao.getPropertyCount(),
    clientDao.getClientCount(),
    dealDao.getActiveDealCount(),
  ) { propertyCount, clientCount, activeDealCount ->
    Triple(propertyCount, clientCount, activeDealCount)
  }

  private val valueTotals = combine(
    propertyDao.getActiveListingValue(),
    dealDao.getActivePipelineValue(),
    dealDao.getClosedWonValue(),
  ) { activeListingValue, activePipelineValue, closedWonValue ->
    Triple(
      activeListingValue ?: 0.0,
      activePipelineValue ?: 0.0,
      closedWonValue ?: 0.0,
    )
  }

  val estateMetrics: Flow<EstateMetrics> = combine(entityCounts, valueTotals) { counts, totals ->
    EstateMetrics(
      propertyCount = counts.first,
      clientCount = counts.second,
      activeDealCount = counts.third,
      activeListingValue = totals.first,
      activePipelineValue = totals.second,
      closedWonValue = totals.third,
    )
  }

  // Properties
  fun searchProperties(query: String): Flow<List<PropertyEntity>> =
    if (query.isBlank()) allProperties else propertyDao.searchProperties(query.trim())

  fun getPropertiesByStatus(status: PropertyStatus): Flow<List<PropertyEntity>> =
    propertyDao.getPropertiesByStatus(status)

  fun getPropertyById(id: Long): Flow<PropertyEntity?> = propertyDao.getPropertyById(id)

  suspend fun saveProperty(property: PropertyEntity): Long {
    val now = System.currentTimeMillis()
    return if (property.id == 0L) {
      propertyDao.insertProperty(property.copy(createdAt = now, updatedAt = now))
    } else {
      propertyDao.updateProperty(property.copy(updatedAt = now))
      property.id
    }
  }

  suspend fun updatePropertyStatus(id: Long, status: PropertyStatus) {
    propertyDao.updatePropertyStatus(id, status, System.currentTimeMillis())
  }

  suspend fun deleteProperty(property: PropertyEntity) {
    propertyDao.deleteProperty(property)
  }

  suspend fun deletePropertyById(id: Long) {
    propertyDao.deletePropertyById(id)
  }

  // Clients
  fun searchClients(query: String): Flow<List<ClientEntity>> =
    if (query.isBlank()) allClients else clientDao.searchClients(query.trim())

  fun getClientsByType(clientType: ClientType): Flow<List<ClientEntity>> =
    clientDao.getClientsByType(clientType)

  fun getClientById(id: Long): Flow<ClientEntity?> = clientDao.getClientById(id)

  suspend fun saveClient(client: ClientEntity): Long {
    val now = System.currentTimeMillis()
    return if (client.id == 0L) {
      clientDao.insertClient(client.copy(createdAt = now, updatedAt = now))
    } else {
      clientDao.updateClient(client.copy(updatedAt = now))
      client.id
    }
  }

  suspend fun deleteClient(client: ClientEntity) {
    clientDao.deleteClient(client)
  }

  suspend fun deleteClientById(id: Long) {
    clientDao.deleteClientById(id)
  }

  // Deals
  fun getDealsByStageWithDetails(stage: DealStage): Flow<List<DealWithDetails>> =
    dealDao.getDealsByStageWithDetails(stage)

  fun getDealsForProperty(propertyId: Long): Flow<List<DealWithDetails>> =
    dealDao.getDealsForProperty(propertyId)

  fun getDealsForClient(clientId: Long): Flow<List<DealWithDetails>> =
    dealDao.getDealsForClient(clientId)

  fun getDealById(id: Long): Flow<DealEntity?> = dealDao.getDealById(id)

  suspend fun saveDeal(deal: DealEntity): Long {
    val now = System.currentTimeMillis()
    return if (deal.id == 0L) {
      dealDao.insertDeal(deal.copy(createdAt = now, updatedAt = now))
    } else {
      dealDao.updateDeal(deal.copy(updatedAt = now))
      deal.id
    }
  }

  suspend fun updateDealStage(id: Long, stage: DealStage) {
    dealDao.updateDealStage(id, stage, System.currentTimeMillis())
  }

  suspend fun deleteDeal(deal: DealEntity) {
    dealDao.deleteDeal(deal)
  }

  suspend fun deleteDealById(id: Long) {
    dealDao.deleteDealById(id)
  }

  companion object {
    fun create(context: Context): EstateRepository {
      val db = EstateDatabase.getInstance(context)
      return EstateRepository(
        propertyDao = db.propertyDao(),
        clientDao = db.clientDao(),
        dealDao = db.dealDao(),
      )
    }
  }
}
