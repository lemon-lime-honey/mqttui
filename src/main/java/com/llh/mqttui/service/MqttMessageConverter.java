package com.llh.mqttui.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.llh.mqttui.config.FieldConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class MqttMessageConverter {
  private final ObjectMapper objectMapper;

  public Map<String, Object> parsePayload(byte[] payload, Map<String, FieldConfig> fieldConfigs) {
    return null;
  }
}
