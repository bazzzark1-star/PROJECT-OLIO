package org.communityshare.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import org.communityshare.BuildConfig
import org.communityshare.data.AiAssistRepository
import org.communityshare.data.GeminiAiAssistRepository
import org.communityshare.data.GeminiService
import org.communityshare.data.InMemoryListingsRepository
import org.communityshare.data.MockAiAssistRepository
import org.communityshare.domain.ListingsRepository
import org.communityshare.viewmodel.AiAssistantViewModel
import org.communityshare.viewmodel.CreateListingViewModel
import org.communityshare.viewmodel.FeedViewModel

class AppContainer {
    val listingsRepository: ListingsRepository = InMemoryListingsRepository()
    val aiAssistRepository: AiAssistRepository =
        if (BuildConfig.GEMINI_API_KEY.isNotBlank()) {
            GeminiAiAssistRepository(GeminiService(BuildConfig.GEMINI_API_KEY))
        } else {
            MockAiAssistRepository()
        }

    fun feedViewModelFactory() = factory { FeedViewModel(listingsRepository) }
    fun createListingViewModelFactory() =
        factory { CreateListingViewModel(listingsRepository, aiAssistRepository) }
    fun aiAssistantViewModelFactory() = factory { AiAssistantViewModel(aiAssistRepository) }

    private inline fun <reified T : ViewModel> factory(crossinline creator: () -> T) =
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <VM : ViewModel> create(modelClass: Class<VM>): VM {
                require(modelClass.isAssignableFrom(T::class.java))
                return creator() as VM
            }
        }
}
