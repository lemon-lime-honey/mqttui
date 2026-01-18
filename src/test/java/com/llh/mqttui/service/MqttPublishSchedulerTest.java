package com.llh.mqttui.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import com.llh.mqttui.config.MqttProperties;
import com.llh.mqttui.config.PublishConfig;
import com.llh.mqttui.config.ScheduleConfig;

@ExtendWith(MockitoExtension.class)
public class MqttPublishSchedulerTest {

  @Mock
  private MqttProperties properties;

  @Mock
  private MqttEngineService engineService;

  @InjectMocks
  private MqttPublishScheduler publishScheduler;

  @Test
  void schedulerStartTest() {
    PublishConfig pub = new PublishConfig();
    ScheduleConfig schedule = new ScheduleConfig();
    schedule.setIntervalMs(1000L);
    pub.setSchedule(schedule);
    pub.setTopic("test/topic");

    Mockito.when(properties.getPublish()).thenReturn(List.of(pub));

    assertDoesNotThrow(() -> publishScheduler.init());
  }
}
