package bg.uni_plovdiv.fmi.tapetransfer.util

import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {

    @Test
    fun orderNumber_hasFourDigits() {
        assertEquals("№0007", Formatters.formatOrderNumber(7))
        assertEquals("№1234", Formatters.formatOrderNumber(1234))
    }

    @Test
    fun initials_fromFullName() {
        assertEquals("ИП", Formatters.formatInitials("Иван Петров"))
        assertEquals("И", Formatters.formatInitials("иван"))
        assertEquals("ИП", Formatters.formatInitials("  Иван   Петров  Георгиев "))
    }
}
