package bg.uni_plovdiv.fmi.tapetransfer.util

import bg.uni_plovdiv.fmi.tapetransfer.TestData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QrCodeParserTest {

    @Test
    fun parsesOrderIdFromLabel() {
        val text = "TapeTransfer\n№0042\nИван Петров\nVHS -> MP4"

        assertEquals(42, QrCodeParser.parseOrderId(text))
    }

    @Test
    fun labelFromGenerator_canBeParsedBack() {
        val order = TestData.order(id = 7)
        val text = QrCodeGenerator.buildContent(order)

        assertEquals(7, QrCodeParser.parseOrderId(text))
    }

    @Test
    fun otherQrCode_returnsNull() {
        assertNull(QrCodeParser.parseOrderId("https://example.com"))
    }

    @Test
    fun missingNumber_returnsNull() {
        assertNull(QrCodeParser.parseOrderId("TapeTransfer\nИван Петров"))
    }

    @Test
    fun invalidNumber_returnsNull() {
        assertNull(QrCodeParser.parseOrderId("TapeTransfer\n№abc"))
    }

    @Test
    fun nullText_returnsNull() {
        assertNull(QrCodeParser.parseOrderId(null))
    }
}
