package com.example.ms_rutas.crud;

import java.util.List;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ms_rutas.crud.dto.RouteRequest;
import com.example.ms_rutas.crud.dto.RouteResponse;
import com.example.ms_rutas.crud.exception.DomainException;
import com.example.ms_rutas.persistence.City;
import com.example.ms_rutas.persistence.CityRepository;
import com.example.ms_rutas.persistence.Route;
import com.example.ms_rutas.persistence.RouteRepository;
import com.example.ms_rutas.persistence.TravelRepository;

@Service
@Transactional
public class RouteService {

    private final RouteRepository routeRepository;
    private final CityRepository cityRepository;
    private final TravelRepository travelRepository;

    public RouteService(RouteRepository routeRepository, CityRepository cityRepository,
                        TravelRepository travelRepository) {
        this.routeRepository = routeRepository;
        this.cityRepository = cityRepository;
        this.travelRepository = travelRepository;
    }

    @Transactional(readOnly = true)
    public List<RouteResponse> list(Integer inicioId, Integer destinoId) {
        List<Route> routes;
        if (inicioId != null && destinoId != null) {
            routes = routeRepository.findByInicioIdAndDestinoId(inicioId, destinoId);
        } else if (inicioId != null) {
            routes = routeRepository.findByInicioId(inicioId);
        } else if (destinoId != null) {
            routes = routeRepository.findByDestinoId(destinoId);
        } else {
            routes = routeRepository.findAll();
        }
        return routes.stream().map(RouteResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public RouteResponse get(UUID id) {
        return RouteResponse.from(findRoute(id));
    }

    public RouteResponse create(RouteRequest request) {
        if (request.inicioId() == null || request.destinoId() == null) {
            throw new DomainException("BAD_REQUEST", "inicioId y destinoId son obligatorios");
        }
        if (request.inicioId().equals(request.destinoId())) {
            throw new DomainException("BAD_REQUEST", "La ciudad de origen y destino deben ser diferentes");
        }
        City inicio = findCity(request.inicioId(), "origen");
        City destino = findCity(request.destinoId(), "destino");
        if (routeRepository.existsByInicioIdAndDestinoId(request.inicioId(), request.destinoId())) {
            throw new DomainException("CONFLICT", "La ruta ya existe");
        }
        try {
            return RouteResponse.from(routeRepository.save(new Route(inicio, destino)));
        } catch (DataIntegrityViolationException exception) {
            throw new DomainException("CONFLICT", "La ruta ya existe");
        }
    }

    public void delete(UUID id) {
        Route route = findRoute(id);
        if (travelRepository.existsByRouteId(id)) {
            throw new DomainException("CONFLICT", "La ruta esta siendo utilizada por un viaje");
        }
        routeRepository.delete(route);
    }

    private City findCity(Integer id, String role) {
        return cityRepository.findById(id)
                .orElseThrow(() -> new DomainException("NOT_FOUND",
                        "Ciudad de " + role + " " + id + " no existe"));
    }

    private Route findRoute(UUID id) {
        return routeRepository.findById(id)
                .orElseThrow(() -> new DomainException("NOT_FOUND", "Ruta " + id + " no existe"));
    }
}
