package yk.example.pamproject.ui.reviews.list

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import yk.example.pamproject.FakeReviewRepository
import yk.example.pamproject.MainDispatcherRule
import yk.example.pamproject.domain.reviews.model.Review

class ReviewListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: ReviewListViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    private fun review(id: String, menuId: String, author: String = "Mahasiswa") = Review(
        id = id,
        menuId = menuId,
        dish = "Nasi ayam",
        author = author,
        stars = 4,
        comment = "Enak",
    )

    @Test
    fun `load filters reviews by menu id and detects my review`() = runTest {
        val mine = review("r1", "1", FakeReviewRepository.DUMMY_AUTHOR)
        val repository = FakeReviewRepository(
            reviews = listOf(mine, review("r2", "2")),
        )
        viewModel = ReviewListViewModel(repository)

        viewModel.load("1", "Nasi ayam")

        assertEquals("1", viewModel.uiState.value.menuId)
        assertEquals("Nasi ayam", viewModel.uiState.value.menuName)
        assertEquals(listOf("r1"), viewModel.uiState.value.reviews.map { it.id })
        assertEquals("r1", viewModel.uiState.value.myReview?.id)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `my review null allows writing a new review`() = runTest {
        val repository = FakeReviewRepository(reviews = listOf(review("r2", "2")))
        viewModel = ReviewListViewModel(repository)

        viewModel.load("1", "Nasi ayam")

        assertNull(viewModel.uiState.value.myReview)
    }

    @Test
    fun `delete removes my review and refreshes list`() = runTest {
        val mine = review("r1", "1", FakeReviewRepository.DUMMY_AUTHOR)
        val repository = FakeReviewRepository(reviews = listOf(mine, review("r3", "1")))
        viewModel = ReviewListViewModel(repository)
        viewModel.load("1", "Nasi ayam")
        assertNotNull(viewModel.uiState.value.myReview)

        viewModel.deleteReview()

        assertEquals("r1", repository.deletedReviewId)
        assertNull(viewModel.uiState.value.myReview)
        assertEquals(listOf("r3"), viewModel.uiState.value.reviews.map { it.id })
        assertFalse(viewModel.uiState.value.isDeleting)
        assertNull(viewModel.uiState.value.errorMessage)
    }
}
