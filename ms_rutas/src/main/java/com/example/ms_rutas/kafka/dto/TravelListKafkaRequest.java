package com.example.ms_rutas.kafka.dto;

public record TravelListKafkaRequest(Integer inicioId, Integer destinoId,
                                     Integer diaOperacion, Boolean soloActivos) {
}
