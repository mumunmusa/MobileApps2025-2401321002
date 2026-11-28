package bg.uni_plovdiv.fmi.tapetransfer.ui

import androidx.lifecycle.SavedStateHandle
import bg.uni_plovdiv.fmi.tapetransfer.MainDispatcherRule
import bg.uni_plovdiv.fmi.tapetransfer.TestData
import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.OrderStatus
import bg.uni_plovdiv.fmi.tapetransfer.data.repository.AuthRepository
import bg.uni_plovdiv.fmi.tapetransfer.data.repository.TapeOrderRepository
import bg.uni_plovdiv.fmi.tapetransfer.data.session.SessionManager
import bg.uni_plovdiv.fmi.tapetransfer.fakes.FakeDataStore
import bg.uni_plovdiv.fmi.tapetransfer.fakes.FakeTapeOrderDao
import bg.uni_plovdiv.fmi.tapetransfer.fakes.FakeUserDao
import bg.uni_plovdiv.fmi.tapetransfer.ui.dashboard.DashboardViewModel
import bg.uni_plovdiv.fmi.tapetransfer.ui.detail.OrderDetailViewModel
import bg.uni_plovdiv.fmi.tapetransfer.ui.orders.OrdersListViewModel
import bg.uni_plovdiv.fmi.tapetransfer.ui.revenue.RevenueViewModel
import bg.uni_plovdiv.fmi.tapetransfer.util.PasswordHasher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OrderViewModelsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val orderRepository = TapeOrderRepository(FakeTapeOrderDao())
    private val authRepository = AuthRepository(FakeUserDao(), PasswordHasher(), SessionManager(FakeDataStore()))

    private suspend fun addSampleOrders() {
        orderRepository.add(TestData.order(clientName = "Чакаща", price = 10.0, status = OrderStatus.PENDING))
        orderRepository.add(TestData.order(clientName = "В процес", price = 20.0, status = OrderStatus.IN_PROGRESS))
        orderRepository.add(
            TestData.order(
                clientName = "Готова",
                price = 30.0,
                status = OrderStatus.DONE,
                completedAt = System.currentTimeMillis(),
            ),
        )
    }

    @Test
    fun dashboard_countsOrdersAndFilters() = runTest {
        addSampleOrders()
        val viewModel = DashboardViewModel(orderRepository, authRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val state = viewModel.uiState.first { it.orders.size == 3 }
        assertEquals(2, state.activeCount)
        assertEquals(1, state.pendingCount)
        assertEquals(1, state.inProgressCount)
        assertEquals(1, state.doneCount)
        assertEquals(30.0, state.monthRevenue, 0.001)
        assertEquals(3, state.orders.size)

        viewModel.selectFilter(OrderStatus.DONE)
        val filtered = viewModel.uiState.first { it.selectedFilter == OrderStatus.DONE }

        assertEquals(1, filtered.orders.size)
    }

    @Test
    fun dashboard_showsUserNameAndMovesStatus() = runTest {
        authRepository.seedDefaultUsersIfNeeded()
        authRepository.login("admin", "Admin123")
        val id = orderRepository.add(TestData.order(status = OrderStatus.PENDING)).toInt()
        val viewModel = DashboardViewModel(orderRepository, authRepository)

        assertEquals("Администратор", viewModel.userName.first { it.isNotEmpty() })
        assertTrue(viewModel.orderExists(id))
        assertFalse(viewModel.orderExists(999))

        viewModel.moveToNextStatus(orderRepository.orderById(id).first()!!)

        assertEquals(OrderStatus.IN_PROGRESS, orderRepository.orderById(id).first()?.status)
    }

    @Test
    fun revenue_sumsOnlyDoneOrders() = runTest {
        addSampleOrders()
        val viewModel = RevenueViewModel(orderRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val state = viewModel.uiState.first { it.months.isNotEmpty() }
        assertEquals(30.0, state.monthTotal, 0.001)
        assertEquals(30.0, state.yearTotal, 0.001)
        assertEquals(30.0, state.allTotal, 0.001)
        assertEquals(1, state.months.size)
    }

    @Test
    fun ordersList_showsActiveOrDone() = runTest {
        addSampleOrders()
        val active = OrdersListViewModel(orderRepository, SavedStateHandle(mapOf("showDone" to false)))
        val done = OrdersListViewModel(orderRepository, SavedStateHandle(mapOf("showDone" to true)))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { active.orders.collect {} }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { done.orders.collect {} }

        val activeOrders = active.orders.first { it.size == 2 }
        assertEquals(1, done.orders.first { it.isNotEmpty() }.size)

        active.moveToNextStatus(activeOrders.first { it.status == OrderStatus.IN_PROGRESS })

        assertEquals(1, active.orders.first { it.size == 1 }.size)
        assertEquals(2, done.orders.first { it.size == 2 }.size)
    }

    @Test
    fun detail_loadsMovesAndDeletesOrder() = runTest {
        authRepository.seedDefaultUsersIfNeeded()
        authRepository.login("admin", "Admin123")
        val admin = authRepository.getCurrentUser()!!
        val id = orderRepository.add(TestData.order(status = OrderStatus.PENDING).copy(createdByUserId = admin.id)).toInt()
        val viewModel = OrderDetailViewModel(orderRepository, authRepository, SavedStateHandle(mapOf("orderId" to id)))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.order.collect {} }

        assertTrue(viewModel.isAdmin.first { it })
        viewModel.loadAcceptedBy(admin.id)
        assertEquals("Администратор", viewModel.acceptedBy.first { it != null })

        viewModel.order.first { it != null }
        viewModel.moveToNextStatus()
        assertEquals(OrderStatus.IN_PROGRESS, viewModel.order.first { it?.status == OrderStatus.IN_PROGRESS }?.status)

        viewModel.deleteOrder()
        assertTrue(viewModel.isDeleted.first { it })
        assertNull(orderRepository.orderById(id).first())
    }
}
