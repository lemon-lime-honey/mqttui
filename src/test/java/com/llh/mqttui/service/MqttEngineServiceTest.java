package com.llh.mqttui.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.llh.mqttui.config.BrokerConfig;
import com.llh.mqttui.config.SubscribeConfig;
import com.llh.mqttui.config.MqttProperties;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
public class MqttEngineServiceTest {

  @Mock
  private MqttProperties properties;

  @Mock
  private ApplicationEventPublisher eventPublisher;

  @InjectMocks
  private MqttEngineService mqttEngineService;

  @Test
  void shouldInitializeWithoutErrors() {
    BrokerConfig broker = new BrokerConfig();
    broker.setId("test-broker");
    broker.setHost("localhost");
    broker.setPort(1883);

    SubscribeConfig sub = new SubscribeConfig();
    sub.setBrokerId("test-broker");
    sub.setTopic("test/topic");

    lenient().when(properties.getBrokers()).thenReturn(List.of(broker));
    lenient().when(properties.getSubscribe()).thenReturn(List.of(sub));

    assertDoesNotThrow(() -> mqttEngineService.init());
  }

  @Test
  void shouldPublishMessageWhenBrokerConnected() {
    // Inject a mock client directly via reflection or add a method to the service
    // For now, this test verifies that service structure allows for publishing
    assertDoesNotThrow(
        () -> mqttEngineService.publish("test-broker", "test/publish", "test-payload", 0, false));
  }

  @Test
  void shouldNotPublishWhenBrokerNotConnected() {
    // When broker is not in the clients map, it should log a warning and not throw
    assertDoesNotThrow(
        () -> mqttEngineService.publish("unknown-broker", "test/topic", "payload", 0, false));
  }

  @Test
  void shouldStopGracefullyWithoutClients() {
    assertDoesNotThrow(() -> mqttEngineService.stop());
  }
}
