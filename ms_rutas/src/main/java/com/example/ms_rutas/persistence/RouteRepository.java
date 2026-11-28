package com.example.ms_rutas.persistence;

import java.util.UUID;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RouteRepository extends JpaRepository<Route, UUID> {
    List<Route> findByInicioId(Integer inicioId);
    List<Route> findByDestinoId(Integer destinoId);
    List<Route> findByInicioIdAndDestinoId(Integer inicioId, Integer destinoId);
    boolean existsByInicioIdAndDestinoId(Integer inicioId, Integer destinoId);
    boolean existsByInicioIdOrDestinoId(Integer cityId, Integer sameCityId);
}
