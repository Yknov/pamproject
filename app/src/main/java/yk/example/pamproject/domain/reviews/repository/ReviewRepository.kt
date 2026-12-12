package yk.example.pamproject.domain.reviews.repository

import yk.example.pamproject.domain.reviews.model.Review

interface ReviewRepository {
    suspend fun getReviews(menuId: String = ""): Result<List<Review>>
    suspend fun getReviewById(reviewId: String): Result<Review?>
    suspend fun getMyReview(menuId: String): Result<Review?>
    suspend fun submitReview(review: Review): Result<Unit>
    suspend fun updateReview(review: Review): Result<Unit>
    suspend fun deleteReview(reviewId: String): Result<Unit>
}
