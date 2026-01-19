package com.llh.mqttui.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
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
  void shouldInitializeWithoutErrors() {
    PublishConfig pub = new PublishConfig();
    ScheduleConfig schedule = new ScheduleConfig();
    schedule.setIntervalMs(1000L);
    pub.setSchedule(schedule);
    pub.setTopic("test/topic");
    pub.setBrokerId("test-broker");

    when(properties.getPublish()).thenReturn(List.of(pub));

    assertDoesNotThrow(() -> publishScheduler.init());
  }

  @Test
  void shouldSchedulePublishTask() throws InterruptedException {
    PublishConfig pub = new PublishConfig();
    ScheduleConfig schedule = new ScheduleConfig();
    schedule.setIntervalMs(100L);
    pub.setSchedule(schedule);
    pub.setTopic("test/topic");
    pub.setBrokerId("test-broker");

    when(properties.getPublish()).thenReturn(List.of(pub));

    publishScheduler.init();

    TimeUnit.MILLISECONDS.sleep(300);

    verify(engineService, timeout(500).atLeastOnce()).publish(anyString(), anyString(), anyString(),
        anyInt(), anyBoolean());
  }

  @Test
  void shouldHandleNullIntervalMsGracefully() throws InterruptedException {
    PublishConfig pub = new PublishConfig();
    ScheduleConfig schedule = new ScheduleConfig();
    schedule.setIntervalMs(null);
    pub.setSchedule(schedule);
    pub.setTopic("test/topic");

    when(properties.getPublish()).thenReturn(List.of(pub));

    publishScheduler.init();

    TimeUnit.MILLISECONDS.sleep(150);

    verify(engineService, never()).publish(anyString(), anyString(), anyString(), anyInt(),
        anyBoolean());
  }

  @Test
  void shouldShutdownSchedulerOnPreDestroy() {
    PublishConfig pub = new PublishConfig();
    ScheduleConfig schedule = new ScheduleConfig();
    schedule.setIntervalMs(1000L);
    pub.setSchedule(schedule);
    pub.setTopic("test/topic");
    pub.setBrokerId("test-broker");

    when(properties.getPublish()).thenReturn(List.of(pub));

    publishScheduler.init();

    assertDoesNotThrow(() -> publishScheduler.shutdown());
  }
}
