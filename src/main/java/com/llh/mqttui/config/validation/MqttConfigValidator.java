package com.llh.mqttui.config.validation;

import com.llh.mqttui.config.MqttProperties;

public interface MqttConfigValidator {
  void validate(MqttProperties properties);
}
