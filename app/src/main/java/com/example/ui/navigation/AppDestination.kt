package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
data class LibraryRoute(val initialCategoryId: String? = null)

@Serializable
object FavoritesRoute

@Serializable
object DownloadsRoute

@Serializable
object SettingsRoute

@Serializable
object PlayerRoute
