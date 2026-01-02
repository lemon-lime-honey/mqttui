package com.llh.mqttui.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import com.llh.mqttui.config.BrokerConfig;
import com.llh.mqttui.config.MqttProperties;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;

@SpringBootTest
@TestPropertySource("classpath:application-test.yml")
class MqttPropertiesTest {
  @Autowired
  MqttProperties mqttProperties;

  @DisplayName("mqttConfigShouldBindCorrectly")
  @Test
  void mqttConfigShouldBindCorrectly() {
    assertThat(mqttProperties).isNotNull();

    assertThat(mqttProperties.getBrokers()).hasSize(1);

    BrokerConfig broker = mqttProperties.getBrokers().get(0);
    assertThat(broker.getId()).isEqualTo("local-dev");
    assertThat(broker.getHost()).isEqualTo("localhost");
    assertThat(broker.getPort()).isEqualTo(1883);
  }

  @DisplayName("subscribeConfigShouldReferenceValidBroker")
  @Test
  void subscribeConfigShouldReferenceValidBroker() {
    List<String> brokerIds = mqttProperties.getBrokers().stream().map(BrokerConfig::getId).toList();

    mqttProperties.getSubscribe().forEach(subscribe -> {
      assertThat(brokerIds).as("subscribe brokerId must exist: %s", subscribe.getBrokerId())
          .contains(subscribe.getBrokerId());
    });
  }

  @DisplayName("publishConfigShouldReferenceValidBroker")
  @Test
  void publishConfigShouldReferenceValidBroker() {
    List<String> brokerIds = mqttProperties.getBrokers().stream().map(BrokerConfig::getId).toList();

    mqttProperties.getPublish().forEach(publish -> {
      assertThat(brokerIds).as("publish brokerId must exist: %s", publish.getBrokerId())
          .contains(publish.getBrokerId());
    });
  }

  @DisplayName("topicShouldNotBeBlank")
  @Test
  void topicShouldNotBeBlank() {
    mqttProperties.getSubscribe().forEach(sub -> {
      assertThat(sub.getTopic()).as("subscribe topic must not be blank").isNotBlank();
    });

    mqttProperties.getPublish().forEach(pub -> {
      assertThat(pub.getTopic()).as("publish topic must not be blank").isNotBlank();
    });
  }


  @DisplayName("brokerIdShouldBeUnique")
  @Test
  void brokerIdShouldBeUnique() {
    List<String> ids = mqttProperties.getBrokers().stream().map(BrokerConfig::getId).toList();

    assertThat(ids).doesNotHaveDuplicates();
  }
}
