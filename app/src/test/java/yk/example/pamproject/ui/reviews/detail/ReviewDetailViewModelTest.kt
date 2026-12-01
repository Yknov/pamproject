package yk.example.pamproject.ui.reviews.detail

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import yk.example.pamproject.FakeReviewRepository
import yk.example.pamproject.MainDispatcherRule
import yk.example.pamproject.domain.reviews.model.Review

class ReviewDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: ReviewDetailViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    private fun review(id: String, author: String) = Review(
        id = id,
        menuId = "1",
        dish = "Nasi ayam",
        author = author,
        stars = 4,
        comment = "Enak",
    )

    @Test
    fun `my review can be edited`() = runTest {
        val mine = review("r1", FakeReviewRepository.DUMMY_AUTHOR)
        val repository = FakeReviewRepository(reviews = listOf(mine))
        viewModel = ReviewDetailViewModel(repository)

        viewModel.load("r1", "1")

        assertTrue(viewModel.uiState.value.isMine)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `other user review cannot be edited`() = runTest {
        val repository = FakeReviewRepository(reviews = listOf(review("r2", "Mahasiswa")))
        viewModel = ReviewDetailViewModel(repository)

        viewModel.load("r2", "1")

        assertFalse(viewModel.uiState.value.isMine)
    }
}
