package com.llh.mqttui.service

import com.llh.mqttui.config.FieldConfig
import com.llh.mqttui.config.PublishConfig
import com.llh.mqttui.config.MqttProperties
import org.springframework.stereotype.Service

@Service
class PublishGuiService(
    private val mqttEngineService: MqttEngineService,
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
            mqttEngineService.publish(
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

    private fun buildPayload(config: PublishConfig, fieldValues: Map<String, String>): String {
        val payloadMap = mutableMapOf<String, Any>()
        for ((fieldName, fieldConfig) in config.fields) {
            val fieldValue = fieldValues[fieldName] ?: ""
            when (fieldConfig.type) {
                "boolean" -> payloadMap[fieldName] = fieldValue.toBoolean()
                "int" -> payloadMap[fieldName] = fieldValue.toIntOrNull() ?: 0
                "double" -> payloadMap[fieldName] = fieldValue.toDoubleOrNull() ?: 0.0
                else -> payloadMap[fieldName] = fieldValue
            }
        }
        return payloadMap.toString()
    }
}
