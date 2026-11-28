Actúa como un arquitecto de software Senior encargado de realizar una auditoría técnica del microservicio `ms-rutas`.

Necesito verificar que la implementación completa sea compatible con el contrato Kafka definido para la arquitectura de microservicios.

Realiza una auditoría de:

1. Modelo de datos y correspondencia con PostgreSQL.
2. Migraciones Flyway.
3. CRUD de ciudades, rutas y viajes.
4. DTOs y formato JSON.
5. Consumers Kafka del BFF.
6. Topics y topics `.reply`.
7. Headers `kafka_correlationId`, `kafka_replyTopic` y `x-correlation-id`.
8. Comunicación request-reply con ms-buses.
9. Validación de buses antes de crear viajes.
10. Consumo de `bus.status.changed`.
11. Patrón Outbox.
12. Idempotencia.
13. Manejo de errores y timeouts.
14. Pruebas automatizadas y cobertura JaCoCo.

Compara la implementación con el contrato original, no con supuestos propios.

Identifica:
- Requisitos cumplidos.
- Requisitos parcialmente cumplidos.
- Requisitos incumplidos.
- Incompatibilidades entre Java, NestJS y Go.
- Posibles errores de concurrencia.
- Problemas de consistencia de datos.

No realices cambios automáticamente durante la primera etapa de auditoría.

Entrega un informe con los problemas ordenados por criticidad y, posteriormente, propone las correcciones necesarias.

El objetivo es que `ms-rutas` pueda integrarse con `bff-gateway` y `ms-buses` sin modificar sus contratos de comunicación.