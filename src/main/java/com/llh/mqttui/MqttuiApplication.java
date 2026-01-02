package com.llh.mqttui;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import com.llh.mqttui.config.MqttProperties;

@SpringBootApplication
@EnableJpaAuditing
@ConfigurationPropertiesScan
public class MqttuiApplication {

  public static void main(String[] args) {
    SpringApplication.run(MqttuiApplication.class, args);
  }

}
