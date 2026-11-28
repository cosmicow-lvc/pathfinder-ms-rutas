package com.example.ms_rutas.kafka;

import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class KafkaReplyEnvelope {

    public Map<String, Object> success(Object data) {
        return Map.of("ok", true, "data", data);
    }

    public Map<String, Object> error(String code, String message) {
        return Map.of(
                "ok", false,
                "error", Map.of("code", code, "message", message));
    }
}
