package yk.example.pamproject.domain.favorites.repository

import yk.example.pamproject.domain.catalog.model.Menu

interface FavoriteRepository {
    suspend fun getFavoriteMenus(): Result<List<Menu>>
    suspend fun getFavoriteMenuById(menuId: String): Result<Menu?>
    suspend fun isFavorite(menuId: String): Result<Boolean>
    suspend fun addFavorite(menuId: String): Result<Unit>
    suspend fun removeFavorite(menuId: String): Result<Unit>
}
