package org.communityshare.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import org.communityshare.domain.ShareItem
import org.communityshare.ui.components.ShareKindBackground
import org.communityshare.ui.screens.CreateListingScreen
import org.communityshare.ui.screens.FeedScreen
import org.communityshare.ui.screens.ImpactSummaryScreen
import org.communityshare.ui.screens.ItemDetailScreen
import org.communityshare.viewmodel.AiAssistantUiState
import org.communityshare.viewmodel.AiAssistantViewModel
import org.communityshare.viewmodel.CreateListingUiState
import org.communityshare.viewmodel.CreateListingViewModel
import org.communityshare.viewmodel.FeedUiState
import org.communityshare.viewmodel.FeedViewModel

private enum class Destination(val title: String, val icon: ImageVector) {
    FEED("Nearby", Icons.Default.Home),
    CREATE("Share", Icons.Default.Add),
    IMPACT("Your impact", Icons.Default.Favorite),
    DETAIL("Item details", Icons.Default.Home)
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ShareKindApp(
    feedState: FeedUiState,
    createState: CreateListingUiState,
    aiState: AiAssistantUiState,
    feedViewModel: FeedViewModel,
    createListingViewModel: CreateListingViewModel,
    aiAssistantViewModel: AiAssistantViewModel
) {
    var destination by remember { mutableStateOf(Destination.FEED) }
    var selectedItem by remember { mutableStateOf<ShareItem?>(null) }

    LaunchedEffect(createState.saved) {
        if (createState.saved) {
            createListingViewModel.consumeSaved()
            destination = Destination.FEED
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(destination.title) },
                navigationIcon = {
                    if (destination == Destination.DETAIL) {
                        IconButton(onClick = { destination = Destination.FEED }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (destination != Destination.DETAIL) {
                NavigationBar {
                    listOf(Destination.FEED, Destination.CREATE, Destination.IMPACT).forEach { page ->
                        NavigationBarItem(
                            selected = destination == page,
                            onClick = { destination = page },
                            icon = { Icon(page.icon, contentDescription = null) },
                            label = { Text(page.title) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        ShareKindBackground {
            when (destination) {
                Destination.FEED -> FeedScreen(
                    state = feedState,
                    onSearchChange = feedViewModel::setSearchQuery,
                    onCategoryChange = feedViewModel::setCategory,
                    onClaim = feedViewModel::claim,
                    onItemClick = {
                        selectedItem = it
                        destination = Destination.DETAIL
                    },
                    onCreateClick = { destination = Destination.CREATE },
                    onClearError = feedViewModel::clearError,
                    contentPadding = padding
                )
                Destination.CREATE -> CreateListingScreen(
                    state = createState,
                    aiState = aiState,
                    onTitleChange = createListingViewModel::updateTitle,
                    onDescriptionChange = createListingViewModel::updateDescription,
                    onCategoryChange = createListingViewModel::updateCategory,
                    onPickupNoteChange = createListingViewModel::updatePickupNote,
                    onLocationChange = createListingViewModel::updateLocation,
                    onCreateDraft = aiAssistantViewModel::createDraft,
                    onDraftApplied = createListingViewModel::applyDraft,
                    onClearAiDraft = aiAssistantViewModel::clearDraft,
                    onClearAiError = aiAssistantViewModel::clearError,
                    onSave = createListingViewModel::save,
                    onBackToFeed = { destination = Destination.FEED },
                    contentPadding = padding
                )
                Destination.IMPACT -> ImpactSummaryScreen(
                    impact = feedState.impact,
                    contentPadding = padding
                )
                Destination.DETAIL -> selectedItem?.let { item ->
                    ItemDetailScreen(
                        item = feedState.allItems.firstOrNull { it.id == item.id } ?: item,
                        impact = feedState.impact,
                        aiState = aiState,
                        onClaim = { feedViewModel.claim(item.id) },
                        onGenerateIdeas = { aiAssistantViewModel.createIdeas(item) },
                        claimError = feedState.errorMessage,
                        onClearClaimError = feedViewModel::clearError,
                        onClearAiError = aiAssistantViewModel::clearError,
                        contentPadding = padding
                    )
                }
            }
        }
    }
}
