package bg.uni_plovdiv.fmi.tapetransfer.ui

import bg.uni_plovdiv.fmi.tapetransfer.MainDispatcherRule
import bg.uni_plovdiv.fmi.tapetransfer.R
import bg.uni_plovdiv.fmi.tapetransfer.data.repository.AuthRepository
import bg.uni_plovdiv.fmi.tapetransfer.data.session.SessionManager
import bg.uni_plovdiv.fmi.tapetransfer.fakes.FakeDataStore
import bg.uni_plovdiv.fmi.tapetransfer.fakes.FakeUserDao
import bg.uni_plovdiv.fmi.tapetransfer.ui.login.LoginViewModel
import bg.uni_plovdiv.fmi.tapetransfer.ui.register.RegisterViewModel
import bg.uni_plovdiv.fmi.tapetransfer.util.PasswordHasher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AuthViewModelsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository = AuthRepository(FakeUserDao(), PasswordHasher(), SessionManager(FakeDataStore()))

    @Test
    fun login_withoutSession_showsForm() = runTest {
        val viewModel = LoginViewModel(authRepository)

        val state = viewModel.uiState.first { !it.isCheckingSession }

        assertFalse(state.isLoggedIn)
    }

    @Test
    fun login_withSavedSession_skipsForm() = runTest {
        authRepository.seedDefaultUsersIfNeeded()
        authRepository.login("admin", "Admin123")

        val viewModel = LoginViewModel(authRepository)

        assertTrue(viewModel.uiState.first { !it.isCheckingSession }.isLoggedIn)
    }

    @Test
    fun login_emptyFields_showsError() {
        val viewModel = LoginViewModel(authRepository)

        viewModel.login("", "")

        assertEquals(R.string.error_empty_fields, viewModel.uiState.value.errorMessage)
    }

    @Test
    fun login_correctPassword_logsIn() = runTest {
        authRepository.seedDefaultUsersIfNeeded()
        val viewModel = LoginViewModel(authRepository)

        viewModel.login("admin", "Admin123")
        val state = viewModel.uiState.first { !it.isLoading }

        assertTrue(state.isLoggedIn)

        viewModel.onNavigatedToDashboard()
        assertFalse(viewModel.uiState.value.isLoggedIn)
    }

    @Test
    fun login_wrongPassword_showsError() = runTest {
        authRepository.seedDefaultUsersIfNeeded()
        val viewModel = LoginViewModel(authRepository)

        viewModel.login("admin", "wrong1")
        val state = viewModel.uiState.first { !it.isLoading }

        assertEquals(R.string.error_invalid_credentials, state.errorMessage)
    }

    @Test
    fun login_notApproved_showsError() = runTest {
        authRepository.register("ivan", "Иван", "Ivan123")
        val viewModel = LoginViewModel(authRepository)

        viewModel.login("ivan", "Ivan123")
        val state = viewModel.uiState.first { !it.isLoading }

        assertEquals(R.string.error_not_approved, state.errorMessage)
    }

    @Test
    fun register_validatesBeforeSaving() {
        val viewModel = RegisterViewModel(authRepository)

        viewModel.register("", "ivan", "Ivan123", "Ivan123")
        assertEquals(R.string.error_empty_fields, viewModel.uiState.value.errorMessage)

        viewModel.register("Иван", "ivan", "Ivan123", "Ivan999")
        assertEquals(R.string.error_passwords_mismatch, viewModel.uiState.value.errorMessage)
    }

    @Test
    fun register_success() = runTest {
        val viewModel = RegisterViewModel(authRepository)

        viewModel.register("Иван", "ivan", "Ivan123", "Ivan123")
        val state = viewModel.uiState.first { !it.isLoading }

        assertTrue(state.isRegistered)
    }

    @Test
    fun register_errorsFromRepository() = runTest {
        val viewModel = RegisterViewModel(authRepository)

        viewModel.register("Иван", "iv", "Ivan123", "Ivan123")
        assertEquals(R.string.error_invalid_username, viewModel.uiState.first { !it.isLoading }.errorMessage)

        viewModel.register("Иван", "ivan", "abc", "abc")
        assertEquals(R.string.error_invalid_password, viewModel.uiState.first { !it.isLoading }.errorMessage)

        viewModel.register("Иван", "ivan", "Ivan123", "Ivan123")
        viewModel.uiState.first { !it.isLoading }
        viewModel.register("Друг", "ivan", "Ivan123", "Ivan123")
        assertEquals(R.string.error_username_taken, viewModel.uiState.first { !it.isLoading }.errorMessage)
    }
}
