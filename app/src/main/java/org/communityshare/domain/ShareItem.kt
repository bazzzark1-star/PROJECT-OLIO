package org.communityshare.domain

data class ShareItem(
    val id: String,
    val title: String,
    val description: String,
    val category: ItemCategory,
    val pickupNote: String,
    val location: String,
    val postedBy: String,
    val status: PickupStatus = PickupStatus.AVAILABLE,
    val impactKg: Double = 0.8
)

enum class ItemCategory(val label: String) {
    FOOD("Food"),
    HOME("Home & kitchen"),
    CLOTHING("Clothing"),
    BOOKS("Books"),
    GARDEN("Garden"),
    OTHER("Other")
}

enum class PickupStatus {
    AVAILABLE,
    CLAIMED
}

data class ImpactSummary(
    val itemsRescued: Int,
    val mealsShared: Int,
    val wastePreventedKg: Double
)
