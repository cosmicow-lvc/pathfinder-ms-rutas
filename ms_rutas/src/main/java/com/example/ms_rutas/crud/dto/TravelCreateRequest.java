package com.example.ms_rutas.crud.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TravelCreateRequest(
        @NotNull(message = "rutaId es obligatorio") UUID rutaId,
        @NotNull(message = "busId es obligatorio") UUID busId,
        @NotNull(message = "costo es obligatorio") @Positive(message = "El costo debe ser positivo") Integer costo,
        @NotBlank(message = "La divisa no puede estar vacia") String divisa,
        @NotNull(message = "duracionMinutos es obligatorio")
        @Positive(message = "La duracion debe ser positiva") Integer duracionMinutos,
        @NotBlank(message = "horaSalida es obligatoria") String horaSalida,
        @NotEmpty(message = "diasOperacion no puede estar vacio") Integer[] diasOperacion) {
}
