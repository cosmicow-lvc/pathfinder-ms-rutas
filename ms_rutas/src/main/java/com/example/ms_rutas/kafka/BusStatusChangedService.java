package com.example.ms_rutas.kafka;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ms_rutas.persistence.ProcessedKafkaEvent;
import com.example.ms_rutas.persistence.ProcessedKafkaEventRepository;
import com.example.ms_rutas.persistence.Travel;
import com.example.ms_rutas.persistence.TravelRepository;
import com.example.ms_rutas.kafka.dto.BusStatusChangedEvent;

@Service
public class BusStatusChangedService {

    private static final Logger log = LoggerFactory.getLogger(BusStatusChangedService.class);

    private final TravelRepository travelRepository;
    private final ProcessedKafkaEventRepository processedEventRepository;

    public BusStatusChangedService(TravelRepository travelRepository,
                                   ProcessedKafkaEventRepository processedEventRepository) {
        this.travelRepository = travelRepository;
        this.processedEventRepository = processedEventRepository;
    }

    @Transactional
    public void process(BusStatusChangedEvent event) {
        validate(event);

        if (processedEventRepository.existsById(event.eventId())) {
            log.debug("Evento Kafka duplicado ignorado: {}", event.eventId());
            return;
        }

        if (!"ACTIVO".equalsIgnoreCase(event.data().estadoNuevo())) {
            List<Travel> activeTravels =
                    travelRepository.findByBusIdAndActivoTrue(event.data().busId());
            for (Travel travel : activeTravels) {
                travel.deactivate();
            }
            travelRepository.saveAll(activeTravels);
            log.info("Desactivados {} viajes del bus {} por estado {}",
                    activeTravels.size(),
                    event.data().busId(),
                    event.data().estadoNuevo());
        } else {
            log.debug("Estado ACTIVO recibido para bus {}; no se reactivan viajes",
                    event.data().busId());
        }

        processedEventRepository.save(
                new ProcessedKafkaEvent(event.eventId(), event.eventType()));
    }

    private void validate(BusStatusChangedEvent event) {
        if (event == null
                || event.eventId() == null
                || event.eventId().isBlank()
                || event.eventType() == null
                || !"bus.status.changed".equals(event.eventType())
                || event.data() == null
                || event.data().busId() == null
                || event.data().estadoNuevo() == null
                || event.data().estadoNuevo().isBlank()) {
            throw new IllegalArgumentException("Evento bus.status.changed inválido");
        }
    }
}
