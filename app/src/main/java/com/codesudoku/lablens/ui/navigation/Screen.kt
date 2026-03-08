package com.codesudoku.lablens.ui.navigation

sealed class Screen(val route: String) {
    object ProfileSelection : Screen("profiles")
    object Dashboard : Screen("dashboard/{profileId}") {
        fun createRoute(profileId: Long) = "dashboard/$profileId"
    }
    object Records : Screen("records/{profileId}") {
        fun createRoute(profileId: Long) = "records/$profileId"
    }
    object Upload : Screen("upload/{profileId}") {
        fun createRoute(profileId: Long) = "upload/$profileId"
    }
}

