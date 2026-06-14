package com.llh.mqttui.domain.event

data class MessageReceivedEvent(
    val brokerId: String,
    val topic: String,
    val payload: String
)

data class MessagePublishedEvent(
    val brokerId: String,
    val topic: String,
    val payload: String
)

data class BrokerConnectionEvent(
    val brokerId: String,
    val connected: Boolean
)
