package com.example.travelmate.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelmate.data.model.Category
import com.example.travelmate.data.model.Destination
import com.example.travelmate.domain.SortOption
import com.example.travelmate.viewmodel.TravelUiState
import com.example.travelmate.viewmodel.TravelViewModel

// =====================================================
// ETYKIETY
// =====================================================

private fun categoryLabel(category: Category): String =
    category.label

private fun sortLabel(option: SortOption): String {
    return when (option) {
        SortOption.RATING -> "Najlepiej oceniane"
        SortOption.PRICE_ASC -> "Cena rosnąco"
        SortOption.PRICE_DESC -> "Cena malejąco"
        SortOption.NAME -> "Nazwa A-Z"
        SortOption.DURATION -> "Czas zwiedzania"
    }
}

// =====================================================
// 1. EKRAN ODKRYWANIA
// =====================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    state: TravelUiState,
    viewModel: TravelViewModel,
    onDetails: (Int) -> Unit
) {
    var filtersExpanded by remember {
        mutableStateOf(false)
    }
    var sortExpanded by remember {
        mutableStateOf(false)
    }
    val destinations = state.filteredDestinations

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        userScrollEnabled = true
    ) {
        item {
            Column {
                Text(
                    text = "Odkrywaj świat",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Znajdź swoje następne miejsce podróży.",
                    fontSize = 14.sp
                )
            }
        }

        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::updateSearch,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                placeholder = {
                    Text("Szukaj miejsca lub kraju")
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Szukaj"
                    )
                },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                viewModel.updateSearch("")
                            }
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Wyczyść"
                            )
                        }
                    }
                }
            )
        }

        item {
            Button(
                onClick = {
                    viewModel.resetFilters()
                    filtersExpanded = false
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Pokaż wszystkie miejsca")
            }
        }

        item {
            Column {
                Text(
                    text = "Wczytane miejsca: ${state.destinations.size}",
                    fontSize = 14.sp
                )
                Text(
                    text = "Dostępne miejsca: ${destinations.size}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Kategorie",
                    fontWeight = FontWeight.Bold
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected =
                                state.selectedCategories.isEmpty(),
                            onClick = {
                                viewModel.clearCategories()
                            },
                            label = {
                                Text("Wszystkie")
                            }
                        )
                    }
                    items(Category.entries.toList()) { category ->
                        FilterChip(
                            selected =
                                category in state.selectedCategories,
                            onClick = {
                                viewModel.toggleCategory(category)
                            },
                            label = {
                                Text(categoryLabel(category))
                            }
                        )
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = {
                    filtersExpanded = !filtersExpanded
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (filtersExpanded)
                        "Ukryj filtry"
                    else
                        "Pokaż filtry"
                )
                Icon(
                    imageVector =
                        if (filtersExpanded)
                            Icons.Default.KeyboardArrowUp
                        else
                            Icons.Default.KeyboardArrowDown,
                    contentDescription = null
                )
            }
        }

        if (filtersExpanded) {
            item {
                val maximum = maxOf(
                    5000,
                    state.destinations.maxOfOrNull {
                        it.price
                    } ?: 0
                )
                ScreenBudgetCard(
                    title = "Maksymalny budżet",
                    value = state.maxPrice,
                    maximum = maximum,
                    onValueChange = viewModel::updateMaxPrice
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Minimalna ocena: ${
                                String.format("%.1f", state.minRating)
                            }",
                            fontWeight = FontWeight.Bold
                        )
                        Slider(
                            value = state.minRating.toFloat(),
                            onValueChange = {
                                viewModel.updateMinRating(
                                    it.toDouble()
                                )
                            },
                            valueRange = 0f..5f,
                            steps = 9
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceBetween
                        ) {
                            Text("0")
                            Text("5")
                        }
                    }
                }
            }

            item {
                Box {
                    OutlinedButton(
                        onClick = {
                            sortExpanded = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(sortLabel(state.sortOption))
                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            contentDescription = null
                        )
                    }
                    DropdownMenu(
                        expanded = sortExpanded,
                        onDismissRequest = {
                            sortExpanded = false
                        }
                    ) {
                        SortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(sortLabel(option))
                                },
                                onClick = {
                                    viewModel.updateSort(option)
                                    sortExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = {
                        viewModel.resetFilters()
                        filtersExpanded = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Resetuj filtry")
                }
            }
        }

        if (destinations.isEmpty()) {
            item {
                ScreenEmptyState(
                    title = "Brak wyników wyszukiwania",
                    description =
                        "Zmień wyszukiwanie lub zresetuj filtry."
                )
            }
            item {
                Button(
                    onClick = {
                        viewModel.reloadDestinations()
                        filtersExpanded = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Wczytaj ponownie miejsca")
                }
            }
        }

        items(
            items = destinations,
            key = { it.id }
        ) { destination ->
            ScreenDestinationCard(
                destination = destination,
                isFavorite =
                    destination.id in state.favoriteIds,
                isInTrip =
                    destination.id in state.tripIds,
                onFavorite = {
                    viewModel.toggleFavorite(destination.id)
                },
                onTrip = {
                    viewModel.toggleTripDestination(
                        destination.id
                    )
                },
                onDetails = {
                    onDetails(destination.id)
                }
            )
        }

        item {
            Spacer(Modifier.height(24.dp))
        }
    }
}

// =====================================================
// 2. EKRAN ULUBIONYCH
// =====================================================

@Composable
fun FavoritesScreen(
    state: TravelUiState,
    viewModel: TravelViewModel,
    onDetails: (Int) -> Unit
) {
    val favorites = state.favoriteDestinations

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        userScrollEnabled = true
    ) {
        item {
            Column {
                Text(
                    text = "Ulubione miejsca",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Liczba ulubionych: ${favorites.size}"
                )
            }
        }

        if (favorites.isEmpty()) {
            item {
                ScreenEmptyState(
                    title = "Brak ulubionych miejsc",
                    description =
                        "Kliknij serce przy wybranym miejscu."
                )
            }
        }

        items(
            items = favorites,
            key = { it.id }
        ) { destination ->
            ScreenDestinationCard(
                destination = destination,
                isFavorite = true,
                isInTrip =
                    destination.id in state.tripIds,
                onFavorite = {
                    viewModel.toggleFavorite(destination.id)
                },
                onTrip = {
                    viewModel.toggleTripDestination(
                        destination.id
                    )
                },
                onDetails = {
                    onDetails(destination.id)
                }
            )
        }

        item {
            Spacer(Modifier.height(24.dp))
        }
    }
}

// =====================================================
// 3. EKRAN PODRÓŻY
// =====================================================

@Composable
fun TripScreen(
    state: TravelUiState,
    viewModel: TravelViewModel,
    onDetails: (Int) -> Unit
) {
    val trip = state.tripDestinations
    var showDialog by remember {
        mutableStateOf(false)
    }
    val budgetProgress =
        if (state.tripBudget > 0) {
            (state.totalTripCost.toFloat() /
                    state.tripBudget.toFloat()).coerceIn(0f, 1f)
        } else {
            if (state.totalTripCost > 0) 1f else 0f
        }
    val recommendations = state.recommendations

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        userScrollEnabled = true
    ) {
        item {
            Text(
                text = "Moja podróż",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            ScreenBudgetCard(
                title = "Budżet podróży",
                value = state.tripBudget,
                maximum = maxOf(20000, state.tripBudget),
                onValueChange = viewModel::updateTripBudget
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        if (state.isBudgetExceeded)
                            MaterialTheme.colorScheme.errorContainer
                        else
                            MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Podsumowanie podróży",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Liczba miejsc: ${trip.size}")
                    Text("Budżet: ${state.tripBudget} zł")
                    Text("Łączny koszt: ${state.totalTripCost} zł")
                    Text(
                        text = "Pozostało: ${state.remainingBudget} zł",
                        fontWeight = FontWeight.Bold
                    )
                    LinearProgressIndicator(
                        progress = { budgetProgress },
                        modifier = Modifier.fillMaxWidth(),
                        color =
                            if (state.isBudgetExceeded)
                                MaterialTheme.colorScheme.error
                            else
                                MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text =
                            if (state.isBudgetExceeded)
                                "Przekroczono budżet podróży!"
                            else
                                "Podróż mieści się w budżecie."
                    )
                }
            }
        }

        if (trip.isEmpty()) {
            item {
                ScreenEmptyState(
                    title = "Nie zaplanowano podróży",
                    description =
                        "Dodaj miejsca na ekranie odkrywania lub szczegółów."
                )
            }
        } else {
            item {
                OutlinedButton(
                    onClick = {
                        showDialog = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Wyczyść podróż")
                }
            }
        }

        items(
            items = trip,
            key = { it.id }
        ) { destination ->
            ScreenDestinationCard(
                destination = destination,
                isFavorite =
                    destination.id in state.favoriteIds,
                isInTrip = true,
                onFavorite = {
                    viewModel.toggleFavorite(destination.id)
                },
                onTrip = {
                    viewModel.toggleTripDestination(
                        destination.id
                    )
                },
                onDetails = {
                    onDetails(destination.id)
                }
            )
        }

        // Rekomendacje mieszczące się w pozostałym budżecie
        if (recommendations.isNotEmpty()) {
            item {
                Column {
                    Text(
                        text = "Rekomendacje w ramach budżetu",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Najlepiej oceniane miejsca, na które " +
                                "wystarczy Ci jeszcze ${state.remainingBudget} zł.",
                        fontSize = 14.sp
                    )
                }
            }
            items(
                items = recommendations,
                key = { "rec_${it.id}" }
            ) { destination ->
                ScreenDestinationCard(
                    destination = destination,
                    isFavorite =
                        destination.id in state.favoriteIds,
                    isInTrip = false,
                    onFavorite = {
                        viewModel.toggleFavorite(destination.id)
                    },
                    onTrip = {
                        viewModel.toggleTripDestination(
                            destination.id
                        )
                    },
                    onDetails = {
                        onDetails(destination.id)
                    }
                )
            }
        }

        item {
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
            },
            title = {
                Text("Wyczyścić podróż?")
            },
            text = {
                Text(
                    "Wszystkie miejsca zostaną usunięte z planu podróży."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearTrip()
                        showDialog = false
                    }
                ) {
                    Text("Usuń")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                    }
                ) {
                    Text("Anuluj")
                }
            }
        )
    }
}

// =====================================================
// 4. EKRAN SZCZEGÓŁÓW
// =====================================================

@Composable
fun DetailsScreen(
    destination: Destination,
    state: TravelUiState,
    viewModel: TravelViewModel,
    onBack: () -> Unit
) {
    val isFavorite =
        destination.id in state.favoriteIds
    val isInTrip =
        destination.id in state.tripIds

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        userScrollEnabled = true
    ) {
        item {
            TextButton(
                onClick = onBack
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Wróć"
                )
                Spacer(Modifier.width(8.dp))
                Text("Powrót")
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                ScreenDestinationImage(
                    destination = destination,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                )
            }
        }

        item {
            Column {
                Text(
                    text = destination.name,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = destination.country,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Informacje o miejscu",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Kategoria: ${categoryLabel(destination.category)}"
                    )
                    Text("Cena: ${destination.price} zł")
                    Text("Ocena: ${destination.rating} / 5")
                    Text(
                        "Czas zwiedzania: ${destination.durationHours} godz."
                    )
                }
            }
        }

        item {
            Column {
                Text(
                    text = "Opis miejsca",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = destination.description,
                    fontSize = 16.sp,
                    lineHeight = 24.sp
                )
            }
        }

        if (destination.tags.isNotEmpty()) {
            item {
                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Tagi",
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        items(destination.tags.toList()) { tag ->
                            AssistChip(
                                onClick = {},
                                label = {
                                    Text(tag)
                                }
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = {
                    viewModel.toggleFavorite(destination.id)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector =
                        if (isFavorite)
                            Icons.Default.Favorite
                        else
                            Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint =
                        if (isFavorite)
                            Color(0xFFE53958)
                        else
                            MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    if (isFavorite)
                        "Usuń z ulubionych"
                    else
                        "Dodaj do ulubionych"
                )
            }
        }

        item {
            Button(
                onClick = {
                    viewModel.toggleTripDestination(
                        destination.id
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector =
                        if (isInTrip)
                            Icons.Default.Check
                        else
                            Icons.Default.Add,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    if (isInTrip)
                        "Usuń z podróży"
                    else
                        "Dodaj do podróży"
                )
            }
        }

        item {
            Spacer(Modifier.height(24.dp))
        }
    }
}

// =====================================================
// 5. EKRAN STATYSTYK
// =====================================================

@Composable
fun StatisticsScreen(
    state: TravelUiState
) {
    val destinations = state.destinations

    // groupingBy + eachCount: grupowanie według kraju i kategorii
    val countries = destinations
        .groupingBy { it.country }
        .eachCount()
        .toList()
        .sortedByDescending { it.second }

    val categories = destinations
        .groupingBy { it.category }
        .eachCount()
        .toList()
        .sortedByDescending { it.second }

    val averageRating =
        if (destinations.isEmpty()) {
            0.0
        } else {
            destinations.map { it.rating }.average()
        }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        userScrollEnabled = true
    ) {
        item {
            Text(
                text = "Statystyki",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                ScreenStatCard(
                    title = "Miejsca",
                    value = destinations.size.toString(),
                    modifier = Modifier.weight(1f)
                )
                ScreenStatCard(
                    title = "Kraje",
                    value = countries.size.toString(),
                    modifier = Modifier.weight(1f)
                )
                ScreenStatCard(
                    title = "Ulubione",
                    value = state.favoriteIds.size.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Miejsca według krajów",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    countries.forEach { (country, count) ->
                        ScreenStatisticsBar(
                            label = country,
                            value = count,
                            total = destinations.size
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Miejsca według kategorii",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    categories.forEach { (category, count) ->
                        ScreenStatisticsBar(
                            label = categoryLabel(category),
                            value = count,
                            total = destinations.size
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Dodatkowe informacje",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Średnia ocena: ${
                            String.format("%.2f", averageRating)
                        } / 5"
                    )
                    Text(
                        "Najtańsze miejsce: ${
                            destinations.minOfOrNull { it.price } ?: 0
                        } zł"
                    )
                    Text(
                        "Najdroższe miejsce: ${
                            destinations.maxOfOrNull { it.price } ?: 0
                        } zł"
                    )
                    Text(
                        "Miejsca w podróży: ${state.tripDestinations.size}"
                    )
                    Text(
                        "Koszt podróży: ${state.totalTripCost} zł"
                    )
                    Text(
                        "Czas zwiedzania: ${
                            state.tripDestinations.sumOf {
                                it.durationHours
                            }
                        } godz."
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(24.dp))
        }
    }
}

// =====================================================
// 6. KARTA MIEJSCA
// =====================================================

@Composable
private fun ScreenDestinationCard(
    destination: Destination,
    isFavorite: Boolean,
    isInTrip: Boolean,
    onFavorite: () -> Unit,
    onTrip: () -> Unit,
    onDetails: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Box {
            ScreenDestinationImage(
                destination = destination,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clickable {
                        onDetails()
                    }
            )
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface
            ) {
                IconButton(
                    onClick = onFavorite
                ) {
                    Icon(
                        imageVector =
                            if (isFavorite)
                                Icons.Default.Favorite
                            else
                                Icons.Default.FavoriteBorder,
                        contentDescription =
                            if (isFavorite)
                                "Usuń z ulubionych"
                            else
                                "Dodaj do ulubionych",
                        tint =
                            if (isFavorite)
                                Color(0xFFE53958)
                            else
                                MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = destination.name,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable {
                    onDetails()
                }
            )
            Text(
                text = destination.country,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${destination.price} zł",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = "Ocena",
                        tint = Color(0xFFFFB300)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("${destination.rating} / 5")
                }
            }
            Text(
                text = categoryLabel(destination.category)
            )
            Text(
                text = "Czas zwiedzania: ${destination.durationHours} godz."
            )
            Button(
                onClick = onDetails,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Zobacz szczegóły")
            }
            OutlinedButton(
                onClick = onTrip,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector =
                        if (isInTrip)
                            Icons.Default.Check
                        else
                            Icons.Default.Add,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    if (isInTrip)
                        "Usuń z podróży"
                    else
                        "Dodaj do podróży"
                )
            }
        }
    }
}

// =====================================================
// 7. ZDJĘCIE MIEJSCA (drawable fotoN lub grafika zastępcza)
// =====================================================

@Composable
private fun ScreenDestinationImage(
    destination: Destination,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val imageId = remember(
        context,
        destination.imageName,
        destination.id
    ) {
        val imageName = destination.imageName
            .substringAfterLast("/")
            .substringBeforeLast(".")

        val resourceId = context.resources.getIdentifier(
            imageName,
            "drawable",
            context.packageName
        )

        if (resourceId != 0) {
            resourceId
        } else {
            context.resources.getIdentifier(
                "foto${destination.id}",
                "drawable",
                context.packageName
            )
        }
    }

    if (imageId != 0) {
        Image(
            painter = painterResource(id = imageId),
            contentDescription = destination.name,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Surface(
            modifier = modifier,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Place,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(destination.name)
                }
            }
        }
    }
}

// =====================================================
// 8. KARTA BUDŻETU
// =====================================================

@Composable
private fun ScreenBudgetCard(
    title: String,
    value: Int,
    maximum: Int,
    onValueChange: (Int) -> Unit
) {
    val safeMaximum = maximum.coerceAtLeast(1)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title)
            Text(
                text = "$value zł",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Slider(
                value = value.toFloat().coerceIn(
                    0f,
                    safeMaximum.toFloat()
                ),
                onValueChange = {
                    onValueChange(it.toInt())
                },
                valueRange = 0f..safeMaximum.toFloat()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {
                Text("0 zł")
                Text("$safeMaximum zł")
            }
        }
    }
}

// =====================================================
// 9. KARTA STATYSTYK
// =====================================================

@Composable
private fun ScreenStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment =
                Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = value,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title,
                fontSize = 12.sp
            )
        }
    }
}

// =====================================================
// 10. PASKI STATYSTYCZNE
// =====================================================

@Composable
private fun ScreenStatisticsBar(
    label: String,
    value: Int,
    total: Int
) {
    val progress =
        if (total > 0) {
            (value.toFloat() / total.toFloat())
                .coerceIn(0f, 1f)
        } else {
            0f
        }

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label)
            Text(
                text = value.toString(),
                fontWeight = FontWeight.Bold
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = MaterialTheme.colorScheme.primary
        )
    }
}

// =====================================================
// 11. PUSTY STAN
// =====================================================

@Composable
private fun ScreenEmptyState(
    title: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            Icons.Default.Search,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary.copy(
                alpha = 0.5f
            )
        )
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = description,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
