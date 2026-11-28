package com.example.ms_rutas.outbox;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.apache.kafka.clients.producer.RecordMetadata;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import com.example.ms_rutas.persistence.Outbox;
import com.example.ms_rutas.persistence.OutboxRepository;
import tools.jackson.databind.ObjectMapper;

@SuppressWarnings({"rawtypes", "unchecked"})
class OutboxPublisherTest {

    @Test
    void publishesPendingEventAndMarksItPublished() throws Exception {
        OutboxRepository repository = mock(OutboxRepository.class);
        KafkaTemplate template = mock(KafkaTemplate.class);
        String busId = UUID.randomUUID().toString();
        Outbox event = new Outbox("travel.created",
                "{\"eventId\":\"e1\",\"eventType\":\"travel.created\",\"data\":{\"busId\":\""
                        + busId + "\"}}");
        java.lang.reflect.Field id = Outbox.class.getDeclaredField("id");
        id.setAccessible(true);
        id.set(event, 10);
        when(repository.findPendingForUpdate(10)).thenReturn(event);

        SendResult sendResult = mock(SendResult.class);
        when(sendResult.getRecordMetadata()).thenReturn(
                new RecordMetadata(null, 0, 0, 0, 0, 1));
        when(template.send(eq("travel.created"), eq(busId), eq(event.getPayload())))
                .thenReturn(CompletableFuture.completedFuture(sendResult));

        OutboxPublisher publisher =
                new OutboxPublisher(repository, template, new ObjectMapper());
        publisher.publishEvent(event);

        org.junit.jupiter.api.Assertions.assertTrue(event.getPublicado());
        verify(repository).save(event);
    }

    @Test
    void kafkaFailureKeepsEventPending() throws Exception {
        OutboxRepository repository = mock(OutboxRepository.class);
        KafkaTemplate template = mock(KafkaTemplate.class);
        Outbox event = new Outbox("travel.created",
                "{\"eventId\":\"e2\",\"eventType\":\"travel.created\",\"data\":{\"busId\":\""
                        + UUID.randomUUID() + "\"}}");
        java.lang.reflect.Field id = Outbox.class.getDeclaredField("id");
        id.setAccessible(true);
        id.set(event, 11);
        when(repository.findPendingForUpdate(11)).thenReturn(event);
        when(template.send(any(String.class), any(String.class), any(String.class)))
                .thenThrow(new RuntimeException("Kafka unavailable"));

        OutboxPublisher publisher =
                new OutboxPublisher(repository, template, new ObjectMapper());
        publisher.publishEvent(event);

        org.junit.jupiter.api.Assertions.assertFalse(event.getPublicado());
        verify(repository, never()).save(event);
    }

    @Test
    void alreadyPublishedEventIsSkipped() throws Exception {
        OutboxRepository repository = mock(OutboxRepository.class);
        KafkaTemplate template = mock(KafkaTemplate.class);
        Outbox event = new Outbox("travel.created", "{\"data\":{\"busId\":\"" + UUID.randomUUID() + "\"}}");
        java.lang.reflect.Field id = Outbox.class.getDeclaredField("id");
        id.setAccessible(true);
        id.set(event, 12);
        event.markPublished();
        when(repository.findPendingForUpdate(12)).thenReturn(event);

        OutboxPublisher publisher =
                new OutboxPublisher(repository, template, new ObjectMapper());
        publisher.publishEvent(event);

        verify(template, never()).send(any(String.class), any(String.class), any(String.class));
    }
}
