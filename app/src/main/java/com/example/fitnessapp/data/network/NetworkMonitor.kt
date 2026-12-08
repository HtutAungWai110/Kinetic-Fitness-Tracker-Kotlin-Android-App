package com.example.fitnessapp.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/** Answers "is the backend reachable right now?" for the offline rules. */
internal interface NetworkMonitor {
    fun isOnline(): Boolean
}

/**
 * Connectivity check via [ConnectivityManager].
 *
 * `VALIDATED` means the network actually reaches the internet, not just that a
 * Wi-Fi or mobile interface is up (captive portals fail it).
 */
internal class AndroidNetworkMonitor(private val context: Context) : NetworkMonitor {

    override fun isOnline(): Boolean {
        val manager = context.getSystemService(ConnectivityManager::class.java) ?: return true
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}
