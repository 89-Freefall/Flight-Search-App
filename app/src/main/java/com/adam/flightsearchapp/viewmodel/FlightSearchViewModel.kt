package com.adam.flightsearchapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adam.flightsearchapp.data.AirportRepository
import com.adam.flightsearchapp.data.FlightDisplay
import com.adam.flightsearchapp.data.Favorite
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FlightSearchViewModel(
    private val repository: AirportRepository
) : ViewModel() {

    // --- UI State ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedDepartureCode = MutableStateFlow<String?>(null)
    private val selectedDepartureCode: StateFlow<String?> = _selectedDepartureCode

    private val _favorites = MutableStateFlow<List<Favorite>>(emptyList())
    val favorites: StateFlow<List<Favorite>> = _favorites

    private val _flights = MutableStateFlow<List<FlightDisplay>>(emptyList())
    val flights: StateFlow<List<FlightDisplay>> = _flights

    init {
        // Load favorites on init
        viewModelScope.launch {
            repository.getFavoriteRoutes().collect { favs ->
                _favorites.value = favs
            }
        }
    }

    // --- Search query updated ---
    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    // --- Departure airport selected ---
    fun onDepartureSelected(code: String) {
        _selectedDepartureCode.value = code
        loadFlights(code)
    }

    private fun loadFlights(departureCode: String) {
        viewModelScope.launch {
            repository.getFlightsFromAirport(departureCode).collect { flightsList ->
                // Map to FlightDisplay with favorite info
                val favSet = _favorites.value.map { it.departureCode + it.destinationCode }.toSet()
                val displayList = flightsList.map { flight ->
                    FlightDisplay(
                        departureCode = flight.departureCode,
                        departureName = flight.departureName,
                        destinationCode = flight.arrivalCode,
                        destinationName = flight.arrivalName,
                        isFavorite = favSet.contains(flight.departureCode + flight.arrivalCode)
                    )
                }
                _flights.value = displayList
            }
        }
    }

    // --- Toggle favorite ---
    fun toggleFavorite(flight: FlightDisplay) {
        viewModelScope.launch {
            repository.toggleFavoriteRoute(flight.departureCode, flight.destinationCode)
            // Refresh favorites after toggling
            repository.getFavoriteRoutes().collect { favs ->
                _favorites.value = favs
            }
            // Reload flights to update star status
            _selectedDepartureCode.value?.let { loadFlights(it) }
        }
    }
}