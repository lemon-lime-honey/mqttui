package com.llh.mqttui.config.validation;

import com.llh.mqttui.config.CustomTypeConfig;
import com.llh.mqttui.config.MqttProperties;
import com.llh.mqttui.config.exception.InvalidMqttConfigException;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class CustomTypeValidator implements MqttConfigValidator {

  private final Set<String> PRIMITIVE_TYPES = Set.of("string", "int", "double", "boolean", "enum");

  @Override
  public void validate(MqttProperties properties) {
    Set<String> validTypes = new HashSet<>(PRIMITIVE_TYPES);

    for (CustomTypeConfig typeConfig : properties.getTypes()) {
      String name = typeConfig.getName();

      if (validTypes.contains(name)) {
        throw new InvalidMqttConfigException("Duplicate type definition: " + name);
      }

      typeConfig.getFields().forEach((fieldName, fieldConfig) -> {
        String type = fieldConfig.getType().toLowerCase(); // 객체에서 type 꺼내기
        if (!validTypes.contains(type)) {
          throw new InvalidMqttConfigException(
              String.format("Invalid type '%s' in '%s.%s'. Not defined yet (check order).", type,
                  name, fieldName));
        }
      });

      validTypes.add(name);
    }
  }
}
