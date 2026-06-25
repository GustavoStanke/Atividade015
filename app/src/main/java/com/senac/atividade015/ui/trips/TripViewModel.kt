package com.senac.atividade015.ui.trips

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.senac.atividade015.data.Trip
import com.senac.atividade015.data.TripDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TripViewModel(private val tripDao: TripDao) : ViewModel() {
    var destination by mutableStateOf("")
    var type by mutableStateOf("Lazer")
    var startDate by mutableStateOf<Long?>(null)
    var endDate by mutableStateOf<Long?>(null)
    var budget by mutableStateOf("")
    
    var errorMessage by mutableStateOf<String?>(null)

    fun onDestinationChange(newValue: String) { destination = newValue }
    fun onTypeChange(newValue: String) { type = newValue }
    fun onStartDateChange(newValue: Long?) { startDate = newValue }
    fun onEndDateChange(newValue: Long?) { endDate = newValue }
    fun onBudgetChange(newValue: String) { budget = newValue }

    fun getTrips(userId: Int): Flow<List<Trip>> {
        return tripDao.getTripsByUser(userId)
    }

    fun getCurrentTrip(userId: Int): Flow<Trip?> {
        return tripDao.getCurrentTrip(userId, System.currentTimeMillis())
    }

    fun saveTrip(userId: Int, tripId: Int? = null, onSuccess: () -> Unit) {
        if (destination.isBlank() || startDate == null || endDate == null || budget.isBlank()) {
            errorMessage = "Todos os campos são obrigatórios"
            return
        }

        val budgetDouble = budget.toDoubleOrNull()
        if (budgetDouble == null) {
            errorMessage = "Orçamento inválido"
            return
        }

        viewModelScope.launch {
            val trip = Trip(
                id = tripId ?: 0,
                destination = destination,
                type = type,
                startDate = startDate!!,
                endDate = endDate!!,
                budget = budgetDouble,
                userId = userId
            )
            if (tripId == null) {
                tripDao.insert(trip)
            } else {
                tripDao.update(trip)
            }
            onSuccess()
        }
    }

    fun deleteTrip(trip: Trip) {
        viewModelScope.launch {
            tripDao.delete(trip)
        }
    }
    
    fun loadTrip(id: Int) {
        viewModelScope.launch {
            val trip = tripDao.getTripById(id)
            trip?.let {
                destination = it.destination
                type = it.type
                startDate = it.startDate
                endDate = it.endDate
                budget = it.budget.toString()
            }
        }
    }
}

class TripViewModelFactory(private val tripDao: TripDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TripViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TripViewModel(tripDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
