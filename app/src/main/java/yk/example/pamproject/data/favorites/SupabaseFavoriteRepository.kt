package yk.example.pamproject.data.favorites

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import yk.example.pamproject.domain.catalog.model.Menu
import yk.example.pamproject.domain.common.UserFacingException
import yk.example.pamproject.domain.favorites.repository.FavoriteRepository

class SupabaseFavoriteRepository(
    private val client: SupabaseClient,
) : FavoriteRepository {

    override suspend fun getFavoriteMenus(): Result<List<Menu>> = runCatching {
        val userId = currentUserId()
        val favoriteRows = client.from(FAVORITES_TABLE)
            .select(Columns.list("menu_id", "created_at")) {
                filter { eq("user_id", userId) }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<FavoriteRowDto>()

        val menuIds = favoriteRows.map { it.menuId }.distinct()
        if (menuIds.isEmpty()) return@runCatching emptyList()

        val menusById = client.from(CATALOG_VIEW)
            .select {
                filter { isIn("id", menuIds) }
            }
            .decodeList<CatalogMenuDto>()
            .associateBy { it.id }

        menuIds.mapNotNull { menusById[it]?.toDomain() }
    }

    override suspend fun getFavoriteMenuById(menuId: String): Result<Menu?> = runCatching {
        if (menuId.isBlank()) return@runCatching null
        val userId = currentUserId()
        val isSaved = client.from(FAVORITES_TABLE)
            .select(Columns.list("id")) {
                filter {
                    eq("user_id", userId)
                    eq("menu_id", menuId)
                }
                limit(1)
            }
            .decodeList<FavoriteIdDto>()
            .isNotEmpty()
        if (!isSaved) return@runCatching null

        client.from(CATALOG_VIEW)
            .select {
                filter { eq("id", menuId) }
                limit(1)
            }
            .decodeList<CatalogMenuDto>()
            .firstOrNull()
            ?.toDomain()
    }

    override suspend fun isFavorite(menuId: String): Result<Boolean> = runCatching {
        if (menuId.isBlank()) return@runCatching false
        val userId = currentUserId()
        client.from(FAVORITES_TABLE)
            .select(Columns.list("id")) {
                filter {
                    eq("user_id", userId)
                    eq("menu_id", menuId)
                }
                limit(1)
            }
            .decodeList<FavoriteIdDto>()
            .isNotEmpty()
    }

    override suspend fun addFavorite(menuId: String): Result<Unit> = runCatching {
        val userId = currentUserId()
        if (menuId.isBlank()) throw UserFacingException("Menu tidak valid.")
        val existing = client.from(FAVORITES_TABLE)
            .select(Columns.list("id")) {
                filter {
                    eq("user_id", userId)
                    eq("menu_id", menuId)
                }
                limit(1)
            }
            .decodeList<FavoriteIdDto>()
        if (existing.isNotEmpty()) return@runCatching Unit

        client.from(FAVORITES_TABLE).insert(
            FavoriteInsertDto(userId = userId, menuId = menuId),
        )
        Unit
    }

    override suspend fun removeFavorite(menuId: String): Result<Unit> = runCatching {
        val userId = currentUserId()
        if (menuId.isBlank()) throw UserFacingException("Menu tidak valid.")
        client.from(FAVORITES_TABLE).delete {
            filter {
                eq("user_id", userId)
                eq("menu_id", menuId)
            }
        }
        Unit
    }

    private suspend fun currentUserId(): String {
        client.auth.awaitInitialization()
        return client.auth.currentUserOrNull()?.id?.takeIf { it.isNotBlank() }
            ?: throw UserFacingException("Sesi login tidak ditemukan. Silakan login ulang.")
    }

    private companion object {
        const val FAVORITES_TABLE = "favorites"
        const val CATALOG_VIEW = "catalog_menu"
    }
}

@Serializable
private data class FavoriteInsertDto(
    @SerialName("user_id")
    val userId: String,
    @SerialName("menu_id")
    val menuId: String,
)

@Serializable
private data class FavoriteRowDto(
    @SerialName("menu_id")
    val menuId: String,
)

@Serializable
private data class FavoriteIdDto(
    val id: String,
)

@Serializable
internal data class CatalogMenuDto(
    val id: String,
    val name: String,
    val stand: String,
    val price: String,
    val category: String,
    val description: String = "",
    @SerialName("image_uri")
    val imageUri: String? = null,
) {
    fun toDomain() = Menu(
        id = id,
        name = name,
        stand = stand,
        price = price,
        category = category,
        description = description,
        imageUri = imageUri,
    )
}
