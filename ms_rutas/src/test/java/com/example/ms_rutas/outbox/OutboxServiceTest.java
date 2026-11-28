package com.example.ms_rutas.outbox;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.example.ms_rutas.persistence.Outbox;
import com.example.ms_rutas.persistence.OutboxRepository;
import tools.jackson.databind.ObjectMapper;

class OutboxServiceTest {

    @Test
    void registersTravelCreatedPayload() {
        OutboxRepository repository = mock(OutboxRepository.class);
        OutboxService service = new OutboxService(repository, new ObjectMapper());

        service.registerTravelCreated(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "corr-1");

        ArgumentCaptor<Outbox> captor = ArgumentCaptor.forClass(Outbox.class);
        verify(repository).save(captor.capture());
        Outbox outbox = captor.getValue();

        org.junit.jupiter.api.Assertions.assertEquals("travel.created", outbox.getEvento());
        org.junit.jupiter.api.Assertions.assertFalse(outbox.getPublicado());
        org.junit.jupiter.api.Assertions.assertTrue(outbox.getPayload().contains("\"eventType\":\"travel.created\""));
        org.junit.jupiter.api.Assertions.assertTrue(outbox.getPayload().contains("\"busId\""));
    }

    @Test
    void registersOneOutboxRecordPerTravel() {
        OutboxRepository repository = mock(OutboxRepository.class);
        OutboxService service = new OutboxService(repository, new ObjectMapper());

        service.registerTravelCreated(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "corr-2");

        verify(repository).save(any(Outbox.class));
    }
}
