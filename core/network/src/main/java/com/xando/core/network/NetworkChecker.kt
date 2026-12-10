package com.xando.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.xando.core.common.network.NetworkConnection
import com.xando.core.common.network.NetworkMonitor
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Проверяет подключение и сообщает об изменениях сети.
 */
@Singleton
class NetworkChecker @Inject constructor(@ApplicationContext context: Context) : NetworkMonitor {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    /** Один callback на процесс; регистрируется при первом обращении к наблюдаемому состоянию. */
    override val connection: StateFlow<NetworkConnection> by lazy {
        val state = MutableStateFlow(NetworkConnection())
        connectivityManager.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
            private var currentNetwork: Network? = null
            private var wasValidated = false

            override fun onAvailable(network: Network) {
                if (currentNetwork == network) return
                currentNetwork = network
                wasValidated = false
                state.update { NetworkConnection(isAvailable = true, version = it.version + 1) }
            }

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                if (currentNetwork != network) return
                val isValidated = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                if (isValidated && !wasValidated) {
                    state.update { it.copy(version = it.version + 1) }
                }
                wasValidated = isValidated
            }

            override fun onLost(network: Network) {
                // При смене сети onLost прежней может прийти уже после onAvailable новой.
                if (currentNetwork != network) return
                currentNetwork = null
                wasValidated = false
                state.update { it.copy(isAvailable = false) }
            }
        })
        state.asStateFlow()
    }

    /**
     * Сеть заявляет поддержку интернета. Доступность конкретного API проверяется самим запросом.
     */
    fun isConnected(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
