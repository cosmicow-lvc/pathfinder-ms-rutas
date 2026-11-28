package com.example.ms_rutas.kafka;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.example.ms_rutas.kafka.dto.BusStatusChangedData;
import com.example.ms_rutas.kafka.dto.BusStatusChangedEvent;
import com.example.ms_rutas.persistence.City;
import com.example.ms_rutas.persistence.ProcessedKafkaEventRepository;
import com.example.ms_rutas.persistence.Route;
import com.example.ms_rutas.persistence.Travel;
import com.example.ms_rutas.persistence.TravelRepository;

class BusStatusChangedServiceTest {

    @Test
    void maintenanceDeactivatesOnlyActiveTravelsOfBus() {
        TravelRepository travelRepository = mock(TravelRepository.class);
        ProcessedKafkaEventRepository eventRepository =
                mock(ProcessedKafkaEventRepository.class);
        UUID busId = UUID.randomUUID();
        Travel active = travel(busId);
        Travel otherBus = travel(UUID.randomUUID());

        when(travelRepository.findByBusIdAndActivoTrue(busId))
                .thenReturn(List.of(active));
        BusStatusChangedService service =
                new BusStatusChangedService(travelRepository, eventRepository);

        service.process(event("event-1", busId, "EN_MANTENCION"));

        assertFalse(active.getActivo());
        verify(travelRepository).saveAll(List.of(active));
    }

    @Test
    void inactiveStatusDeactivatesActiveTravels() {
        TravelRepository travelRepository = mock(TravelRepository.class);
        ProcessedKafkaEventRepository eventRepository =
                mock(ProcessedKafkaEventRepository.class);
        UUID busId = UUID.randomUUID();
        Travel active = travel(busId);
        when(travelRepository.findByBusIdAndActivoTrue(busId))
                .thenReturn(List.of(active));
        BusStatusChangedService service =
                new BusStatusChangedService(travelRepository, eventRepository);

        service.process(event("event-2", busId, "INACTIVO"));

        assertFalse(active.getActivo());
        verify(travelRepository).saveAll(List.of(active));
    }

    @Test
    void duplicateEventIsIgnored() {
        TravelRepository travelRepository = mock(TravelRepository.class);
        ProcessedKafkaEventRepository eventRepository =
                mock(ProcessedKafkaEventRepository.class);
        UUID busId = UUID.randomUUID();
        when(eventRepository.existsById("event-duplicate")).thenReturn(true);
        BusStatusChangedService service =
                new BusStatusChangedService(travelRepository, eventRepository);

        service.process(event("event-duplicate", busId, "EN_MANTENCION"));

        verify(travelRepository, never()).findByBusIdAndActivoTrue(busId);
        verify(travelRepository, never()).saveAll(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void activeStatusDoesNotReactivateTravels() {
        TravelRepository travelRepository = mock(TravelRepository.class);
        ProcessedKafkaEventRepository eventRepository =
                mock(ProcessedKafkaEventRepository.class);
        UUID busId = UUID.randomUUID();
        Travel inactive = travel(busId);
        inactive.deactivate();
        BusStatusChangedService service =
                new BusStatusChangedService(travelRepository, eventRepository);

        service.process(event("event-active", busId, "ACTIVO"));

        assertFalse(inactive.getActivo());
        verify(travelRepository, never()).findByBusIdAndActivoTrue(busId);
    }

    @Test
    void invalidEventIsRejected() {
        TravelRepository travelRepository = mock(TravelRepository.class);
        ProcessedKafkaEventRepository eventRepository =
                mock(ProcessedKafkaEventRepository.class);
        BusStatusChangedService service =
                new BusStatusChangedService(travelRepository, eventRepository);

        BusStatusChangedEvent invalid = new BusStatusChangedEvent(
                null, "wrong.event", null, null,
                new BusStatusChangedData(UUID.randomUUID(), "ACTIVO", "INACTIVO"));

        assertThrows(IllegalArgumentException.class, () -> service.process(invalid));
        verify(travelRepository, never()).findByBusIdAndActivoTrue(
                org.mockito.ArgumentMatchers.any());
    }

    private BusStatusChangedEvent event(String eventId, UUID busId, String newStatus) {
        return new BusStatusChangedEvent(
                eventId,
                "bus.status.changed",
                "2026-11-19T14:30:00Z",
                "correlation-1",
                new BusStatusChangedData(busId, "ACTIVO", newStatus));
    }

    private Travel travel(UUID busId) {
        Route route = new Route(
                new City("Santiago", "Chile", "Metropolitana"),
                new City("Valparaiso", "Chile", "Valparaiso"));
        return new Travel(route, busId, 10000, "CLP", 60,
                LocalTime.of(8, 30), new Integer[]{1, 2});
    }
}
