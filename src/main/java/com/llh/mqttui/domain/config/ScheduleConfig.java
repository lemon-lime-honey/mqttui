package com.llh.mqttui.domain.config;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ScheduleConfig {
  private ScheduleType type;
  private Long intervalMs;
  private String cron;
}
