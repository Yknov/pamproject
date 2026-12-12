package yk.example.pamproject.data.catalog

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import java.util.UUID
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import yk.example.pamproject.domain.catalog.model.Menu
import yk.example.pamproject.domain.catalog.repository.CatalogRepository
import yk.example.pamproject.domain.common.UserFacingException

class SupabaseCatalogRepository(
    private val client: SupabaseClient,
) : CatalogRepository {

    override suspend fun getMenus(query: String, category: String): Result<List<Menu>> = runCatching {
        client.from(CATALOG_VIEW)
            .select()
            .decodeList<CatalogMenuDto>()
            .map { it.toDomain() }
            .filter { menu ->
                val matchesCategory = category.isBlank() ||
                    category == "Semua" ||
                    menu.category.equals(category, ignoreCase = true)
                val matchesQuery = query.isBlank() ||
                    menu.name.contains(query, ignoreCase = true) ||
                    menu.stand.contains(query, ignoreCase = true)
                matchesCategory && matchesQuery
            }
    }

    override suspend fun getMenuByName(name: String): Result<Menu?> = runCatching {
        getMenus().getOrThrow().firstOrNull { it.name.equals(name, ignoreCase = true) }
    }

    override suspend fun saveMenu(menu: Menu): Result<Unit> = runCatching {
        val standId = menu.standId.takeIf { it.isNotBlank() }
            ?: throw UserFacingException("Stand belum dipilih.")
        val body = MenuWriteDto(
            name = menu.name.trim(),
            standId = standId,
            price = parsePrice(menu.price),
            category = menu.category.ifBlank { DEFAULT_CATEGORY },
            description = menu.description.trim(),
            imageUri = menu.imageUri?.takeIf { it.isNotBlank() },
        )
        val id = menu.id.takeIf { it.isNotBlank() }
        if (id == null) {
            client.from(MENUS_TABLE).insert(body) { select() }
        } else {
            client.from(MENUS_TABLE).update(body) {
                filter {
                    eq("id", id)
                }
            }
        }
        Unit
    }

    override suspend fun deleteMenu(id: String): Result<Unit> = runCatching {
        if (id.isBlank()) throw UserFacingException("Menu tidak ditemukan.")
        client.from(MENUS_TABLE).delete {
            filter {
                eq("id", id)
            }
        }
        Unit
    }

    override suspend fun uploadMenuImage(
        fileName: String,
        bytes: ByteArray,
        contentType: String,
    ): Result<String> = runCatching {
        if (bytes.isEmpty()) throw UserFacingException("File gambar kosong.")
        val ext = fileName.substringAfterLast('.', "").lowercase().ifBlank { extensionFor(contentType) }
        val safeExt = ext.filter { it.isLetterOrDigit() }.ifBlank { "jpg" }
        val path = "menus/${UUID.randomUUID()}.$safeExt"
        val bucket = client.storage.from(MENU_IMAGES_BUCKET)
        bucket.upload(path = path, data = bytes) {
            upsert = false
            contentType?.takeIf { it.isNotBlank() }?.let {
                this.contentType = ContentType.parse(it)
            }
        }
        bucket.publicUrl(path)
    }

    override suspend fun deleteMenuImage(imageUrl: String): Result<Unit> = runCatching {
        val path = storagePathFromUrl(imageUrl) ?: return@runCatching Unit
        client.storage.from(MENU_IMAGES_BUCKET).delete(path)
        Unit
    }

    private fun storagePathFromUrl(imageUrl: String): String? {
        if (imageUrl.isBlank()) return null
        val marker = "/object/public/$MENU_IMAGES_BUCKET/"
        val index = imageUrl.indexOf(marker)
        if (index == -1) return null
        return imageUrl.substring(index + marker.length).substringBefore('?').takeIf { it.isNotBlank() }
    }

    private fun extensionFor(contentType: String): String = when (contentType.lowercase()) {
        "image/png" -> "png"
        "image/webp" -> "webp"
        "image/gif" -> "gif"
        else -> "jpg"
    }

    private fun parsePrice(value: String): Int =
        value.filter { it.isDigit() }.toIntOrNull()
            ?: throw UserFacingException("Harga harus berupa angka.")

    private companion object {
        const val CATALOG_VIEW = "catalog_menu"
        const val MENUS_TABLE = "menus"
        const val MENU_IMAGES_BUCKET = "menu-images"
        const val DEFAULT_CATEGORY = "Makanan"
    }
}

@Serializable
private data class CatalogMenuDto(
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

@Serializable
private data class MenuWriteDto(
    val name: String,
    @SerialName("stand_id")
    val standId: String,
    val price: Int,
    val category: String,
    val description: String,
    @SerialName("image_uri")
    val imageUri: String? = null,
)
