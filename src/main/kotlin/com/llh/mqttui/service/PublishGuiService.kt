package com.llh.mqttui.service

import com.llh.mqttui.config.FieldConfig
import com.llh.mqttui.config.PublishConfig
import com.llh.mqttui.config.MqttProperties
import org.springframework.stereotype.Service

@Service
class PublishGuiService(
    private val mqttPublisher: MqttPublisher,
    private val properties: MqttProperties
) {
    val availableTopics: List<String> = properties.publish.map { it.topic }
    val topicFields: Map<String, Map<String, String>> = properties.publish.associate { config ->
        config.topic to config.fields.keys.associateWith { "" }
    }

    fun publishMessage(topic: String, fieldValues: Map<String, String>): Boolean {
        return try {
            val config = properties.publish.find { it.topic == topic }
                ?: throw IllegalArgumentException("Topic not found in configuration")

            val payload = buildPayload(config, fieldValues)
            mqttPublisher.publish(
                config.brokerId,
                topic,
                payload,
                config.qos,
                config.isRetain
            )
            true
        } catch (e: Exception) {
            false
        }
    }

    private val converters: Map<String, (String) -> Any> = mapOf(
        "boolean" to { it.toBoolean() },
        "int" to { it.toIntOrNull() ?: 0 },
        "double" to { it.toDoubleOrNull() ?: 0.0 }
    )

    private fun buildPayload(config: PublishConfig, fieldValues: Map<String, String>): String {
        val payloadMap = mutableMapOf<String, Any>()
        for ((fieldName, fieldConfig) in config.fields) {
            val fieldValue = fieldValues[fieldName] ?: ""
            val converter = converters[fieldConfig.type] ?: { v: String -> v }
            payloadMap[fieldName] = converter(fieldValue)
        }
        return payloadMap.toString()
    }
}
