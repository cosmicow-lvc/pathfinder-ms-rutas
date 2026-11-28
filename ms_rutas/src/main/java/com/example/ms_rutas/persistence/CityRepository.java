package com.example.ms_rutas.persistence;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CityRepository extends JpaRepository<City, Integer> {
    List<City> findByPaisIgnoreCase(String pais);
    boolean existsByNombreIgnoreCaseAndPaisIgnoreCaseAndRegionIgnoreCase(
            String nombre, String pais, String region);
}
