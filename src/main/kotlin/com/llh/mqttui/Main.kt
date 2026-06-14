package com.llh.mqttui

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.springframework.boot.WebApplicationType
import org.springframework.boot.builder.SpringApplicationBuilder
import com.llh.mqttui.gui.App

fun main(args: Array<String>) {
    val context = SpringApplicationBuilder(MqttuiApplication::class.java)
        .web(WebApplicationType.NONE)
        .headless(false)
        .run(*args)

    application {
        Window(
            onCloseRequest = {
                context.close()
                exitApplication()
            },
            title = "MQTT UI"
        ) {
            App(context)
        }
    }
}
