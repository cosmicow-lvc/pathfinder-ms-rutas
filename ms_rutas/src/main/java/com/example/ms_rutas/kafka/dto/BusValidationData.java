package com.example.ms_rutas.kafka.dto;

import java.util.UUID;

public record BusValidationData(UUID busId, Boolean exists, String estado, Boolean available) {
}
