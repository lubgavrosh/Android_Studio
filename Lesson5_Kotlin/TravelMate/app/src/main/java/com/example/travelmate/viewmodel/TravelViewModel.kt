package com.example.travelmate.viewmodel

import androidx.lifecycle.ViewModel
import com.example.travelmate.data.model.Category
import com.example.travelmate.data.repository.DestinationRepository
import com.example.travelmate.domain.SortOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class TravelViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        TravelUiState(
            destinations =
                DestinationRepository.getDestinations()
        )
    )

    val uiState = _uiState.asStateFlow()

    fun updateSearch(query: String) {
        _uiState.update {
            it.copy(searchQuery = query)
        }
    }

    fun updateMaxPrice(price: Int) {
        _uiState.update {
            it.copy(maxPrice = price.coerceAtLeast(0))
        }
    }

    fun updateMinRating(rating: Double) {
        _uiState.update {
            it.copy(minRating = rating.coerceIn(0.0, 5.0))
        }
    }

    fun updateSort(option: SortOption) {
        _uiState.update {
            it.copy(sortOption = option)
        }
    }

    fun toggleCategory(category: Category) {
        _uiState.update { state ->
            val categories =
                if (category in state.selectedCategories) {
                    state.selectedCategories - category
                } else {
                    state.selectedCategories + category
                }
            state.copy(selectedCategories = categories)
        }
    }

    fun clearCategories() {
        _uiState.update {
            it.copy(selectedCategories = emptySet())
        }
    }

    // Set<Int> gwarantuje brak duplikatów w ulubionych
    fun toggleFavorite(id: Int) {
        _uiState.update { state ->
            val favorites =
                if (id in state.favoriteIds) {
                    state.favoriteIds - id
                } else {
                    state.favoriteIds + id
                }
            state.copy(favoriteIds = favorites)
        }
    }

    fun toggleTripDestination(id: Int) {
        _uiState.update { state ->
            val trip =
                if (id in state.tripIds) {
                    state.tripIds - id
                } else {
                    state.tripIds + id
                }
            state.copy(tripIds = trip)
        }
    }

    fun updateTripBudget(budget: Int) {
        _uiState.update {
            it.copy(
                tripBudget = budget.coerceAtLeast(0)
            )
        }
    }

    fun resetFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedCategories = emptySet(),
                maxPrice = 3000,
                minRating = 0.0,
                sortOption = SortOption.RATING
            )
        }
    }

    fun reloadDestinations() {
        _uiState.update {
            it.copy(
                destinations =
                    DestinationRepository.getDestinations()
            )
        }
    }

    fun clearTrip() {
        _uiState.update {
            it.copy(tripIds = emptySet())
        }
    }
}
