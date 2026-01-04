package com.llh.mqttui.config.validation;

import java.util.List;
import org.springframework.stereotype.Component;
import com.llh.mqttui.config.MqttProperties;
import jakarta.annotation.PostConstruct;

@Component
public class MqttPropertiesValidator {

  private final List<MqttConfigValidator> validators;
  private final MqttProperties properties;

  public MqttPropertiesValidator(List<MqttConfigValidator> validators, MqttProperties properties) {
    this.validators = validators;
    this.properties = properties;
  }

  public void validate(MqttProperties properties) {
    validators.forEach(v -> v.validate(properties));
  }

  @PostConstruct
  public void init() {
    validate(this.properties);
  }
}
