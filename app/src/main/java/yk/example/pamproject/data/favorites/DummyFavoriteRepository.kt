package yk.example.pamproject.data.favorites

import yk.example.pamproject.domain.catalog.model.Menu
import yk.example.pamproject.domain.favorites.model.FavoriteMenu
import yk.example.pamproject.domain.favorites.repository.FavoriteRepository

/**
 * Fallback [FavoriteRepository] in-memory saat kredensial Supabase belum dikonfigurasi.
 */
class DummyFavoriteRepository(
    initialFavorites: List<FavoriteMenu> = defaultSeedFavorites(),
) : FavoriteRepository {

    private val storedFavorites = initialFavorites.toMutableList()

    override suspend fun getFavorites(): Result<List<FavoriteMenu>> = runCatching {
        storedFavorites.toList()
    }

    override suspend fun getFavoriteByMenuId(menuId: String): Result<FavoriteMenu?> = runCatching {
        if (menuId.isBlank()) return@runCatching null
        storedFavorites.firstOrNull { it.menuId == menuId }
    }

    override suspend fun isFavorite(menuId: String): Result<Boolean> = runCatching {
        menuId.isNotBlank() && storedFavorites.any { it.menuId == menuId }
    }

    override suspend fun addFavorite(menu: Menu): Result<Unit> = runCatching {
        if (storedFavorites.none { it.menuId == menu.id }) {
            storedFavorites.add(
                0,
                FavoriteMenu(
                    id = "fav-${menu.id}",
                    menuId = menu.id,
                    menuName = menu.name,
                    standName = menu.stand,
                    price = menu.price,
                    category = menu.category,
                    description = menu.description.ifBlank {
                        "Menu favorit dari ${menu.stand} (${menu.category}). Siap dipesan kembali dengan cepat."
                    },
                    imageUri = menu.imageUri,
                    isSubscribedStand = true,
                ),
            )
        }
    }

    override suspend fun removeFavorite(menuId: String): Result<Unit> = runCatching {
        storedFavorites.removeAll { it.menuId == menuId }
        Unit
    }

    companion object {
        fun defaultSeedFavorites(): List<FavoriteMenu> = listOf(
            FavoriteMenu(
                id = "fav-1",
                menuId = "1",
                menuName = "Nasi ayam sambal matah",
                standName = "Warung Bu Rini",
                price = "Rp18.000",
                category = "Makanan",
                description = "Nasi hangat dengan ayam suwir bumbu sambal matah segar khas kantin kampus.",
                isSubscribedStand = true,
            ),
            FavoriteMenu(
                id = "fav-3",
                menuId = "3",
                menuName = "Es teh kampus",
                standName = "Kedai Segar",
                price = "Rp5.000",
                category = "Minuman",
                description = "Es teh manis racikan segar untuk menemani waktu istirahat kuliah.",
                isSubscribedStand = true,
            ),
        )
    }
}
