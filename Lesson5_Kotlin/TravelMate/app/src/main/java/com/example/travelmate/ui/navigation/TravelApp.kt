package com.example.travelmate.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.travelmate.ui.screens.*
import com.example.travelmate.viewmodel.TravelViewModel

enum class TravelTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    EXPLORE("explore", "Odkrywaj", Icons.Default.Explore),
    FAVORITES("favorites", "Ulubione", Icons.Default.Favorite),
    TRIP("trip", "Podróż", Icons.Default.Luggage),
    STATISTICS("statistics", "Statystyki", Icons.Default.BarChart)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelApp(
    viewModel: TravelViewModel = viewModel()
) {
    val navController = rememberNavController()
    val state by viewModel.uiState
        .collectAsStateWithLifecycle()
    val backStackEntry by navController
        .currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isDetails = currentRoute == "details/{id}"

    val openDetails: (Int) -> Unit = { id ->
        navController.navigate("details/$id") {
            launchSingleTop = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text("TravelMate Pro")
                },
                navigationIcon = {
                    if (isDetails) {
                        IconButton(
                            onClick = {
                                navController.popBackStack()
                            }
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Wróć"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor =
                        MaterialTheme.colorScheme.primary,
                    titleContentColor =
                        MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor =
                        MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            if (!isDetails) {
                NavigationBar {
                    TravelTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(
                                        navController.graph
                                            .findStartDestination().id
                                    ) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(tab.label)
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TravelTab.EXPLORE.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable("explore") {
                ExploreScreen(
                    state = state,
                    viewModel = viewModel,
                    onDetails = openDetails
                )
            }
            composable("favorites") {
                FavoritesScreen(
                    state = state,
                    viewModel = viewModel,
                    onDetails = openDetails
                )
            }
            composable("trip") {
                TripScreen(
                    state = state,
                    viewModel = viewModel,
                    onDetails = openDetails
                )
            }
            composable("statistics") {
                StatisticsScreen(
                    state = state
                )
            }
            composable(
                route = "details/{id}",
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.IntType
                    }
                )
            ) { entry ->
                val id = entry.arguments?.getInt("id")
                val destination = state.destinations.find {
                    it.id == id
                }
                if (destination != null) {
                    DetailsScreen(
                        destination = destination,
                        state = state,
                        viewModel = viewModel,
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                } else {
                    Text("Nie znaleziono miejsca.")
                }
            }
        }
    }
}
