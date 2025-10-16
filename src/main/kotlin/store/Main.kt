package store

import java.time.LocalDate

fun main() {
    val products = listOf(
        Product("새우깡", 1500, ProductCategory.SNACK,     30,  5, null),
        Product("콜라 500ml", 1000, ProductCategory.BEVERAGE, 50, 25, null),
        Product("김치찌개 도시락", 5500, ProductCategory.FOOD, 20,  3, LocalDate.now().plusDays(2)),
        Product("햄버거", 2500, ProductCategory.FOOD,     15, 12, LocalDate.now().plusDays(1)),
        Product("부리또", 2000, ProductCategory.FOOD,     10,  2, LocalDate.now().plusDays(1)),
        Product("쥬시 주스", 1200, ProductCategory.BEVERAGE, 25,  8, null),
        Product("랄라 스낵", 3000, ProductCategory.SNACK,   12,  3, LocalDate.now().plusDays(1)),
        Product("떡볶이", 4500, ProductCategory.FOOD,     40, 45, LocalDate.now().plusDays(30)),
        Product("삼각김밥", 1800, ProductCategory.FOOD,    35, 10, LocalDate.now().plusDays(1)),
        Product("컵라면", 1500, ProductCategory.FOOD,     60, 15, null),
    )

    val todaysSales = mapOf(
        "새우깡" to 15,
        "콜라 500ml" to 12,
        "햄버거" to 10,
        "랄라 스낵" to 8,
        "쥬시 주스" to 7,
        "컵라면" to 20,
        "삼각김밥" to 18,
        "부리또" to 2,
        "김치찌개 도시락" to 3
    )

    val stockThreshold = 0.3
    val expiryWarningDays = 3L
    val discountPolicy = mapOf(
        0.0 to 0, 0.3 to 30, 0.5 to 50, 0.7 to 70
    )

    val manager = InventoryManager(stockThreshold, expiryWarningDays, discountPolicy)
    manager.addAll(products)
    manager.applySales(todaysSales)

    println(manager.buildReport())
}
