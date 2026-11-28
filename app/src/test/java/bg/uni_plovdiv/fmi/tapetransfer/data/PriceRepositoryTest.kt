package bg.uni_plovdiv.fmi.tapetransfer.data

import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.MediaType
import bg.uni_plovdiv.fmi.tapetransfer.data.repository.PriceRepository
import bg.uni_plovdiv.fmi.tapetransfer.fakes.FakePriceDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PriceRepositoryTest {

    private val repository = PriceRepository(FakePriceDao())

    @Test
    fun seed_createsPriceForEveryMediaType() = runTest {
        repository.seedDefaultsIfNeeded()

        val prices = repository.prices.first()

        assertEquals(MediaType.entries.size, prices.size)
        assertEquals(MediaType.VHS, prices.first().mediaType)
        assertEquals(2, repository.discounts.first().size)
    }

    @Test
    fun seed_doesNotOverwriteChangedPrices() = runTest {
        repository.seedDefaultsIfNeeded()
        val vhs = repository.prices.first().first { it.mediaType == MediaType.VHS }
        repository.updatePrice(vhs.copy(pricePerHour = 9.5))

        repository.seedDefaultsIfNeeded()

        val updated = repository.prices.first().first { it.mediaType == MediaType.VHS }
        assertEquals(9.5, updated.pricePerHour, 0.001)
    }

    @Test
    fun updateDiscount_changesPercent() = runTest {
        repository.seedDefaultsIfNeeded()
        val firstTier = repository.discounts.first().first()

        repository.updateDiscount(firstTier.copy(percent = 12))

        assertEquals(12, repository.discounts.first().first().percent)
    }
}
