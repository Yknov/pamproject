package yk.example.pamproject.domain.favorites.repository

import yk.example.pamproject.domain.catalog.model.Menu
import yk.example.pamproject.domain.favorites.model.FavoriteMenu

/**
 * Contract for managing the user's favorite menus (Read, Insert, Delete).
 */
interface FavoriteRepository {
    suspend fun getFavorites(): Result<List<FavoriteMenu>>

    suspend fun getFavoriteByMenuId(menuId: String): Result<FavoriteMenu?>

    suspend fun isFavorite(menuId: String): Result<Boolean>

    suspend fun addFavorite(menu: Menu): Result<Unit>

    suspend fun removeFavorite(menuId: String): Result<Unit>
}
