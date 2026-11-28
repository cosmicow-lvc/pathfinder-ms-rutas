package com.example.ms_rutas.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.example.ms_rutas.kafka.dto.BusStatusChangedEvent;
import tools.jackson.databind.ObjectMapper;

@Component
public class BusStatusChangedListener {

    private static final Logger log =
            LoggerFactory.getLogger(BusStatusChangedListener.class);

    private final ObjectMapper objectMapper;
    private final BusStatusChangedService service;

    public BusStatusChangedListener(ObjectMapper objectMapper,
                                    BusStatusChangedService service) {
        this.objectMapper = objectMapper;
        this.service = service;
    }

    @KafkaListener(
            topics = "bus.status.changed",
            groupId = "ms-rutas",
            containerFactory = "kafkaListenerContainerFactory")
    public void consume(ConsumerRecord<String, String> record) {
        try {
            BusStatusChangedEvent event =
                    objectMapper.readValue(record.value(), BusStatusChangedEvent.class);

            if (record.key() != null
                    && event.data() != null
                    && event.data().busId() != null
                    && !record.key().equals(event.data().busId().toString())) {
                throw new IllegalArgumentException(
                        "La clave Kafka no coincide con el busId del evento");
            }

            if (event.correlationId() != null) {
                log.debug("Procesando evento {} correlationId={}",
                        event.eventId(), event.correlationId());
            }
            service.process(event);
        } catch (IllegalArgumentException | tools.jackson.core.JacksonException exception) {
            log.warn("Evento Kafka bus.status.changed inválido: {}", exception.getMessage());
        } catch (Exception exception) {
            log.error("Error procesando bus.status.changed", exception);
            throw exception;
        }
    }
}
