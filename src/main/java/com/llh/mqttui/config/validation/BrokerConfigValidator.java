package com.llh.mqttui.config.validation;

import org.springframework.stereotype.Component;
import com.llh.mqttui.config.BrokerConfig;
import com.llh.mqttui.config.MqttProperties;
import com.llh.mqttui.config.exception.InvalidMqttConfigException;

@Component
public class BrokerConfigValidator implements MqttConfigValidator {
  @Override
  public void validate(MqttProperties properties) {
    long unique = properties.getBrokers().stream().map(BrokerConfig::getId).distinct().count();

    if (unique != properties.getBrokers().size()) {
      throw new InvalidMqttConfigException("Duplicate broker IDs found in configuration.");
    }
  }
}
