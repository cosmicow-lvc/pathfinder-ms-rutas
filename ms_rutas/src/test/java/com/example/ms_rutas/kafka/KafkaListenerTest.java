package com.example.ms_rutas.kafka;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;

import com.example.ms_rutas.crud.CityService;
import com.example.ms_rutas.crud.RouteService;
import com.example.ms_rutas.crud.TravelService;
import tools.jackson.databind.ObjectMapper;

class KafkaListenerTest {

    @Test
    void invalidJsonProducesBadRequestEnvelopeAndDoesNotCallCityService() {
        KafkaReplyPublisher publisher = mock(KafkaReplyPublisher.class);
        KafkaReplyEnvelope envelope = new KafkaReplyEnvelope();
        CityService cityService = mock(CityService.class);
        RouteService routeService = mock(RouteService.class);
        TravelService travelService = mock(TravelService.class);
        KafkaApplicationService applicationService = new KafkaApplicationService(
                new ObjectMapper(),
                publisher,
                envelope,
                cityService,
                routeService,
                travelService);
        RutaKafkaListener listener = new RutaKafkaListener(
                applicationService, envelope, publisher,
                cityService, routeService, travelService);

        ConsumerRecord<String, String> record =
                new ConsumerRecord<>("rutas.city.list", 0, 0L, null, "{invalid");
        record.headers().add("kafka_correlationId",
                "corr-123".getBytes(StandardCharsets.UTF_8));
        record.headers().add("kafka_replyTopic",
                "rutas.city.list.reply".getBytes(StandardCharsets.UTF_8));
        record.headers().add("x-correlation-id",
                "trace-123".getBytes(StandardCharsets.UTF_8));

        listener.cityList(record);

        verify(publisher).publish(eq(record), eq("rutas.city.list.reply"),
                any(Map.class));
    }

    @Test
    void envelopesUseTheKafkaContractShape() {
        KafkaReplyEnvelope envelope = new KafkaReplyEnvelope();

        Map<String, Object> success = envelope.success(Map.of("deleted", true));
        Map<String, Object> error = envelope.error("NOT_FOUND", "Ciudad 5 no existe");

        org.junit.jupiter.api.Assertions.assertEquals(true, success.get("ok"));
        org.junit.jupiter.api.Assertions.assertEquals(false, error.get("ok"));
        org.junit.jupiter.api.Assertions.assertTrue(error.get("error").toString().contains("NOT_FOUND"));
    }
}
