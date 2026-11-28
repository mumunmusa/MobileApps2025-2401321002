package bg.uni_plovdiv.fmi.tapetransfer.data

import bg.uni_plovdiv.fmi.tapetransfer.TestData
import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.OrderStatus
import bg.uni_plovdiv.fmi.tapetransfer.data.repository.RevenuePeriod
import bg.uni_plovdiv.fmi.tapetransfer.data.repository.TapeOrderRepository
import bg.uni_plovdiv.fmi.tapetransfer.fakes.FakeTapeOrderDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar

class TapeOrderRepositoryTest {

    private val repository = TapeOrderRepository(FakeTapeOrderDao())

    @Test
    fun nextStatus_goesPendingThenInProgressThenDone() {
        assertEquals(OrderStatus.IN_PROGRESS, TapeOrderRepository.nextStatus(OrderStatus.PENDING))
        assertEquals(OrderStatus.DONE, TapeOrderRepository.nextStatus(OrderStatus.IN_PROGRESS))
        assertNull(TapeOrderRepository.nextStatus(OrderStatus.DONE))
    }

    @Test
    fun summary_countsActiveAndSumsOnlyDoneOrders() {
        val orders = listOf(
            TestData.order(price = 10.0, status = OrderStatus.PENDING),
            TestData.order(price = 20.0, status = OrderStatus.IN_PROGRESS),
            TestData.order(price = 15.0, status = OrderStatus.DONE),
            TestData.order(price = 25.0, status = OrderStatus.DONE),
        )

        val summary = TapeOrderRepository.calculateSummary(orders)

        assertEquals(2, summary.activeCount)
        assertEquals(2, summary.doneCount)
        assertEquals(40.0, summary.totalRevenue, 0.001)
    }

    @Test
    fun summary_forMonth_ignoresOtherMonths() {
        val now = TestData.date(2026, Calendar.NOVEMBER, 20)
        val orders = listOf(
            TestData.order(price = 15.0, status = OrderStatus.DONE, completedAt = TestData.date(2026, Calendar.NOVEMBER, 3)),
            TestData.order(price = 30.0, status = OrderStatus.DONE, completedAt = TestData.date(2026, Calendar.OCTOBER, 3)),
            TestData.order(price = 50.0, status = OrderStatus.DONE, completedAt = TestData.date(2025, Calendar.NOVEMBER, 3)),
        )

        val month = TapeOrderRepository.calculateSummary(orders, RevenuePeriod.MONTH, now)
        val year = TapeOrderRepository.calculateSummary(orders, RevenuePeriod.YEAR, now)
        val all = TapeOrderRepository.calculateSummary(orders, RevenuePeriod.ALL, now)

        assertEquals(15.0, month.totalRevenue, 0.001)
        assertEquals(45.0, year.totalRevenue, 0.001)
        assertEquals(95.0, all.totalRevenue, 0.001)
    }

    @Test
    fun revenueByMonth_groupsAndSortsNewestFirst() {
        val orders = listOf(
            TestData.order(price = 10.0, status = OrderStatus.DONE, completedAt = TestData.date(2026, Calendar.OCTOBER, 1)),
            TestData.order(price = 20.0, status = OrderStatus.DONE, completedAt = TestData.date(2026, Calendar.NOVEMBER, 1)),
            TestData.order(price = 5.0, status = OrderStatus.DONE, completedAt = TestData.date(2026, Calendar.NOVEMBER, 15)),
            TestData.order(price = 99.0, status = OrderStatus.PENDING),
        )

        val months = TapeOrderRepository.revenueByMonth(orders)

        assertEquals(2, months.size)
        assertEquals(Calendar.NOVEMBER, months[0].month)
        assertEquals(2, months[0].orderCount)
        assertEquals(25.0, months[0].total, 0.001)
        assertEquals(Calendar.OCTOBER, months[1].month)
        assertEquals(10.0, months[1].total, 0.001)
    }

    @Test
    fun add_update_delete_workThroughDao() = runTest {
        val id = repository.add(TestData.order(clientName = "Нова")).toInt()
        val saved = repository.orderById(id).first()
        assertNotNull(saved)

        repository.update(saved!!.copy(clientName = "Променена"))
        assertEquals("Променена", repository.orderById(id).first()?.clientName)

        repository.delete(saved)
        assertNull(repository.orderById(id).first())
    }

    @Test
    fun moveToNextStatus_setsCompletedAtWhenDone() = runTest {
        val id = repository.add(TestData.order(status = OrderStatus.IN_PROGRESS)).toInt()
        val order = repository.orderById(id).first()!!

        repository.moveToNextStatus(order)

        val updated = repository.orderById(id).first()!!
        assertEquals(OrderStatus.DONE, updated.status)
        assertNotNull(updated.completedAt)
    }
}
