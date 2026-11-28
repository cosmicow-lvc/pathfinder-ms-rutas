Actúa como un arquitecto de software Senior especializado en Spring Boot, PostgreSQL, Kafka y patrones de consistencia distribuida.

Necesito implementar el patrón Transactional Outbox en el microservicio `ms-rutas`.

### 1. Objetivo

Garantizar que los eventos que deban publicarse en Kafka se registren primero en PostgreSQL, dentro de la misma transacción que modifica los datos del negocio.

De esta manera, si Kafka está temporalmente fuera de servicio, el evento no se pierde.

### 2. Modelo Outbox existente

Utiliza la tabla oficial:

**outbox**
- id: INT, PK.
- evento: VARCHAR.
- payload: JSON.
- publicado: BOOLEAN.
- created_at: TIMESTAMP.

Inspecciona primero la implementación actual de esta tabla.

No cambies sus columnas ni tipos sin justificar la necesidad y documentar la migración.

### 3. Eventos a registrar

Implementa el registro de eventos para:

**travel.created**

Payload:

{
  "eventId": "uuid",
  "eventType": "travel.created",
  "occurredAt": "2026-11-19T14:35:00Z",
  "correlationId": "e3a1...",
  "data": {
    "travelId": "uuid",
    "rutaId": "uuid",
    "busId": "uuid"
  }
}

Este evento es opcional según el contrato, pero impleméntalo si es viable.

### 4. Transaccionalidad

Al crear un Travel:

1. Validar el bus mediante `bus.validate`.
2. Iniciar la transacción de persistencia.
3. Guardar Travel.
4. Guardar el evento correspondiente en Outbox.
5. Confirmar ambas operaciones dentro de la misma transacción.

Si falla el guardado de Outbox, también debe revertirse la creación del Travel.

No publiques directamente en Kafka dentro de la transacción de persistencia.

### 5. Publicador Outbox

Implementa un componente independiente que consulte periódicamente los eventos pendientes.

Utiliza `@Scheduled` para ejecutar un poller.

El proceso debe:

1. Buscar registros con `publicado = false`.
2. Deserializar el payload.
3. Publicar el evento en el topic correspondiente.
4. Utilizar el `busId` como clave cuando se trate de eventos de buses.
5. Marcar el evento como publicado únicamente después de una confirmación satisfactoria de Kafka.

Ten en cuenta que el esquema actual de Outbox no contiene una columna para la clave Kafka. Diseña la obtención de la clave desde el payload cuando corresponda.

### 6. Concurrencia y confiabilidad

Considera:
- Procesamiento por lotes.
- Evitar que dos pollers publiquen simultáneamente el mismo registro.
- Reintentos ante errores de Kafka.
- Persistencia de eventos pendientes.
- Manejo de duplicados.

No asumas entrega exactamente una vez.

Explica cómo se comporta el sistema ante un fallo ocurrido después de publicar el evento pero antes de marcarlo como publicado.

### 7. Resultado esperado

Implementa:
- OutboxEntity.
- OutboxRepository.
- OutboxService.
- OutboxPublisher.
- Configuración del scheduler.
- Integración transaccional con TravelService.
- Pruebas unitarias con Mockito.
- Pruebas de integración cuando sea posible.

Documenta el flujo y las garantías reales del patrón implementado.

No agregues complejidad innecesaria ni modifiques el modelo oficial sin autorización.