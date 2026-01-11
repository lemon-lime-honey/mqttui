package com.llh.mqttui.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import lombok.Getter;
import lombok.Setter;

@ConfigurationProperties(prefix = "mqtt")
@Getter
@Setter
public class MqttProperties {
  private List<BrokerConfig> brokers = new ArrayList<>();
  private List<CustomTypeConfig> types = new ArrayList<>();
  private List<SubscribeConfig> subscribe = new ArrayList<>();
  private List<PublishConfig> publish = new ArrayList<>();
}
