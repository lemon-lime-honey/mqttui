package com.llh.mqttui.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "mqtt")
class MqttProperties {
    var brokers: List<BrokerConfig> = ArrayList()
    var types: List<CustomTypeConfig> = ArrayList()
    var subscribe: List<SubscribeConfig> = ArrayList()
    var publish: List<PublishConfig> = ArrayList()
}

class BrokerConfig {
    var id: String = ""
    var host: String = ""
    var port: Int = 1883
    var username: String? = null
    var password: String? = null
}

class CustomTypeConfig {
    var name: String = ""
    var fields: Map<String, FieldConfig> = LinkedHashMap()
}

class FieldConfig {
    var type: String = ""
    var options: List<String>? = null
    var unit: String? = null
    var description: String? = null
}

class SubscribeConfig {
    var brokerId: String = ""
    var topic: String = ""
    var store: Boolean = true
    var fields: Map<String, FieldConfig> = LinkedHashMap()
}

class PublishConfig {
    var brokerId: String = ""
    var topic: String = ""
    var qos: Int = 0
    var isRetain: Boolean = false
    var fields: Map<String, FieldConfig> = LinkedHashMap()
    var schedule: ScheduleConfig? = null
}

class ScheduleConfig {
    var type: ScheduleType? = null
    var intervalMs: Long? = null
    var cron: String? = null
}

enum class ScheduleType {
    ONCE, FIXED_RATE, CRON
}
