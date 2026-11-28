package com.example.ms_rutas.crud;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.example.ms_rutas.crud.dto.CityRequest;
import com.example.ms_rutas.crud.exception.DomainException;
import com.example.ms_rutas.persistence.City;
import com.example.ms_rutas.persistence.CityRepository;
import com.example.ms_rutas.persistence.RouteRepository;

class CityServiceTest {

    @Test
    void createRejectsDuplicateCity() {
        CityRepository cityRepository = mock(CityRepository.class);
        RouteRepository routeRepository = mock(RouteRepository.class);
        when(cityRepository.existsByNombreIgnoreCaseAndPaisIgnoreCaseAndRegionIgnoreCase(
                "Santiago", "Chile", "Metropolitana")).thenReturn(true);

        CityService service = new CityService(cityRepository, routeRepository);

        assertThrows(DomainException.class,
                () -> service.create(new CityRequest("Santiago", "Chile", "Metropolitana")));
        verify(cityRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void getReturnsNotFoundForMissingCity() {
        CityRepository cityRepository = mock(CityRepository.class);
        RouteRepository routeRepository = mock(RouteRepository.class);
        when(cityRepository.findById(99)).thenReturn(Optional.empty());

        CityService service = new CityService(cityRepository, routeRepository);

        DomainException exception = assertThrows(DomainException.class,
                () -> service.get(99));
        org.junit.jupiter.api.Assertions.assertEquals("NOT_FOUND", exception.getCode());
    }

    @Test
    void deleteRejectsCityUsedByRoute() {
        CityRepository cityRepository = mock(CityRepository.class);
        RouteRepository routeRepository = mock(RouteRepository.class);
        City city = new City("Santiago", "Chile", "Metropolitana");
        when(cityRepository.findById(1)).thenReturn(Optional.of(city));
        when(routeRepository.existsByInicioIdOrDestinoId(1, 1)).thenReturn(true);

        CityService service = new CityService(cityRepository, routeRepository);

        assertThrows(DomainException.class, () -> service.delete(1));
        verify(cityRepository, never()).delete(city);
    }
}
