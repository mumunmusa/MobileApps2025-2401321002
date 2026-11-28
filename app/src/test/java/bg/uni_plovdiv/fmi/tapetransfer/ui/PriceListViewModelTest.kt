package bg.uni_plovdiv.fmi.tapetransfer.ui

import bg.uni_plovdiv.fmi.tapetransfer.MainDispatcherRule
import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.MediaType
import bg.uni_plovdiv.fmi.tapetransfer.data.repository.AuthRepository
import bg.uni_plovdiv.fmi.tapetransfer.data.repository.PriceRepository
import bg.uni_plovdiv.fmi.tapetransfer.data.session.SessionManager
import bg.uni_plovdiv.fmi.tapetransfer.fakes.FakeDataStore
import bg.uni_plovdiv.fmi.tapetransfer.fakes.FakePriceDao
import bg.uni_plovdiv.fmi.tapetransfer.fakes.FakeUserDao
import bg.uni_plovdiv.fmi.tapetransfer.ui.prices.PriceListViewModel
import bg.uni_plovdiv.fmi.tapetransfer.util.PasswordHasher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PriceListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val priceRepository = PriceRepository(FakePriceDao())
    private val authRepository = AuthRepository(FakeUserDao(), PasswordHasher(), SessionManager(FakeDataStore()))

    @Test
    fun admin_seesEditRights() = runTest {
        priceRepository.seedDefaultsIfNeeded()
        authRepository.seedDefaultUsersIfNeeded()
        authRepository.login("admin", "Admin123")
        val viewModel = PriceListViewModel(priceRepository, authRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val state = viewModel.uiState.value
        assertTrue(state.isAdmin)
        assertEquals(MediaType.entries.size, state.prices.size)
    }

    @Test
    fun operator_cannotEdit() = runTest {
        authRepository.seedDefaultUsersIfNeeded()
        authRepository.login("operator", "Oper123")
        val viewModel = PriceListViewModel(priceRepository, authRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertFalse(viewModel.uiState.value.isAdmin)
    }

    @Test
    fun updatePrice_validatesValue() = runTest {
        priceRepository.seedDefaultsIfNeeded()
        val viewModel = PriceListViewModel(priceRepository, authRepository)
        val vhs = priceRepository.prices.first().first { it.mediaType == MediaType.VHS }

        assertFalse(viewModel.updatePrice(vhs, "0"))
        assertFalse(viewModel.updatePrice(vhs, "abc"))
        assertTrue(viewModel.updatePrice(vhs, "9,50"))

        val updated = priceRepository.prices.first().first { it.mediaType == MediaType.VHS }
        assertEquals(9.5, updated.pricePerHour, 0.001)
    }

    @Test
    fun updateDiscount_validatesPercent() = runTest {
        priceRepository.seedDefaultsIfNeeded()
        val viewModel = PriceListViewModel(priceRepository, authRepository)
        val tier = priceRepository.discounts.first().first()

        assertFalse(viewModel.updateDiscount(tier, "95"))
        assertTrue(viewModel.updateDiscount(tier, "12"))

        assertEquals(12, priceRepository.discounts.first().first().percent)
    }
}
