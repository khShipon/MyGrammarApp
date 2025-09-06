package com.example.mygrammarapp.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.preference.PreferenceManager

class PreferencesManager(context: Context) {
    
    private val prefs: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)
    
    companion object {
        private const val KEY_LAST_SYNC_TIME = "last_sync_time"
        private const val KEY_DATA_VERSION = "data_version"
        private const val KEY_DATA_HASH = "data_hash"
        private const val KEY_CACHE_DURATION = "cache_duration_hours"
        private const val KEY_SYNC_ON_STARTUP = "sync_on_startup"
        private const val KEY_WIFI_ONLY = "wifi_only_sync"
        private const val KEY_AUTO_SYNC_ENABLED = "auto_sync_enabled"
        
        // Default values
        private const val DEFAULT_CACHE_DURATION = 24 // hours
        private const val DEFAULT_SYNC_ON_STARTUP = true
        private const val DEFAULT_WIFI_ONLY = false
        private const val DEFAULT_AUTO_SYNC = true
    }
    
    // Last sync time
    var lastSyncTime: Long
        get() = prefs.getLong(KEY_LAST_SYNC_TIME, 0)
        set(value) = prefs.edit().putLong(KEY_LAST_SYNC_TIME, value).apply()
    
    // Data version for tracking updates
    var dataVersion: Int
        get() = prefs.getInt(KEY_DATA_VERSION, 0)
        set(value) = prefs.edit().putInt(KEY_DATA_VERSION, value).apply()
    
    // Data hash for detecting changes
    var dataHash: String
        get() = prefs.getString(KEY_DATA_HASH, "") ?: ""
        set(value) = prefs.edit().putString(KEY_DATA_HASH, value).apply()
    
    // Cache duration in hours
    var cacheDurationHours: Int
        get() = prefs.getInt(KEY_CACHE_DURATION, DEFAULT_CACHE_DURATION)
        set(value) = prefs.edit().putInt(KEY_CACHE_DURATION, value).apply()
    
    // Sync on startup setting
    var syncOnStartup: Boolean
        get() = prefs.getBoolean(KEY_SYNC_ON_STARTUP, DEFAULT_SYNC_ON_STARTUP)
        set(value) = prefs.edit().putBoolean(KEY_SYNC_ON_STARTUP, value).apply()
    
    // WiFi only sync
    var wifiOnlySync: Boolean
        get() = prefs.getBoolean(KEY_WIFI_ONLY, DEFAULT_WIFI_ONLY)
        set(value) = prefs.edit().putBoolean(KEY_WIFI_ONLY, value).apply()
    
    // Auto sync enabled
    var autoSyncEnabled: Boolean
        get() = prefs.getBoolean(KEY_AUTO_SYNC_ENABLED, DEFAULT_AUTO_SYNC)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_SYNC_ENABLED, value).apply()
    
    // Check if cache is expired
    fun isCacheExpired(): Boolean {
        val currentTime = System.currentTimeMillis()
        val lastSync = lastSyncTime
        val cacheDurationMillis = cacheDurationHours * 60 * 60 * 1000L
        return (currentTime - lastSync) > cacheDurationMillis
    }
    
    // Clear all sync-related preferences
    fun clearSyncData() {
        prefs.edit().apply {
            remove(KEY_LAST_SYNC_TIME)
            remove(KEY_DATA_VERSION)
            remove(KEY_DATA_HASH)
            apply()
        }
    }
    
    // Update sync metadata
    fun updateSyncMetadata(version: Int, hash: String) {
        prefs.edit().apply {
            putLong(KEY_LAST_SYNC_TIME, System.currentTimeMillis())
            putInt(KEY_DATA_VERSION, version)
            putString(KEY_DATA_HASH, hash)
            apply()
        }
    }
}
