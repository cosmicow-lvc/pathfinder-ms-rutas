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

## Persistencia

El esquema de PostgreSQL se crea mediante la migración Flyway
`src/main/resources/db/migration/V1__create_ms_rutas_schema.sql`.

Las entidades JPA respetan las tablas `cities`, `routes`, `travels` y `outbox`.
`travels.rute_id` se mantiene exactamente con ese nombre y no existe una entidad JPA
para buses externos. `dias_operacion` utiliza `INTEGER[]`, `hora_salida` utiliza `TIME`
y `outbox.payload` utiliza `JSONB`. Hibernate usa `ddl-auto=validate` y no modifica
el esquema automáticamente.

## Eventos de estado de buses

`ms-rutas` consume `bus.status.changed` y desactiva únicamente los viajes activos
asociados al `busId`. El evento `ACTIVO` no reactiva viajes. La reactivación debe
realizarse mediante `updateTravel`.

Los `eventId` procesados se almacenan en `processed_kafka_events`. Esta tabla
operativa permite controlar entregas duplicadas y no pertenece al modelo de
dominio oficial. Los errores de deserialización se registran y se descartan;
los errores de procesamiento usan reintentos Kafka configurados.

## Transactional Outbox

Al crear un viaje se guarda `travel.created` en la tabla `outbox` dentro de la
misma transacción que persiste el viaje. Un poller cada segundo publica los
eventos pendientes y marca `publicado=true` únicamente después de la confirmación
de Kafka. Usa `busId` como clave del mensaje.

Si Kafka falla antes de confirmar, el registro permanece pendiente y se reintenta.
Si el servicio falla después de publicar pero antes de marcar el registro, el
evento puede publicarse nuevamente. Por ello el consumidor debe tratar `eventId`
como clave de idempotencia. El esquema no incluye una columna de clave Kafka;
`busId` se obtiene del payload.

## Pruebas

Ejecutar toda la suite y generar el reporte JaCoCo:

```powershell
cd ms_rutas
.\mvnw.cmd clean verify
```

La cobertura se publica en `ms_rutas/target/site/jacoco/index.html`.
La construcción falla si la cobertura de instrucciones queda por debajo del 60%.

Las exclusiones justificadas son:

- La clase principal de Spring Boot.
- DTOs simples de entrada y salida.
- Configuraciones de infraestructura Kafka.

No se excluyen servicios, repositorios ni lógica de negocio. La suite incluye
pruebas unitarias de City, Route, Travel, Kafka, bus.status.changed y Outbox,
además del contexto Spring con Testcontainers.

## Posibles Detalles Técnicos

- Request-reply entre instancias

ReplyingKafkaTemplate requiere una configuración correcta del listener de respuestas y su correlación. Si en el futuro ejecutas varias instancias de ms-rutas, debes evitar que una instancia consuma la respuesta destinada a otra.

- Outbox y eventos duplicados

El patrón Outbox normalmente garantiza publicación al menos una vez, no exactamente una vez. Por eso, los consumidores deben soportar duplicados.

## Correcciones Propuestas en la Revisión

1. Añadir dos parámetros de trazabilidad:

- Correlation Kafka propia.
- Correlation de punta a punta preservada como x-correlation-id.

2. Validar el correlation ID recibido por bus.validate.reply.

3. Confirmar asincrónicamente las respuestas BFF con timeout y manejo de error.

4. Simplificar la configuración del reply topic compartido y probar con dos instancias.

5. Separar validación externa y persistencia transaccional.

6. Mover Kafka fuera de la transacción de Outbox.

7. Capturar violaciones referenciales en City/Route delete.

8. Añadir pruebas E2E y multiinstancia antes de producción.

9. Añadir límite de lote e intervalo configurable al poller Outbox.
