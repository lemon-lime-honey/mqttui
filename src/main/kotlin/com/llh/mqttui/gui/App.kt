package com.llh.mqttui.gui

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.springframework.context.ApplicationContext
import com.llh.mqttui.service.MqttEngineService
import com.llh.mqttui.service.PublishGuiService
import com.llh.mqttui.config.MqttProperties

@Composable
fun App(context: ApplicationContext) {
    val mqttEngineService = context.getBean(MqttEngineService::class.java)
    val mqttProperties = context.getBean(MqttProperties::class.java)
    val publishGuiService = context.getBean(PublishGuiService::class.java)

    var currentTab by remember { mutableStateOf(0) }
    val tabs = listOf("Dashboard", "Publish", "Subscribe", "Connections")

    // State updated from Spring services
    var connectionStatuses by remember { mutableStateOf(mapOf<String, Boolean>()) }
    var receivedMessages by remember { mutableStateOf(listOf<String>()) }
    var sentMessages by remember { mutableStateOf(listOf<String>()) }

    LaunchedEffect(Unit) {
        while (true) {
            connectionStatuses = mqttEngineService.connectionStatus.toMap()
            receivedMessages = mqttEngineService.receivedMessages.toList()
            sentMessages = mqttEngineService.sentMessages.toList()
            delay(1000)
        }
    }

    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("MQTT UI Tool") }
                )
            }
        ) { paddingValues ->
            Column(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
                TabRow(selectedTabIndex = currentTab) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = currentTab == index,
                            onClick = { currentTab = index },
                            text = { Text(title) }
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).padding(16.dp)) {
                    when (currentTab) {
                        0 -> DashboardView(connectionStatuses, receivedMessages)
                        1 -> PublishView(publishGuiService, mqttProperties, sentMessages)
                        2 -> SubscribeView(receivedMessages)
                        3 -> ConnectionsView(connectionStatuses, mqttProperties)
                    }
                }
            }
        }
    }
}
