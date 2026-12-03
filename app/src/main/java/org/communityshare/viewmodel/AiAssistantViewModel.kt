package org.communityshare.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import org.communityshare.data.AiAssistRepository
import org.communityshare.data.ListingDraft
import org.communityshare.domain.ShareItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AiAssistantUiState(
    val isLoading: Boolean = false,
    val draft: ListingDraft? = null,
    val ideas: List<String> = emptyList(),
    val ideasForItemId: String? = null,
    val errorMessage: String? = null
)

class AiAssistantViewModel(
    private val repository: AiAssistRepository
) : ViewModel() {
    private val mutableState = MutableStateFlow(AiAssistantUiState())
    val uiState: StateFlow<AiAssistantUiState> = mutableState.asStateFlow()

    fun createDraft(context: String) {
        if (context.isBlank()) {
            mutableState.update { it.copy(errorMessage = "Add a few details first so the assistant can help.") }
            return
        }
        viewModelScope.launch {
            mutableState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val draft = repository.draftListing(context)
                mutableState.update { it.copy(isLoading = false, draft = draft) }
            } catch (exception: Exception) {
                mutableState.update {
                    it.copy(isLoading = false, errorMessage = exception.message ?: "Could not draft listing.")
                }
            }
        }
    }

    fun createIdeas(item: ShareItem) {
        viewModelScope.launch {
            mutableState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    ideas = emptyList(),
                    ideasForItemId = item.id
                )
            }
            try {
                val ideas = repository.ideasFor(item)
                mutableState.update { it.copy(isLoading = false, ideas = ideas) }
            } catch (exception: Exception) {
                mutableState.update {
                    it.copy(isLoading = false, errorMessage = exception.message ?: "Could not create ideas.")
                }
            }
        }
    }

    fun clearDraft() {
        mutableState.update { it.copy(draft = null, errorMessage = null) }
    }

    fun clearError() {
        mutableState.update { it.copy(errorMessage = null) }
    }
}
