package com.example.ms_rutas.crud.dto;

import com.example.ms_rutas.persistence.City;

public record CityResponse(Integer id, String nombre, String pais, String region) {
    public static CityResponse from(City city) {
        return new CityResponse(city.getId(), city.getNombre(), city.getPais(), city.getRegion());
    }
}
