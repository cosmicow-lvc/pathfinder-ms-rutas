package com.example.ms_rutas.kafka.dto;

public record BusStatusChangedEvent(
        String eventId,
        String eventType,
        String occurredAt,
        String correlationId,
        BusStatusChangedData data) {
}
