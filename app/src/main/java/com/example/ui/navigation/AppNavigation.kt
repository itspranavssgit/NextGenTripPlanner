package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.repository.UserRepository
import com.example.ui.screens.AIAssistantScreen
import com.example.ui.screens.AITripPlannerScreen
import com.example.ui.screens.ARPreviewScreen
import com.example.ui.screens.BookingPaymentScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ItineraryDetailScreen
import com.example.ui.screens.MyTripsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedPlacesScreen
import com.example.ui.screens.SuddenTripScreen
import com.example.ui.screens.Virtual360Screen
import com.example.viewmodel.TripViewModel
import com.example.viewmodel.VoiceViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector?) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Explore : Screen("explore", "Explore", Icons.Default.Explore)
    object Planner : Screen("planner", "Planner", Icons.Default.AutoAwesome)
    object SuddenTrip : Screen("sudden_trip", "Sudden", null)
    object Assistant : Screen("assistant", "AI Assistant", Icons.Default.Psychology)
    object MyTrips : Screen("my_trips", "My Trips", Icons.Default.Map)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object ItineraryDetail : Screen("itinerary_detail", "Itinerary", null)
    object SavedPlaces : Screen("saved_places", "Saved Places", null)
    object ARPreview : Screen("ar_preview", "AR Preview", null)
    object Virtual360 : Screen("virtual_360", "Virtual 360", null)
    object BookingPayment : Screen("booking_payment", "Checkout", null)
}

@Composable
fun AppNavigation(
    tripViewModel: TripViewModel,
    voiceViewModel: VoiceViewModel,
    userRepository: UserRepository,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        Screen.Home,
        Screen.Explore,
        Screen.Planner,
        Screen.Assistant,
        Screen.MyTrips,
        Screen.Profile
    )

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomNavItems.map { it.route }) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    bottomNavItems.forEach { screen ->
                        val isSelected = currentRoute == screen.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                screen.icon?.let {
                                    Icon(
                                        imageVector = it,
                                        contentDescription = screen.title
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontSize = 10.sp
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("nav_item_${screen.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(
                        tripViewModel = tripViewModel,
                        onNavigateToPlanner = { navController.navigate(Screen.Planner.route) },
                        onNavigateToSuddenTrip = { navController.navigate(Screen.SuddenTrip.route) },
                        onNavigateToExplore = { navController.navigate(Screen.Explore.route) },
                        onNavigateToMyTrips = { navController.navigate(Screen.MyTrips.route) },
                        onNavigateToAssistant = { navController.navigate(Screen.Assistant.route) },
                        onNavigateToAR = { navController.navigate(Screen.ARPreview.route) },
                        onNavigateToTripDetail = { trip ->
                            tripViewModel.selectTrip(trip)
                            navController.navigate(Screen.ItineraryDetail.route)
                        }
                    )
                }

                composable(Screen.Planner.route) {
                    AITripPlannerScreen(
                        tripViewModel = tripViewModel,
                        voiceViewModel = voiceViewModel,
                        onTripGenerated = { trip ->
                            tripViewModel.selectTrip(trip)
                            navController.navigate(Screen.ItineraryDetail.route)
                        }
                    )
                }

                composable(Screen.SuddenTrip.route) {
                    SuddenTripScreen(
                        tripViewModel = tripViewModel,
                        onTripGenerated = { trip ->
                            tripViewModel.selectTrip(trip)
                            navController.navigate(Screen.ItineraryDetail.route)
                        }
                    )
                }

                composable(Screen.Explore.route) {
                    ExploreScreen(
                        tripViewModel = tripViewModel,
                        onNavigateTo360 = { navController.navigate(Screen.Virtual360.route) },
                        onNavigateToAR = { navController.navigate(Screen.ARPreview.route) }
                    )
                }

                composable(Screen.Assistant.route) {
                    AIAssistantScreen(
                        tripViewModel = tripViewModel,
                        voiceViewModel = voiceViewModel
                    )
                }

                composable(Screen.MyTrips.route) {
                    MyTripsScreen(
                        tripViewModel = tripViewModel,
                        onSelectTrip = { trip ->
                            tripViewModel.selectTrip(trip)
                            navController.navigate(Screen.ItineraryDetail.route)
                        },
                        onNavigateToSavedPlaces = { navController.navigate(Screen.SavedPlaces.route) }
                    )
                }

                composable(Screen.ItineraryDetail.route) {
                    val activeTrip by tripViewModel.currentTrip.collectAsState()
                    activeTrip?.let { trip ->
                        ItineraryDetailScreen(
                            tripPlan = trip,
                            tripViewModel = tripViewModel,
                            voiceViewModel = voiceViewModel,
                            onNavigateBack = { navController.popBackStack() },
                            onNavigateToCheckout = { itemType, title, amount ->
                                navController.navigate("booking_payment/$itemType/$title/$amount")
                            }
                        )
                    }
                }

                composable("booking_payment/{itemType}/{title}/{amount}") { backStackEntry ->
                    val itemType = backStackEntry.arguments?.getString("itemType") ?: "Stay"
                    val title = backStackEntry.arguments?.getString("title") ?: "Hotel Booking"
                    val amountStr = backStackEntry.arguments?.getString("amount") ?: "2500"
                    val amount = amountStr.toDoubleOrNull() ?: 2500.0

                    BookingPaymentScreen(
                        itemType = itemType,
                        title = title,
                        amount = amount,
                        tripViewModel = tripViewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.SavedPlaces.route) {
                    SavedPlacesScreen(
                        tripViewModel = tripViewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.ARPreview.route) {
                    ARPreviewScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Virtual360.route) {
                    Virtual360Screen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Profile.route) {
                    ProfileScreen(
                        userRepository = userRepository,
                        onLogoutClick = { navController.navigate(Screen.Home.route) }
                    )
                }
            }
        }
    }
}
