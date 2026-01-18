package com.llh.mqttui.config.validation;

import com.llh.mqttui.config.MqttProperties;
import com.llh.mqttui.config.exception.InvalidMqttConfigException;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class PublishConfigValidator implements MqttConfigValidator {

  private final Set<String> PRIMITIVE_TYPES = Set.of("string", "int", "double", "boolean", "enum");

  @Override
  public void validate(MqttProperties properties) {
    Set<String> brokerIds =
        properties.getBrokers().stream().map(b -> b.getId()).collect(Collectors.toSet());

    Set<String> customTypeNames = properties.getTypes().stream().map(t -> t.getName().toLowerCase())
        .collect(Collectors.toSet());

    for (var pub : properties.getPublish()) {
      if (pub.getTopic() == null || pub.getTopic().isBlank()) {
        throw new InvalidMqttConfigException("Publish topic must not be empty");
      }

      if (!brokerIds.contains(pub.getBrokerId())) {
        throw new InvalidMqttConfigException(String
            .format("Broker ID '%s' not found for topic '%s'", pub.getBrokerId(), pub.getTopic()));
      }

      pub.getFields().forEach((fieldName, fieldConfig) -> {
        String type = fieldConfig.getType().toLowerCase();
        if (!PRIMITIVE_TYPES.contains(type) && !customTypeNames.contains(type)) {
          throw new InvalidMqttConfigException(
              String.format("Unknown type '%s' in publish field '%s'", type, fieldName));
        }
      });
    }
  }
}
