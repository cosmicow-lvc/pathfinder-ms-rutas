package com.example.ms_rutas.crud.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CityUpdateRequest(
        @NotNull(message = "El id es obligatorio") Integer id,
        @NotBlank(message = "El nombre no puede estar vacio") String nombre,
        @NotBlank(message = "El pais no puede estar vacio") String pais,
        @NotBlank(message = "La region no puede estar vacia") String region) {
}
