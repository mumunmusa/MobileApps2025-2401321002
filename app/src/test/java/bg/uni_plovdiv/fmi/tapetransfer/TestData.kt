package bg.uni_plovdiv.fmi.tapetransfer

import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.MediaType
import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.OrderStatus
import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.OutputFormat
import bg.uni_plovdiv.fmi.tapetransfer.data.local.entity.TapeOrderEntity
import java.util.Calendar

object TestData {

    fun order(
        id: Int = 0,
        clientName: String = "Иван Петров",
        phone: String = "0888123456",
        price: Double = 10.0,
        status: OrderStatus = OrderStatus.PENDING,
        createdAt: Long = System.currentTimeMillis(),
        completedAt: Long? = null,
    ) = TapeOrderEntity(
        id = id,
        clientName = clientName,
        clientPhone = phone,
        mediaType = MediaType.VHS,
        outputFormat = OutputFormat.MP4,
        durationMinutes = 60,
        price = price,
        status = status,
        createdAt = createdAt,
        completedAt = completedAt,
    )

    fun date(year: Int, month: Int, day: Int): Long {
        val calendar = Calendar.getInstance()
        calendar.set(year, month, day, 12, 0, 0)
        return calendar.timeInMillis
    }
}
