package yk.example.pamproject.data.favorites

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import yk.example.pamproject.domain.catalog.model.Menu
import yk.example.pamproject.domain.common.UserFacingException
import yk.example.pamproject.domain.favorites.model.FavoriteMenu
import yk.example.pamproject.domain.favorites.repository.FavoriteRepository

/**
 * Implementasi [FavoriteRepository] menggunakan tabel `public.favorites` dan view `public.catalog_menu`
 * di Supabase (Read, Insert, Delete per user yang login).
 */
class SupabaseFavoriteRepository(
    private val client: SupabaseClient,
) : FavoriteRepository {

    override suspend fun getFavorites(): Result<List<FavoriteMenu>> = runCatching {
        val userId = requireUserId()
        val rows = client.from(FAVORITES_TABLE)
            .select {
                filter {
                    eq("user_id", userId)
                }
            }
            .decodeList<FavoriteRowDto>()
            .sortedByDescending { it.createdAt.orEmpty() }

        if (rows.isEmpty()) return@runCatching emptyList()

        val menusById = catalogMenusById()
        rows.mapNotNull { row ->
            menusById[row.menuId]?.let { menu -> row.toDomain(menu) }
        }
    }

    override suspend fun getFavoriteByMenuId(menuId: String): Result<FavoriteMenu?> = runCatching {
        if (menuId.isBlank()) return@runCatching null
        val userId = requireUserId()
        val row = client.from(FAVORITES_TABLE)
            .select {
                filter {
                    eq("user_id", userId)
                    eq("menu_id", menuId)
                }
            }
            .decodeList<FavoriteRowDto>()
            .firstOrNull() ?: return@runCatching null

        val menu = client.from(CATALOG_VIEW)
            .select {
                filter {
                    eq("id", menuId)
                }
            }
            .decodeList<FavoriteCatalogMenuDto>()
            .firstOrNull() ?: return@runCatching null

        row.toDomain(menu)
    }

    override suspend fun isFavorite(menuId: String): Result<Boolean> = runCatching {
        if (menuId.isBlank()) return@runCatching false
        client.auth.awaitInitialization()
        val userId = client.auth.currentUserOrNull()?.id ?: return@runCatching false
        client.from(FAVORITES_TABLE)
            .select {
                filter {
                    eq("user_id", userId)
                    eq("menu_id", menuId)
                }
            }
            .decodeList<FavoriteRowDto>()
            .isNotEmpty()
    }

    override suspend fun addFavorite(menu: Menu): Result<Unit> = runCatching {
        val menuId = menu.id.takeIf { it.isNotBlank() }
            ?: throw UserFacingException("Menu tidak ditemukan.")
        val userId = requireUserId()
        val alreadySaved = client.from(FAVORITES_TABLE)
            .select {
                filter {
                    eq("user_id", userId)
                    eq("menu_id", menuId)
                }
            }
            .decodeList<FavoriteRowDto>()
            .isNotEmpty()

        if (!alreadySaved) {
            client.from(FAVORITES_TABLE).insert(
                FavoriteWriteDto(
                    userId = userId,
                    menuId = menuId,
                ),
            )
        }
        Unit
    }

    override suspend fun removeFavorite(menuId: String): Result<Unit> = runCatching {
        if (menuId.isBlank()) throw UserFacingException("Menu favorit tidak ditemukan.")
        val userId = requireUserId()
        client.from(FAVORITES_TABLE).delete {
            filter {
                eq("user_id", userId)
                eq("menu_id", menuId)
            }
        }
        Unit
    }

    private suspend fun requireUserId(): String {
        client.auth.awaitInitialization()
        return client.auth.currentUserOrNull()?.id
            ?: throw UserFacingException("Sesi login tidak ditemukan. Silakan login ulang.")
    }

    private suspend fun catalogMenusById(): Map<String, FavoriteCatalogMenuDto> =
        client.from(CATALOG_VIEW)
            .select()
            .decodeList<FavoriteCatalogMenuDto>()
            .associateBy { it.id }

    private companion object {
        const val FAVORITES_TABLE = "favorites"
        const val CATALOG_VIEW = "catalog_menu"
    }
}

@Serializable
internal data class FavoriteRowDto(
    val id: String,
    @SerialName("menu_id")
    val menuId: String,
    @SerialName("created_at")
    val createdAt: String? = null,
) {
    fun toDomain(menu: FavoriteCatalogMenuDto) = FavoriteMenu(
        id = id,
        menuId = menuId,
        menuName = menu.name,
        standName = menu.stand,
        price = menu.price,
        category = menu.category,
        description = menu.description,
        imageUri = menu.imageUri,
        isSubscribedStand = true,
    )
}

@Serializable
internal data class FavoriteCatalogMenuDto(
    val id: String,
    val name: String,
    val stand: String,
    val price: String,
    val category: String,
    val description: String = "",
    @SerialName("image_uri")
    val imageUri: String? = null,
)

@Serializable
private data class FavoriteWriteDto(
    @SerialName("user_id")
    val userId: String,
    @SerialName("menu_id")
    val menuId: String,
)
