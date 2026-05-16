package com.example.nimmaguru123.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem(
        "home",
        "Home",
        Icons.Default.Home
    )

    object Mentors : BottomNavItem(
        "mentors",
        "Mentors",
        Icons.Default.People
    )

    object BecomeGuru : BottomNavItem(
        "become_guru",
        "Become Guru",
        Icons.Default.PersonAdd
    )

    object Appreciation : BottomNavItem(
        "appreciation",
        "Appreciation",
        Icons.Default.Favorite
    )

    object Admin : BottomNavItem(
        "admin",
        "Admin",
        Icons.Default.AdminPanelSettings
    )
}
