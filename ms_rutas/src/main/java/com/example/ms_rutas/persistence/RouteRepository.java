package com.example.ms_rutas.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RouteRepository extends JpaRepository<Route, UUID> {
}
