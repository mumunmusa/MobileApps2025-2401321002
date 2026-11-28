package bg.uni_plovdiv.fmi.tapetransfer.fakes

import bg.uni_plovdiv.fmi.tapetransfer.data.local.dao.PriceDao
import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.DiscountEntity
import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.PriceEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakePriceDao : PriceDao {

    private val prices = MutableStateFlow<List<PriceEntity>>(emptyList())
    private val discounts = MutableStateFlow<List<DiscountEntity>>(emptyList())

    override fun observePrices(): Flow<List<PriceEntity>> = prices

    override fun observeDiscounts(): Flow<List<DiscountEntity>> = discounts

    override suspend fun insertPrices(prices: List<PriceEntity>) {
        this.prices.value = prices
    }

    override suspend fun insertDiscounts(discounts: List<DiscountEntity>) {
        this.discounts.value = discounts.sortedBy { it.minQuantity }
    }

    override suspend fun updatePrice(price: PriceEntity) {
        prices.value = prices.value.map { if (it.mediaType == price.mediaType) price else it }
    }

    override suspend fun updateDiscount(discount: DiscountEntity) {
        discounts.value = discounts.value.map { if (it.minQuantity == discount.minQuantity) discount else it }
    }

    override suspend fun countPrices(): Int = prices.value.size
}
