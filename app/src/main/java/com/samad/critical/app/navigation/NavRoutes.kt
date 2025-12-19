package com.samad.critical.app.navigation

sealed class NavRoutes(val route: String) {
    data object Login : NavRoutes("login_screen")
    data object HeadLines : NavRoutes("headlines_screen")
    data object Article : NavRoutes("article_screen")
}