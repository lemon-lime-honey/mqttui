package com.llh.mqttui.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.llh.mqttui.config.FieldConfig;
import com.llh.mqttui.config.CustomTypeConfig;
import com.llh.mqttui.config.MqttProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;

@Component
@RequiredArgsConstructor
public class MqttMessageConverter {
  private final ObjectMapper objectMapper;
  private final MqttProperties mqttProperties;

  public Map<String, Object> parsePayload(byte[] payload, Map<String, FieldConfig> fieldConfigs) {
    try {
      String payloadStr = new String(payload);
      Map<String, Object> rawMessage = objectMapper.readValue(payloadStr, Map.class);
      
      Map<String, Object> parsedMessage = new LinkedHashMap<>();
      
      for (Map.Entry<String, FieldConfig> entry : fieldConfigs.entrySet()) {
        String fieldName = entry.getKey();
        FieldConfig fieldConfig = entry.getValue();
        Object rawValue = rawMessage.get(fieldName);
        
        if (rawValue != null) {
          Object parsedValue = parseFieldValue(rawValue, fieldConfig);
          parsedMessage.put(fieldName + " (" + fieldConfig.getType() + ")", parsedValue);
          
          if (fieldConfig.getUnit() != null) {
            parsedMessage.put(fieldName + " unit", fieldConfig.getUnit());
          }
          if (fieldConfig.getDescription() != null) {
            parsedMessage.put(fieldName + " description", fieldConfig.getDescription());
          }
        }
      }
      
      return parsedMessage;
    } catch (Exception e) {
      Map<String, Object> errorResult = new HashMap<>();
      errorResult.put("error", "Failed to parse message: " + e.getMessage());
      errorResult.put("rawPayload", new String(payload));
      return errorResult;
    }
  }
  
  private Object parseFieldValue(Object value, FieldConfig fieldConfig) {
    String type = fieldConfig.getType();
    
    if (type == null) {
      return value;
    }
    
    try {
      switch (type.toLowerCase()) {
        case "boolean":
          if (value instanceof Boolean) {
            return value;
          } else if (value instanceof String) {
            return Boolean.parseBoolean((String) value);
          } else {
            return Boolean.valueOf(value.toString());
          }
          
        case "int":
          if (value instanceof Integer) {
            return value;
          } else if (value instanceof String) {
            return Integer.parseInt((String) value);
          } else {
            return Integer.valueOf(value.toString());
          }
          
        case "double":
          if (value instanceof Double) {
            return value;
          } else if (value instanceof String) {
            return Double.parseDouble((String) value);
          } else {
            return Double.valueOf(value.toString());
          }
          
        case "coordinates":
          if (value instanceof Map) {
            Map<?, ?> coordMap = (Map<?, ?>) value;
            double lat = ((Number) coordMap.get("latitude")).doubleValue();
            double lon = ((Number) coordMap.get("longitude")).doubleValue();
            return String.format("Lat: %.6f, Lon: %.6f", lat, lon);
          }
          return value.toString();
          
        case "sensordata":
          if (value instanceof Map) {
            Map<?, ?> sensorMap = (Map<?, ?>) value;
            StringBuilder result = new StringBuilder("Sensor: ");
            
            if (sensorMap.containsKey("temp")) {
              double temp = ((Number) sensorMap.get("temp")).doubleValue();
              result.append(String.format("Temp=%.1f°C", temp));
            }
            
            if (sensorMap.containsKey("active")) {
              boolean active = (Boolean) sensorMap.get("active");
              result.append(String.format(", Active=%s", active ? "Yes" : "No"));
            }
            
            if (sensorMap.containsKey("coord")) {
              String coord = sensorMap.get("coord").toString();
              result.append(String.format(", Coord=%s", coord));
            }
            
            return result.toString();
          }
          return value.toString();
          
        default:
          return value;
      }
    } catch (Exception e) {
      return value + " (parse error: " + e.getMessage() + ")";
    }
  }
}
