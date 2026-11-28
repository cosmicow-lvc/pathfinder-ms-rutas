package com.example.ms_rutas.kafka;

import java.util.UUID;

public interface BusValidationClient {
    void validate(UUID busId, String correlationId);
}
