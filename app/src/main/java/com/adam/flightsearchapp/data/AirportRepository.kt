package com.adam.flightsearchapp.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Simple Flight data class to represent flights for UI
data class Flight(
    val departureCode: String,
    val departureName: String,
    val arrivalCode: String,
    val arrivalName: String
)

class AirportRepository(
    private val airportDao: AirportDao
) {

    // --- Search airports for autocomplete ---
    fun searchAirport(query: String): Flow<List<Airport>> {
        return airportDao.searchAirports("%$query%")
    }

    // --- Get all favorite routes ---
    fun getFavoriteRoutes(): Flow<List<Favorite>> {
        return airportDao.getFavorites()
    }

    // --- Add a favorite route ---
    suspend fun addFavoriteRoute(departureCode: String, destinationCode: String) {
        val favorite = Favorite(
            departureCode = departureCode,
            destinationCode = destinationCode
        )
        airportDao.insertFavorite(favorite)
    }

    // --- Remove a favorite route ---
    suspend fun removeFavoriteRoute(favorite: Favorite) {
        airportDao.deleteFavorite(favorite)
    }

    // --- Toggle favorite convenience method ---
    suspend fun toggleFavoriteRoute(departureCode: String, destinationCode: String) {
        val currentFavorites = airportDao.getFavoritesOnce()
        val existing = currentFavorites.find { it.departureCode == departureCode && it.destinationCode == destinationCode }
        if (existing != null) {
            airportDao.deleteFavorite(existing)
        } else {
            airportDao.insertFavorite(
                Favorite(
                    departureCode = departureCode,
                    destinationCode = destinationCode
                )
            )
        }
    }

    // --- Get a list of flights from a departure airport ---
    fun getFlightsFromAirport(departureCode: String): Flow<List<Flight>> {
        return airportDao.getAllAirportsFlow().map { airports ->
            airports.filter { it.iataCode != departureCode } // don't create flight to same airport
                .map { airport ->
                    Flight(
                        departureCode = departureCode,
                        departureName = airports.find { it.iataCode == departureCode }?.name.orEmpty(),
                        arrivalCode = airport.iataCode,
                        arrivalName = airport.name
                    )
                }
        }
    }
}