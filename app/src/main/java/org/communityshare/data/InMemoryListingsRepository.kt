package org.communityshare.data

import org.communityshare.domain.ItemCategory
import org.communityshare.domain.ListingsRepository
import org.communityshare.domain.PickupStatus
import org.communityshare.domain.ShareItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryListingsRepository : ListingsRepository {
    private val mutableItems = MutableStateFlow(seedItems())
    override val items: StateFlow<List<ShareItem>> = mutableItems.asStateFlow()

    override suspend fun addItem(item: ShareItem) {
        synchronized(mutableItems) {
            mutableItems.value = listOf(item) + mutableItems.value
        }
    }

    override suspend fun updateItem(item: ShareItem): Boolean =
        synchronized(mutableItems) {
            val current = mutableItems.value
            val index = current.indexOfFirst { it.id == item.id }
            if (index < 0) {
                false
            } else {
                mutableItems.value = current.toMutableList().also { it[index] = item }
                true
            }
        }

    override suspend fun deleteItem(itemId: String): Boolean =
        synchronized(mutableItems) {
            val current = mutableItems.value
            val updated = current.filterNot { it.id == itemId }
            if (updated.size == current.size) {
                false
            } else {
                mutableItems.value = updated
                true
            }
        }

    override suspend fun claimItem(itemId: String): Boolean {
        return synchronized(mutableItems) {
            val current = mutableItems.value
            val index = current.indexOfFirst {
                it.id == itemId && it.status == PickupStatus.AVAILABLE
            }
            if (index < 0) {
                false
            } else {
                mutableItems.value = current.toMutableList().also { items ->
                    items[index] = items[index].copy(status = PickupStatus.CLAIMED)
                }
                true
            }
        }
    }

    override fun findItem(itemId: String): ShareItem? =
        mutableItems.value.firstOrNull { it.id == itemId }

    private companion object {
        fun seedItems() = listOf(
            ShareItem(
                id = "seed-1",
                title = "A little fruit-bowl rescue",
                description = "A few ripe bananas and two crisp apples looking for a good home.",
                category = ItemCategory.FOOD,
                pickupNote = "Collect from the porch before 6pm today.",
                location = "Maple Street · 0.3 mi",
                postedBy = "Jamie",
                impactKg = 0.9
            ),
            ShareItem(
                id = "seed-2",
                title = "Fresh garden herbs",
                description = "Rosemary, mint and parsley cut this morning. Bring a small jar.",
                category = ItemCategory.GARDEN,
                pickupNote = "Message before heading over; side gate is open.",
                location = "Riverside · 0.6 mi",
                postedBy = "Asha",
                impactKg = 0.3
            ),
            ShareItem(
                id = "seed-3",
                title = "Set of glass storage jars",
                description = "Four clean jars with lids. Great for pantry staples or leftovers.",
                category = ItemCategory.HOME,
                pickupNote = "Lobby shelf, available any time this afternoon.",
                location = "Oak Court · 0.8 mi",
                postedBy = "Morgan",
                impactKg = 1.2
            ),
            ShareItem(
                id = "seed-4",
                title = "Sourdough loaf for sharing",
                description = "Baked this morning, still lovely and crusty. About half a loaf.",
                category = ItemCategory.FOOD,
                pickupNote = "Please pick up by 7pm. Wrapped in a clean tea towel.",
                location = "Willow Lane · 1.1 mi",
                postedBy = "Sam",
                impactKg = 0.5
            ),
            ShareItem(
                id = "seed-5",
                title = "Picture books, ages 3–6",
                description = "A small bundle of much-loved picture books, ready for another reader.",
                category = ItemCategory.BOOKS,
                pickupNote = "Doorstep pickup; send a message for the house number.",
                location = "Parkside · 1.4 mi",
                postedBy = "Taylor",
                impactKg = 1.0
            ),
            ShareItem(
                id = "seed-6",
                title = "Warm winter scarf",
                description = "Soft navy scarf in great condition. Freshly washed.",
                category = ItemCategory.CLOTHING,
                pickupNote = "Collect from the front desk before 5pm.",
                location = "Cedar Apartments · 1.7 mi",
                postedBy = "Riley",
                impactKg = 0.4
            )
        )
    }
}
