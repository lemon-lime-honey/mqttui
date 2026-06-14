package com.llh.mqttui.service;

import com.llh.mqttui.config.MqttProperties;
import com.llh.mqttui.config.BrokerConfig;
import com.llh.mqttui.domain.event.MessageReceivedEvent;
import com.llh.mqttui.domain.event.MessagePublishedEvent;
import com.llh.mqttui.domain.event.BrokerConnectionEvent;
import org.springframework.context.ApplicationEventPublisher;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.IMqttClient;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class MqttEngineService implements MqttPublisher, MqttConnectionManager {

  private final MqttProperties properties;
  private final ApplicationEventPublisher eventPublisher;
  private final Map<String, IMqttClient> clients = new ConcurrentHashMap<>();
  private final Map<String, Boolean> connectionStatus = new ConcurrentHashMap<>();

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
        connectionStatus.put(brokerConfig.getId(), true);
        eventPublisher.publishEvent(new BrokerConnectionEvent(brokerConfig.getId(), true));

        subscribeToTopics(brokerConfig.getId(), client);

       } catch (Exception e) {
        connectionStatus.put(brokerConfig.getId(), false);
        eventPublisher.publishEvent(new BrokerConnectionEvent(brokerConfig.getId(), false));
        log.error("Broker connection error [{}]: {}", brokerConfig.getId(), e.getMessage());
      }
    });
  }

  private void subscribeToTopics(String brokerId, IMqttClient client) {
    properties.getSubscribe().stream().filter(sub -> sub.getBrokerId().equals(brokerId))
        .forEach(subConfig -> {
          try {
            client.subscribe(subConfig.getTopic(), (topic, message) -> {
              String payload = new String(message.getPayload());
              log.info("Message received from [{}]: {}", topic, payload);
              eventPublisher.publishEvent(new MessageReceivedEvent(brokerId, topic, payload));
            });
            log.info("Subscribed to topic: {} on broker: {}", subConfig.getTopic(), brokerId);
          } catch (Exception e) {
            log.error("Subscription error for topic [{}]: {}", subConfig.getTopic(),
                e.getMessage());
          }
        });
  }

  @Override
  public void publish(String brokerId, String topic, String payload, int qos, boolean retain) {
    IMqttClient client = clients.get(brokerId);
    if (client != null && client.isConnected()) {
      try {
        client.publish(topic, payload.getBytes(), qos, retain);
        eventPublisher.publishEvent(new MessagePublishedEvent(brokerId, topic, payload));
        
        log.debug("Message published to {}: {}", topic, payload);
      } catch (Exception e) {
        log.error("Error publishing to topic {}: {}", topic, e.getMessage());
      }
    } else {
      log.warn("Cannot publish. Broker client [{}] not connected.", brokerId);
    }
  }

  @Override
  public Map<String, Boolean> getConnectionStatus() {
    return connectionStatus;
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
