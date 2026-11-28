package com.example.ms_rutas.crud.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record TravelUpdateRequest(
        @NotNull(message = "El id es obligatorio") UUID id,
        Integer costo,
        String divisa,
        Integer duracionMinutos,
        String horaSalida,
        Integer[] diasOperacion,
        Boolean activo) {
}
