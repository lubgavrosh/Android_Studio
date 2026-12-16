package com.example.travelmate.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.travelmate.data.model.Category
import com.example.travelmate.data.model.Destination
import kotlin.math.roundToInt

// ==================================================
// KOLORY APLIKACJI
// ==================================================

private val TravelGreen = Color(0xFF145C46)
private val DarkGreen = Color(0xFF103D30)
private val LightGreen = Color(0xFFDFEDE3)
private val FavoriteColor = Color(0xFFD64C6B)
private val StarColor = Color(0xFFFFB300)

// ==================================================
// 1. NAGŁÓWEK APLIKACJI
// ==================================================

@Composable
fun TravelHeader(
    title: String = "TravelMate Pro",
    subtitle: String = "Twoja kolejna przygoda zaczyna się tutaj."
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(DarkGreen, TravelGreen)
                )
            )
            .statusBarsPadding()
            .padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Explore,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 14.sp
        )
    }
}

// ==================================================
// 2. WYSZUKIWARKA
// ==================================================

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text("Wyszukaj miejsce...") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = TravelGreen
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Wyczyść wyszukiwanie"
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = TravelGreen,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            cursorColor = TravelGreen
        )
    )
}

// ==================================================
// 3. SUWAK BUDŻETU
// ==================================================

@Composable
fun BudgetSlider(
    budget: Int,
    onBudgetChange: (Int) -> Unit,
    maxBudget: Int = 5000
) {
    val upperLimit = maxBudget.coerceAtLeast(1)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = LightGreen)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    tint = TravelGreen
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Maksymalny budżet",
                    color = DarkGreen,
                    fontSize = 16.sp
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "$budget zł",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = TravelGreen
            )

            Slider(
                value = budget.coerceIn(0, upperLimit).toFloat(),
                onValueChange = { value ->
                    onBudgetChange(value.roundToInt())
                },
                valueRange = 0f..upperLimit.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = TravelGreen,
                    activeTrackColor = TravelGreen,
                    inactiveTrackColor = TravelGreen.copy(alpha = 0.2f)
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "0 zł", color = DarkGreen)
                Text(text = "$upperLimit zł", color = DarkGreen)
            }
        }
    }
}

// ==================================================
// 4. FILTROWANIE KATEGORII
// ==================================================

@Composable
fun CategoryFilter(
    categories: List<Category>,
    selectedCategory: Category?,
    onCategorySelected: (Category?) -> Unit,
    categoryLabel: (Category) -> String = { it.toString() }
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onCategorySelected(null) },
                label = { Text("Wszystkie") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = TravelGreen,
                    selectedLabelColor = Color.White
                )
            )
        }

        items(items = categories, key = { it }) { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = {
                    onCategorySelected(
                        if (selectedCategory == category) null
                        else category
                    )
                },
                label = { Text(text = categoryLabel(category)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = TravelGreen,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

// ==================================================
// 5. SORTOWANIE
// ==================================================

@Composable
fun SortSelector(
    selectedOption: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Sort,
                contentDescription = null
            )
            Spacer(Modifier.width(8.dp))
            Text(selectedOption)
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Rozwiń opcje sortowania"
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    },
                    trailingIcon = {
                        if (option == selectedOption) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Wybrana opcja",
                                tint = TravelGreen
                            )
                        }
                    }
                )
            }
        }
    }
}

// ==================================================
// 6. KARTA MIEJSCA TURYSTYCZNEGO
// ==================================================

@Composable
fun DestinationCard(
    destination: Destination,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes imageRes: Int? = null,
    categoryName: String? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                // Zdjęcie miejsca turystycznego
                if (imageRes != null) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = destination.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Grafika zastępcza
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        DarkGreen,
                                        TravelGreen,
                                        Color(0xFF72B69A)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Landscape,
                            contentDescription = null,
                            modifier = Modifier.size(80.dp),
                            tint = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                // Przycisk ulubionych
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    shape = RoundedCornerShape(50),
                    color = Color.White
                ) {
                    IconButton(onClick = onFavoriteClick) {
                        Icon(
                            imageVector =
                                if (isFavorite) Icons.Default.Favorite
                                else Icons.Outlined.FavoriteBorder,
                            contentDescription =
                                if (isFavorite) "Usuń z ulubionych"
                                else "Dodaj do ulubionych",
                            tint =
                                if (isFavorite) FavoriteColor
                                else TravelGreen
                        )
                    }
                }

                // Ocena miejsca
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Ocena",
                            tint = StarColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = destination.rating.toString(),
                            color = DarkGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Informacje o miejscu
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = destination.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        tint = TravelGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = destination.country,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Kategoria miejsca
                if (categoryName != null) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LightGreen
                    ) {
                        Text(
                            text = categoryName,
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            ),
                            color = TravelGreen,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Szacowany koszt podróży",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${destination.price} zł",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = TravelGreen
                )
            }
        }
    }
}

// ==================================================
// 7. POJEDYNCZA KARTA STATYSTYK
// ==================================================

@Composable
fun StatisticsCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    iconColor: Color = TravelGreen
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TravelGreen
            )
            Text(
                text = title,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ==================================================
// 8. ZESTAWIENIE STATYSTYK
// ==================================================

@Composable
fun TravelStatistics(
    destinations: List<Destination>,
    favoriteIds: Set<Int>
) {
    // List -> Set: unikalne kraje
    val countries = destinations
        .map { it.country }
        .toSet()

    // Filtrowanie ulubionych miejsc
    val favorites = destinations.filter { it.id in favoriteIds }

    // Map – zestawienie statystyk
    val statistics: Map<String, Int> = mapOf(
        "Miejsca" to destinations.size,
        "Kraje" to countries.size,
        "Ulubione" to favorites.size
    )

    val icons: Map<String, ImageVector> = mapOf(
        "Miejsca" to Icons.Default.Place,
        "Kraje" to Icons.Default.Public,
        "Ulubione" to Icons.Default.Favorite
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        statistics.forEach { (title, value) ->
            StatisticsCard(
                title = title,
                value = value.toString(),
                icon = icons[title] ?: Icons.Default.Info,
                iconColor =
                    if (title == "Ulubione") FavoriteColor
                    else TravelGreen,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// ==================================================
// 9. STATYSTYKI WEDŁUG KRAJÓW
// ==================================================

@Composable
fun CountryStatistics(statistics: Map<String, Int>) {
    // Sortowanie malejąco według liczby miejsc
    val sortedStatistics = statistics
        .toList()
        .sortedByDescending { it.second }

    val total = statistics.values.sum()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Miejsca według krajów",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            if (sortedStatistics.isEmpty()) {
                Text("Brak danych statystycznych.")
            }

            sortedStatistics.forEach { (country, count) ->
                val progress =
                    if (total > 0) count.toFloat() / total
                    else 0f

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(country)
                        Text(
                            text = count.toString(),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = TravelGreen,
                        trackColor = LightGreen
                    )
                }
            }
        }
    }
}

// ==================================================
// 10. OBSŁUGA PUSTEJ KOLEKCJI
// ==================================================

@Composable
fun EmptyState(
    title: String = "Brak wyników",
    message: String = "Zmień kryteria wyszukiwania lub budżet."
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = TravelGreen.copy(alpha = 0.5f)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = message,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ==================================================
// 11. STAN ŁADOWANIA
// ==================================================

@Composable
fun LoadingState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = TravelGreen)
        Spacer(Modifier.height(16.dp))
        Text("Ładowanie miejsc turystycznych...")
    }
}

// ==================================================
// 12. OBSŁUGA BŁĘDÓW
// ==================================================

@Composable
fun ErrorState(
    message: String,
    onRetry: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Error,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = message,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Center
            )
            if (onRetry != null) {
                Spacer(Modifier.height(12.dp))
                Button(onClick = onRetry) {
                    Text("Spróbuj ponownie")
                }
            }
        }
    }
}
