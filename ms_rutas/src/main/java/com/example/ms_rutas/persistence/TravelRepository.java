package com.example.ms_rutas.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TravelRepository extends JpaRepository<Travel, UUID> {
    boolean existsByRouteId(UUID routeId);
}
