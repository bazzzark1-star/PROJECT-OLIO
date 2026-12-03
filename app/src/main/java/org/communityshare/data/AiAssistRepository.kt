package org.communityshare.data

import org.communityshare.domain.ItemCategory
import org.communityshare.domain.ShareItem

data class ListingDraft(
    val title: String,
    val description: String,
    val category: ItemCategory,
    val pickupNote: String
)

interface AiAssistRepository {
    suspend fun draftListing(context: String): ListingDraft
    suspend fun ideasFor(item: ShareItem): List<String>
}
