package com.example.ms_rutas.kafka.dto;

import java.util.UUID;

public record BusStatusChangedData(
        UUID busId,
        String estadoAnterior,
        String estadoNuevo) {
}
