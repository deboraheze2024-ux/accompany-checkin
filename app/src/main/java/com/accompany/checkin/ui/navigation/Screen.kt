package com.accompany.checkin.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Phrases : Screen("phrases")
    data object PhraseDetail : Screen("phrase/{category}") {
        fun createRoute(category: String) = "phrase/$category"
    }
    data object Phases : Screen("phases")
    data object Statistics : Screen("statistics")
    data object Settings : Screen("settings")
}
