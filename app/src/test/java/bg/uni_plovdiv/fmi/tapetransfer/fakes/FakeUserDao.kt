package bg.uni_plovdiv.fmi.tapetransfer.fakes

import bg.uni_plovdiv.fmi.tapetransfer.data.local.dao.UserDao
import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeUserDao : UserDao {

    private val users = MutableStateFlow<List<UserEntity>>(emptyList())
    private var nextId = 1

    override suspend fun insert(user: UserEntity): Long {
        val saved = user.copy(id = nextId++)
        users.value = users.value + saved
        return saved.id.toLong()
    }

    override suspend fun update(user: UserEntity) {
        users.value = users.value.map { if (it.id == user.id) user else it }
    }

    override suspend fun delete(user: UserEntity) {
        users.value = users.value.filter { it.id != user.id }
    }

    override suspend fun getByUsername(username: String): UserEntity? =
        users.value.find { it.username == username }

    override fun observeById(id: Int): Flow<UserEntity?> =
        users.map { list -> list.find { it.id == id } }

    override fun observePendingUsers(): Flow<List<UserEntity>> =
        users.map { list -> list.filter { !it.isApproved } }

    override fun observeApprovedUsers(): Flow<List<UserEntity>> =
        users.map { list -> list.filter { it.isApproved } }

    override suspend fun count(): Int = users.value.size
}
