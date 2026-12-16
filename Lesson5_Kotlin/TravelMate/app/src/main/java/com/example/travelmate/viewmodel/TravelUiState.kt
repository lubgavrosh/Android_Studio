package com.example.travelmate.viewmodel

import com.example.travelmate.data.model.Category
import com.example.travelmate.data.model.Destination
import com.example.travelmate.domain.SortOption
import com.example.travelmate.domain.TravelAnalytics

data class TravelUiState(
    val destinations: List<Destination> = emptyList(),
    val favoriteIds: Set<Int> = emptySet(),
    val tripIds: Set<Int> = emptySet(),
    val selectedCategories: Set<Category> = emptySet(),
    val searchQuery: String = "",
    val maxPrice: Int = 3000,
    val minRating: Double = 0.0,
    val tripBudget: Int = 5000,
    val sortOption: SortOption = SortOption.RATING
) {
    val filteredDestinations: List<Destination>
        get() = TravelAnalytics.filterDestinations(
            destinations = destinations,
            query = searchQuery,
            categories = selectedCategories,
            maxBudget = maxPrice,
            minRating = minRating,
            sortOption = sortOption
        )

    val favoriteDestinations: List<Destination>
        get() = destinations.filter {
            it.id in favoriteIds
        }

    val tripDestinations: List<Destination>
        get() = destinations.filter {
            it.id in tripIds
        }

    val totalTripCost: Int
        get() = TravelAnalytics.calculateTotalCost(
            tripDestinations
        )

    val remainingBudget: Int
        get() = tripBudget - totalTripCost

    val isBudgetExceeded: Boolean
        get() = totalTripCost > tripBudget

    val statistics
        get() = TravelAnalytics.calculateStatistics(
            tripDestinations
        )

    val recommendations: List<Destination>
        get() = TravelAnalytics.recommendDestinations(
            destinations = destinations,
            tripIds = tripIds,
            remainingBudget = remainingBudget
        )
}
