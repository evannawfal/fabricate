package com.example.cpen321application.model

enum class ShopDepartment(val apiValue: String?, val label: String) {
    All(null, "All"),
    Mens("mens", "Men's"),
    Womens("womens", "Women's"),
}

/** An item from an online store, mirrors StoreItem in backend. */
data class StoreItem(
    val name: String,
    val price: String,
    val imageUrl: String,
    val link: String,
    val store: String,
    val reason: String,
    val pairsWith: List<ClothingItem>,
)

/** Why the back-end found a gap, mirrors GapKind in backend. */
enum class GapKind(val apiValue: String, val explanation: String) {
    Missing("missing", "Found because your closet has nothing in this category yet."),
    Balance(
        "balance",
        "Found because you have far more of one than the other, so some of your clothes have little to pair with.",
    ),
    Occasion("occasion", "Found because none of your clothes are in the style this occasion calls for."),
    Neutrals(
        "neutrals",
        "Found because almost all your clothes are neutral colours, like black, white, grey or beige. " +
            "Each outfit counted is this top with one of your bottoms and a pair of your shoes that match it.",
    ),
    Outfits(
        "outfits",
        "Found because it matches many of your clothes in colour and style. Each outfit counted is this " +
            "piece with one of your tops or bottoms and a pair of your shoes that match it.",
    ),
    ;

    companion object {
        fun fromApi(value: String): GapKind? = entries.firstOrNull { it.apiValue == value }
    }
}

/** A gap in the user's closet, and the closet items a piece that fills it would go with. */
data class Gap(val reason: String, val kind: GapKind?, val pairsWith: List<ClothingItem>)

data class Recommendations(val gaps: List<Gap>, val items: List<StoreItem>)

/** The store items that fill [gap], in the order the back-end ranked them. */
fun Recommendations.itemsFor(gap: Gap): List<StoreItem> = items.filter { it.reason == gap.reason }
