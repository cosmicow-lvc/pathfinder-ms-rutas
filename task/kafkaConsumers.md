Actúa como un desarrollador Backend Senior especializado en Spring Kafka y comunicación entre microservicios.

Necesito implementar los consumers Kafka que permitirán que `ms-rutas` reciba solicitudes del microservicio `bff-gateway` (NestJS).

### 1. Contexto de comunicación

El BFF envía solicitudes mediante Kafka y espera una respuesta en un topic `.reply`.

Todos los mensajes utilizan JSON.

Los nombres de propiedades del JSON deben utilizar camelCase.

Los IDs se representan como strings.

### 2. Topics que debe consumir ms-rutas

**Ciudades**
- rutas.city.list
- rutas.city.get
- rutas.city.create
- rutas.city.update
- rutas.city.delete

**Rutas**
- rutas.ruta.list
- rutas.ruta.get
- rutas.ruta.create
- rutas.ruta.delete

**Viajes**
- rutas.travel.list
- rutas.travel.get
- rutas.travel.create
- rutas.travel.update

Cada topic debe tener su correspondiente topic de respuesta terminado en `.reply`.

### 3. Headers obligatorios

Todos los mensajes deben manejar:

- `kafka_correlationId`: identificador de la petición.
- `kafka_replyTopic`: topic donde debe publicarse la respuesta.
- `x-correlation-id`: identificador de trazabilidad.

El servicio debe devolver el mismo `kafka_correlationId` recibido.

También debe propagar `x-correlation-id`.

No inventes un nuevo correlationId cuando ya existe uno.

### 4. Formato de respuesta

Todas las respuestas deben utilizar el siguiente envelope:

Respuesta exitosa:

{
  "ok": true,
  "data": {}
}

Respuesta con error:

{
  "ok": false,
  "error": {
    "code": "NOT_FOUND",
    "message": "Ciudad no encontrada"
  }
}

Códigos admitidos:
- BAD_REQUEST.
- NOT_FOUND.
- CONFLICT.
- INTERNAL.

Respeta las convenciones de errores del contrato.

### 5. Implementación

Implementa:

- Consumers mediante `@KafkaListener`.
- Serialización y deserialización JSON.
- DTOs específicos para cada operación.
- Un servicio de aplicación que invoque los servicios de negocio existentes.
- Un componente reutilizable para construir envelopes de respuesta.
- Manejo de headers Kafka.
- Publicación de respuestas al topic indicado por `kafka_replyTopic`.

Puedes utilizar `@SendTo` cuando sea compatible con el mecanismo de respuesta y el topic de destino, o `KafkaTemplate` para publicar dinámicamente en el topic indicado por el header.

No dupliques la lógica de negocio dentro de los listeners.

### 6. Consumer groups

Utiliza el consumer group:

`ms-rutas`

### 7. Manejo de errores

El servicio debe responder siempre ante errores de negocio previsibles.

No debe dejar esperando al BFF hasta que se produzca el timeout de 5 segundos.

Si un mensaje contiene JSON inválido:
- Registra el error.
- Evita bloquear permanentemente el consumer.
- Configura una estrategia apropiada de recuperación o descarte.
- No generes respuestas con datos inventados.

### 8. Resultado esperado

Implementa todos los listeners correspondientes a los topics indicados.

Verifica que:
- Los mensajes se deserialicen correctamente.
- Se invoquen los servicios correctos.
- Las respuestas se publiquen en los topics `.reply`.
- Los headers se preserven.
- Los envelopes sean compatibles con NestJS.

Incluye pruebas con mensajes simulados y verifica la integración con Kafka en un entorno local.