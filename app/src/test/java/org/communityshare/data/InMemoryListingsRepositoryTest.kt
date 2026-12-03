package org.communityshare.data

import kotlinx.coroutines.runBlocking
import org.communityshare.domain.ItemCategory
import org.communityshare.domain.PickupStatus
import org.communityshare.domain.ShareItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InMemoryListingsRepositoryTest {
    @Test
    fun addClaimAndRejectSecondClaim() = runBlocking {
        val repository = InMemoryListingsRepository()
        val item = testItem("new-item")

        repository.addItem(item)

        assertEquals(item, repository.findItem(item.id))
        assertTrue(repository.claimItem(item.id))
        assertFalse(repository.claimItem(item.id))
        assertEquals(PickupStatus.CLAIMED, repository.findItem(item.id)?.status)
    }

    @Test
    fun updateAndDeleteExistingListing() = runBlocking {
        val repository = InMemoryListingsRepository()
        val original = repository.items.value.first()
        val updated = original.copy(title = "Updated title")

        assertTrue(repository.updateItem(updated))
        assertEquals("Updated title", repository.findItem(original.id)?.title)
        assertTrue(repository.deleteItem(original.id))
        assertEquals(null, repository.findItem(original.id))
        assertFalse(repository.deleteItem(original.id))
    }

    @Test
    fun mockAssistantCreatesUsefulFoodDraft() = runBlocking {
        val draft = MockAiAssistRepository().draftListing("Two ripe bananas for a neighbour")

        assertEquals(ItemCategory.FOOD, draft.category)
        assertEquals("Two ripe bananas for a neighbour", draft.title)
        assertTrue(draft.pickupNote.isNotBlank())
    }

    private fun testItem(id: String) = ShareItem(
        id = id,
        title = "Shared pantry jars",
        description = "A pair of clean glass jars.",
        category = ItemCategory.HOME,
        pickupNote = "Porch pickup.",
        location = "Maple Street",
        postedBy = "Casey"
    )
}
