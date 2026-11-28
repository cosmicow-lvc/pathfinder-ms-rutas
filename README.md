# pathfinder-ms-rutas

## Docker local

Este microservicio incluye una pila local con PostgreSQL y Kafka.

1. Copia las variables de ejemplo:

   ```powershell
   Copy-Item ms_rutas\.env.example ms_rutas\.env
   ```

2. Cambia `POSTGRES_PASSWORD` en `ms_rutas/.env` antes de iniciar.

### Comandos

Ejecuta los comandos desde `ms_rutas/`:

```powershell
# Construir la imagen
docker compose build ms-rutas

# Construir y levantar PostgreSQL, Kafka y ms-rutas
docker compose up -d --build

# Levantar únicamente si ya fueron construidos
docker compose up -d

# Ver logs
docker compose logs -f ms-rutas

# Reconstruir la imagen y reemplazar el contenedor
docker compose up -d --build --force-recreate ms-rutas

# Ver estado de salud
docker compose ps

# Detener servicios sin eliminar datos
docker compose down

# Detener y eliminar también los datos locales
docker compose down -v
```

El Actuator queda disponible en `http://localhost:8080/actuator/health`.

Las dependencias usan nombres DNS internos: `postgres:5432` y `kafka:9092`.