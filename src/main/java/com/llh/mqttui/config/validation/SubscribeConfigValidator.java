package com.llh.mqttui.config.validation;

import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import com.llh.mqttui.config.MqttProperties;
import com.llh.mqttui.config.exception.InvalidMqttConfigException;

@Component
public class SubscribeConfigValidator implements MqttConfigValidator {
  private final Set<String> PRIMITIVE_TYPES = Set.of("string", "int", "double", "boolean", "enum");

  @Override
  public void validate(MqttProperties properties) {
    Set<String> customTypeNames = properties.getTypes().stream().map(t -> t.getName().toLowerCase())
        .collect(Collectors.toSet());

    for (var sub : properties.getSubscribe()) {
      sub.getFields().forEach((fieldName, fieldConfig) -> {
        String type = fieldConfig.getType().toLowerCase();

        if (!PRIMITIVE_TYPES.contains(type) && !customTypeNames.contains(type)) {
          throw new InvalidMqttConfigException(
              String.format("Unknown type '%s' in topic '%s'", type, sub.getTopic()));
        }
      });
    }
  }
}
