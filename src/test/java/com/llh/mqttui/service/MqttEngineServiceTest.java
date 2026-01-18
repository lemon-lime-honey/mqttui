package com.llh.mqttui.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import com.llh.mqttui.config.BrokerConfig;
import com.llh.mqttui.config.MqttProperties;

@ExtendWith(MockitoExtension.class)
public class MqttEngineServiceTest {

  @Mock
  private MqttProperties properties;

  @InjectMocks
  private MqttEngineService mqttEngineService;

  @BeforeEach
  void setUp() {
    BrokerConfig broker = new BrokerConfig();
    broker.setId("test-broker");
    broker.setHost("localhost");
    broker.setPort(1883);

    Mockito.when(properties.getBrokers()).thenReturn(List.of(broker));
  }

  @Test
  void engineInitializationTest() {
    assertDoesNotThrow(() -> mqttEngineService.init());
  }
}
