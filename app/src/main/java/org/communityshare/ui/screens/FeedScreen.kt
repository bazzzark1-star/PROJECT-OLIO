package org.communityshare.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.communityshare.domain.ItemCategory
import org.communityshare.domain.ShareItem
import org.communityshare.ui.components.ListingCard
import org.communityshare.ui.components.SectionTitle
import org.communityshare.viewmodel.FeedUiState

@Composable
fun FeedScreen(
    state: FeedUiState,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (ItemCategory?) -> Unit,
    onClaim: (String) -> Unit,
    onItemClick: (ShareItem) -> Unit,
    onCreateClick: () -> Unit,
    onClearError: () -> Unit,
    contentPadding: PaddingValues
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = 20.dp,
            top = contentPadding.calculateTopPadding() + 10.dp,
            end = 20.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(22.dp)) {
                    Text("Good things, shared nearby", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Rescue useful things, share a meal, and make less go to waste.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${state.impact.itemsRescued} rescued · ${"%.1f".format(state.impact.wastePreventedKg)} kg saved",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = onCreateClick) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text("Share")
                        }
                    }
                }
            }
        }
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search food, books, home…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp)
            )
        }
        item {
            androidx.compose.foundation.lazy.LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = state.selectedCategory == null,
                        onClick = { onCategoryChange(null) },
                        label = { Text("All") }
                    )
                }
                items(ItemCategory.entries) { category ->
                    FilterChip(
                        selected = state.selectedCategory == category,
                        onClick = {
                            onCategoryChange(if (state.selectedCategory == category) null else category)
                        },
                        label = { Text(category.label) }
                    )
                }
            }
        }
        state.errorMessage?.let { message ->
            item {
                androidx.compose.material3.Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                TextButton(onClick = onClearError) { Text("Dismiss") }
            }
        }
        item { SectionTitle("Free things near you") }
        if (state.items.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Nothing here just yet", style = MaterialTheme.typography.titleMedium)
                    Text("Try another filter or share something with your neighbours.")
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = onCreateClick) { Text("Create a listing") }
                }
            }
        } else {
            items(state.items, key = { it.id }) { item ->
                ListingCard(
                    item = item,
                    onClick = { onItemClick(item) },
                    onClaim = { onClaim(item.id) }
                )
            }
        }
    }
}
