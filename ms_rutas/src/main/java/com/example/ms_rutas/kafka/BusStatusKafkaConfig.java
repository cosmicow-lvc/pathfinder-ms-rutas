package com.example.ms_rutas.kafka;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class BusStatusKafkaConfig {

    @Bean
    public DefaultErrorHandler kafkaDefaultErrorHandler() {
        DefaultErrorHandler handler = new DefaultErrorHandler(
                new FixedBackOff(1000L, 3L));
        handler.setCommitRecovered(true);
        return handler;
    }
}
