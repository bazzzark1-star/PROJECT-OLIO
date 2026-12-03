package org.communityshare.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Icon
import org.communityshare.data.ListingDraft
import org.communityshare.domain.ItemCategory
import org.communityshare.viewmodel.AiAssistantUiState
import org.communityshare.viewmodel.CreateListingUiState

@Composable
fun CreateListingScreen(
    state: CreateListingUiState,
    aiState: AiAssistantUiState,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCategoryChange: (ItemCategory) -> Unit,
    onPickupNoteChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onCreateDraft: (String) -> Unit,
    onDraftApplied: (ListingDraft) -> Unit,
    onClearAiDraft: () -> Unit,
    onClearAiError: () -> Unit,
    onSave: () -> Unit,
    onBackToFeed: () -> Unit,
    contentPadding: PaddingValues
) {
    LaunchedEffect(aiState.draft) {
        aiState.draft?.let {
            onDraftApplied(it)
            onClearAiDraft()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 20.dp,
                top = contentPadding.calculateTopPadding() + 8.dp,
                end = 20.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            )
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "Give a good thing another life.",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            "Add a few details for your neighbours. Your listing is saved for this app session only.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("AI listing helper", style = MaterialTheme.typography.titleMedium)
                Text("Write rough notes below, then let the assistant shape them into a listing.")
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { onCreateDraft(state.description) },
                    enabled = !aiState.isLoading
                ) {
                    if (aiState.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    }
                    Text("  Draft title and details")
                }
                aiState.errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = onClearAiError) { Text("Dismiss") }
                }
            }
        }
        OutlinedTextField(
            value = state.title,
            onValueChange = onTitleChange,
            label = { Text("Listing title") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = state.description,
            onValueChange = onDescriptionChange,
            label = { Text("Description or rough notes") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        CategoryPicker(value = state.category, onValueChange = onCategoryChange)
        OutlinedTextField(
            value = state.pickupNote,
            onValueChange = onPickupNoteChange,
            label = { Text("Storage and pickup note") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )
        OutlinedTextField(
            value = state.location,
            onValueChange = onLocationChange,
            label = { Text("Neighbourhood or pickup area") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = onSave,
            enabled = !state.isSaving,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isSaving) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            Text(if (state.isSaving) "  Sharing…" else "Share with the community")
        }
        TextButton(onClick = onBackToFeed, modifier = Modifier.fillMaxWidth()) {
            Text("Cancel")
        }
    }
}

@Composable
private fun CategoryPicker(
    value: ItemCategory,
    onValueChange: (ItemCategory) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    androidx.compose.foundation.layout.Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Category  ·  ${value.label}")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ItemCategory.entries.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category.label) },
                    onClick = {
                        onValueChange(category)
                        expanded = false
                    }
                )
            }
        }
    }
}
