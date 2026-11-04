package com.example.zeroallergens

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/**
 * Sprawdza, czy urządzenie ma aktywne połączenie z internetem.
 *
 * Sprawdza dostępność sieci przez [ConnectivityManager] i obecność
 * co najmniej jednej z możliwości: WIFI, CELLULAR lub ETHERNET.
 */
fun Context.isNetworkAvailable(): Boolean {
    val connectivityManager =
        getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false

    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false

    return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
}

