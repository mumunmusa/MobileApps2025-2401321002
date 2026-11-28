package bg.uni_plovdiv.fmi.tapetransfer.fakes

import bg.uni_plovdiv.fmi.tapetransfer.data.local.dao.TapeOrderDao
import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.OrderStatus
import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.TapeOrderEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeTapeOrderDao : TapeOrderDao {

    private val orders = MutableStateFlow<List<TapeOrderEntity>>(emptyList())
    private var nextId = 1

    override suspend fun insert(order: TapeOrderEntity): Long {
        val saved = order.copy(id = nextId++)
        orders.value = orders.value + saved
        return saved.id.toLong()
    }

    override suspend fun update(order: TapeOrderEntity) {
        orders.value = orders.value.map { if (it.id == order.id) order else it }
    }

    override suspend fun delete(order: TapeOrderEntity) {
        orders.value = orders.value.filter { it.id != order.id }
    }

    override fun getAllOrders(): Flow<List<TapeOrderEntity>> =
        orders.map { list -> list.sortedByDescending { it.createdAt } }

    override fun getOrdersByStatus(status: OrderStatus): Flow<List<TapeOrderEntity>> =
        orders.map { list -> list.filter { it.status == status } }

    override fun getOrderById(id: Int): Flow<TapeOrderEntity?> =
        orders.map { list -> list.find { it.id == id } }
}
