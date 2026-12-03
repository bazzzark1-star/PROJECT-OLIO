package org.communityshare.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import org.communityshare.data.AiAssistRepository
import org.communityshare.data.ListingDraft
import org.communityshare.domain.ItemCategory
import org.communityshare.domain.ListingsRepository
import org.communityshare.domain.ShareItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class CreateListingUiState(
    val title: String = "",
    val description: String = "",
    val category: ItemCategory = ItemCategory.FOOD,
    val pickupNote: String = "",
    val location: String = "",
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val saved: Boolean = false
)

class CreateListingViewModel(
    private val listingsRepository: ListingsRepository,
    private val aiAssistRepository: AiAssistRepository
) : ViewModel() {
    private val mutableState = MutableStateFlow(CreateListingUiState())
    val uiState: StateFlow<CreateListingUiState> = mutableState.asStateFlow()

    fun updateTitle(value: String) = mutableState.update { it.copy(title = value) }
    fun updateDescription(value: String) = mutableState.update { it.copy(description = value) }
    fun updateCategory(value: ItemCategory) = mutableState.update { it.copy(category = value) }
    fun updatePickupNote(value: String) = mutableState.update { it.copy(pickupNote = value) }
    fun updateLocation(value: String) = mutableState.update { it.copy(location = value) }
    fun setError(value: String?) = mutableState.update { it.copy(errorMessage = value) }
    fun consumeSaved() {
        mutableState.value = CreateListingUiState()
    }

    fun applyDraft(draft: ListingDraft) {
        mutableState.update {
            it.copy(
                title = draft.title,
                description = draft.description,
                category = draft.category,
                pickupNote = draft.pickupNote,
                errorMessage = null
            )
        }
    }

    fun save() {
        val current = mutableState.value
        if (current.title.isBlank() || current.description.isBlank() ||
            current.location.isBlank() || current.pickupNote.isBlank()
        ) {
            mutableState.update { it.copy(errorMessage = "Please complete each field before sharing.") }
            return
        }

        viewModelScope.launch {
            mutableState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                listingsRepository.addItem(
                    ShareItem(
                        id = UUID.randomUUID().toString(),
                        title = current.title.trim(),
                        description = current.description.trim(),
                        category = current.category,
                        pickupNote = current.pickupNote.trim(),
                        location = current.location.trim(),
                        postedBy = "You"
                    )
                )
                mutableState.update { it.copy(isSaving = false, saved = true) }
            } catch (exception: Exception) {
                mutableState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = exception.message ?: "Could not create listing."
                    )
                }
            }
        }
    }
}
