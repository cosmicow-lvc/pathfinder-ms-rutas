package com.example.ms_rutas.crud.dto;

import jakarta.validation.constraints.NotNull;

public record RouteRequest(
        @NotNull(message = "inicioId es obligatorio") Integer inicioId,
        @NotNull(message = "destinoId es obligatorio") Integer destinoId) {
}
