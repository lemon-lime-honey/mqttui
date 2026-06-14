package com.llh.mqttui.gui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.llh.mqttui.config.MqttProperties
import com.llh.mqttui.service.PublishGuiService

@Composable
fun PublishView(
    publishGuiService: PublishGuiService,
    mqttProperties: MqttProperties,
    sentMessages: List<String>
) {
    var selectedTopic by remember { mutableStateOf(publishGuiService.availableTopics.firstOrNull() ?: "") }
    var dropdownExpanded by remember { mutableStateOf(false) }

    // Map to hold input field values
    val fieldValues = remember(selectedTopic) {
        mutableStateMapOf<String, String>().apply {
            val config = mqttProperties.publish.find { it.topic == selectedTopic }
            config?.fields?.keys?.forEach { put(it, "") }
        }
    }

    var publishStatus by remember { mutableStateOf("Ready") }

    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        // Left Column: Inputs and Publish
        Column(modifier = Modifier.weight(1.5f)) {
            Text("Publish Message", style = MaterialTheme.typography.h6)
            Spacer(modifier = Modifier.height(16.dp))

            // Topic Selector
            Box {
                OutlinedTextField(
                    value = selectedTopic,
                    onValueChange = {},
                    label = { Text("Topic") },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { dropdownExpanded = true }) {
                            Text("▼")
                        }
                    }
                )
                DropdownMenu(expanded = dropdownExpanded, onDismissRequest = { dropdownExpanded = false }) {
                    publishGuiService.availableTopics.forEach { topic ->
                        DropdownMenuItem(onClick = {
                            selectedTopic = topic
                            dropdownExpanded = false
                        }) {
                            Text(topic)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Field inputs
            val currentConfig = mqttProperties.publish.find { it.topic == selectedTopic }
            if (currentConfig != null) {
                currentConfig.fields.forEach { (fieldName, fieldConfig) ->
                    val value = fieldValues[fieldName] ?: ""
                    OutlinedTextField(
                        value = value,
                        onValueChange = { fieldValues[fieldName] = it },
                        label = { Text("$fieldName (${fieldConfig.type})") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val success = publishGuiService.publishMessage(selectedTopic, fieldValues.toMap())
                        publishStatus = if (success) "Published successfully" else "Error publishing message"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Publish")
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("Status: $publishStatus", style = MaterialTheme.typography.body2)
            } else {
                Text("No publishing configuration found for topic $selectedTopic")
            }
        }

        // Right Column: Sent Messages Log
        Column(modifier = Modifier.weight(1f)) {
            Text("Sent Log", style = MaterialTheme.typography.h6)
            Spacer(modifier = Modifier.height(16.dp))

            Card(modifier = Modifier.fillMaxSize(), elevation = 2.dp) {
                if (sentMessages.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Text("No messages sent yet", style = MaterialTheme.typography.body2)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(sentMessages.reversed()) { msg ->
                            Text(msg, style = MaterialTheme.typography.caption)
                            Divider()
                        }
                    }
                }
            }
        }
    }
}
