package yk.example.pamproject.data.favorites

import yk.example.pamproject.data.catalog.DummyCatalogRepository
import yk.example.pamproject.domain.catalog.model.Menu
import yk.example.pamproject.domain.favorites.repository.FavoriteRepository

class DummyFavoriteRepository(
    initialMenuIds: Set<String> = setOf("1", "3"),
    private val catalogMenus: List<Menu> = DummyCatalogRepository.dummyMenus,
) : FavoriteRepository {

    private val favoriteMenuIds = linkedSetOf<String>().apply {
        addAll(initialMenuIds)
    }

    override suspend fun getFavoriteMenus(): Result<List<Menu>> = runCatching {
        favoriteMenuIds.mapNotNull { id ->
            catalogMenus.firstOrNull { it.id == id }
        }
    }

    override suspend fun getFavoriteMenuById(menuId: String): Result<Menu?> = runCatching {
        if (menuId.isBlank() || menuId !in favoriteMenuIds) {
            null
        } else {
            catalogMenus.firstOrNull { it.id == menuId }
        }
    }

    override suspend fun isFavorite(menuId: String): Result<Boolean> = runCatching {
        menuId in favoriteMenuIds
    }

    override suspend fun addFavorite(menuId: String): Result<Unit> = runCatching {
        if (menuId.isNotBlank()) favoriteMenuIds.add(menuId)
        Unit
    }

    override suspend fun removeFavorite(menuId: String): Result<Unit> = runCatching {
        favoriteMenuIds.remove(menuId)
        Unit
    }
}
