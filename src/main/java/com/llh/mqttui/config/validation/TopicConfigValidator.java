package com.llh.mqttui.config.validation;

import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import com.llh.mqttui.config.BrokerConfig;
import com.llh.mqttui.config.MqttProperties;
import com.llh.mqttui.config.exception.InvalidMqttConfigException;

@Component
public class TopicConfigValidator implements MqttConfigValidator {
  @Override
  public void validate(MqttProperties properties) {
    Set<String> brokerIds =
        properties.getBrokers().stream().map(BrokerConfig::getId).collect(Collectors.toSet());

    properties.getSubscribe().forEach(sub -> {
      if (!brokerIds.contains(sub.getBrokerId())) {
        throw new InvalidMqttConfigException(
            "Broker ID '" + sub.getBrokerId() + "' not found for topic: " + sub.getTopic());
      }
    });

    properties.getPublish().forEach(pub -> {
      if (!brokerIds.contains(pub.getBrokerId())) {
        throw new InvalidMqttConfigException(
            "Broker ID '" + pub.getBrokerId() + "' not found for topic: " + pub.getTopic());
      }
    });
  }
}
