package com.llh.mqttui.repository;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import com.llh.mqttui.domain.message.SubscribeMessage;
import jakarta.persistence.EntityManager;

@DataJpaTest
public class SubscribeMessageRepositoryTest {
  @Autowired
  SubscribeMessageRepository repository;

  @Autowired
  EntityManager em;

  @Test
  void save_and_load_subscribe_message() {
    SubscribeMessage message =
        SubscribeMessage.of("local", "localhost", 1883, "test/topic", "payload");

    SubscribeMessage saved = repository.save(message);

    em.flush();
    em.clear();

    SubscribeMessage found = repository.findById(saved.getId()).orElseThrow();

    assertThat(found.getBrokerId()).isEqualTo("local");
    assertThat(found.getTopic()).isEqualTo("test/topic");
    assertThat(found.getMessage()).isEqualTo("payload");
    assertThat(found.getTimestamp()).isNotNull();
  }
}
