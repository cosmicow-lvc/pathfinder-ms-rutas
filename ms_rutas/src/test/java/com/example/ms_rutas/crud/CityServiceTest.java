package com.example.ms_rutas.crud;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;

import java.util.Optional;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.ms_rutas.crud.dto.CityRequest;
import com.example.ms_rutas.crud.exception.DomainException;
import com.example.ms_rutas.persistence.City;
import com.example.ms_rutas.persistence.CityRepository;
import com.example.ms_rutas.persistence.RouteRepository;

class CityServiceTest {
    @Test
    void listCitiesAndFilterByCountry() {
        CityRepository cityRepository = mock(CityRepository.class);
        RouteRepository routeRepository = mock(RouteRepository.class);
        City city = new City("Santiago", "Chile", "Metropolitana");
        when(cityRepository.findAll()).thenReturn(List.of(city));
        when(cityRepository.findByPaisIgnoreCase("Chile")).thenReturn(List.of(city));
        CityService service = new CityService(cityRepository, routeRepository);

        assertEquals(1, service.list(null).size());
        assertEquals(1, service.list("Chile").size());
    }

    @Test
    void getExistingCity() {
        CityRepository cityRepository = mock(CityRepository.class);
        when(cityRepository.findById(1)).thenReturn(
                Optional.of(new City("Santiago", "Chile", "Metropolitana")));
        CityService service = new CityService(cityRepository, mock(RouteRepository.class));

        assertEquals("Santiago", service.get(1).nombre());
    }

    @Test
    void createAndUpdateCity() {
        CityRepository cityRepository = mock(CityRepository.class);
        when(cityRepository.save(any(City.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(cityRepository.findById(1)).thenReturn(
                Optional.of(new City("Santiago", "Chile", "Metropolitana")));
        CityService service = new CityService(cityRepository, mock(RouteRepository.class));

        assertEquals("Santiago",
                service.create(new CityRequest(" Santiago ", " Chile ", " Metropolitana ")).nombre());

        assertEquals("Valparaiso",
                service.update(new com.example.ms_rutas.crud.dto.CityUpdateRequest(
                        1, "Valparaiso", "Chile", "Valparaiso")).nombre());
    }

    @Test
    void rejectBlankCityFieldsAndDeleteExistingCity() {
        CityRepository cityRepository = mock(CityRepository.class);
        RouteRepository routeRepository = mock(RouteRepository.class);
        City city = new City("Santiago", "Chile", "Metropolitana");
        when(cityRepository.findById(1)).thenReturn(Optional.of(city));
        when(routeRepository.existsByInicioIdOrDestinoId(1, 1)).thenReturn(false);
        CityService service = new CityService(cityRepository, routeRepository);

        assertThrows(DomainException.class,
                () -> service.create(new CityRequest(" ", "Chile", "Metropolitana")));
        service.delete(1);
        verify(cityRepository).delete(city);
    }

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
