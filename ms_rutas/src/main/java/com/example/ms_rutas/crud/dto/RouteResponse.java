package com.example.ms_rutas.crud.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.example.ms_rutas.persistence.Route;

public record RouteResponse(UUID id, CityResponse inicio, CityResponse destino,
                            LocalDateTime createdAt, LocalDateTime updatedAt) {
    public static RouteResponse from(Route route) {
        return new RouteResponse(
                route.getId(),
                CityResponse.from(route.getInicio()),
                CityResponse.from(route.getDestino()),
                route.getCreatedAt(),
                route.getUpdatedAt());
    }
}
