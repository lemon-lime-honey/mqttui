package com.llh.mqttui.service;

import com.llh.mqttui.config.MqttProperties;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.IMqttClient;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class MqttEngineService {

  private final MqttProperties properties;
  private final Map<String, IMqttClient> clients = new ConcurrentHashMap<>();

  @PostConstruct
  public void init() {
    connectAndSubscribe();
  }

  private void connectAndSubscribe() {
    properties.getBrokers().forEach(brokerConfig -> {
      try {
        String serverUri =
            String.format("tcp://%s:%d", brokerConfig.getHost(), brokerConfig.getPort());
        IMqttClient client = new MqttClient(serverUri, brokerConfig.getId());

        MqttConnectOptions options = new MqttConnectOptions();
        options.setAutomaticReconnect(true);
        options.setCleanSession(true);

        client.connect(options);
        clients.put(brokerConfig.getId(), client);
        log.info("Connected to broker: {}", brokerConfig.getId());

        subscribeToTopics(brokerConfig.getId(), client);

      } catch (Exception e) {
        log.error("Broker connection error [{}]: {}", brokerConfig.getId(), e.getMessage());
      }
    });
  }

  private void subscribeToTopics(String brokerId, IMqttClient client) {
    properties.getSubscribe().stream().filter(sub -> sub.getBrokerId().equals(brokerId))
        .forEach(subConfig -> {
          try {
            client.subscribe(subConfig.getTopic(), (topic, message) -> {
              log.info("Message received from [{}]: {}", topic, new String(message.getPayload()));
            });
            log.info("Subscribed to topic: {} on broker: {}", subConfig.getTopic(), brokerId);
          } catch (Exception e) {
            log.error("Subscription error for topic [{}]: {}", subConfig.getTopic(),
                e.getMessage());
          }
        });
  }

  public void publish(String brokerId, String topic, String payload, int qos, boolean retain) {
    IMqttClient client = clients.get(brokerId);
    if (client != null && client.isConnected()) {
      try {
        client.publish(topic, payload.getBytes(), qos, retain);
        log.debug("Message published to {}: {}", topic, payload);
      } catch (Exception e) {
        log.error("Error publishing to topic {}: {}", topic, e.getMessage());
      }
    } else {
      log.warn("Cannot publish. Broker client [{}] not connected.", brokerId);
    }
  }

  @PreDestroy
  public void stop() {
    clients.values().forEach(client -> {
      try {
        if (client.isConnected())
          client.disconnect();
      } catch (Exception ignored) {
      }
    });
  }
}
