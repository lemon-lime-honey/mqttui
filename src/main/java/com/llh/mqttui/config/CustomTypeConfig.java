package com.llh.mqttui.config;

import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomTypeConfig {
  private String name;
  private Map<String, FieldConfig> fields = new LinkedHashMap<>();
}
