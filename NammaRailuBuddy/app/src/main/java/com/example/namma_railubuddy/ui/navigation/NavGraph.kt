package com.example.namma_railubuddy.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.namma_railubuddy.ui.screens.*

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Home : Screen("home")
    object Search : Screen("search")
    object PlatformInfo : Screen("platform_info/{trainNumber}") {
        fun createRoute(trainNumber: String) = "platform_info/$trainNumber"
    }
    object CoachPosition : Screen("coach_position/{trainNumber}") {
        fun createRoute(trainNumber: String) = "coach_position/$trainNumber"
    }
    object AiAssistant : Screen("ai_assistant")
    object LiveStatus : Screen("live_status/{trainNumber}") {
        fun createRoute(trainNumber: String) = "live_status/$trainNumber"
    }
    object PnrStatus : Screen("pnr_status")
    object SeatAvailability : Screen("seat_availability")
    object StationLiveBoard : Screen("station_live_board")
    object FareInquiry : Screen("fare_inquiry")
    object TrainBetweenStations : Screen("train_between_stations")
    object Alarm : Screen("alarm")
}

@Composable
fun SetupNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) { SplashScreen(navController) }
        composable(Screen.Login.route) { LoginScreen(navController) }
        composable(Screen.Home.route) { HomeScreen(navController) }
        composable(Screen.Search.route) { SearchScreen(navController) }
        composable(Screen.PlatformInfo.route) { backStackEntry ->
            val trainNumber = backStackEntry.arguments?.getString("trainNumber") ?: ""
            PlatformInfoScreen(navController, trainNumber)
        }
        composable(Screen.CoachPosition.route) { backStackEntry ->
            val trainNumber = backStackEntry.arguments?.getString("trainNumber") ?: ""
            CoachPositionScreen(navController, trainNumber)
        }
        composable(Screen.AiAssistant.route) { AiAssistantScreen(navController) }
        composable(Screen.LiveStatus.route) { backStackEntry ->
            val trainNumber = backStackEntry.arguments?.getString("trainNumber") ?: ""
            LiveStatusScreen(navController, trainNumber)
        }
        composable(Screen.PnrStatus.route) { PnrStatusScreen(navController) }
        composable(Screen.SeatAvailability.route) { SeatAvailabilityScreen(navController) }
        composable(Screen.StationLiveBoard.route) { StationLiveBoardScreen(navController) }
        composable(Screen.FareInquiry.route) { FareInquiryScreen(navController) }
        composable(Screen.TrainBetweenStations.route) { TrainBetweenStationsScreen(navController) }
        composable(Screen.Alarm.route) { AlarmScreen(navController) }
    }
}
