package com.xando.core.common.network

import kotlinx.coroutines.flow.StateFlow

/** Общее состояние подключения без зависимости от Android и HTTP-клиента. */
interface NetworkMonitor {
    val connection: StateFlow<NetworkConnection>
}

/**
 * @property isAvailable Есть сеть, через которую можно попробовать выполнить запрос.
 * @property version Меняется при подключении к новой сети или восстановлении проверенного доступа
 * к интернету. Позволяет заметить восстановление, случившееся до завершения неудачного запроса.
 */
data class NetworkConnection(val isAvailable: Boolean = false, val version: Long = 0)
