package com.llh.mqttui.domain.config;

import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubscribeConfig {
  private String brokerId;
  private String topic;
  private boolean store = true;
  private Map<String, String> fields = new LinkedHashMap<>();
}
