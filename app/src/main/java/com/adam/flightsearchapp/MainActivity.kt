package com.adam.flightsearchapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.adam.flightsearchapp.data.AirportRepository
import com.adam.flightsearchapp.data.FlightSearchDatabase
import com.adam.flightsearchapp.data.UserPreferencesRepository
import com.adam.flightsearchapp.flightsearchui.FlightSearchScreen

class MainActivity : ComponentActivity() {

    private lateinit var airportRepository: AirportRepository
    private lateinit var preferencesRepository: UserPreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- Setup Repositories ---
        val db = FlightSearchDatabase.getDatabase(this)
        airportRepository = AirportRepository(db.airportDao())
        preferencesRepository = UserPreferencesRepository(this)

        setContent {
            MaterialTheme {
                Surface {
                    FlightSearchScreen(
                        repository = airportRepository,
                        preferencesRepo = preferencesRepository
                    )
                }
            }
        }
    }
}