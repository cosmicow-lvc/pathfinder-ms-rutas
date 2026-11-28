package com.example.ms_rutas.crud;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import com.example.ms_rutas.crud.dto.TravelCreateRequest;
import com.example.ms_rutas.crud.dto.TravelResponse;
import com.example.ms_rutas.crud.dto.TravelUpdateRequest;
import com.example.ms_rutas.crud.exception.DomainException;
import com.example.ms_rutas.persistence.Route;
import com.example.ms_rutas.persistence.RouteRepository;
import com.example.ms_rutas.persistence.Travel;
import com.example.ms_rutas.persistence.TravelRepository;
import com.example.ms_rutas.kafka.BusValidationClient;
import com.example.ms_rutas.outbox.OutboxService;

@Service
@Transactional
public class TravelService {

    private final TravelRepository travelRepository;
    private final RouteRepository routeRepository;
    private final BusValidationClient busValidationClient;
    private final OutboxService outboxService;

    public TravelService(TravelRepository travelRepository, RouteRepository routeRepository) {
        this.travelRepository = travelRepository;
        this.routeRepository = routeRepository;
        this.busValidationClient = new BusValidationClientUnavailable();
        this.outboxService = null;
    }

    public TravelService(TravelRepository travelRepository, RouteRepository routeRepository,
                         BusValidationClient busValidationClient) {
        this.travelRepository = travelRepository;
        this.routeRepository = routeRepository;
        this.busValidationClient = busValidationClient;
        this.outboxService = null;
    }

    @Autowired
    public TravelService(TravelRepository travelRepository, RouteRepository routeRepository,
                         BusValidationClient busValidationClient,
                         OutboxService outboxService) {
        this.travelRepository = travelRepository;
        this.routeRepository = routeRepository;
        this.busValidationClient = busValidationClient;
        this.outboxService = outboxService;
    }

    @Transactional(readOnly = true)
    public List<TravelResponse> listTravels(Integer inicioId, Integer destinoId,
                                             Integer diaOperacion, Boolean soloActivos) {
        List<Travel> travels = travelRepository.findTravels(inicioId, destinoId, soloActivos);
        if (diaOperacion != null) {
            validateOperationDay(diaOperacion);
            travels = travels.stream()
                    .filter(travel -> travel.getDiasOperacion() != null
                            && Arrays.asList(travel.getDiasOperacion()).contains(diaOperacion))
                    .toList();
        }
        return travels.stream().map(TravelResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TravelResponse get(UUID id) {
        return TravelResponse.from(findTravel(id));
    }

    public TravelResponse create(TravelCreateRequest request) {
        return create(request, null);
    }

    public TravelResponse create(TravelCreateRequest request, String correlationId) {
        validateCreateRequest(request);

        Route route = routeRepository.findById(request.rutaId())
                .orElseThrow(() -> new DomainException("NOT_FOUND",
                        "Ruta " + request.rutaId() + " no existe"));

        busValidationClient.validate(request.busId(), correlationId);

        LocalTime horaSalida = parseTime(request.horaSalida());
        Integer[] diasOperacion = Arrays.copyOf(request.diasOperacion(), request.diasOperacion().length);

        Travel travel = new Travel(
                route,
                request.busId(),
                request.costo(),
                request.divisa().trim(),
                request.duracionMinutos(),
                horaSalida,
                diasOperacion);

        Travel saved = travelRepository.save(travel);
        if (outboxService != null) {
            outboxService.registerTravelCreated(
                    saved.getId(), saved.getRoute().getId(),
                    saved.getBusId(), correlationId);
        }
        return TravelResponse.from(saved);
    }

    public TravelResponse update(TravelUpdateRequest request) {
        Travel travel = findTravel(request.id());
        LocalTime horaSalida = null;

        if (request.costo() != null && request.costo() <= 0) {
            throw new DomainException("BAD_REQUEST", "El costo debe ser positivo");
        }
        if (request.divisa() != null && request.divisa().isBlank()) {
            throw new DomainException("BAD_REQUEST", "La divisa no puede estar vacia");
        }
        if (request.duracionMinutos() != null && request.duracionMinutos() <= 0) {
            throw new DomainException("BAD_REQUEST", "La duracion debe ser positiva");
        }
        if (request.horaSalida() != null) {
            horaSalida = parseTime(request.horaSalida());
        }
        Integer[] diasOperacion = null;
        if (request.diasOperacion() != null) {
            validateOperationDays(request.diasOperacion());
            diasOperacion = Arrays.copyOf(request.diasOperacion(), request.diasOperacion().length);
        }

        travel.update(
                request.costo(),
                request.divisa() == null ? null : request.divisa().trim(),
                request.duracionMinutos(),
                horaSalida,
                diasOperacion,
                request.activo());

        return TravelResponse.from(travelRepository.save(travel));
    }

    private Travel findTravel(UUID id) {
        return travelRepository.findById(id)
                .orElseThrow(() -> new DomainException("NOT_FOUND", "Viaje " + id + " no existe"));
    }

    private void validateCreateRequest(TravelCreateRequest request) {
        if (request.rutaId() == null || request.busId() == null
                || request.costo() == null || request.divisa() == null
                || request.duracionMinutos() == null || request.horaSalida() == null
                || request.diasOperacion() == null) {
            throw new DomainException("BAD_REQUEST", "Todos los campos obligatorios deben enviarse");
        }
        if (request.costo() <= 0) {
            throw new DomainException("BAD_REQUEST", "El costo debe ser positivo");
        }
        if (request.divisa().isBlank()) {
            throw new DomainException("BAD_REQUEST", "La divisa no puede estar vacia");
        }
        if (request.duracionMinutos() <= 0) {
            throw new DomainException("BAD_REQUEST", "La duracion debe ser positiva");
        }
        parseTime(request.horaSalida());
        validateOperationDays(request.diasOperacion());
    }

    private LocalTime parseTime(String value) {
        try {
            return LocalTime.parse(value.trim());
        } catch (DateTimeParseException | NullPointerException exception) {
            throw new DomainException("BAD_REQUEST",
                    "horaSalida debe tener formato ISO HH:mm o HH:mm:ss");
        }
    }

    private void validateOperationDays(Integer[] diasOperacion) {
        if (diasOperacion.length == 0) {
            throw new DomainException("BAD_REQUEST", "diasOperacion no puede estar vacio");
        }
        if (new HashSet<>(Arrays.asList(diasOperacion)).size() != diasOperacion.length) {
            throw new DomainException("BAD_REQUEST", "diasOperacion no puede contener valores duplicados");
        }
        for (Integer day : diasOperacion) {
            validateOperationDay(day);
        }
    }

    private void validateOperationDay(Integer day) {
        if (day == null || day < 1 || day > 7) {
            throw new DomainException("BAD_REQUEST",
                    "Los dias de operacion deben estar entre 1 y 7");
        }
    }

    private static class BusValidationClientUnavailable implements BusValidationClient {
        @Override
        public void validate(UUID busId, String correlationId) {
            // The two-argument constructor is retained for isolated unit tests.
        }
    }
}
