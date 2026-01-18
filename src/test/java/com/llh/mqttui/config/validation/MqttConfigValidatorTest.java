package com.llh.mqttui.config.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.llh.mqttui.config.*;
import com.llh.mqttui.config.exception.InvalidMqttConfigException;

public class MqttConfigValidatorTest {
  private MqttProperties properties;

  @BeforeEach
  void setUp() {
    properties = new MqttProperties();
  }

  @Test
  void shouldThrowExceptionWhenBrokerIdIsDuplicate() {
    BrokerConfig b1 = new BrokerConfig();
    b1.setId("local");

    BrokerConfig b2 = new BrokerConfig();
    b2.setId("local");

    properties.setBrokers(List.of(b1, b2));

    BrokerConfigValidator validator = new BrokerConfigValidator();

    assertThrows(InvalidMqttConfigException.class, () -> validator.validate(properties));
  }

  @Test
  void shouldThrowExceptionWhenReferencingNonExistentBroker() {
    BrokerConfig b1 = new BrokerConfig();
    b1.setId("real-broker");
    properties.setBrokers(List.of(b1));

    SubscribeConfig sub = new SubscribeConfig();
    sub.setBrokerId("fake-broker");
    sub.setTopic("test/topic");
    properties.setSubscribe(List.of(sub));

    TopicConfigValidator validator = new TopicConfigValidator();

    assertThrows(InvalidMqttConfigException.class, () -> validator.validate(properties));
  }

  @Test
  void customTypeOrderSuccessTest() {
    CustomTypeConfig coordinates = new CustomTypeConfig();
    coordinates.setName("coordinates");

    coordinates.getFields().put("latitude", createField("double"));
    coordinates.getFields().put("longitude", createField("double"));

    CustomTypeConfig sensorData = new CustomTypeConfig();
    sensorData.setName("sensorData");
    sensorData.getFields().put("coord", createField("coordinates"));
    sensorData.getFields().put("val", createField("int"));

    properties.getTypes().addAll(List.of(coordinates, sensorData));

    CustomTypeValidator validator = new CustomTypeValidator();
    assertDoesNotThrow(() -> validator.validate(properties));
  }

  @Test
  void customTypeOrderFailTest() {
    CustomTypeConfig sensorData = new CustomTypeConfig();
    sensorData.setName("sensorData");
    sensorData.getFields().put("coord", createField("coordinates"));

    CustomTypeConfig coordinates = new CustomTypeConfig();
    coordinates.setName("coordinates");
    coordinates.getFields().put("x", createField("double"));

    properties.getTypes().addAll(List.of(sensorData, coordinates));

    CustomTypeValidator validator = new CustomTypeValidator();
    assertThrows(InvalidMqttConfigException.class, () -> validator.validate(properties));
  }

  private FieldConfig createField(String type) {
    FieldConfig field = new FieldConfig();
    field.setType(type);
    return field;
  }
}
