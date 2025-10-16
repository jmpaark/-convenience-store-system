package store

import java.time.LocalDate
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

class InventoryManager(
    private val stockThreshold: Double,
    private val expiryWarningDays: Long,
    private val discountPolicy: Map<Double, Int>,
    private val categoryMargin: Map<ProductCategory, Double> = mapOf(
        ProductCategory.SNACK to 0.35,
        ProductCategory.BEVERAGE to 0.25,
        ProductCategory.FOOD to 0.30,
    ),
) {
    private val products = mutableMapOf<String, Product>()
    private val today = LocalDate.now()

    fun addAll(list: List<Product>) { list.forEach { products[it.name] = it } }

    fun applySales(sales: Map<String, Int>) {
        sales.forEach { (name, qty) ->
            val p = products[name] ?: return@forEach
            val sell = min(qty, p.stock)
            p.stock -= sell
            p.soldToday += sell
        }
    }

    data class LowStock(val name: String, val left: Int, val min: Int)
    fun lowStockItems(): List<LowStock> =
        products.values
            .filter {
                it.stock <= it.safetyStock ||
                it.stock <= ceil(it.initialStock * stockThreshold).toInt()
            }
            .sortedBy { it.stock }
            .map { LowStock(it.name, it.stock, it.safetyStock) }

    data class ExpirySoon(val name: String, val daysLeft: Long, val suggestedDiscount: Int)
    fun expiryWarnings(): List<ExpirySoon> =
        products.values.mapNotNull { p ->
            val d = p.daysUntilExpiry(today) ?: return@mapNotNull null
            if (d <= expiryWarningDays)
                ExpirySoon(p.name, d, discountRateByDaysLeft(d, discountPolicy))
            else null
        }.sortedBy { it.daysLeft }

    data class Line(
        val name: String,
        val unitPrice: Int,
        val sold: Int,
        val revenue: Int,
        val estCost: Int,
        val profit: Int,
        val category: ProductCategory
    )

    data class Summary(
        val lines: List<Line>,
        val totalSold: Int,
        val revenue: Int,
        val estCost: Int,
        val profit: Int,
        val avgMargin: Double
    )

    fun summarize(): Summary {
        val lines = products.values.map { p ->
            val sold = p.soldToday
            val revenue = p.price * sold
            val margin = categoryMargin[p.category] ?: 0.30
            val estCost = (revenue * (1 - margin)).toInt()
            val profit = revenue - estCost
            Line(p.name, p.price, sold, revenue, estCost, profit, p.category)
        }
        val totalSold = lines.sumOf { it.sold }
        val revenue = lines.sumOf { it.revenue }
        val estCost = lines.sumOf { it.estCost }
        val profit = lines.sumOf { it.profit }
        val avgMargin = if (revenue == 0) 0.0 else profit.toDouble() / revenue
        return Summary(lines.sortedByDescending { it.sold }, totalSold, revenue, estCost, profit, avgMargin)
    }

    fun topN(n: Int) = summarize().lines.take(n)
    fun slowN(n: Int) = summarize().lines.sortedBy { it.sold }.take(n)

    data class RestockPlan(val name: String, val recommendQty: Int, val reason: String)
    fun restockPlan(): List<RestockPlan> {
        val sum = summarize()
        val avgSold = max(1, sum.totalSold / max(1, products.size))
        return products.values.mapNotNull { p ->
            val needSafe = max(0, p.safetyStock - p.stock)
            val extraForFast = if (p.soldToday >= avgSold) (p.soldToday * 2) else 0
            val qty = needSafe + extraForFast
            if (qty > 0) RestockPlan(p.name, qty, if (extraForFast > 0) "빠른 판매 대응" else "안전재고 보충") else null
        }.sortedByDescending { it.recommendQty }
    }

    fun comboSuggestions(): List<Combo> {
        val has = products.keys
        val combos = mutableListOf<Combo>()
        if (has.containsAll(listOf("삼각김밥", "컵라면", "콜라 500ml"))) {
            combos += Combo("점심 베이직 세트", listOf("삼각김밥", "컵라면", "콜라 500ml"), 10)
        }
        if (has.containsAll(listOf("햄버거", "콜라 500ml"))) {
            combos += Combo("버거&콜라 세트", listOf("햄버거", "콜라 500ml"), 8)
        }
        return combos
    }

    fun buildReport(): String {
        val sb = StringBuilder()
        val sum = summarize()
        fun line(t: String) = sb.appendLine(t)
        fun bullet(t: String) = sb.appendLine("  • $t")

        line("=== 24시간 학교 편의점 스마트 재고 관리 시스템 ===")
        line("")

        line("🧯 긴급 재고 경고 (기준: 재고 ${(stockThreshold*100).toInt()}% 이하 또는 안전재고 미만)")
        val lows = lowStockItems()
        if (lows.isEmpty()) bullet("저재고 품목 없음 ✅")
        else lows.forEach { bullet("${it.name}: 남은 ${it.left}개 (안전재고 ${it.min}개)") }
        line("")

        line("⏰ 유통기한 임박 (기준: D-$expiryWarningDays 이내)")
        val exps = expiryWarnings()
        if (exps.isEmpty()) bullet("임박 품목 없음 ✅")
        else exps.forEach {
            val disc = if (it.suggestedDiscount > 0) " → 권장 할인 ${it.suggestedDiscount}%" else ""
            bullet("${it.name}: D-${it.daysLeft}$disc")
        }
        line("")

        line("🏆 오늘의 베스트 TOP 5")
        topN(5).forEachIndexed { i, l -> bullet("${i + 1}위: ${l.name} (${l.sold}개, 단가 ${l.unitPrice.asWon()})") }
        line("")

        line("🐢 느린 품목 3")
        slowN(3).forEach { bullet("${it.name} (${it.sold}개)") }
        line("")

        line("💰 매출 요약")
        bullet("총 판매 수량: ${sum.totalSold}개")
        bullet("총 매출: ${sum.revenue.asWon()}")
        bullet("예상 원가: ${sum.estCost.asWon()}")
        bullet("예상 순이익: ${sum.profit.asWon()}")
        bullet("평균 마진율: ${sum.avgMargin.asPercent()}")
        line("")

        line("📦 재입고 추천")
        val plan = restockPlan()
        if (plan.isEmpty()) bullet("재입고 필요 없음 ✅")
        else plan.forEach { bullet("${it.name}: ${it.recommendQty}개 (${it.reason})") }
        line("")

        line("🧃🥪 세트/번들 제안")
        val combos = comboSuggestions()
        if (combos.isEmpty()) bullet("추천 세트 없음")
        else combos.forEach { bullet("${it.name} – ${it.items.joinToString(" + ")} (${it.discountPercent}% 할인)") }
        line("")

        line("📋 상세 판매 내역")
        sum.lines.forEach {
            bullet("${it.name.padEnd(12)} | ${it.sold}개 | 매출 ${it.revenue.asWon()} | 추정원가 ${it.estCost.asWon()} | 이익 ${it.profit.asWon()}")
        }

        return sb.toString()
    }
}
