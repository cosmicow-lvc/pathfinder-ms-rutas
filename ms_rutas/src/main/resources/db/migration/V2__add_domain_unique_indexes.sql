CREATE UNIQUE INDEX IF NOT EXISTS uk_cities_domain
    ON cities (LOWER(nombre), LOWER(pais), LOWER(region));

CREATE UNIQUE INDEX IF NOT EXISTS uk_routes_cities
    ON routes (inicio, destino);
