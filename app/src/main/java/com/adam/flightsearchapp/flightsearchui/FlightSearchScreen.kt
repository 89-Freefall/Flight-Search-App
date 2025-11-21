package com.adam.flightsearchapp.flightsearchui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.adam.flightsearchapp.data.Airport
import com.adam.flightsearchapp.data.Favorite
import com.adam.flightsearchapp.data.FlightDisplay
import com.adam.flightsearchapp.data.AirportRepository
import com.adam.flightsearchapp.data.UserPreferencesRepository
import com.adam.flightsearchapp.viewmodel.FlightSearchViewModel
import kotlinx.coroutines.launch

@Composable
fun FlightSearchScreen(
    repository: AirportRepository,
    preferencesRepo: UserPreferencesRepository
) {
    val viewModel = remember { FlightSearchViewModel(repository) }
    val scope = rememberCoroutineScope()

    val searchText by viewModel.searchQuery.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val flights by viewModel.flights.collectAsState()

    var airportSuggestions by remember { mutableStateOf(listOf<Airport>()) }

    // Load suggestions as user types
    LaunchedEffect(searchText) {
        airportSuggestions = if (searchText.isNotEmpty()) {
            repository.searchAirport(searchText).collect { list ->
                airportSuggestions = list
            }
            airportSuggestions
        } else emptyList()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // --- TITLE ---
        Text(
            text = "Flight Search",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // --- SEARCH BAR ---
        TextField(
            value = searchText,
            onValueChange = { newText ->
                viewModel.onSearchQueryChanged(newText)
            },
            placeholder = { Text("Enter airport code or name") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            trailingIcon = { Icon(Icons.Default.Mic, contentDescription = "Mic") },
            modifier = Modifier.fillMaxWidth()
        )

        // --- AUTOCOMPLETE ---
        if (searchText.isNotEmpty() && airportSuggestions.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 250.dp)
                    .padding(top = 8.dp)
            ) {
                items(airportSuggestions) { airport ->
                    Text(
                        "${airport.iataCode} - ${airport.name}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.onDepartureSelected(airport.iataCode)
                            }
                            .padding(12.dp)
                    )
                    Divider()
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- FLIGHTS SECTION ---
        if (flights.isNotEmpty()) {
            Text(
                "Flights from ${flights.first().departureCode}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyColumn {
                items(flights) { flight ->
                    FlightItem(flight = flight) { clickedFlight ->
                        scope.launch {
                            viewModel.toggleFavorite(clickedFlight)
                        }
                    }
                    Divider()
                }
            }
        }

        // --- FAVORITES SECTION ---
        else if (searchText.isEmpty()) {
            Text(
                "Favorite Routes",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (favorites.isEmpty()) {
                Text("No favorite routes yet.")
            } else {
                LazyColumn {
                    items(favorites) { fav ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Depart", style = MaterialTheme.typography.labelSmall)
                                Text(fav.departureCode, style = MaterialTheme.typography.bodyLarge)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Arrive", style = MaterialTheme.typography.labelSmall)
                                Text(fav.destinationCode, style = MaterialTheme.typography.bodyLarge)
                            }
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Favorite",
                                tint = Color.Yellow
                            )
                        }
                        Divider()
                    }
                }
            }
        }
    }
}

@Composable
fun FlightItem(
    flight: FlightDisplay,
    onFavoriteClick: (FlightDisplay) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("Depart", style = MaterialTheme.typography.labelSmall)
            Text("${flight.departureCode} - ${flight.departureName}", style = MaterialTheme.typography.bodyLarge)

            Spacer(modifier = Modifier.height(6.dp))

            Text("Arrive", style = MaterialTheme.typography.labelSmall)
            Text("${flight.destinationCode} - ${flight.destinationName}", style = MaterialTheme.typography.bodyLarge)
        }

        // Star icon
        val starIcon = if (flight.isFavorite) Icons.Default.Star else Icons.Default.StarBorder
        val starColor = if (flight.isFavorite) Color.Yellow else Color.Gray
        Icon(
            imageVector = starIcon,
            contentDescription = "Favorite",
            tint = starColor,
            modifier = Modifier.clickable { onFavoriteClick(flight) }
        )
    }
}