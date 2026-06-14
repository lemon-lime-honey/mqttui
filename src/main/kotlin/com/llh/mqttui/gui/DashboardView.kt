package com.llh.mqttui.gui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DashboardView(
    connectionStatuses: Map<String, Boolean>,
    receivedMessages: List<String>
) {
    val totalBrokers = connectionStatuses.size
    val activeBrokers = connectionStatuses.values.count { it }

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Overview", style = MaterialTheme.typography.h5)
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.weight(1f).padding(4.dp), elevation = 4.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Brokers Connection Status", style = MaterialTheme.typography.subtitle2)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("$activeBrokers / $totalBrokers Connected", style = MaterialTheme.typography.h6)
                }
            }

            Card(modifier = Modifier.weight(1f).padding(4.dp), elevation = 4.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Total Messages Received", style = MaterialTheme.typography.subtitle2)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("${receivedMessages.size}", style = MaterialTheme.typography.h6)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Recent Messages", style = MaterialTheme.typography.h6)
        Spacer(modifier = Modifier.height(8.dp))

        Card(modifier = Modifier.fillMaxWidth().weight(1f), elevation = 2.dp) {
            if (receivedMessages.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text("No messages received yet", style = MaterialTheme.typography.body2)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Display up to last 10 messages
                    items(receivedMessages.takeLast(10).reversed()) { msg ->
                        Text(msg, style = MaterialTheme.typography.body2)
                        Divider()
                    }
                }
            }
        }
    }
}
