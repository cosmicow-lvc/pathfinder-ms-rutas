package com.example.ms_rutas.outbox;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ms_rutas.persistence.Outbox;
import com.example.ms_rutas.persistence.OutboxRepository;
import tools.jackson.databind.ObjectMapper;

@Service
public class OutboxService {

    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public OutboxService(OutboxRepository outboxRepository, ObjectMapper objectMapper) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void registerTravelCreated(UUID travelId, UUID routeId, UUID busId,
                                      String correlationId) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("travelId", travelId.toString());
        data.put("rutaId", routeId.toString());
        data.put("busId", busId.toString());

        Map<String, Object> event = new LinkedHashMap<>();
        event.put("eventId", UUID.randomUUID().toString());
        event.put("eventType", "travel.created");
        event.put("occurredAt", Instant.now().toString());
        event.put("correlationId", correlationId == null ? "" : correlationId);
        event.put("data", data);

        String payload;
        try {
            payload = objectMapper.writeValueAsString(event);
        } catch (Exception exception) {
            throw new IllegalStateException("No se pudo serializar el evento travel.created",
                    exception);
        }

        outboxRepository.save(new Outbox("travel.created", payload));
    }
}
