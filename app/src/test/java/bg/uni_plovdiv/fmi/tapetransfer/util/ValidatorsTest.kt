package bg.uni_plovdiv.fmi.tapetransfer.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorsTest {

    @Test
    fun username() {
        assertTrue(Validators.isValidUsername("ivan"))
        assertTrue(Validators.isValidUsername("ivan_p.92"))
        assertFalse(Validators.isValidUsername("iv"))
        assertFalse(Validators.isValidUsername("иван"))
        assertFalse(Validators.isValidUsername("ivan petrov"))
    }

    @Test
    fun password() {
        assertTrue(Validators.isValidPassword("Admin123"))
        assertFalse(Validators.isValidPassword("abc12"))
        assertFalse(Validators.isValidPassword("abcdefgh"))
        assertFalse(Validators.isValidPassword("12345678"))
    }

    @Test
    fun clientName() {
        assertTrue(Validators.isValidClientName("Иван"))
        assertFalse(Validators.isValidClientName("   "))
    }

    @Test
    fun price() {
        assertTrue(Validators.isValidPrice(12.5))
        assertFalse(Validators.isValidPrice(0.0))
        assertFalse(Validators.isValidPrice(-5.0))
        assertFalse(Validators.isValidPrice(null))
    }

    @Test
    fun quantity() {
        assertTrue(Validators.isValidQuantity(1))
        assertTrue(Validators.isValidQuantity(999))
        assertFalse(Validators.isValidQuantity(0))
        assertFalse(Validators.isValidQuantity(1000))
        assertFalse(Validators.isValidQuantity(null))
    }

    @Test
    fun discount() {
        assertTrue(Validators.isValidDiscount(0))
        assertTrue(Validators.isValidDiscount(90))
        assertFalse(Validators.isValidDiscount(91))
        assertFalse(Validators.isValidDiscount(-1))
    }

    @Test
    fun duration() {
        assertTrue(Validators.isValidDuration(45))
        assertFalse(Validators.isValidDuration(0))
        assertFalse(Validators.isValidDuration(null))
    }

    @Test
    fun phone() {
        assertTrue(Validators.isValidPhone(""))
        assertTrue(Validators.isValidPhone("0888123456"))
        assertTrue(Validators.isValidPhone("+359 888 123 456"))
        assertFalse(Validators.isValidPhone("123"))
        assertFalse(Validators.isValidPhone("abc123456"))
    }
}
