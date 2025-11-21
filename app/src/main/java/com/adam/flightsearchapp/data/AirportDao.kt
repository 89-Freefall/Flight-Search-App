package com.adam.flightsearchapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AirportDao {

    // --- Search airports by IATA code or name ---
    @Query(
        """
        SELECT * FROM airport
        WHERE iata_code LIKE '%' || :query || '%'
        OR name LIKE '%' || :query || '%'
        ORDER BY passengers DESC
        """
    )
    fun searchAirports(query: String): Flow<List<Airport>>

    // --- Get all airports ---
    @Query("SELECT * FROM airport ORDER BY passengers DESC")
    fun getAllAirportsFlow(): Flow<List<Airport>>

    // --- Get all airports once (suspend) ---
    @Query("SELECT * FROM airport ORDER BY passengers DESC")
    suspend fun getAllAirportsOnce(): List<Airport>

    // --- Favorites ---
    @Insert
    suspend fun insertFavorite(favorite: Favorite)

    @Delete
    suspend fun deleteFavorite(favorite: Favorite)

    @Query("SELECT * FROM favorite ORDER BY id ASC")
    fun getFavorites(): Flow<List<Favorite>>

    @Query("SELECT * FROM favorite")
    suspend fun getFavoritesOnce(): List<Favorite>

    @Query(
        """
        SELECT * FROM favorite
        WHERE departure_Code = :departure
        AND destination_Code = :destination
        LIMIT 1
        """
    )
    suspend fun getFavorite(departure: String, destination: String): Favorite?
}