package yk.example.pamproject.ui.reviews.form

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import yk.example.pamproject.FakeCatalogRepository
import yk.example.pamproject.FakeReviewRepository
import yk.example.pamproject.MainDispatcherRule
import yk.example.pamproject.domain.catalog.model.Menu
import yk.example.pamproject.domain.reviews.model.Review

class ReviewFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: ReviewFormViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    private fun menu(id: String, name: String) = Menu(
        id = id,
        name = name,
        stand = "Warung Bu Rini",
        standId = "s1",
        price = "12000",
        category = "Makanan",
    )

    @Test
    fun `blank menu requires menu selection before submit`() = runTest {
        val reviews = FakeReviewRepository()
        viewModel = ReviewFormViewModel(
            reviews,
            FakeCatalogRepository(
                getMenusResult = Result.success(listOf(menu("1", "Nasi ayam"))),
            ),
        )

        viewModel.initialize("", "")

        assertEquals(listOf("Nasi ayam"), viewModel.uiState.value.menuOptions)
        assertEquals("", viewModel.uiState.value.dish)
        assertFalse(viewModel.uiState.value.canSubmit)
        viewModel.onSubmitClick()
        assertNull(reviews.submittedReview)
    }

    @Test
    fun `menu id from argument is preselected and locked`() = runTest {
        viewModel = ReviewFormViewModel(
            FakeReviewRepository(),
            FakeCatalogRepository(
                getMenusResult = Result.success(listOf(menu("1", "Nasi ayam"))),
            ),
        )

        viewModel.initialize("1", "")

        assertEquals("Nasi ayam", viewModel.uiState.value.dish)
        assertEquals("1", viewModel.uiState.value.menuId)
        assertTrue(viewModel.uiState.value.isMenuFixed)
        assertTrue(viewModel.uiState.value.canSubmit)
        viewModel.onDishChange("Es teh")
        assertEquals("Nasi ayam", viewModel.uiState.value.dish)
    }

    @Test
    fun `selected menu id is attached to submitted review`() = runTest {
        val reviews = FakeReviewRepository()
        viewModel = ReviewFormViewModel(
            reviews,
            FakeCatalogRepository(
                getMenusResult = Result.success(
                    listOf(menu("1", "Nasi ayam"), menu("2", "Es teh")),
                ),
            ),
        )
        viewModel.initialize("", "")
        viewModel.onDishChange("Es teh")
        viewModel.onCommentChange("Segar")

        viewModel.onSubmitClick()

        assertEquals("Es teh", reviews.submittedReview?.dish)
        assertEquals("2", reviews.submittedReview?.menuId)
        assertEquals(ReviewFormEffect.Submitted, viewModel.effect.first())
    }

    @Test
    fun `edit mode prefills review and updates instead of inserting`() = runTest {
        val existing = Review(
            id = "r1",
            menuId = "1",
            dish = "Nasi ayam",
            author = FakeReviewRepository.DUMMY_AUTHOR,
            stars = 5,
            comment = "Enak",
        )
        val reviews = FakeReviewRepository(reviews = listOf(existing))
        viewModel = ReviewFormViewModel(
            reviews,
            FakeCatalogRepository(
                getMenusResult = Result.success(listOf(menu("1", "Nasi ayam"))),
            ),
        )

        viewModel.initialize("1", "r1")

        assertEquals("r1", viewModel.uiState.value.reviewId)
        assertEquals("Nasi ayam", viewModel.uiState.value.dish)
        assertEquals(5, viewModel.uiState.value.rating)
        assertEquals("Enak", viewModel.uiState.value.comment)

        viewModel.onRatingChange(4)
        viewModel.onCommentChange("Lebih enak sekarang")
        viewModel.onSubmitClick()

        assertNull(reviews.submittedReview)
        assertEquals("r1", reviews.updatedReview?.id)
        assertEquals("1", reviews.updatedReview?.menuId)
        assertEquals(4, reviews.updatedReview?.stars)
        assertEquals("Lebih enak sekarang", reviews.updatedReview?.comment)
        assertEquals(ReviewFormEffect.Submitted, viewModel.effect.first())
    }
}
