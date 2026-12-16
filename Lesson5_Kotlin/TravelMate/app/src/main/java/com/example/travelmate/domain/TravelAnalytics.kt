package com.example.travelmate.domain

import com.example.travelmate.data.model.Category
import com.example.travelmate.data.model.Destination

enum class SortOption {
    RATING,
    PRICE_ASC,
    PRICE_DESC,
    NAME,
    DURATION
}

data class TravelStatistics(
    val totalPlaces: Int,
    val totalCountries: Int,
    val totalCost: Int,
    val averageRating: Double,
    val totalDuration: Int,
    val countries: Map<String, Int>,
    val categories: Map<Category, Int>
)

object TravelAnalytics {

    fun filterDestinations(
        destinations: List<Destination>,
        query: String,
        categories: Set<Category>,
        maxBudget: Int,
        minRating: Double,
        sortOption: SortOption
    ): List<Destination> {

        val search = query.trim()

        val result = destinations.filter { destination ->

            val matchesSearch =
                search.isEmpty() ||
                        destination.name.contains(search, ignoreCase = true) ||
                        destination.country.contains(search, ignoreCase = true) ||
                        destination.description.contains(search, ignoreCase = true) ||
                        destination.tags.any {
                            it.contains(search, ignoreCase = true)
                        }

            val matchesCategory =
                categories.isEmpty() ||
                        destination.category in categories

            val matchesPrice =
                destination.price <= maxBudget

            val matchesRating =
                destination.rating >= minRating

            matchesSearch &&
                    matchesCategory &&
                    matchesPrice &&
                    matchesRating
        }

        return when (sortOption) {
            SortOption.RATING ->
                result.sortedByDescending { it.rating }
            SortOption.PRICE_ASC ->
                result.sortedBy { it.price }
            SortOption.PRICE_DESC ->
                result.sortedByDescending { it.price }
            SortOption.NAME ->
                result.sortedBy { it.name }
            SortOption.DURATION ->
                result.sortedBy { it.durationHours }
        }
    }

    fun calculateTotalCost(
        destinations: List<Destination>
    ): Int = destinations.sumOf { it.price }

    fun calculateStatistics(
        destinations: List<Destination>
    ): TravelStatistics {
        return TravelStatistics(
            totalPlaces = destinations.size,
            totalCountries = destinations
                .map { it.country }
                .distinct()
                .size,
            totalCost = destinations.sumOf { it.price },
            averageRating =
                if (destinations.isEmpty()) 0.0
                else destinations.map { it.rating }.average(),
            totalDuration =
                destinations.sumOf { it.durationHours },
            countries = destinations
                .groupingBy { it.country }
                .eachCount(),
            categories = destinations
                .groupingBy { it.category }
                .eachCount()
        )
    }

    /**
     * Rekomendacje mieszczące się w pozostałym budżecie:
     * miejsca spoza planu, najwyżej oceniane, a przy równej
     * ocenie — tańsze.
     */
    fun recommendDestinations(
        destinations: List<Destination>,
        tripIds: Set<Int>,
        remainingBudget: Int,
        limit: Int = 3
    ): List<Destination> =
        destinations
            .filter { it.id !in tripIds && it.price <= remainingBudget }
            .sortedWith(
                compareByDescending<Destination> { it.rating }
                    .thenBy { it.price }
            )
            .take(limit)
}
