package org.communityshare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.communityshare.di.AppContainer
import org.communityshare.ui.ShareKindApp
import org.communityshare.ui.theme.ShareKindTheme
import org.communityshare.viewmodel.AiAssistantViewModel
import org.communityshare.viewmodel.CreateListingViewModel
import org.communityshare.viewmodel.FeedViewModel

class MainActivity : ComponentActivity() {
    private val appContainer: AppContainer
        get() = (application as ShareKindApplication).appContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ShareKindTheme {
                val feedViewModel: FeedViewModel = viewModel(
                    factory = appContainer.feedViewModelFactory()
                )
                val createListingViewModel: CreateListingViewModel = viewModel(
                    factory = appContainer.createListingViewModelFactory()
                )
                val aiAssistantViewModel: AiAssistantViewModel = viewModel(
                    factory = appContainer.aiAssistantViewModelFactory()
                )
                val feedState by feedViewModel.uiState.collectAsStateWithLifecycle()
                val createState by createListingViewModel.uiState.collectAsStateWithLifecycle()
                val aiState by aiAssistantViewModel.uiState.collectAsStateWithLifecycle()

                ShareKindApp(
                    feedState = feedState,
                    createState = createState,
                    aiState = aiState,
                    feedViewModel = feedViewModel,
                    createListingViewModel = createListingViewModel,
                    aiAssistantViewModel = aiAssistantViewModel
                )
            }
        }
    }
}
