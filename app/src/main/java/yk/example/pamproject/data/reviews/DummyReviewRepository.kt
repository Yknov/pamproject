package yk.example.pamproject.data.reviews

import yk.example.pamproject.domain.reviews.model.Review
import yk.example.pamproject.domain.reviews.repository.ReviewRepository

class DummyReviewRepository : ReviewRepository {

    private val reviews = dummyReviews.toMutableList()

    override suspend fun getReviews(menuId: String): Result<List<Review>> = runCatching {
        if (menuId.isBlank()) reviews.toList() else reviews.filter { it.menuId == menuId }
    }

    override suspend fun getReviewById(reviewId: String): Result<Review?> = runCatching {
        reviews.firstOrNull { it.id == reviewId }
    }

    override suspend fun getMyReview(menuId: String): Result<Review?> = runCatching {
        reviews.firstOrNull { it.menuId == menuId && it.author == DUMMY_AUTHOR }
    }

    override suspend fun submitReview(review: Review): Result<Unit> = runCatching {
        reviews.add(
            review.copy(
                id = (reviews.size + 1).toString(),
                author = DUMMY_AUTHOR,
            ),
        )
        Unit
    }

    override suspend fun updateReview(review: Review): Result<Unit> = runCatching {
        val index = reviews.indexOfFirst { it.id == review.id && it.author == DUMMY_AUTHOR }
        if (index >= 0) reviews[index] = review.copy(author = DUMMY_AUTHOR)
        Unit
    }

    override suspend fun deleteReview(reviewId: String): Result<Unit> = runCatching {
        reviews.removeAll { it.id == reviewId && it.author == DUMMY_AUTHOR }
        Unit
    }

    companion object {
        private const val DUMMY_AUTHOR = "Pengguna CanteenKu"

        val dummyReviews: List<Review> = listOf(
            Review(
                id = "1",
                menuId = "1",
                dish = "Nasi ayam sambal matah",
                author = DUMMY_AUTHOR,
                stars = 5,
                comment = "Sambalnya segar dan porsinya pas.",
            ),
            Review(
                id = "2",
                menuId = "2",
                dish = "Mie ayam jamur",
                author = "Mahasiswa",
                stars = 4,
                comment = "Rasanya enak, pelayanannya cukup cepat.",
            ),
            Review(
                id = "3",
                menuId = "3",
                dish = "Es teh kampus",
                author = "Mahasiswa",
                stars = 5,
                comment = "Manisnya pas dan segar saat cuaca panas.",
            ),
        )
    }
}
