package com.example.ms_rutas.kafka;

import java.nio.charset.StandardCharsets;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.Headers;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import tools.jackson.databind.ObjectMapper;

@Component
public class KafkaReplyPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaReplyPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaReplyPublisher(KafkaTemplate<String, String> kafkaTemplate,
                               ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publish(ConsumerRecord<String, String> request,
                        String fallbackReplyTopic,
                        Object envelope) {
        String replyTopic = header(request.headers(), "kafka_replyTopic");
        if (replyTopic == null || replyTopic.isBlank()) {
            replyTopic = fallbackReplyTopic;
        }
        if (replyTopic == null || replyTopic.isBlank()) {
            log.error("No se pudo determinar kafka_replyTopic para la respuesta");
            return;
        }

        ProducerRecord<String, String> producerRecord;
        try {
            producerRecord = new ProducerRecord<>(
                    replyTopic,
                    null,
                    objectMapper.writeValueAsString(envelope));

            copyHeader(producerRecord.headers(), request.headers(), "kafka_correlationId");
            copyHeader(producerRecord.headers(), request.headers(), "x-correlation-id");
        } catch (Exception exception) {
            log.error("No se pudo serializar la respuesta Kafka", exception);
            return;
        }

        kafkaTemplate.send(producerRecord);
    }

    private String header(Headers headers, String name) {
        Header header = headers.lastHeader(name);
        return header == null ? null
                : new String(header.value(), StandardCharsets.UTF_8);
    }

    private void copyHeader(Headers target, Headers source, String name) {
        Header header = source.lastHeader(name);
        if (header != null) {
            target.add(new RecordHeader(name, header.value()));
        }
    }
}
