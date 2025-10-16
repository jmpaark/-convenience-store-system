package store

/** Phase 3: 확장 구조 예시 - 세트/번들 */
data class Combo(
    val name: String,
    val items: List<String>,
    val discountPercent: Int = 10
)
