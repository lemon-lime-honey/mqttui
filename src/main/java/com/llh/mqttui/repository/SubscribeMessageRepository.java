package com.llh.mqttui.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.llh.mqttui.domain.message.SubscribeMessage;

public interface SubscribeMessageRepository extends JpaRepository<SubscribeMessage, Long> {
}
