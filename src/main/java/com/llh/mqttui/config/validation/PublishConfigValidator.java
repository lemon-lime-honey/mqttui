package com.llh.mqttui.config.validation;

import org.springframework.stereotype.Component;
import com.llh.mqttui.config.MqttProperties;
import com.llh.mqttui.config.exception.InvalidMqttConfigException;

@Component
public class PublishConfigValidator implements MqttConfigValidator {
  @Override
  public void validate(MqttProperties properties) {
    for (var publish : properties.getPublish()) {
      if (publish.getTopic() == null || publish.getTopic().isBlank()) {
        throw new InvalidMqttConfigException("Publish topic must not be empty");
      }
    }
  }
}
