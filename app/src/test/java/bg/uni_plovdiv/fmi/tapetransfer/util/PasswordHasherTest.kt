package bg.uni_plovdiv.fmi.tapetransfer.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    private val hasher = PasswordHasher()

    @Test
    fun correctPassword_isVerified() {
        val salt = hasher.generateSalt()
        val hash = hasher.hash("Admin123", salt)

        assertTrue(hasher.verify("Admin123", salt, hash))
    }

    @Test
    fun wrongPassword_isRejected() {
        val salt = hasher.generateSalt()
        val hash = hasher.hash("Admin123", salt)

        assertFalse(hasher.verify("admin123", salt, hash))
    }

    @Test
    fun samePassword_differentSalt_givesDifferentHash() {
        val first = hasher.hash("Admin123", hasher.generateSalt())
        val second = hasher.hash("Admin123", hasher.generateSalt())

        assertNotEquals(first, second)
    }

    @Test
    fun salt_has16BytesInHex() {
        assertEquals(32, hasher.generateSalt().length)
    }
}
