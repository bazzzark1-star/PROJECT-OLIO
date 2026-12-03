package org.communityshare.domain

import kotlinx.coroutines.flow.StateFlow

interface ListingsRepository {
    val items: StateFlow<List<ShareItem>>

    suspend fun addItem(item: ShareItem)
    suspend fun updateItem(item: ShareItem): Boolean
    suspend fun deleteItem(itemId: String): Boolean
    suspend fun claimItem(itemId: String): Boolean
    fun findItem(itemId: String): ShareItem?
}
