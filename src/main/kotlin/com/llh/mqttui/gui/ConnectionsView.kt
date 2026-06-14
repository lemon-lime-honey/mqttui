package com.llh.mqttui.gui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.llh.mqttui.config.MqttProperties

@Composable
fun ConnectionsView(
    connectionStatuses: Map<String, Boolean>,
    mqttProperties: MqttProperties
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text("Broker Connections", style = MaterialTheme.typography.h6)
        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxSize().weight(1f), elevation = 2.dp) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(mqttProperties.brokers) { broker ->
                    val isConnected = connectionStatuses[broker.id] ?: false
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(broker.id, style = MaterialTheme.typography.subtitle1)
                            Text("Host: ${broker.host}:${broker.port}", style = MaterialTheme.typography.caption)
                        }
                        if (isConnected) {
                            Text("Connected", color = MaterialTheme.colors.primary, style = MaterialTheme.typography.body1)
                        } else {
                            Text("Disconnected", color = MaterialTheme.colors.error, style = MaterialTheme.typography.body1)
                        }
                    }
                    Divider()
                }
            }
        }
    }
}
