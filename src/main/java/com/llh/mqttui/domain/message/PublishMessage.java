package com.llh.mqttui.domain.message;

import java.time.LocalDateTime;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class PublishMessage {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String brokerId;

  @Column(nullable = false)
  private String brokerHost;

  @Column(nullable = false)
  private String brokerPort;

  @Column(nullable = false)
  private String topic;

  @CreatedDate
  @Column(nullable = false, updatable = false)
  private LocalDateTime timestamp;

  @Column(nullable = false, updatable = false)
  private Boolean status;

  @Lob
  @Column(nullable = false)
  private String message;
}
