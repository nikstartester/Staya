package com.xando.pet_details.domain

import com.xando.core.common.network.NetworkConnection
import com.xando.core.common.network.NetworkMonitor
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/** Предоставляет состояние сети для повторной загрузки открытой карточки. */
internal class ObserveNetworkConnectionUseCase @Inject constructor(private val networkMonitor: NetworkMonitor) {
    operator fun invoke(): StateFlow<NetworkConnection> = networkMonitor.connection
}
