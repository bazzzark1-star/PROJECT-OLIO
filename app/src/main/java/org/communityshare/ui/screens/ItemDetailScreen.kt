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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Icon
import org.communityshare.domain.ImpactSummary
import org.communityshare.domain.PickupStatus
import org.communityshare.domain.ShareItem
import org.communityshare.viewmodel.AiAssistantUiState

@Composable
fun ItemDetailScreen(
    item: ShareItem,
    impact: ImpactSummary,
    aiState: AiAssistantUiState,
    onClaim: () -> Unit,
    onGenerateIdeas: () -> Unit,
    claimError: String?,
    onClearClaimError: () -> Unit,
    onClearAiError: () -> Unit,
    contentPadding: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 20.dp,
                top = contentPadding.calculateTopPadding() + 8.dp,
                end = 20.dp,
                bottom = 24.dp
            )
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(item.category.label.uppercase(), color = MaterialTheme.colorScheme.primary)
        Text(item.title, style = MaterialTheme.typography.headlineMedium)
        Text(item.description, style = MaterialTheme.typography.bodyLarge)
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pickup details", style = MaterialTheme.typography.titleMedium)
                Text(item.pickupNote)
                Text(item.location, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Shared by ${item.postedBy}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (item.status == PickupStatus.AVAILABLE) {
            Button(onClick = onClaim, modifier = Modifier.fillMaxWidth()) { Text("Claim item") }
        } else {
            OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
                Text("Claimed · ${impact.itemsRescued} rescued this session")
            }
        }
        claimError?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = onClearClaimError) { Text("Dismiss") }
        }
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("Make the most of it", style = MaterialTheme.typography.titleMedium)
                Text("Get practical ideas to use, reuse, or pass this item on.")
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onGenerateIdeas, enabled = !aiState.isLoading) {
                    if (aiState.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    }
                    Text("  Suggest zero-waste ideas")
                }
                if (aiState.errorMessage != null) {
                    Text(aiState.errorMessage, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = onClearAiError) { Text("Dismiss") }
                }
                if (aiState.ideasForItemId == item.id) {
                    aiState.ideas.forEachIndexed { index, idea ->
                        Text("${index + 1}. $idea", modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
        }
    }
}
