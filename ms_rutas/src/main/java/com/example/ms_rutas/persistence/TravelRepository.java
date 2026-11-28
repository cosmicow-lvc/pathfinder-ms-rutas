package com.example.ms_rutas.persistence;

import java.util.UUID;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TravelRepository extends JpaRepository<Travel, UUID> {
    boolean existsByRouteId(UUID routeId);
    List<Travel> findByBusIdAndActivoTrue(UUID busId);

    @Query("""
            select t from Travel t
            join fetch t.route r
            join fetch r.inicio
            join fetch r.destino
            where (:inicioId is null or r.inicio.id = :inicioId)
              and (:destinoId is null or r.destino.id = :destinoId)
              and (:soloActivos is null or t.activo = :soloActivos)
            """)
    List<Travel> findTravels(@Param("inicioId") Integer inicioId,
                             @Param("destinoId") Integer destinoId,
                             @Param("soloActivos") Boolean soloActivos);
}
