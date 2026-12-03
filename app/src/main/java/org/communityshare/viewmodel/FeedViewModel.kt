package org.communityshare.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import org.communityshare.domain.ImpactSummary
import org.communityshare.domain.ItemCategory
import org.communityshare.domain.ListingsRepository
import org.communityshare.domain.PickupStatus
import org.communityshare.domain.ShareItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FeedUiState(
    val items: List<ShareItem> = emptyList(),
    val allItems: List<ShareItem> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: ItemCategory? = null,
    val impact: ImpactSummary = ImpactSummary(0, 0, 0.0),
    val errorMessage: String? = null
)

class FeedViewModel(
    private val repository: ListingsRepository
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val category = MutableStateFlow<ItemCategory?>(null)
    private val error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<FeedUiState> = combine(
        repository.items,
        query,
        category,
        error
    ) { items, search, selectedCategory, errorMessage ->
        val claimedItems = items.filter { it.status == PickupStatus.CLAIMED }
        FeedUiState(
            items = items.filter { item ->
                item.status == PickupStatus.AVAILABLE &&
                    (selectedCategory == null || item.category == selectedCategory) &&
                    (search.isBlank() || "${item.title} ${item.description} ${item.location}"
                        .contains(search, ignoreCase = true))
            },
            allItems = items,
            searchQuery = search,
            selectedCategory = selectedCategory,
            impact = ImpactSummary(
                itemsRescued = claimedItems.size,
                mealsShared = claimedItems.count { it.category == ItemCategory.FOOD } * 2,
                wastePreventedKg = claimedItems.sumOf { it.impactKg }
            ),
            errorMessage = errorMessage
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FeedUiState())

    fun setSearchQuery(value: String) {
        query.value = value
    }

    fun setCategory(value: ItemCategory?) {
        category.value = value
    }

    fun claim(itemId: String) {
        viewModelScope.launch {
            error.value = try {
                if (!repository.claimItem(itemId)) "This item has already been claimed." else null
            } catch (exception: Exception) {
                exception.message ?: "Could not claim this item."
            }
        }
    }

    fun clearError() {
        error.value = null
    }
}
