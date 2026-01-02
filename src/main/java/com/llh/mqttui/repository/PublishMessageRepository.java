package com.llh.mqttui.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.llh.mqttui.domain.message.PublishMessage;

public interface PublishMessageRepository extends JpaRepository<PublishMessage, Long> {
}
