package com.llh.mqttui.service;

import com.llh.mqttui.config.MqttProperties;
import com.llh.mqttui.config.BrokerConfig;
import com.llh.mqttui.domain.message.SubscribeMessage;
import com.llh.mqttui.domain.message.PublishMessage;
import com.llh.mqttui.repository.SubscribeMessageRepository;
import com.llh.mqttui.repository.PublishMessageRepository;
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
public class MqttEngineService {

  private final MqttProperties properties;
  private final SubscribeMessageRepository subscribeMessageRepository;
  private final PublishMessageRepository publishMessageRepository;
  private final Map<String, IMqttClient> clients = new ConcurrentHashMap<>();
  private final Map<String, Boolean> connectionStatus = new ConcurrentHashMap<>();
  private final List<String> receivedMessages = new ArrayList<>();
  private final List<String> sentMessages = new ArrayList<>();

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
        log.info("Connected to broker: {}", brokerConfig.getId());

        subscribeToTopics(brokerConfig.getId(), client);

       } catch (Exception e) {
        connectionStatus.put(brokerConfig.getId(), false);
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
              
              BrokerConfig brokerConfig = properties.getBrokers().stream()
                  .filter(b -> b.getId().equals(brokerId))
                  .findFirst()
                  .orElse(null);
              
              if (brokerConfig != null) {
                SubscribeMessage subscribeMessage = SubscribeMessage.of(
                    brokerId,
                    brokerConfig.getHost(),
                    brokerConfig.getPort(),
                    topic,
                    payload
                );
                subscribeMessageRepository.save(subscribeMessage);
              }
              
              receivedMessages.add(payload);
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
        String messageLog = String.format("[%s] %s -> %s", brokerId, topic, payload);
        sentMessages.add(messageLog);
        
        BrokerConfig brokerConfig = properties.getBrokers().stream()
            .filter(b -> b.getId().equals(brokerId))
            .findFirst()
            .orElse(null);
        
        if (brokerConfig != null) {
          PublishMessage publishMessage = PublishMessage.of(
              brokerId,
              brokerConfig.getHost(),
              brokerConfig.getPort(),
              topic,
              true,
              payload
          );
          publishMessageRepository.save(publishMessage);
        }
        
        log.debug("Message published to {}: {}", topic, payload);
      } catch (Exception e) {
        log.error("Error publishing to topic {}: {}", topic, e.getMessage());
      }
    } else {
      log.warn("Cannot publish. Broker client [{}] not connected.", brokerId);
    }
  }

  public Map<String, Boolean> getConnectionStatus() {
    return connectionStatus;
  }

  public List<String> getReceivedMessages() {
    return new ArrayList<>(receivedMessages);
  }

  public void clearReceivedMessages() {
    receivedMessages.clear();
  }

  public List<String> getSentMessages() {
    return new ArrayList<>(sentMessages);
  }

  public void clearSentMessages() {
    sentMessages.clear();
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
