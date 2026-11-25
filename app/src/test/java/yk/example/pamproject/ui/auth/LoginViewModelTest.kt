package yk.example.pamproject.ui.auth

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import yk.example.pamproject.FakeAuthRepository
import yk.example.pamproject.MainDispatcherRule
import yk.example.pamproject.domain.auth.model.UserSession
import yk.example.pamproject.domain.common.UserFacingException

class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: LoginViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
    }

    @Test
    fun `login success emits navigate effect and clears submitting`() = runTest {
        val session = UserSession(email = "admin@canteenku.test", name = "Admin", isAdmin = true)
        val repository = FakeAuthRepository(signInResult = Result.success(session))
        viewModel = LoginViewModel(repository)
        viewModel.onEmailChange("admin@canteenku.test")
        viewModel.onPasswordChange("rahasia")

        viewModel.onLoginClick()

        assertEquals(false, viewModel.uiState.value.isSubmitting)
        assertEquals(LoginEffect.NavigateToHome(session), viewModel.effect.first())
    }

    @Test
    fun `login failure hides technical error message`() = runTest {
        val repository = FakeAuthRepository(
            signInResult = Result.failure(RuntimeException("HTTP 401: invalid api key")),
        )
        viewModel = LoginViewModel(repository)
        viewModel.onEmailChange("user@canteenku.test")
        viewModel.onPasswordChange("salah")

        viewModel.onLoginClick()

        assertEquals("Gagal masuk. Coba lagi.", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isSubmitting)
    }

    @Test
    fun `login failure shows user facing validation message`() = runTest {
        val repository = FakeAuthRepository(
            signInResult = Result.failure(UserFacingException("Email atau password salah.")),
        )
        viewModel = LoginViewModel(repository)
        viewModel.onEmailChange("user@canteenku.test")
        viewModel.onPasswordChange("salah")

        viewModel.onLoginClick()

        assertEquals("Email atau password salah.", viewModel.uiState.value.errorMessage)
        assertTrue(viewModel.uiState.value.errorMessage!!.isNotBlank())
    }
}
