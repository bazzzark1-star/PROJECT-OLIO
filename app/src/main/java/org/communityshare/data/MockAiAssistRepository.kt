package org.communityshare.data

import org.communityshare.domain.ItemCategory
import org.communityshare.domain.ShareItem

class MockAiAssistRepository : AiAssistRepository {
    override suspend fun draftListing(context: String): ListingDraft {
        val cleaned = context.trim().ifBlank { "Something useful to share with a neighbour" }
        val title = cleaned
            .lineSequence()
            .first()
            .trim()
            .trimEnd('.', '!', '?')
            .take(54)
            .ifBlank { "Free item for a neighbour" }
        val category = when {
            listOf(
                "food", "bread", "fruit", "banana", "apple", "veg", "vegetable", "meal",
                "herb", "produce", "snack", "rice", "pasta"
            )
                .any { cleaned.contains(it, ignoreCase = true) } ->
                ItemCategory.FOOD
            listOf("book", "novel", "read").any { cleaned.contains(it, ignoreCase = true) } ->
                ItemCategory.BOOKS
            listOf("shirt", "coat", "scarf", "clothes", "wear")
                .any { cleaned.contains(it, ignoreCase = true) } ->
                ItemCategory.CLOTHING
            listOf("plant", "garden", "seed", "pot").any { cleaned.contains(it, ignoreCase = true) } ->
                ItemCategory.GARDEN
            listOf("jar", "plate", "kitchen", "chair", "home")
                .any { cleaned.contains(it, ignoreCase = true) } ->
                ItemCategory.HOME
            else -> ItemCategory.OTHER
        }
        return ListingDraft(
            title = title,
            description = "Free to a neighbour: $cleaned",
            category = category,
            pickupNote = "Please message to arrange a convenient pickup time."
        )
    }

    override suspend fun ideasFor(item: ShareItem): List<String> = when (item.category) {
        ItemCategory.FOOD -> listOf(
            "Use what you need first and share any extra with someone nearby.",
            "Try a simple seasonal snack or meal with pantry staples you already have.",
            "Store leftovers in a reusable container and enjoy them tomorrow."
        )
        ItemCategory.GARDEN -> listOf(
            "Keep fresh herbs in a glass of water to help them last longer.",
            "Dry extra leaves for a fragrant, low-waste pantry seasoning.",
            "Root suitable cuttings in water and pass a new plant along."
        )
        ItemCategory.HOME -> listOf(
            "Give it a second life for storage, organising, or a small DIY project.",
            "Clean and pass it on again when you no longer need it.",
            "Pair it with items you already own instead of buying something new."
        )
        ItemCategory.CLOTHING -> listOf(
            "Mend or customise it to make it feel new to you.",
            "Pass it along again through a local swap when you are done.",
            "Use fabric scraps for simple cleaning cloths or craft projects."
        )
        ItemCategory.BOOKS -> listOf(
            "Start a little neighbourhood book-swap shelf.",
            "Read together, then pass the story to another reader.",
            "Donate it to a community library when it has had a few more adventures."
        )
        ItemCategory.OTHER -> listOf(
            "Think of a second use before recycling or replacing it.",
            "Share it with a neighbour who can use it, then pass it on again.",
            "Repair, reuse, or repurpose it with materials you already have."
        )
    }
}
