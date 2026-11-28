package com.example.ms_rutas.crud.dto;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;

import com.example.ms_rutas.persistence.Travel;

public record TravelResponse(UUID id, RouteResponse ruta, UUID busId, Integer costo,
                             String divisa, Integer duracionMinutos, String horaSalida,
                             Integer[] diasOperacion, Boolean activo,
                             LocalDateTime createdAt, LocalDateTime updatedAt) {
    public static TravelResponse from(Travel travel) {
        return new TravelResponse(
                travel.getId(),
                RouteResponse.from(travel.getRoute()),
                travel.getBusId(),
                travel.getCosto(),
                travel.getDivisa(),
                travel.getDuracionMinutos(),
                travel.getHoraSalida() == null ? null : travel.getHoraSalida().toString(),
                travel.getDiasOperacion() == null ? null : Arrays.copyOf(travel.getDiasOperacion(), travel.getDiasOperacion().length),
                travel.getActivo(),
                travel.getCreatedAt(),
                travel.getUpdatedAt());
    }
}
