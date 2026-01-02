package com.llh.mqttui;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import com.llh.mqttui.domain.config.MqttProperties;

@SpringBootApplication
@ConfigurationPropertiesScan
public class MqttuiApplication {

  public static void main(String[] args) {
    SpringApplication.run(MqttuiApplication.class, args);
  }

}
