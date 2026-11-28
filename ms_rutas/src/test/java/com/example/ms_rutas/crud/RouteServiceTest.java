package com.example.ms_rutas.crud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.example.ms_rutas.crud.dto.RouteRequest;
import com.example.ms_rutas.crud.exception.DomainException;
import com.example.ms_rutas.persistence.City;
import com.example.ms_rutas.persistence.CityRepository;
import com.example.ms_rutas.persistence.RouteRepository;
import com.example.ms_rutas.persistence.TravelRepository;

class RouteServiceTest {

    @Test
    void createRejectsSameOriginAndDestination() {
        RouteRepository routeRepository = mock(RouteRepository.class);
        CityRepository cityRepository = mock(CityRepository.class);
        TravelRepository travelRepository = mock(TravelRepository.class);
        RouteService service = new RouteService(routeRepository, cityRepository, travelRepository);

        DomainException exception = assertThrows(DomainException.class,
                () -> service.create(new RouteRequest(1, 1)));

        assertEquals("BAD_REQUEST", exception.getCode());
        verify(routeRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void createRejectsMissingDestinationCity() {
        RouteRepository routeRepository = mock(RouteRepository.class);
        CityRepository cityRepository = mock(CityRepository.class);
        TravelRepository travelRepository = mock(TravelRepository.class);
        when(cityRepository.findById(1)).thenReturn(
                Optional.of(new City("Santiago", "Chile", "Metropolitana")));
        when(cityRepository.findById(2)).thenReturn(Optional.empty());
        RouteService service = new RouteService(routeRepository, cityRepository, travelRepository);

        DomainException exception = assertThrows(DomainException.class,
                () -> service.create(new RouteRequest(1, 2)));

        assertEquals("NOT_FOUND", exception.getCode());
    }

    @Test
    void deleteRejectsRouteUsedByTravel() {
        RouteRepository routeRepository = mock(RouteRepository.class);
        CityRepository cityRepository = mock(CityRepository.class);
        TravelRepository travelRepository = mock(TravelRepository.class);
        UUID routeId = UUID.randomUUID();
        com.example.ms_rutas.persistence.Route route = new com.example.ms_rutas.persistence.Route(
                new City("Santiago", "Chile", "Metropolitana"),
                new City("Valparaiso", "Chile", "Valparaiso"));
        when(routeRepository.findById(routeId)).thenReturn(Optional.of(route));
        when(travelRepository.existsByRouteId(routeId)).thenReturn(true);
        RouteService service = new RouteService(routeRepository, cityRepository, travelRepository);

        assertThrows(DomainException.class, () -> service.delete(routeId));
        verify(routeRepository, never()).delete(route);
    }
}
