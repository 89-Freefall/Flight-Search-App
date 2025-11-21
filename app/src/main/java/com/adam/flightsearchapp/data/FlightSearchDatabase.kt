package com.adam.flightsearchapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Airport::class, Favorite::class],
    version = 1,
    exportSchema = false
)
abstract class FlightSearchDatabase : RoomDatabase() {

    abstract fun airportDao(): AirportDao

    companion object {
        @Volatile
        private var Instance: FlightSearchDatabase? = null

        fun getDatabase(context: Context): FlightSearchDatabase {
            // Double-check locking for thread safety
            return Instance ?: synchronized(this) {

                // Build the database from the assets file
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FlightSearchDatabase::class.java,
                    "flights.db" // internal DB name
                )
                    .createFromAsset("flight_search.db")
                    .fallbackToDestructiveMigration()
                    .build()

                Instance = instance
                instance
            }
        }
    }
}