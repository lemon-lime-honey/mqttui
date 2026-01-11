package com.llh.mqttui.config;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FieldConfig {
  private String type;
  private List<String> options;
  private String unit;
  private String description;
}
