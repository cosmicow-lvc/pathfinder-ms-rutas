package com.example.ms_rutas.crud.dto;

import jakarta.validation.constraints.NotBlank;

public record CityRequest(
        @NotBlank(message = "El nombre no puede estar vacio") String nombre,
        @NotBlank(message = "El pais no puede estar vacio") String pais,
        @NotBlank(message = "La region no puede estar vacia") String region) {
}
