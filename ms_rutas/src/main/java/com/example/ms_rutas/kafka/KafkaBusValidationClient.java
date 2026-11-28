package com.example.ms_rutas.kafka;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.kafka.requestreply.RequestReplyFuture;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Component;

import com.example.ms_rutas.crud.exception.DomainException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class KafkaBusValidationClient implements BusValidationClient {

    private static final Logger log = LoggerFactory.getLogger(KafkaBusValidationClient.class);
    private static final Duration TIMEOUT = Duration.ofSeconds(4);

    private final ReplyingKafkaTemplate<String, String, String> replyingKafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaBusValidationClient(
            ReplyingKafkaTemplate<String, String, String> replyingKafkaTemplate,
            ObjectMapper objectMapper) {
        this.replyingKafkaTemplate = replyingKafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void validate(UUID busId, String correlationId) {
        try {
            String payload = objectMapper.writeValueAsString(
                    new com.example.ms_rutas.kafka.dto.BusValidationRequest(busId));

            ProducerRecord<String, String> request =
                    new ProducerRecord<>("bus.validate", null, payload);

            String correlation = correlationId == null || correlationId.isBlank()
                    ? UUID.randomUUID().toString()
                    : correlationId;
            request.headers().add(new RecordHeader(
                    "kafka_correlationId", correlation.getBytes(StandardCharsets.UTF_8)));
            request.headers().add(new RecordHeader(
                    "kafka_replyTopic", "bus.validate.reply".getBytes(StandardCharsets.UTF_8)));
            request.headers().add(new RecordHeader(
                    "x-correlation-id", correlation.getBytes(StandardCharsets.UTF_8)));

            RequestReplyFuture<String, String, String> future =
                    replyingKafkaTemplate.sendAndReceive(request, TIMEOUT);
            ConsumerRecord<String, String> response =
                    future.get(TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);

            validateEnvelope(response.value(), busId);
        } catch (DomainException exception) {
            throw exception;
        } catch (java.util.concurrent.TimeoutException exception) {
            throw new DomainException("INTERNAL",
                    "ms-buses no respondió la validación del bus antes del timeout");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new DomainException("INTERNAL",
                    "La validación del bus fue interrumpida");
        } catch (Exception exception) {
            log.error("Error validando el bus {} con ms-buses", busId, exception);
            throw new DomainException("INTERNAL",
                    "No fue posible validar el bus");
        }
    }

    private void validateEnvelope(String payload, UUID expectedBusId) {
        JsonNode response;
        try {
            response = objectMapper.readTree(payload);
        } catch (Exception exception) {
            throw new DomainException("INTERNAL", "La respuesta de validación del bus no es válida");
        }

        if (response == null || !response.has("ok")) {
            throw new DomainException("INTERNAL", "La respuesta de validación del bus no es válida");
        }

        if (!response.path("ok").asBoolean(false)) {
            throw new DomainException("INTERNAL", "ms-buses rechazó la validación del bus");
        }

        JsonNode data = response.path("data");
        if (!data.isObject()
                || !data.hasNonNull("exists")
                || !data.hasNonNull("available")
                || !data.hasNonNull("busId")) {
            throw new DomainException("INTERNAL", "La respuesta de validación del bus no es válida");
        }

        UUID responseBusId;
        try {
            responseBusId = UUID.fromString(data.path("busId").asText());
        } catch (IllegalArgumentException exception) {
            throw new DomainException("INTERNAL", "La respuesta de validación del bus no es válida");
        }
        if (!expectedBusId.equals(responseBusId)) {
            throw new DomainException("INTERNAL", "La respuesta de validación corresponde a otro bus");
        }

        boolean exists = data.path("exists").asBoolean(false);
        boolean available = data.path("available").asBoolean(false);
        if (!exists) {
            throw new DomainException("BUS_NOT_FOUND", "El bus " + expectedBusId + " no existe");
        }
        if (!available) {
            throw new DomainException("BUS_NOT_ACTIVE", "El bus " + expectedBusId + " no está activo");
        }
    }
}
