package com.example.cpen321application.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient

/**
 * The connection pool every back-end client shares. A connection opened on one network is dead once
 * the device switches to another (Wi-Fi off and on again, or Wi-Fi to mobile data), but OkHttp would
 * still reuse it, and the request would get no answer until its read timeout, minutes later. So the
 * pool is emptied whenever the device's network changes.
 */
object HttpConnections {
    private val pool = ConnectionPool()
    private var watching = false

    /** A client builder that uses the shared pool. */
    fun clientBuilder(): OkHttpClient.Builder = OkHttpClient.Builder().connectionPool(pool)

    /** Empties the pool whenever the device's default network changes. Only the first call registers. */
    @Synchronized
    fun watchNetwork(context: Context) {
        if (watching) return
        watching = true
        context.getSystemService(ConnectivityManager::class.java).registerDefaultNetworkCallback(
            object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) = pool.evictAll()

                override fun onLost(network: Network) = pool.evictAll()
            },
        )
    }
}
