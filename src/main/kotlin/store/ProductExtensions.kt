package store

import kotlin.math.roundToInt

fun Int.asWon(): String = "₩" + "%,d".format(this)
fun Double.asPercent(): String = "%.1f%%".format(this * 100)

/** 유통기한 남은 일수 -> 권장 할인율 계산 */
fun discountRateByDaysLeft(daysLeft: Long?, policy: Map<Double, Int>): Int {
    if (daysLeft == null) return 0
    val scaled = when {
        daysLeft <= 0 -> 1.0
        daysLeft <= 1 -> 0.9
        daysLeft <= 2 -> 0.7
        daysLeft <= 3 -> 0.5
        daysLeft <= 5 -> 0.3
        else -> 0.0
    }
    val key = policy.keys.sorted().lastOrNull { scaled >= it } ?: 0.0
    return policy[key] ?: 0
}

fun discountedPrice(price: Int, ratePercent: Int): Int =
    (price * (1 - ratePercent / 100.0)).roundToInt()
