package bg.uni_plovdiv.fmi.tapetransfer.util

import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.DiscountEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class PriceCalculatorTest {

    private val discounts = listOf(
        DiscountEntity(minQuantity = 5, percent = 10),
        DiscountEntity(minQuantity = 10, percent = 15),
    )

    @Test
    fun startedHours_roundsUp() {
        assertEquals(1, PriceCalculator.startedHours(1))
        assertEquals(1, PriceCalculator.startedHours(60))
        assertEquals(2, PriceCalculator.startedHours(61))
        assertEquals(3, PriceCalculator.startedHours(180))
    }

    @Test
    fun discountFor_usesHighestMatchingTier() {
        assertEquals(0, PriceCalculator.discountFor(1, discounts))
        assertEquals(0, PriceCalculator.discountFor(4, discounts))
        assertEquals(10, PriceCalculator.discountFor(5, discounts))
        assertEquals(10, PriceCalculator.discountFor(9, discounts))
        assertEquals(15, PriceCalculator.discountFor(10, discounts))
        assertEquals(15, PriceCalculator.discountFor(50, discounts))
    }

    @Test
    fun discountFor_noTiers_returnsZero() {
        assertEquals(0, PriceCalculator.discountFor(20, emptyList()))
    }

    @Test
    fun calculate_withoutDiscount() {
        val quote = PriceCalculator.calculate(10.0, 90, 1, discounts)

        assertEquals(2, quote.hours)
        assertEquals(0, quote.discountPercent)
        assertEquals(20.0, quote.total, 0.001)
    }

    @Test
    fun calculate_withDiscount() {
        val quote = PriceCalculator.calculate(10.0, 90, 5, discounts)

        assertEquals(10, quote.discountPercent)
        assertEquals(18.0, quote.total, 0.001)
    }

    @Test
    fun calculate_roundsToCents() {
        val quote = PriceCalculator.calculate(8.33, 60, 10, discounts)

        assertEquals(7.08, quote.total, 0.001)
    }
}
