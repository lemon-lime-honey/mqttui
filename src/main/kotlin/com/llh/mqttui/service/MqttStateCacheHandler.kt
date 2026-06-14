package com.llh.mqttui.service

import com.llh.mqttui.domain.event.BrokerConnectionEvent
import com.llh.mqttui.domain.event.MessagePublishedEvent
import com.llh.mqttui.domain.event.MessageReceivedEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class MqttStateCacheHandler {
    private val _receivedMessages = MutableStateFlow<List<String>>(emptyList())
    val receivedMessages: StateFlow<List<String>> = _receivedMessages.asStateFlow()

    private val _sentMessages = MutableStateFlow<List<String>>(emptyList())
    val sentMessages: StateFlow<List<String>> = _sentMessages.asStateFlow()

    private val _connectionStatuses = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val connectionStatuses: StateFlow<Map<String, Boolean>> = _connectionStatuses.asStateFlow()

    @EventListener
    fun onMessageReceived(event: MessageReceivedEvent) {
        _receivedMessages.update { currentList ->
            currentList + event.payload
        }
    }

    @EventListener
    fun onMessagePublished(event: MessagePublishedEvent) {
        val messageLog = "[${event.brokerId}] ${event.topic} -> ${event.payload}"
        _sentMessages.update { currentList ->
            currentList + messageLog
        }
    }

    @EventListener
    fun onBrokerConnection(event: BrokerConnectionEvent) {
        _connectionStatuses.update { currentMap ->
            val newMap = currentMap.toMutableMap()
            newMap[event.brokerId] = event.connected
            newMap
        }
    }

    fun clearReceivedMessages() {
        _receivedMessages.value = emptyList()
    }

    fun clearSentMessages() {
        _sentMessages.value = emptyList()
    }
}
