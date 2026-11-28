package bg.uni_plovdiv.fmi.tapetransfer.ui

import androidx.lifecycle.SavedStateHandle
import bg.uni_plovdiv.fmi.tapetransfer.MainDispatcherRule
import bg.uni_plovdiv.fmi.tapetransfer.R
import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.MediaType
import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.OrderStatus
import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.OutputFormat
import bg.uni_plovdiv.fmi.tapetransfer.data.repository.AuthRepository
import bg.uni_plovdiv.fmi.tapetransfer.data.repository.PriceRepository
import bg.uni_plovdiv.fmi.tapetransfer.data.repository.TapeOrderRepository
import bg.uni_plovdiv.fmi.tapetransfer.data.session.SessionManager
import bg.uni_plovdiv.fmi.tapetransfer.fakes.FakeDataStore
import bg.uni_plovdiv.fmi.tapetransfer.fakes.FakePriceDao
import bg.uni_plovdiv.fmi.tapetransfer.fakes.FakeTapeOrderDao
import bg.uni_plovdiv.fmi.tapetransfer.fakes.FakeUserDao
import bg.uni_plovdiv.fmi.tapetransfer.ui.order.AddEditOrderViewModel
import bg.uni_plovdiv.fmi.tapetransfer.ui.order.OrderForm
import bg.uni_plovdiv.fmi.tapetransfer.util.PasswordHasher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddEditOrderViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val orderRepository = TapeOrderRepository(FakeTapeOrderDao())
    private val priceRepository = PriceRepository(FakePriceDao())
    private val authRepository = AuthRepository(FakeUserDao(), PasswordHasher(), SessionManager(FakeDataStore()))

    private lateinit var viewModel: AddEditOrderViewModel

    @Before
    fun setUp() = runTest {
        priceRepository.seedDefaultsIfNeeded()
        viewModel = AddEditOrderViewModel(orderRepository, authRepository, priceRepository, SavedStateHandle())
    }

    private fun form(
        clientName: String = "Иван Петров",
        quantity: String = "1",
        duration: String = "90",
        price: String = "20.00",
    ) = OrderForm(
        clientName = clientName,
        phone = "0888123456",
        mediaType = MediaType.S_VHS,
        outputFormat = OutputFormat.MP4,
        quantityText = quantity,
        durationText = duration,
        priceText = price,
        notes = "",
    )

    @Test
    fun newOrder_isNotEditMode() {
        assertFalse(viewModel.isEditMode)
    }

    @Test
    fun quote_usesPriceListAndDiscount() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.priceList.collect {} }

        val single = viewModel.calculateQuote(MediaType.S_VHS, "90", "1")
        val five = viewModel.calculateQuote(MediaType.S_VHS, "90", "5")

        assertEquals(20.0, single!!.total, 0.001)
        assertEquals(18.0, five!!.total, 0.001)
        assertEquals(10, five.discountPercent)
    }

    @Test
    fun quote_withoutMinutes_isNull() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.priceList.collect {} }

        assertNull(viewModel.calculateQuote(MediaType.VHS, "", "1"))
        assertNull(viewModel.calculateQuote(MediaType.VHS, "0", "1"))
    }

    @Test
    fun save_withEmptyFields_showsErrors() {
        viewModel.save(form(clientName = " ", quantity = "0", duration = "", price = "-1"))

        val state = viewModel.uiState.value
        assertEquals(R.string.error_client_required, state.clientNameError)
        assertEquals(R.string.error_quantity_invalid, state.quantityError)
        assertEquals(R.string.error_duration_invalid, state.durationError)
        assertEquals(R.string.error_price_invalid, state.priceError)
        assertFalse(state.isSaved)
    }

    @Test
    fun save_validForm_createsPendingOrder() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.priceList.collect {} }

        viewModel.save(form(quantity = "5", price = "18,00"))

        assertTrue(viewModel.uiState.value.isSaved)
        val saved = orderRepository.allOrders.first().single()
        assertEquals("Иван Петров", saved.clientName)
        assertEquals(5, saved.quantity)
        assertEquals(18.0, saved.price, 0.001)
        assertEquals(10, saved.discountPercent)
        assertEquals(OrderStatus.PENDING, saved.status)
        assertNotNull(saved.createdAt)
    }

    @Test
    fun save_manualPrice_hasNoDiscount() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.priceList.collect {} }

        viewModel.save(form(quantity = "5", price = "15"))

        val saved = orderRepository.allOrders.first().single()
        assertEquals(15.0, saved.price, 0.001)
        assertEquals(0, saved.discountPercent)
    }
}
