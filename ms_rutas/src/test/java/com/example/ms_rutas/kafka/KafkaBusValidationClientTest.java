package com.example.ms_rutas.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.concurrent.TimeoutException;
import java.util.UUID;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.kafka.requestreply.RequestReplyFuture;

import com.example.ms_rutas.crud.exception.DomainException;
import tools.jackson.databind.ObjectMapper;

@SuppressWarnings({"rawtypes", "unchecked"})
class KafkaBusValidationClientTest {

    @Test
    void positiveBusValidationSucceeds() throws Exception {
        ReplyingKafkaTemplate template = mock(ReplyingKafkaTemplate.class);
        RequestReplyFuture future = mock(RequestReplyFuture.class);
        UUID busId = UUID.randomUUID();
        ConsumerRecord<String, String> response = new ConsumerRecord<>(
                "bus.validate.reply", 0, 0L, null,
                "{\"ok\":true,\"data\":{\"busId\":\"" + busId
                        + "\",\"exists\":true,\"estado\":\"ACTIVO\",\"available\":true}}");
        when(template.sendAndReceive(any(org.apache.kafka.clients.producer.ProducerRecord.class),
                any(java.time.Duration.class))).thenReturn(future);
        when(future.get(any(Long.class), any(java.util.concurrent.TimeUnit.class)))
                .thenReturn(response);

        KafkaBusValidationClient client =
                new KafkaBusValidationClient(template, new ObjectMapper());

        client.validate(busId, "corr-1");
    }

    @Test
    void missingBusReturnsBusNotFound() throws Exception {
        UUID busId = UUID.randomUUID();
        KafkaBusValidationClient client = clientReturning(
                "{\"ok\":true,\"data\":{\"busId\":\"" + busId
                        + "\",\"exists\":false,\"available\":false}}");

        DomainException exception = assertThrows(DomainException.class,
                () -> client.validate(busId, "corr-2"));

        assertEquals("BUS_NOT_FOUND", exception.getCode());
    }

    @Test
    void inactiveBusReturnsBusNotActive() throws Exception {
        UUID busId = UUID.randomUUID();
        KafkaBusValidationClient client = clientReturning(
                "{\"ok\":true,\"data\":{\"busId\":\"" + busId
                        + "\",\"exists\":true,\"estado\":\"INACTIVO\",\"available\":false}}");

        DomainException exception = assertThrows(DomainException.class,
                () -> client.validate(busId, "corr-3"));

        assertEquals("BUS_NOT_ACTIVE", exception.getCode());
    }

    @Test
    void timeoutReturnsInternalError() throws Exception {
        ReplyingKafkaTemplate template = mock(ReplyingKafkaTemplate.class);
        RequestReplyFuture future = mock(RequestReplyFuture.class);
        when(template.sendAndReceive(any(org.apache.kafka.clients.producer.ProducerRecord.class),
                any(java.time.Duration.class))).thenReturn(future);
        when(future.get(any(Long.class), any(java.util.concurrent.TimeUnit.class)))
                .thenThrow(new TimeoutException());

        KafkaBusValidationClient client =
                new KafkaBusValidationClient(template, new ObjectMapper());

        DomainException exception = assertThrows(DomainException.class,
                () -> client.validate(UUID.randomUUID(), "corr-4"));
        assertEquals("INTERNAL", exception.getCode());
    }

    @Test
    void invalidResponseReturnsInternalError() throws Exception {
        UUID busId = UUID.randomUUID();
        KafkaBusValidationClient client = clientReturning("{invalid");

        DomainException exception = assertThrows(DomainException.class,
                () -> client.validate(busId, "corr-5"));
        assertEquals("INTERNAL", exception.getCode());
    }

    private KafkaBusValidationClient clientReturning(String payload) throws Exception {
        ReplyingKafkaTemplate template = mock(ReplyingKafkaTemplate.class);
        RequestReplyFuture future = mock(RequestReplyFuture.class);
        ConsumerRecord<String, String> response =
                new ConsumerRecord<>("bus.validate.reply", 0, 0L, null, payload);
        when(template.sendAndReceive(any(org.apache.kafka.clients.producer.ProducerRecord.class),
                any(java.time.Duration.class))).thenReturn(future);
        when(future.get(any(Long.class), any(java.util.concurrent.TimeUnit.class)))
                .thenReturn(response);
        return new KafkaBusValidationClient(template, new ObjectMapper());
    }
}
