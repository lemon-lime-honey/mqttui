package com.llh.mqttui.config.validation;

import org.springframework.stereotype.Component;
import com.llh.mqttui.config.MqttProperties;
import com.llh.mqttui.config.ScheduleType;
import com.llh.mqttui.config.exception.InvalidMqttConfigException;

@Component
public class ScheduleConfigValidator implements MqttConfigValidator {
  @Override
  public void validate(MqttProperties properties) {
    for (var pub : properties.getPublish()) {
      if (pub.getSchedule() != null) {
        var schedule = pub.getSchedule();
        if (schedule.getType() == ScheduleType.FIXED_RATE && schedule.getIntervalMs() == null) {
          throw new InvalidMqttConfigException(
              "intervalMs is required for FIXED_RATE schedule in topic: " + pub.getTopic());
        }
        if (schedule.getType() == ScheduleType.CRON
            && (schedule.getCron() == null || schedule.getCron().isBlank())) {
          throw new InvalidMqttConfigException(
              "cron expression is required for CRON schedule in topic: " + pub.getTopic());
        }
      }
    }
  }
}
