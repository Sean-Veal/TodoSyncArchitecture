package com.sean.todosyncandroid.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class TabBarItem(
    val image: ImageVector,
    val title: String,
    val route: String
) {
    data object Home: TabBarItem(Icons.Filled.Home, "Home",  "home_screen")
    data object Settings: TabBarItem(Icons.Filled.Settings, "Settings", "settings_screen")
}