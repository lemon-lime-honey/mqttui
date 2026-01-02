package com.llh.mqttui.domain.config;

import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PublishConfig {
  private String brokerId;
  private String topic;
  private int qos = 0;
  private boolean retain = false;
  private Map<String, String> payload = new LinkedHashMap<>();
  private ScheduleConfig schedule;
}
