package com.llh.mqttui.service;

import com.llh.mqttui.config.MqttProperties;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class MqttPublishScheduler {

  private final MqttProperties properties;
  private final MqttEngineService engineService;
  private final ThreadPoolTaskScheduler taskScheduler = new ThreadPoolTaskScheduler();

  @PostConstruct
  public void init() {
    taskScheduler.initialize();
    startSchedules();
  }

  private void startSchedules() {
    properties.getPublish().stream().filter(pub -> pub.getSchedule() != null).forEach(pubConfig -> {
      long intervalMs = pubConfig.getSchedule().getIntervalMs();

      taskScheduler.scheduleAtFixedRate(() -> {
        try {
          log.info("Scheduled publish to topic: {} (interval: {}ms)", pubConfig.getTopic(),
              intervalMs);
        } catch (Exception e) {
          log.error("Failed to execute scheduled publish for topic: {}", pubConfig.getTopic(), e);
        }
      }, Duration.ofMillis(intervalMs));
    });
  }
}
