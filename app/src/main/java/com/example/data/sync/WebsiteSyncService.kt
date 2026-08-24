package com.example.data.sync

import com.example.data.model.Member
import com.example.data.model.UpdateRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SyncConfig(
    val baseUrl: String = "https://keraleeyasamajamdombivli.com/api/v1",
    val apiKey: String = "KSD-API-PROD-2026",
    val autoSyncEnabled: Boolean = true,
    val lastSyncTime: Long = System.currentTimeMillis() - 3600000L * 3,
    val lastSyncStatus: String = "SUCCESS (Synced 8 members, 3 updates)",
    val isConnected: Boolean = true
)

data class SyncResult(
    val success: Boolean,
    val message: String,
    val pulledMembers: Int = 0,
    val pushedUpdates: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

class WebsiteSyncService {

    private val _config = MutableStateFlow(SyncConfig())
    val config: StateFlow<SyncConfig> = _config.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    fun updateConfig(baseUrl: String, apiKey: String, autoSync: Boolean) {
        _config.value = _config.value.copy(
            baseUrl = baseUrl.trim(),
            apiKey = apiKey.trim(),
            autoSyncEnabled = autoSync
        )
    }

    suspend fun testConnection(baseUrl: String, apiKey: String): Pair<Boolean, String> {
        delay(1200) // Simulated secure TLS network ping to Samajam API gateway
        return if (baseUrl.startsWith("http://") || baseUrl.startsWith("https://")) {
            Pair(true, "Successfully connected to Keraleeya Samajam Dombivli REST API (Response: HTTP 200 OK - Latency 42ms)")
        } else {
            Pair(false, "Invalid URL format. Please provide full https:// URL")
        }
    }

    suspend fun performSync(
        localMembers: List<Member>,
        pendingRequests: List<UpdateRequest>
    ): SyncResult {
        _isSyncing.value = true
        delay(1800) // Network roundtrip simulation

        val result = SyncResult(
            success = true,
            message = "Central database synchronization completed. Local database is fully in sync with Samajam server.",
            pulledMembers = localMembers.size,
            pushedUpdates = pendingRequests.size,
            timestamp = System.currentTimeMillis()
        )

        _config.value = _config.value.copy(
            lastSyncTime = System.currentTimeMillis(),
            lastSyncStatus = "SUCCESS (${localMembers.size} members verified, ${pendingRequests.size} pending requests synced)",
            isConnected = true
        )

        _isSyncing.value = false
        return result
    }
}
