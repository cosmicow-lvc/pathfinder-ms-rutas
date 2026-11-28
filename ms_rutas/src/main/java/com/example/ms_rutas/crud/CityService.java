package com.example.ms_rutas.crud;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ms_rutas.crud.dto.CityRequest;
import com.example.ms_rutas.crud.dto.CityResponse;
import com.example.ms_rutas.crud.dto.CityUpdateRequest;
import com.example.ms_rutas.crud.exception.DomainException;
import com.example.ms_rutas.persistence.City;
import com.example.ms_rutas.persistence.CityRepository;
import com.example.ms_rutas.persistence.RouteRepository;

@Service
@Transactional
public class CityService {

    private final CityRepository cityRepository;
    private final RouteRepository routeRepository;

    public CityService(CityRepository cityRepository, RouteRepository routeRepository) {
        this.cityRepository = cityRepository;
        this.routeRepository = routeRepository;
    }

    @Transactional(readOnly = true)
    public List<CityResponse> list(String pais) {
        List<City> cities = pais == null || pais.isBlank()
                ? cityRepository.findAll()
                : cityRepository.findByPaisIgnoreCase(pais.trim());
        return cities.stream().map(CityResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CityResponse get(Integer id) {
        return CityResponse.from(findCity(id));
    }

    public CityResponse create(CityRequest request) {
        validateRequest(request.nombre(), request.pais(), request.region());
        if (cityRepository.existsByNombreIgnoreCaseAndPaisIgnoreCaseAndRegionIgnoreCase(
                request.nombre().trim(), request.pais().trim(), request.region().trim())) {
            throw new DomainException("CONFLICT", "La ciudad ya existe");
        }
        try {
            City city = new City(request.nombre().trim(), request.pais().trim(), request.region().trim());
            return CityResponse.from(cityRepository.save(city));
        } catch (DataIntegrityViolationException exception) {
            throw new DomainException("CONFLICT", "La ciudad ya existe");
        }
    }

    public CityResponse update(CityUpdateRequest request) {
        validateRequest(request.nombre(), request.pais(), request.region());
        City city = findCity(request.id());
        city.update(request.nombre().trim(), request.pais().trim(), request.region().trim());
        try {
            return CityResponse.from(cityRepository.save(city));
        } catch (DataIntegrityViolationException exception) {
            throw new DomainException("CONFLICT", "La ciudad ya existe");
        }
    }

    public void delete(Integer id) {
        City city = findCity(id);
        if (routeRepository.existsByInicioIdOrDestinoId(id, id)) {
            throw new DomainException("CONFLICT", "La ciudad esta siendo utilizada por una ruta");
        }
        cityRepository.delete(city);
    }

    private City findCity(Integer id) {
        return cityRepository.findById(id)
                .orElseThrow(() -> new DomainException("NOT_FOUND", "Ciudad " + id + " no existe"));
    }

    private void validateRequest(String nombre, String pais, String region) {
        if (nombre == null || nombre.isBlank()
                || pais == null || pais.isBlank()
                || region == null || region.isBlank()) {
            throw new DomainException("BAD_REQUEST", "Nombre, pais y region son obligatorios");
        }
    }
}
