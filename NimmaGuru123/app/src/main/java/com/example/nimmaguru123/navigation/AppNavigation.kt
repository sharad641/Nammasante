package com.example.nimmaguru123.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.nimmaguru123.data.local.AppDatabase
import com.example.nimmaguru123.data.repository.AppreciationRepository
import com.example.nimmaguru123.data.repository.MentorRepository
import com.example.nimmaguru123.ui.screens.*
import com.example.nimmaguru123.ui.viewmodel.*
import com.example.nimmaguru123.ui.components.AppCard

@Composable
fun AppNavigation(
    darkMode: Boolean,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val mentorRepository = MentorRepository(database.mentorDao())
    val appreciationRepository = AppreciationRepository(database.appreciationDao())

    val mentorViewModel: MentorViewModel = viewModel(
        factory = MentorViewModelFactory(mentorRepository)
    )
    val adminViewModel: AdminViewModel = viewModel(
        factory = AdminViewModelFactory(mentorRepository)
    )
    val appreciationViewModel: AppreciationViewModel = viewModel(
        factory = AppreciationViewModelFactory(appreciationRepository)
    )

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Mentors,
        BottomNavItem.BecomeGuru,
        BottomNavItem.Appreciation
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (bottomNavItems.any { it.route == currentRoute }) {
                FloatingBottomNavigation(
                    navController = navController,
                    items = bottomNavItems,
                    currentRoute = currentRoute
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("splash") {
                SplashScreen(
                    onSplashFinished = {
                        navController.navigate("home") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                )
            }

            composable("home") {
                HomeScreen(
                    viewModel = mentorViewModel,
                    darkMode = darkMode,
                    onToggleTheme = onToggleTheme,
                    onNavigateToMentors = { navController.navigate("mentors") },
                    onNavigateToBecomeGuru = { navController.navigate("become_guru") },
                    onAdminAccess = { navController.navigate("admin") },
                    onMentorClick = { mentor ->
                        navController.navigate("mentor_profile/${mentor.id}")
                    }
                )
            }

            composable("mentors") {
                MentorScreen(
                    viewModel = mentorViewModel,
                    onMentorClick = { mentor ->
                        navController.navigate("mentor_profile/${mentor.id}")
                    }
                )
            }

            composable("become_guru") {
                BecomeGuruScreen(
                    viewModel = mentorViewModel,
                    onSuccess = { navController.navigate("home") }
                )
            }

            composable("appreciation") {
                AppreciationScreen(viewModel = appreciationViewModel)
            }

            composable("admin") {
                AdminScreen(viewModel = adminViewModel)
            }

            composable(
                route = "mentor_profile/{mentorId}",
                arguments = listOf(navArgument("mentorId") { type = NavType.IntType }),
                enterTransition = { slideInHorizontally { it } },
                exitTransition = { slideOutHorizontally { it } }
            ) { backStackEntry ->
                val mentorId = backStackEntry.arguments?.getInt("mentorId")
                val mentors by mentorViewModel.mentors.collectAsState()
                val mentor = mentors.find { it.id == mentorId }

                mentor?.let {
                    MentorProfileScreen(
                        mentor = it,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

@Composable
fun FloatingBottomNavigation(
    navController: NavHostController,
    items: List<BottomNavItem>,
    currentRoute: String?
) {
    AppCard(
        modifier = Modifier
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .fillMaxWidth()
            .height(80.dp),
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        elevation = 8.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = currentRoute == item.route
                val contentColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                
                IconButton(
                    onClick = {
                        if (currentRoute != item.route) {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = contentColor,
                            modifier = Modifier.size(26.dp)
                        )
                        AnimatedVisibility(visible = selected) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = contentColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
