package com.example.ms_rutas.crud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.example.ms_rutas.crud.dto.TravelCreateRequest;
import com.example.ms_rutas.crud.dto.TravelUpdateRequest;
import com.example.ms_rutas.crud.exception.DomainException;
import com.example.ms_rutas.persistence.City;
import com.example.ms_rutas.persistence.Route;
import com.example.ms_rutas.persistence.RouteRepository;
import com.example.ms_rutas.persistence.TravelRepository;

class TravelServiceTest {

    @Test
    void createRejectsMissingRoute() {
        TravelRepository travelRepository = mock(TravelRepository.class);
        RouteRepository routeRepository = mock(RouteRepository.class);
        UUID routeId = UUID.randomUUID();
        when(routeRepository.findById(routeId)).thenReturn(Optional.empty());
        TravelService service = new TravelService(travelRepository, routeRepository);

        DomainException exception = assertThrows(DomainException.class,
                () -> service.create(new TravelCreateRequest(
                        routeId, UUID.randomUUID(), 15000, "CLP", 90,
                        "08:30", new Integer[]{1, 2, 3})));

        assertEquals("NOT_FOUND", exception.getCode());
        verify(travelRepository, never()).save(any());
    }

    @Test
    void createRejectsInvalidCost() {
        TravelRepository travelRepository = mock(TravelRepository.class);
        RouteRepository routeRepository = mock(RouteRepository.class);
        TravelService service = new TravelService(travelRepository, routeRepository);

        DomainException exception = assertThrows(DomainException.class,
                () -> service.create(new TravelCreateRequest(
                        UUID.randomUUID(), UUID.randomUUID(), 0, "CLP", 90,
                        "08:30", new Integer[]{1, 2, 3})));

        assertEquals("BAD_REQUEST", exception.getCode());
    }

    @Test
    void createRejectsDuplicateOperationDays() {
        TravelRepository travelRepository = mock(TravelRepository.class);
        RouteRepository routeRepository = mock(RouteRepository.class);
        TravelService service = new TravelService(travelRepository, routeRepository);

        DomainException exception = assertThrows(DomainException.class,
                () -> service.create(new TravelCreateRequest(
                        UUID.randomUUID(), UUID.randomUUID(), 15000, "CLP", 90,
                        "08:30", new Integer[]{1, 1, 3})));

        assertEquals("BAD_REQUEST", exception.getCode());
        verify(travelRepository, never()).save(any());
    }

    @Test
    void getReturnsNotFoundForMissingTravel() {
        TravelRepository travelRepository = mock(TravelRepository.class);
        RouteRepository routeRepository = mock(RouteRepository.class);
        UUID travelId = UUID.randomUUID();
        when(travelRepository.findById(travelId)).thenReturn(Optional.empty());
        TravelService service = new TravelService(travelRepository, routeRepository);

        DomainException exception = assertThrows(DomainException.class,
                () -> service.get(travelId));

        assertEquals("NOT_FOUND", exception.getCode());
    }

    @Test
    void updateOnlyChangesProvidedFields() {
        TravelRepository travelRepository = mock(TravelRepository.class);
        RouteRepository routeRepository = mock(RouteRepository.class);
        UUID travelId = UUID.randomUUID();
        Route route = new Route(
                new City("Santiago", "Chile", "Metropolitana"),
                new City("Valparaiso", "Chile", "Valparaiso"));
        com.example.ms_rutas.persistence.Travel travel =
                new com.example.ms_rutas.persistence.Travel(
                        route, UUID.randomUUID(), 10000, "CLP", 60,
                        java.time.LocalTime.of(8, 30), new Integer[]{1, 2});
        when(travelRepository.findById(travelId)).thenReturn(Optional.empty());

        java.lang.reflect.Field idField;
        try {
            idField = com.example.ms_rutas.persistence.Travel.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(travel, travelId);
        } catch (ReflectiveOperationException exception) {
            throw new RuntimeException(exception);
        }
        when(travelRepository.findById(travelId)).thenReturn(Optional.of(travel));
        when(travelRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        TravelService service = new TravelService(travelRepository, routeRepository);

        var result = service.update(new TravelUpdateRequest(
                travelId, 12000, null, null, null, null, false));

        assertEquals(12000, result.costo());
        assertEquals("CLP", result.divisa());
        assertEquals(Boolean.FALSE, result.activo());
    }
}
