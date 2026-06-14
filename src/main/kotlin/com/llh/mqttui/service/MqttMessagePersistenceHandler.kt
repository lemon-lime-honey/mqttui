package com.llh.mqttui.service

import com.llh.mqttui.config.MqttProperties
import com.llh.mqttui.domain.event.MessagePublishedEvent
import com.llh.mqttui.domain.event.MessageReceivedEvent
import com.llh.mqttui.domain.message.PublishMessage
import com.llh.mqttui.domain.message.SubscribeMessage
import com.llh.mqttui.repository.PublishMessageRepository
import com.llh.mqttui.repository.SubscribeMessageRepository
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class MqttMessagePersistenceHandler(
    private val subscribeMessageRepository: SubscribeMessageRepository,
    private val publishMessageRepository: PublishMessageRepository,
    private val properties: MqttProperties
) {
    @EventListener
    fun onMessageReceived(event: MessageReceivedEvent) {
        val brokerConfig = properties.brokers.find { it.id == event.brokerId }
        if (brokerConfig != null) {
            val subscribeMessage = SubscribeMessage.of(
                event.brokerId,
                brokerConfig.host,
                brokerConfig.port,
                event.topic,
                event.payload
            )
            subscribeMessageRepository.save(subscribeMessage)
        }
    }

    @EventListener
    fun onMessagePublished(event: MessagePublishedEvent) {
        val brokerConfig = properties.brokers.find { it.id == event.brokerId }
        if (brokerConfig != null) {
            val publishMessage = PublishMessage.of(
                event.brokerId,
                brokerConfig.host,
                brokerConfig.port,
                event.topic,
                true,
                event.payload
            )
            publishMessageRepository.save(publishMessage)
        }
    }
}
