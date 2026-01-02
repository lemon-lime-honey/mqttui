package com.llh.mqttui.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import com.llh.mqttui.domain.message.PublishMessage;
import jakarta.persistence.EntityManager;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class PublishMessageRepositoryTest {
  @Autowired
  PublishMessageRepository repository;

  @Autowired
  EntityManager em;

  @Test
  void save_and_find_publish_message() {
    PublishMessage message =
        PublishMessage.of("local", "localhost", 1883, "test/topic", true, "hello");

    PublishMessage saved = repository.save(message);

    em.flush();
    em.clear();

    PublishMessage found = repository.findById(saved.getId()).orElseThrow();

    assertThat(found.getTopic()).isEqualTo("test/topic");
    assertThat(found.isStatus()).isTrue();
    assertThat(found.getMessage()).isEqualTo("hello");
    assertThat(found.getTimestamp()).isNotNull();
  }
}
