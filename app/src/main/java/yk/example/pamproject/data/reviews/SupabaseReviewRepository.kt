package yk.example.pamproject.data.reviews

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import yk.example.pamproject.domain.reviews.model.Review
import yk.example.pamproject.domain.reviews.repository.ReviewRepository

class SupabaseReviewRepository(
    private val client: SupabaseClient,
) : ReviewRepository {

    override suspend fun getReviews(menuName: String): Result<List<Review>> = runCatching {
        val reviews = client.from(REVIEW_VIEW)
            .select()
            .decodeList<ReviewFeedDto>()
            .map { it.toDomain() }

        if (menuName.isBlank()) {
            reviews
        } else {
            reviews.filter { it.dish.equals(menuName, ignoreCase = true) }
        }
    }

    override suspend fun getReviewByDish(dish: String): Result<Review?> = runCatching {
        getReviews(dish).getOrThrow().firstOrNull()
    }

    override suspend fun submitReview(review: Review): Result<Unit> = runCatching {
        val authorId = client.auth.currentUserOrNull()?.id
            ?: error("Silakan login terlebih dahulu untuk mengirim ulasan.")
        val dish = review.dish.trim()
        val menuId = client.from(MENUS_TABLE)
            .select {
                filter {
                    eq("name", dish)
                }
            }
            .decodeList<MenuIdDto>()
            .firstOrNull()
            ?.id
            ?: error("Menu \"$dish\" tidak ditemukan di katalog.")

        client.from(REVIEWS_TABLE).insert(
            ReviewWriteDto(
                menuId = menuId,
                authorId = authorId,
                stars = review.stars.coerceIn(1, 5),
                comment = review.comment.trim(),
            ),
        )
        Unit
    }

    private companion object {
        const val REVIEW_VIEW = "review_feed"
        const val MENUS_TABLE = "menus"
        const val REVIEWS_TABLE = "reviews"
    }
}

@Serializable
private data class ReviewFeedDto(
    val id: String,
    val dish: String,
    val author: String,
    val stars: Int,
    val comment: String,
) {
    fun toDomain() = Review(
        id = id,
        dish = dish,
        author = author,
        stars = stars,
        comment = comment,
    )
}

@Serializable
private data class MenuIdDto(
    val id: String,
)

@Serializable
private data class ReviewWriteDto(
    @SerialName("menu_id")
    val menuId: String,
    @SerialName("author_id")
    val authorId: String,
    val stars: Int,
    val comment: String,
)
