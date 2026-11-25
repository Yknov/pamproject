package yk.example.pamproject.data.reviews

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import yk.example.pamproject.domain.common.UserFacingException
import yk.example.pamproject.domain.reviews.model.Review
import yk.example.pamproject.domain.reviews.repository.ReviewRepository

class SupabaseReviewRepository(
    private val client: SupabaseClient,
) : ReviewRepository {

    override suspend fun getReviews(menuId: String): Result<List<Review>> = runCatching {
        val feed = reviewFeedById()
        reviewRows()
            .filter { menuId.isBlank() || it.menuId == menuId }
            .mapNotNull { row -> feed[row.id]?.let(row::toDomain) }
    }

    override suspend fun getReviewById(reviewId: String): Result<Review?> = runCatching {
        if (reviewId.isBlank()) return@runCatching null
        val feed = reviewFeedById()[reviewId] ?: return@runCatching null
        reviewRows().firstOrNull { it.id == reviewId }?.toDomain(feed)
    }

    override suspend fun getMyReview(menuId: String): Result<Review?> = runCatching {
        val authorId = client.auth.currentUserOrNull()?.id ?: return@runCatching null
        if (menuId.isBlank()) return@runCatching null
        val row = reviewRows().firstOrNull {
            it.menuId == menuId && it.authorId == authorId
        } ?: return@runCatching null
        val feed = reviewFeedById()[row.id] ?: return@runCatching null
        row.toDomain(feed)
    }

    override suspend fun submitReview(review: Review): Result<Unit> = runCatching {
        val menuId = review.menuId.takeIf { it.isNotBlank() }
            ?: throw UserFacingException("Pilih menu terlebih dahulu.")
        client.from(REVIEWS_TABLE).insert(
            ReviewWriteDto(
                menuId = menuId,
                authorId = currentAuthorId(),
                stars = review.stars.coerceIn(1, 5),
                comment = review.comment.trim(),
            ),
        )
        Unit
    }

    override suspend fun updateReview(review: Review): Result<Unit> = runCatching {
        if (review.id.isBlank()) throw UserFacingException("Ulasan tidak ditemukan.")
        client.from(REVIEWS_TABLE).update(
            ReviewUpdateDto(
                stars = review.stars.coerceIn(1, 5),
                comment = review.comment.trim(),
            ),
        ) {
            filter {
                eq("id", review.id)
                eq("author_id", currentAuthorId())
            }
        }
        Unit
    }

    override suspend fun deleteReview(reviewId: String): Result<Unit> = runCatching {
        if (reviewId.isBlank()) throw UserFacingException("Ulasan tidak ditemukan.")
        client.from(REVIEWS_TABLE).delete {
            filter {
                eq("id", reviewId)
                eq("author_id", currentAuthorId())
            }
        }
        Unit
    }

    private fun currentAuthorId(): String =
        client.auth.currentUserOrNull()?.id
            ?: throw UserFacingException("Silakan login terlebih dahulu untuk mengelola ulasan.")

    private suspend fun reviewFeedById(): Map<String, ReviewFeedDto> =
        client.from(REVIEW_VIEW)
            .select()
            .decodeList<ReviewFeedDto>()
            .associateBy { it.id }

    private suspend fun reviewRows(): List<ReviewRowDto> =
        client.from(REVIEWS_TABLE)
            .select()
            .decodeList<ReviewRowDto>()

    private companion object {
        const val REVIEW_VIEW = "review_feed"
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
)

@Serializable
private data class ReviewRowDto(
    val id: String,
    @SerialName("menu_id") val menuId: String,
    @SerialName("author_id") val authorId: String? = null,
) {
    fun toDomain(feed: ReviewFeedDto) = Review(
        id = id,
        menuId = menuId,
        dish = feed.dish,
        author = feed.author,
        stars = feed.stars,
        comment = feed.comment,
    )
}

@Serializable
private data class ReviewWriteDto(
    @SerialName("menu_id") val menuId: String,
    @SerialName("author_id") val authorId: String,
    val stars: Int,
    val comment: String,
)

@Serializable
private data class ReviewUpdateDto(
    val stars: Int,
    val comment: String,
)
