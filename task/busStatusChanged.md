Actúa como un desarrollador Backend Senior especializado en Spring Kafka y arquitectura orientada a eventos.

Necesito implementar el consumer del evento `bus.status.changed` en el microservicio `ms-rutas`.

### 1. Objetivo

Cuando `ms-buses` cambie el estado de un bus, debe publicar un evento Kafka que será consumido por `ms-rutas`.

Si el bus pasa a un estado diferente de ACTIVO, todos los viajes asociados a ese bus deben desactivarse.

### 2. Contrato del evento

Topic:

`bus.status.changed`

Payload:

{
  "eventId": "b1f0c4e2-...",
  "eventType": "bus.status.changed",
  "occurredAt": "2026-11-19T14:30:00Z",
  "correlationId": "e3a1...",
  "data": {
    "busId": "7c9e6679-...",
    "estadoAnterior": "ACTIVO",
    "estadoNuevo": "EN_MANTENCION"
  }
}

### 3. Implementación

Crea:

- DTO del evento.
- DTO de los datos del evento.
- Consumer Kafka mediante `@KafkaListener`.
- Servicio encargado de procesar el cambio de estado.
- Método en TravelRepository para buscar y actualizar los viajes asociados a un `busId`.

Consumer group:

`ms-rutas`

La clave Kafka de los eventos de buses debe ser `busId`, respetando el contrato.

### 4. Reglas de negocio

Cuando `estadoNuevo != ACTIVO`:

- Buscar todos los Travel asociados al bus.
- Desactivar los viajes que estén activos.
- Actualizar `updated_at`.
- Mantener intactos los demás campos.

Cuando `estadoNuevo == ACTIVO`:

- No reactivar automáticamente los viajes.
- La reactivación debe realizarse mediante la operación administrativa `updateTravel`.

### 5. Idempotencia

Kafka puede entregar el mismo evento varias veces.

Implementa idempotencia utilizando `eventId`.

Puedes utilizar la tabla de control correspondiente si el proyecto ya dispone de ella, o diseñar una solución persistente compatible con el esquema oficial.

Importante: no agregues una tabla al modelo oficial sin justificar y documentar la migración necesaria.

Si utilizas operaciones idempotentes como desactivar solamente los viajes que estén activos, explica qué garantías ofrece y qué limitaciones tiene respecto al procesamiento duplicado.

### 6. Manejo de errores

- Un evento inválido no debe detener el consumer.
- Registrar errores de deserialización y procesamiento.
- Configurar una estrategia apropiada de reintentos.
- Evitar actualizaciones innecesarias.
- Mantener la trazabilidad mediante `correlationId`.

### 7. Resultado esperado

Implementa el consumer completo y su integración con TravelRepository.

Agrega pruebas para:
- Cambio de ACTIVO a EN_MANTENCION.
- Cambio de ACTIVO a INACTIVO.
- Evento duplicado.
- Evento con datos inválidos.
- Cambio a ACTIVO sin reactivación de viajes.

Verifica que los viajes asociados al bus correcto sean los únicos afectados.