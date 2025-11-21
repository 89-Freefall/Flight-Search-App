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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.adam.flightsearchapp.data.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest

@Composable
fun FlightSearchApp(
    repository: AirportRepository,
    preferencesRepo: UserPreferencesRepository
) {
    val scope = rememberCoroutineScope()

    // Search text from DataStore
    val storedSearchText by preferencesRepo.searchTextFlow.collectAsState(initial = "")
    var searchText by remember { mutableStateOf(storedSearchText) }

    // Selected departure airport
    var selectedDeparture by remember { mutableStateOf<Airport?>(null) }

    // Flights from selected departure
    var flightsFromDeparture by remember { mutableStateOf<List<Flight>>(emptyList()) }

    // Favorites
    val favorites by repository.getFavoriteRoutes().collectAsState(initial = emptyList())

    // Collect flights whenever a new departure is selected
    LaunchedEffect(selectedDeparture) {
        selectedDeparture?.let { departure ->
            repository.getFlightsFromAirport(departure.iataCode).collect { flights ->
                flightsFromDeparture = flights
            }
        } ?: run { flightsFromDeparture = emptyList() }
    }

    // Autocomplete suggestions
    val suggestions by repository.searchAirport(searchText).collectAsState(initial = emptyList())

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        // TITLE
        Text(
            text = "Flight Search",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // SEARCH BAR
        AirportSearchBar(
            searchText = searchText,
            onSearchTextChange = { newText: String ->
                searchText = newText
                selectedDeparture = null
                scope.launch { preferencesRepo.saveSearchText(newText) }
            },
            suggestions = suggestions,
            onAirportSelected = { airport: Airport ->
                selectedDeparture = airport
                searchText = airport.iataCode
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Flights list (if airport selected)
        selectedDeparture?.let { departure ->
            Text(
                text = "Flights from ${departure.iataCode}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            FlightList(
                flights = flightsFromDeparture,
                favorites = favorites,
                onFavoriteClick = { flight ->
                    scope.launch {
                        repository.toggleFavoriteRoute(flight.departureCode, flight.arrivalCode)
                    }
                }
            )
        }

        // Show favorites if search is empty
        if (searchText.isEmpty() && flightsFromDeparture.isEmpty()) {
            FavoritesSection(favorites)
        }
    }
}

/* --------------------- SEARCH BAR + AUTOCOMPLETE ---------------------- */
@Composable
fun AirportSearchBar(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    suggestions: List<Airport>,
    onAirportSelected: (Airport) -> Unit
) {
    Column {
        TextField(
            value = searchText,
            onValueChange = onSearchTextChange,
            placeholder = { Text("Enter airport code or name") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            trailingIcon = { Icon(Icons.Default.Mic, contentDescription = "Mic") },
            modifier = Modifier.fillMaxWidth()
        )

        // Autocomplete dropdown
        if (suggestions.isNotEmpty() && searchText.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 250.dp)
            ) {
                items(suggestions) { airport ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAirportSelected(airport) }
                            .padding(12.dp)
                    ) {
                        Text("${airport.iataCode} - ${airport.name}")
                    }
                    Divider()
                }
            }
        }
    }
}

/* --------------------- FLIGHT LIST ---------------------- */
@Composable
fun FlightList(
    flights: List<Flight>,
    favorites: List<Favorite>,
    onFavoriteClick: (Flight) -> Unit
) {
    LazyColumn {
        items(flights) { flight ->
            FlightItem(
                flight = flight,
                favorites = favorites,
                onFavoriteClick = onFavoriteClick
            )
            Divider()
        }
    }
}

@Composable
fun FlightItem(
    flight: Flight,
    favorites: List<Favorite>,
    onFavoriteClick: (Flight) -> Unit
) {
    val isFav = favorites.any { it.departureCode == flight.departureCode && it.destinationCode == flight.arrivalCode }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("Depart", style = MaterialTheme.typography.labelSmall)
            Text("${flight.departureCode} ${flight.departureName}", style = MaterialTheme.typography.bodyLarge)

            Spacer(modifier = Modifier.height(6.dp))

            Text("Arrive", style = MaterialTheme.typography.labelSmall)
            Text("${flight.arrivalCode} ${flight.arrivalName}", style = MaterialTheme.typography.bodyLarge)
        }

        Icon(
            imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
            contentDescription = "Favorite",
            tint = if (isFav) Color.Yellow else Color.Gray,
            modifier = Modifier
                .size(32.dp)
                .clickable { onFavoriteClick(flight) }
        )
    }
}

/* --------------------- FAVORITES SECTION ---------------------- */
@Composable
fun FavoritesSection(favorites: List<Favorite>) {
    Column {
        Text(
            "Favorite Routes",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (favorites.isEmpty()) {
            Text("No favorite routes yet.")
        } else {
            favorites.forEach { fav ->
                Text("${fav.departureCode} → ${fav.destinationCode}")
            }
        }
    }
}