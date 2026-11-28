package com.example.ms_rutas.crud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.ms_rutas.crud.dto.TravelCreateRequest;
import com.example.ms_rutas.crud.dto.TravelUpdateRequest;
import com.example.ms_rutas.crud.exception.DomainException;
import com.example.ms_rutas.persistence.City;
import com.example.ms_rutas.persistence.Route;
import com.example.ms_rutas.persistence.RouteRepository;
import com.example.ms_rutas.persistence.TravelRepository;
import com.example.ms_rutas.kafka.BusValidationClient;

class TravelServiceTest {
    @Test
    void listAndFilterTravels() {
        TravelRepository travelRepository = mock(TravelRepository.class);
        RouteRepository routeRepository = mock(RouteRepository.class);
        Route route = new Route(
                new City("Santiago", "Chile", "Metropolitana"),
                new City("Valparaiso", "Chile", "Valparaiso"));
        com.example.ms_rutas.persistence.Travel travel =
                new com.example.ms_rutas.persistence.Travel(
                        route, UUID.randomUUID(), 10000, "CLP", 60,
                        java.time.LocalTime.of(8, 30), new Integer[]{1, 2});
        when(travelRepository.findTravels(1, 2, true)).thenReturn(List.of(travel));
        TravelService service = new TravelService(travelRepository, routeRepository);

        assertEquals(1, service.listTravels(1, 2, null, true).size());
        assertEquals(1, service.listTravels(1, 2, 1, true).size());
    }

    @Test
    void createValidTravel() {
        TravelRepository travelRepository = mock(TravelRepository.class);
        RouteRepository routeRepository = mock(RouteRepository.class);
        BusValidationClient busValidationClient = mock(BusValidationClient.class);
        UUID routeId = UUID.randomUUID();
        Route route = new Route(
                new City("Santiago", "Chile", "Metropolitana"),
                new City("Valparaiso", "Chile", "Valparaiso"));
        when(routeRepository.findById(routeId)).thenReturn(Optional.of(route));
        when(travelRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        TravelService service =
                new TravelService(travelRepository, routeRepository, busValidationClient);

        var result = service.create(new TravelCreateRequest(
                routeId, UUID.randomUUID(), 15000, "CLP", 90,
                "08:30", new Integer[]{1, 2, 3}), "corr-valid");

        assertEquals(15000, result.costo());
        assertEquals(Boolean.TRUE, result.activo());
    }

    @Test
    void rejectInvalidDurationTimeAndDays() {
        TravelRepository travelRepository = mock(TravelRepository.class);
        RouteRepository routeRepository = mock(RouteRepository.class);
        TravelService service = new TravelService(travelRepository, routeRepository);
        UUID routeId = UUID.randomUUID();

        assertThrows(DomainException.class, () -> service.create(new TravelCreateRequest(
                routeId, UUID.randomUUID(), 10000, "CLP", 0,
                "08:30", new Integer[]{1, 2})));
        assertThrows(DomainException.class, () -> service.create(new TravelCreateRequest(
                routeId, UUID.randomUUID(), 10000, "CLP", 60,
                "hora", new Integer[]{1, 2})));
        assertThrows(DomainException.class, () -> service.create(new TravelCreateRequest(
                routeId, UUID.randomUUID(), 10000, "CLP", 60,
                "08:30", new Integer[]{8})));
    }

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
    void createDoesNotPersistWhenBusDoesNotExist() {
        TravelRepository travelRepository = mock(TravelRepository.class);
        RouteRepository routeRepository = mock(RouteRepository.class);
        BusValidationClient busValidationClient = mock(BusValidationClient.class);
        UUID routeId = UUID.randomUUID();
        UUID busId = UUID.randomUUID();
        Route route = new Route(
                new City("Santiago", "Chile", "Metropolitana"),
                new City("Valparaiso", "Chile", "Valparaiso"));
        when(routeRepository.findById(routeId)).thenReturn(Optional.of(route));
        doThrow(new DomainException("BUS_NOT_FOUND", "El bus no existe"))
                .when(busValidationClient).validate(busId, "corr-1");
        TravelService service =
                new TravelService(travelRepository, routeRepository, busValidationClient);

        DomainException exception = assertThrows(DomainException.class,
                () -> service.create(new TravelCreateRequest(
                        routeId, busId, 15000, "CLP", 90,
                        "08:30", new Integer[]{1, 2, 3}), "corr-1"));

        assertEquals("BUS_NOT_FOUND", exception.getCode());
        verify(travelRepository, never()).save(any());
    }

    @Test
    void createDoesNotPersistWhenBusIsInactive() {
        TravelRepository travelRepository = mock(TravelRepository.class);
        RouteRepository routeRepository = mock(RouteRepository.class);
        BusValidationClient busValidationClient = mock(BusValidationClient.class);
        UUID routeId = UUID.randomUUID();
        UUID busId = UUID.randomUUID();
        Route route = new Route(
                new City("Santiago", "Chile", "Metropolitana"),
                new City("Valparaiso", "Chile", "Valparaiso"));
        when(routeRepository.findById(routeId)).thenReturn(Optional.of(route));
        doThrow(new DomainException("BUS_NOT_ACTIVE", "El bus no está activo"))
                .when(busValidationClient).validate(busId, "corr-2");
        TravelService service =
                new TravelService(travelRepository, routeRepository, busValidationClient);

        DomainException exception = assertThrows(DomainException.class,
                () -> service.create(new TravelCreateRequest(
                        routeId, busId, 15000, "CLP", 90,
                        "08:30", new Integer[]{1, 2, 3}), "corr-2"));

        assertEquals("BUS_NOT_ACTIVE", exception.getCode());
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
