package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DeliveryEntity
import com.example.data.DeliveryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DeliveryUiState(
    val deliveries: List<DeliveryEntity> = emptyList(),
    val filteredDeliveries: List<DeliveryEntity> = emptyList(),
    val isLoading: Boolean = false,
    val selectedDelivery: DeliveryEntity? = null,
    val searchQuery: String = "",
    val selectedDateFilter: String = "Todas",
    val availableDates: List<String> = emptyList(),
    val error: String? = null
)

class DeliveryViewModel(private val repository: DeliveryRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(DeliveryUiState(isLoading = true))
    val uiState: StateFlow<DeliveryUiState> = _uiState.asStateFlow()

    init {
        loadDeliveries()
    }

    private fun loadDeliveries() {
        viewModelScope.launch {
            repository.allDeliveries
                .catch { exception ->
                    _uiState.update { it.copy(isLoading = false, error = exception.localizedMessage) }
                }
                .collect { list ->
                    _uiState.update { currentState ->
                        // Define a entrega selecionada: mantém a atual se ainda existir, caso contrário, seleciona a mais recente das filtradas
                        val updatedSelected = currentState.selectedDelivery?.let { selected ->
                            list.find { it.id == selected.id }
                        } ?: list.firstOrNull()

                        // Extrai datas únicas formatadas como "dd/MM/yyyy"
                        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        val dates = list.map { sdf.format(Date(it.timestamp)) }.distinct()

                        val stateWithList = currentState.copy(
                            deliveries = list,
                            isLoading = false,
                            selectedDelivery = updatedSelected,
                            availableDates = dates
                        )
                        stateWithList.applyFilter()
                    }
                }
        }
    }

    /**
     * Cadastra uma nova entrega com um timestamp opcional para separar por dia.
     */
    fun addDelivery(
        clientName: String,
        street: String,
        number: String,
        city: String,
        paymentStatus: String,
        timestamp: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            try {
                repository.insertDelivery(
                    clientName = clientName.trim(),
                    street = street.trim(),
                    number = number.trim(),
                    city = city,
                    paymentStatus = paymentStatus,
                    timestamp = timestamp
                )
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Erro ao salvar entrega: ${e.localizedMessage}") }
            }
        }
    }

    /**
     * Define o texto de busca para busca/filtro por entregas diárias.
     */
    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query).applyFilter() }
    }

    /**
     * Filtra as entregas por uma data específica ("Todas", ou "dd/MM/yyyy").
     */
    fun selectDateFilter(date: String) {
        _uiState.update { it.copy(selectedDateFilter = date).applyFilter() }
    }

    /**
     * Seleciona uma entrega para focar no mapa e destacar na lista.
     */
    fun selectDelivery(delivery: DeliveryEntity?) {
        _uiState.update { it.copy(selectedDelivery = delivery) }
    }

    /**
     * Remove uma entrega cadastrada.
     */
    fun deleteDelivery(delivery: DeliveryEntity) {
        viewModelScope.launch {
            try {
                repository.deleteDelivery(delivery)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Erro ao deletar entrega: ${e.localizedMessage}") }
            }
        }
    }

    /**
     * Alterna o status de conclusão de uma entrega.
     * Se a entrega for concluída e estivesse selecionada, deseleciona para liberar o mapa para o próximo cadastro.
     */
    fun toggleDeliveryCompletion(delivery: DeliveryEntity) {
        viewModelScope.launch {
            try {
                val updated = delivery.copy(isCompleted = !delivery.isCompleted)
                repository.updateDelivery(updated)
                _uiState.update { currentState ->
                    val nextSelected = if (currentState.selectedDelivery?.id == delivery.id) {
                        null
                    } else {
                        currentState.selectedDelivery
                    }
                    currentState.copy(selectedDelivery = nextSelected)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Erro ao atualizar entrega: ${e.localizedMessage}") }
            }
        }
    }

    /**
     * Limpa mensagens de erro.
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    /**
     * Aplica os filtros de busca e data ao estado atual.
     */
    private fun DeliveryUiState.applyFilter(): DeliveryUiState {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val filtered = deliveries.filter { delivery ->
            val dateStr = sdf.format(Date(delivery.timestamp))
            val matchesDate = if (selectedDateFilter == "Todas") {
                true
            } else {
                dateStr == selectedDateFilter
            }

            val matchesQuery = if (searchQuery.isBlank()) {
                true
            } else {
                delivery.clientName.contains(searchQuery, ignoreCase = true) ||
                delivery.street.contains(searchQuery, ignoreCase = true) ||
                delivery.city.contains(searchQuery, ignoreCase = true) ||
                dateStr.contains(searchQuery)
            }

            matchesDate && matchesQuery
        }

        return this.copy(filteredDeliveries = filtered)
    }
}

class DeliveryViewModelFactory(private val repository: DeliveryRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DeliveryViewModel::class.java)) {
            return DeliveryViewModel(repository) as T
        }
        throw IllegalArgumentException("Classe ViewModel desconhecida: ${modelClass.name}")
    }
}
