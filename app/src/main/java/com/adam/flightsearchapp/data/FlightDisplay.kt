package com.adam.flightsearchapp.data

data class FlightDisplay(
    val departureCode: String,
    val departureName: String,
    val destinationCode: String,
    val destinationName: String,
    val isFavorite: Boolean
)