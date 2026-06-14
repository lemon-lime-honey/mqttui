package com.llh.mqttui.gui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SubscribeView(receivedMessages: List<String>) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text("Received Messages (Real-Time)", style = MaterialTheme.typography.h6)
        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxSize().weight(1f), elevation = 2.dp) {
            if (receivedMessages.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text("Waiting for messages...", style = MaterialTheme.typography.body2)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(receivedMessages.reversed()) { msg ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text(msg, style = MaterialTheme.typography.body2)
                        }
                        Divider()
                    }
                }
            }
        }
    }
}
