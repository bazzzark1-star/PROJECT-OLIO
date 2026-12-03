package org.communityshare.data

import org.communityshare.domain.ItemCategory
import org.communityshare.domain.ShareItem
import org.json.JSONObject

class GeminiAiAssistRepository(
    private val service: GeminiService
) : AiAssistRepository {
    override suspend fun draftListing(context: String): ListingDraft {
        val response = service.generate(
            """Create a concise free-share listing from this context: "$context".
                |Return only a JSON object with title, description, category, and pickupNote.
                |category must be one of FOOD, HOME, CLOTHING, BOOKS, GARDEN, OTHER.
                |Do not invent a pickup address or claim facts not supplied.""".trimMargin()
        )
        val jsonStart = response.indexOf('{')
        val jsonEnd = response.lastIndexOf('}')
        require(jsonStart >= 0 && jsonEnd > jsonStart) {
            "Gemini returned a listing draft that was not valid JSON."
        }
        val json = JSONObject(response.substring(jsonStart, jsonEnd + 1))
        val category = ItemCategory.valueOf(json.getString("category").uppercase())
        return ListingDraft(
            title = json.getString("title"),
            description = json.getString("description"),
            category = category,
            pickupNote = json.getString("pickupNote")
        )
    }

    override suspend fun ideasFor(item: ShareItem): List<String> {
        val response = service.generate(
            """Suggest three brief, practical zero-waste recipe or reuse ideas for "${item.title}".
                |Category: ${item.category.label}. Description: ${item.description}
                |Return one idea per line, without numbering.""".trimMargin()
        )
        return response.lines().map { it.trim().removePrefix("-").trim() }.filter(String::isNotBlank).take(3)
    }
}
