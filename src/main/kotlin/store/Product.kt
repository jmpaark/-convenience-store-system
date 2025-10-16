package store

import java.time.LocalDate

enum class ProductCategory { SNACK, BEVERAGE, FOOD }

/** Phase 1: 기본 상품 클래스 */
data class Product(
    val name: String,
    val price: Int,
    val category: ProductCategory,
    var stock: Int,
    val safetyStock: Int,
    val expiresAt: LocalDate? = null,
) {
    val initialStock: Int = stock
    var soldToday: Int = 0
    fun daysUntilExpiry(today: LocalDate = LocalDate.now()): Long? =
        expiresAt?.let { java.time.temporal.ChronoUnit.DAYS.between(today, it) }
}
