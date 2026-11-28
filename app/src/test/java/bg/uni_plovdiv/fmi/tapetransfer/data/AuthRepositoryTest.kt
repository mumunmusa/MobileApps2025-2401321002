package bg.uni_plovdiv.fmi.tapetransfer.data

import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.UserRole
import bg.uni_plovdiv.fmi.tapetransfer.data.repository.AuthRepository
import bg.uni_plovdiv.fmi.tapetransfer.data.repository.LoginResult
import bg.uni_plovdiv.fmi.tapetransfer.data.repository.RegisterResult
import bg.uni_plovdiv.fmi.tapetransfer.data.session.SessionManager
import bg.uni_plovdiv.fmi.tapetransfer.fakes.FakeDataStore
import bg.uni_plovdiv.fmi.tapetransfer.fakes.FakeUserDao
import bg.uni_plovdiv.fmi.tapetransfer.util.PasswordHasher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthRepositoryTest {

    private val userDao = FakeUserDao()
    private val repository = AuthRepository(userDao, PasswordHasher(), SessionManager(FakeDataStore()))

    @Test
    fun seed_createsAdminAndOperatorOnlyOnce() = runTest {
        repository.seedDefaultUsersIfNeeded()
        repository.seedDefaultUsersIfNeeded()

        assertEquals(2, userDao.count())
        assertEquals(UserRole.ADMIN, userDao.getByUsername("admin")?.role)
    }

    @Test
    fun login_withCorrectPassword_savesSession() = runTest {
        repository.seedDefaultUsersIfNeeded()

        val result = repository.login("admin", "Admin123")

        assertEquals(LoginResult.SUCCESS, result)
        assertEquals("admin", repository.getCurrentUser()?.username)
        assertTrue(repository.hasActiveSession())
    }

    @Test
    fun login_withWrongPassword_fails() = runTest {
        repository.seedDefaultUsersIfNeeded()

        assertEquals(LoginResult.INVALID_CREDENTIALS, repository.login("admin", "wrong1"))
        assertEquals(LoginResult.INVALID_CREDENTIALS, repository.login("nobody", "Admin123"))
        assertFalse(repository.hasActiveSession())
    }

    @Test
    fun newEmployee_needsApprovalBeforeLogin() = runTest {
        assertEquals(RegisterResult.SUCCESS, repository.register("ivan", "Иван", "Ivan123"))
        assertEquals(LoginResult.NOT_APPROVED, repository.login("ivan", "Ivan123"))

        val pending = repository.pendingUsers.first()
        assertEquals(1, pending.size)

        repository.approveUser(pending[0])

        assertEquals(LoginResult.SUCCESS, repository.login("ivan", "Ivan123"))
        assertEquals(UserRole.OPERATOR, repository.getCurrentUser()?.role)
    }

    @Test
    fun register_rejectsInvalidData() = runTest {
        repository.register("ivan", "Иван", "Ivan123")

        assertEquals(RegisterResult.INVALID_USERNAME, repository.register("iv", "Иван", "Ivan123"))
        assertEquals(RegisterResult.INVALID_PASSWORD, repository.register("petar", "Петър", "abc"))
        assertEquals(RegisterResult.USERNAME_TAKEN, repository.register("ivan", "Друг", "Ivan123"))
    }

    @Test
    fun logout_clearsSession() = runTest {
        repository.seedDefaultUsersIfNeeded()
        repository.login("admin", "Admin123")

        repository.logout()

        assertNull(repository.getCurrentUser())
        assertNull(repository.currentUser.first())
    }

    @Test
    fun deleteUser_removesEmployee() = runTest {
        repository.register("ivan", "Иван", "Ivan123")
        val ivan = userDao.getByUsername("ivan")!!

        repository.deleteUser(ivan)

        assertNull(userDao.getByUsername("ivan"))
        assertTrue(repository.approvedUsers.first().isEmpty())
    }
}
