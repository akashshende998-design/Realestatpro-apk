package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.DealEntity
import com.example.data.local.entity.DealWithDetails
import com.example.data.local.entity.PropertyEntity
import com.example.data.local.model.ClientType
import com.example.data.local.model.DealStage
import com.example.data.local.model.PropertyStatus
import com.example.data.repository.EstateMetrics
import com.example.data.repository.EstateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EstateViewModel(
  private val repository: EstateRepository,
) : ViewModel() {

  private val _propertySearchQuery = MutableStateFlow("")
  val propertySearchQuery: StateFlow<String> = _propertySearchQuery.asStateFlow()

  private val _selectedPropertyStatus = MutableStateFlow<PropertyStatus?>(null)
  val selectedPropertyStatus: StateFlow<PropertyStatus?> = _selectedPropertyStatus.asStateFlow()

  private val _clientSearchQuery = MutableStateFlow("")
  val clientSearchQuery: StateFlow<String> = _clientSearchQuery.asStateFlow()

  private val _selectedClientType = MutableStateFlow<ClientType?>(null)
  val selectedClientType: StateFlow<ClientType?> = _selectedClientType.asStateFlow()

  private val _dealSearchQuery = MutableStateFlow("")
  val dealSearchQuery: StateFlow<String> = _dealSearchQuery.asStateFlow()

  private val _selectedDealStage = MutableStateFlow<DealStage?>(null)
  val selectedDealStage: StateFlow<DealStage?> = _selectedDealStage.asStateFlow()

  val metrics: StateFlow<EstateMetrics> =
    repository.estateMetrics.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = EstateMetrics(),
    )

  val allProperties: StateFlow<List<PropertyEntity>> =
    repository.allProperties.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val allClients: StateFlow<List<ClientEntity>> =
    repository.allClients.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val filteredProperties: StateFlow<List<PropertyEntity>> =
    combine(
      repository.allProperties,
      _propertySearchQuery,
      _selectedPropertyStatus,
    ) { properties, query, status ->
      val trimmed = query.trim().lowercase()
      properties.filter { item ->
        val matchesStatus = status == null || item.status == status
        val matchesQuery =
          trimmed.isEmpty() ||
            item.title.lowercase().contains(trimmed) ||
            item.address.lowercase().contains(trimmed) ||
            item.city.lowercase().contains(trimmed)
        matchesStatus && matchesQuery
      }
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val filteredClients: StateFlow<List<ClientEntity>> =
    combine(
      repository.allClients,
      _clientSearchQuery,
      _selectedClientType,
    ) { clients, query, clientType ->
      val trimmed = query.trim().lowercase()
      clients.filter { item ->
        val matchesType = clientType == null || item.clientType == clientType
        val matchesQuery =
          trimmed.isEmpty() ||
            item.fullName.lowercase().contains(trimmed) ||
            item.phone.lowercase().contains(trimmed) ||
            item.email.lowercase().contains(trimmed) ||
            item.preferredLocation.lowercase().contains(trimmed)
        matchesType && matchesQuery
      }
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val filteredDeals: StateFlow<List<DealWithDetails>> =
    combine(
      repository.allDealsWithDetails,
      _dealSearchQuery,
      _selectedDealStage,
    ) { deals, query, stage ->
      val trimmed = query.trim().lowercase()
      deals.filter { item ->
        val matchesStage = stage == null || item.deal.stage == stage
        val matchesQuery =
          trimmed.isEmpty() ||
            item.deal.title.lowercase().contains(trimmed) ||
            (item.property?.title?.lowercase()?.contains(trimmed) == true) ||
            (item.client?.fullName?.lowercase()?.contains(trimmed) == true)
        matchesStage && matchesQuery
      }
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  fun setPropertySearchQuery(query: String) {
    _propertySearchQuery.value = query
  }

  fun setSelectedPropertyStatus(status: PropertyStatus?) {
    _selectedPropertyStatus.value = status
  }

  fun setClientSearchQuery(query: String) {
    _clientSearchQuery.value = query
  }

  fun setSelectedClientType(type: ClientType?) {
    _selectedClientType.value = type
  }

  fun setDealSearchQuery(query: String) {
    _dealSearchQuery.value = query
  }

  fun setSelectedDealStage(stage: DealStage?) {
    _selectedDealStage.value = stage
  }

  fun saveProperty(property: PropertyEntity) {
    viewModelScope.launch { repository.saveProperty(property) }
  }

  fun updatePropertyStatus(id: Long, status: PropertyStatus) {
    viewModelScope.launch { repository.updatePropertyStatus(id, status) }
  }

  fun deleteProperty(property: PropertyEntity) {
    viewModelScope.launch { repository.deleteProperty(property) }
  }

  fun saveClient(client: ClientEntity) {
    viewModelScope.launch { repository.saveClient(client) }
  }

  fun deleteClient(client: ClientEntity) {
    viewModelScope.launch { repository.deleteClient(client) }
  }

  fun saveDeal(deal: DealEntity) {
    viewModelScope.launch { repository.saveDeal(deal) }
  }

  fun updateDealStage(id: Long, stage: DealStage) {
    viewModelScope.launch { repository.updateDealStage(id, stage) }
  }

  fun deleteDeal(deal: DealEntity) {
    viewModelScope.launch { repository.deleteDeal(deal) }
  }

  class Factory(private val repository: EstateRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(EstateViewModel::class.java)) {
        return EstateViewModel(repository) as T
      }
      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
