package com.example.ms_rutas.kafka;

import java.util.UUID;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.ms_rutas.crud.CityService;
import com.example.ms_rutas.crud.RouteService;
import com.example.ms_rutas.crud.TravelService;
import com.example.ms_rutas.crud.dto.CityRequest;
import com.example.ms_rutas.crud.dto.CityUpdateRequest;
import com.example.ms_rutas.crud.dto.RouteRequest;
import com.example.ms_rutas.crud.dto.TravelUpdateRequest;
import com.example.ms_rutas.crud.exception.DomainException;
import com.example.ms_rutas.kafka.dto.CityCreateKafkaRequest;
import com.example.ms_rutas.kafka.dto.CityUpdateKafkaRequest;
import tools.jackson.databind.ObjectMapper;

@Service
public class KafkaApplicationService {

    private static final Logger log = LoggerFactory.getLogger(KafkaApplicationService.class);

    private final ObjectMapper objectMapper;
    private final KafkaReplyPublisher replyPublisher;
    private final KafkaReplyEnvelope envelope;
    private final CityService cityService;
    private final RouteService routeService;
    private final TravelService travelService;

    public KafkaApplicationService(ObjectMapper objectMapper,
                                   KafkaReplyPublisher replyPublisher,
                                   KafkaReplyEnvelope envelope,
                                   CityService cityService,
                                   RouteService routeService,
                                   TravelService travelService) {
        this.objectMapper = objectMapper;
        this.replyPublisher = replyPublisher;
        this.envelope = envelope;
        this.cityService = cityService;
        this.routeService = routeService;
        this.travelService = travelService;
    }

    public void execute(org.apache.kafka.clients.consumer.ConsumerRecord<String, String> record,
                        String topic,
                        Supplier<Object> operation) {
        try {
            Object data = operation.get();
            replyPublisher.publish(record, topic, envelope.success(data));
        } catch (DomainException exception) {
            replyPublisher.publish(record, topic,
                    envelope.error(exception.getCode(), exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            replyPublisher.publish(record, topic,
                    envelope.error("BAD_REQUEST", exception.getMessage()));
        } catch (Exception exception) {
            log.error("Error procesando el topic Kafka {}", topic, exception);
            replyPublisher.publish(record, topic,
                    envelope.error("INTERNAL", "Error interno del servicio"));
        }
    }

    public <T> T parse(String payload, Class<T> type) {
        return objectMapper.readValue(payload, type);
    }

    public int parseCityId(String id) {
        try {
            return Integer.parseInt(id);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("El id de ciudad debe ser un entero");
        }
    }

    public UUID parseUuid(String id) {
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("El id debe ser un UUID valido");
        }
    }

    public CityRequest toCityRequest(CityCreateKafkaRequest request) {
        return new CityRequest(request.nombre(), request.pais(), request.region());
    }

    public CityUpdateRequest toCityUpdateRequest(CityUpdateKafkaRequest request) {
        return new CityUpdateRequest(parseCityId(request.id()),
                request.nombre(), request.pais(), request.region());
    }

    public RouteRequest toRouteRequest(Integer inicioId, Integer destinoId) {
        return new RouteRequest(inicioId, destinoId);
    }

    public TravelUpdateRequest toTravelUpdateRequest(String id, Object request) {
        tools.jackson.databind.JsonNode node = objectMapper.valueToTree(request);
        Integer costo = node.hasNonNull("costo") ? node.get("costo").asInt() : null;
        String divisa = node.hasNonNull("divisa") ? node.get("divisa").asText() : null;
        Integer duracion = node.hasNonNull("duracionMinutos") ? node.get("duracionMinutos").asInt() : null;
        String hora = node.hasNonNull("horaSalida") ? node.get("horaSalida").asText() : null;
        Integer[] dias = null;
        if (node.has("diasOperacion") && node.get("diasOperacion").isArray()) {
            dias = objectMapper.convertValue(node.get("diasOperacion"), Integer[].class);
        }
        Boolean activo = node.hasNonNull("activo") ? node.get("activo").asBoolean() : null;
        return new TravelUpdateRequest(parseUuid(id), costo, divisa, duracion, hora, dias, activo);
    }
}
