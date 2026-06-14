package com.llh.mqttui.service

interface MqttPublisher {
    fun publish(brokerId: String, topic: String, payload: String, qos: Int, retain: Boolean)
}

interface MqttConnectionManager {
    fun getConnectionStatus(): Map<String, Boolean>
}
