package com.llh.mqttui.config.validation;

import java.util.List;
import com.llh.mqttui.config.MqttProperties;
import com.llh.mqttui.config.exception.InvalidMqttConfigException;

public class SubscribeConfigValidator implements MqttConfigValidator {
  private final List<String> SUPPORTED_TYPES =
      List.of("string", "int", "double", "boolean", "enum");

  @Override
  public void validate(MqttProperties properties) {
    for (var sub : properties.getSubscribe()) {
      sub.getFields().forEach((fieldName, typeName) -> {
        if (!SUPPORTED_TYPES.contains(typeName.toLowerCase())) {
          throw new InvalidMqttConfigException(
              "Unsupported type: " + typeName + " in field: " + fieldName);
        }
      });
    }
  }
}
