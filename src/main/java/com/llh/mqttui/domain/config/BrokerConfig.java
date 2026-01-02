package com.llh.mqttui.domain.config;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BrokerConfig {
  private String id;
  private String host;
  private Integer port;

  private String username;
  private String password;
}
