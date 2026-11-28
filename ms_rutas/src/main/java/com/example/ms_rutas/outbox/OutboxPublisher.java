package com.example.ms_rutas.outbox;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.ms_rutas.persistence.Outbox;
import com.example.ms_rutas.persistence.OutboxRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class OutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OutboxPublisher(OutboxRepository outboxRepository,
                           KafkaTemplate<String, String> kafkaTemplate,
                           ObjectMapper objectMapper) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelayString = "${outbox.poll-delay-ms:1000}")
    @Transactional
    public void publishPendingEvents() {
        List<Outbox> pending = outboxRepository.findPending();
        for (Outbox event : pending) {
            publishEvent(event);
        }
    }

    @Transactional
    public void publishEvent(Outbox event) {
        Outbox locked = outboxRepository.findPendingForUpdate(event.getId());
        if (locked == null || locked.getPublicado()) {
            return;
        }

        String key = null;
        try {
            JsonNode payload = objectMapper.readTree(locked.getPayload());
            JsonNode data = payload.path("data");
            if (data.hasNonNull("busId")) {
                key = data.path("busId").asText();
            }

            SendResult<String, String> sendResult =
                    kafkaTemplate.send(locked.getEvento(), key, locked.getPayload())
                            .get(4, TimeUnit.SECONDS);
            if (sendResult == null || sendResult.getRecordMetadata() == null) {
                throw new IllegalStateException("Kafka no confirmó el envío");
            }
            locked.markPublished();
            outboxRepository.save(locked);
        } catch (Exception exception) {
            log.error("Error publicando evento outbox id={} evento={}",
                    locked.getId(), locked.getEvento(), exception);
        }
    }
}
