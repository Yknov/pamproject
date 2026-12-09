package yk.example.pamproject.ui.session

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import yk.example.pamproject.FakeAuthRepository
import yk.example.pamproject.MainDispatcherRule
import yk.example.pamproject.domain.auth.model.UserSession
import yk.example.pamproject.domain.common.UserFacingException

class SessionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: SessionViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    @Test
    fun `init restores existing session and marks session checked`() = runTest {
        val session = UserSession(email = "admin@canteenku.test", name = "Admin", isAdmin = true)
        val repository = FakeAuthRepository(currentSessionResult = Result.success(session))

        viewModel = SessionViewModel(repository)

        assertEquals(session, viewModel.uiState.value.session)
        assertTrue(viewModel.uiState.value.isSessionChecked)
        assertTrue(viewModel.uiState.value.isAdmin)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `init failure exposes safe message instead of swallowing error`() = runTest {
        val repository = FakeAuthRepository(
            currentSessionResult = Result.failure(RuntimeException("Supabase Auth 500")),
        )

        viewModel = SessionViewModel(repository)

        assertEquals("Gagal memulihkan sesi login.", viewModel.uiState.value.errorMessage)
        assertTrue(viewModel.uiState.value.isSessionChecked)
    }

    @Test
    fun `user facing session error can be dismissed`() = runTest {
        val repository = FakeAuthRepository(
            currentSessionResult = Result.failure(UserFacingException("Sesi berakhir. Silakan masuk lagi.")),
        )
        viewModel = SessionViewModel(repository)
        assertEquals("Sesi berakhir. Silakan masuk lagi.", viewModel.uiState.value.errorMessage)

        viewModel.dismissError()

        assertNull(viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoggedIn)
    }

    @Test
    fun `logout clears session and signs out repository`() = runTest {
        val repository = FakeAuthRepository(
            currentSessionResult = Result.success(
                UserSession(email = "user@canteenku.test", name = "User", isAdmin = false),
            ),
        )
        viewModel = SessionViewModel(repository)

        viewModel.onLogout()

        assertNull(viewModel.uiState.value.session)
        assertTrue(repository.signOutCalled)
    }
}
