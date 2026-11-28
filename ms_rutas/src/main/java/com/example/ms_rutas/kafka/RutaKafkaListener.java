package com.example.ms_rutas.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.example.ms_rutas.crud.CityService;
import com.example.ms_rutas.crud.RouteService;
import com.example.ms_rutas.crud.TravelService;
import com.example.ms_rutas.crud.dto.TravelCreateRequest;
import com.example.ms_rutas.kafka.dto.CityCreateKafkaRequest;
import com.example.ms_rutas.kafka.dto.CityIdKafkaRequest;
import com.example.ms_rutas.kafka.dto.CityListKafkaRequest;
import com.example.ms_rutas.kafka.dto.CityUpdateKafkaRequest;
import com.example.ms_rutas.kafka.dto.RouteCreateKafkaRequest;
import com.example.ms_rutas.kafka.dto.RouteIdKafkaRequest;
import com.example.ms_rutas.kafka.dto.RouteListKafkaRequest;
import com.example.ms_rutas.kafka.dto.TravelIdKafkaRequest;
import com.example.ms_rutas.kafka.dto.TravelListKafkaRequest;

@Component
public class RutaKafkaListener {

    private static final Logger log = LoggerFactory.getLogger(RutaKafkaListener.class);

    private final KafkaApplicationService applicationService;
    private final KafkaReplyEnvelope envelope;
    private final KafkaReplyPublisher publisher;
    private final CityService cityService;
    private final RouteService routeService;
    private final TravelService travelService;

    public RutaKafkaListener(KafkaApplicationService applicationService,
                             KafkaReplyEnvelope envelope,
                             KafkaReplyPublisher publisher,
                             CityService cityService,
                             RouteService routeService,
                             TravelService travelService) {
        this.applicationService = applicationService;
        this.envelope = envelope;
        this.publisher = publisher;
        this.cityService = cityService;
        this.routeService = routeService;
        this.travelService = travelService;
    }

    @KafkaListener(topics = "rutas.city.list", groupId = "ms-rutas")
    public void cityList(ConsumerRecord<String, String> record) {
        execute(record, "rutas.city.list.reply", () -> {
            CityListKafkaRequest request = parse(record, CityListKafkaRequest.class);
            return cityService.list(request.pais());
        });
    }

    @KafkaListener(topics = "rutas.city.get", groupId = "ms-rutas")
    public void cityGet(ConsumerRecord<String, String> record) {
        execute(record, "rutas.city.get.reply", () -> {
            CityIdKafkaRequest request = parse(record, CityIdKafkaRequest.class);
            return cityService.get(applicationService.parseCityId(request.id()));
        });
    }

    @KafkaListener(topics = "rutas.city.create", groupId = "ms-rutas")
    public void cityCreate(ConsumerRecord<String, String> record) {
        execute(record, "rutas.city.create.reply", () -> {
            CityCreateKafkaRequest request = parse(record, CityCreateKafkaRequest.class);
            return cityService.create(applicationService.toCityRequest(request));
        });
    }

    @KafkaListener(topics = "rutas.city.update", groupId = "ms-rutas")
    public void cityUpdate(ConsumerRecord<String, String> record) {
        execute(record, "rutas.city.update.reply", () -> {
            CityUpdateKafkaRequest request = parse(record, CityUpdateKafkaRequest.class);
            return cityService.update(applicationService.toCityUpdateRequest(request));
        });
    }

    @KafkaListener(topics = "rutas.city.delete", groupId = "ms-rutas")
    public void cityDelete(ConsumerRecord<String, String> record) {
        execute(record, "rutas.city.delete.reply", () -> {
            CityIdKafkaRequest request = parse(record, CityIdKafkaRequest.class);
            cityService.delete(applicationService.parseCityId(request.id()));
            return java.util.Map.of("deleted", true);
        });
    }

    @KafkaListener(topics = "rutas.ruta.list", groupId = "ms-rutas")
    public void routeList(ConsumerRecord<String, String> record) {
        execute(record, "rutas.ruta.list.reply", () -> {
            RouteListKafkaRequest request = parse(record, RouteListKafkaRequest.class);
            return routeService.list(request.inicioId(), request.destinoId());
        });
    }

    @KafkaListener(topics = "rutas.ruta.get", groupId = "ms-rutas")
    public void routeGet(ConsumerRecord<String, String> record) {
        execute(record, "rutas.ruta.get.reply", () -> {
            RouteIdKafkaRequest request = parse(record, RouteIdKafkaRequest.class);
            return routeService.get(applicationService.parseUuid(request.id()));
        });
    }

    @KafkaListener(topics = "rutas.ruta.create", groupId = "ms-rutas")
    public void routeCreate(ConsumerRecord<String, String> record) {
        execute(record, "rutas.ruta.create.reply", () -> {
            RouteCreateKafkaRequest request = parse(record, RouteCreateKafkaRequest.class);
            return routeService.create(applicationService.toRouteRequest(
                    request.inicioId(), request.destinoId()));
        });
    }

    @KafkaListener(topics = "rutas.ruta.delete", groupId = "ms-rutas")
    public void routeDelete(ConsumerRecord<String, String> record) {
        execute(record, "rutas.ruta.delete.reply", () -> {
            RouteIdKafkaRequest request = parse(record, RouteIdKafkaRequest.class);
            routeService.delete(applicationService.parseUuid(request.id()));
            return java.util.Map.of("deleted", true);
        });
    }

    @KafkaListener(topics = "rutas.travel.list", groupId = "ms-rutas")
    public void travelList(ConsumerRecord<String, String> record) {
        execute(record, "rutas.travel.list.reply", () -> {
            TravelListKafkaRequest request = parse(record, TravelListKafkaRequest.class);
            return travelService.listTravels(request.inicioId(), request.destinoId(),
                    request.diaOperacion(), request.soloActivos());
        });
    }

    @KafkaListener(topics = "rutas.travel.get", groupId = "ms-rutas")
    public void travelGet(ConsumerRecord<String, String> record) {
        execute(record, "rutas.travel.get.reply", () -> {
            TravelIdKafkaRequest request = parse(record, TravelIdKafkaRequest.class);
            return travelService.get(applicationService.parseUuid(request.id()));
        });
    }

    @KafkaListener(topics = "rutas.travel.create", groupId = "ms-rutas")
    public void travelCreate(ConsumerRecord<String, String> record) {
        execute(record, "rutas.travel.create.reply", () -> {
            TravelCreateRequest request = parse(record, TravelCreateRequest.class);
            String correlationId = header(record, "kafka_correlationId");
            if (correlationId == null) {
                correlationId = header(record, "x-correlation-id");
            }
            return travelService.create(request, correlationId);
        });
    }

    @KafkaListener(topics = "rutas.travel.update", groupId = "ms-rutas")
    public void travelUpdate(ConsumerRecord<String, String> record) {
        execute(record, "rutas.travel.update.reply", () -> {
            tools.jackson.databind.JsonNode node =
                    parse(record, tools.jackson.databind.JsonNode.class);
            if (!node.hasNonNull("id")) {
                throw new IllegalArgumentException("El id del viaje es obligatorio");
            }
            return travelService.update(applicationService.toTravelUpdateRequest(
                    node.get("id").asText(), node));
        });
    }

    private <T> T parse(ConsumerRecord<String, String> record, Class<T> type) {
        try {
            return applicationService.parse(record.value(), type);
        } catch (Exception exception) {
            log.warn("Mensaje JSON invalido en topic {}", record.topic(), exception);
            throw new IllegalArgumentException("El mensaje JSON no es valido");
        }
    }

    private void execute(ConsumerRecord<String, String> record,
                         String fallbackReplyTopic,
                         java.util.function.Supplier<Object> operation) {
        applicationService.execute(record, fallbackReplyTopic, operation);
    }

    private String header(ConsumerRecord<String, String> record, String name) {
        org.apache.kafka.common.header.Header header = record.headers().lastHeader(name);
        return header == null ? null
                : new String(header.value(), java.nio.charset.StandardCharsets.UTF_8);
    }
}
