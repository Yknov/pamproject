package yk.example.pamproject.data.favorites

import yk.example.pamproject.domain.catalog.model.Menu
import yk.example.pamproject.domain.favorites.repository.FavoriteRepository

class DummyFavoriteRepository : FavoriteRepository {

    private val favoriteMenuIds = linkedSetOf<String>()

    override suspend fun getFavoriteMenus(): Result<List<Menu>> = runCatching {
        emptyList()
    }

    override suspend fun isFavorite(menuId: String): Result<Boolean> = runCatching {
        menuId in favoriteMenuIds
    }

    override suspend fun addFavorite(menuId: String): Result<Unit> = runCatching {
        if (menuId.isNotBlank()) favoriteMenuIds.add(menuId)
    }

    override suspend fun removeFavorite(menuId: String): Result<Unit> = runCatching {
        favoriteMenuIds.remove(menuId)
    }
}
