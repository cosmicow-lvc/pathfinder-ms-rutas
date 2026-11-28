Actúa como un arquitecto y desarrollador Backend Senior especializado en Spring Kafka y comunicación request-reply entre microservicios.

Necesito implementar la comunicación desde `ms-rutas` (Java Spring Boot) hacia `ms-buses` (Go), utilizando Kafka.

### 1. Objetivo

Cuando se cree un Travel, `ms-rutas` debe validar que el bus asociado exista y esté activo antes de guardar el viaje.

### 2. Contrato Kafka

Topic de solicitud:

`bus.validate`

Topic de respuesta:

`bus.validate.reply`

Request:

{
  "busId": "7c9e6679-7425-40de-944b-e07fc1f90ae7"
}

Respuesta exitosa:

{
  "ok": true,
  "data": {
    "busId": "7c9e6679-7425-40de-944b-e07fc1f90ae7",
    "exists": true,
    "estado": "ACTIVO",
    "available": true
  }
}

### 3. Headers

La solicitud debe incluir:

- `kafka_correlationId`.
- `kafka_replyTopic`.
- `x-correlation-id`.

El correlationId debe permitir identificar la respuesta correspondiente a la solicitud.

La respuesta de ms-buses debe devolver el correlationId original.

### 4. Implementación

Implementa un componente independiente para comunicarse con ms-buses.

Utiliza `ReplyingKafkaTemplate` o el mecanismo request-reply apropiado de Spring Kafka.

Configura:
- ProducerFactory.
- ConsumerFactory.
- KafkaTemplate o ReplyingKafkaTemplate según corresponda.
- Listener del topic de respuesta.
- Serialización JSON.
- CorrelationId.
- Reply timeout.

Ten en cuenta que el topic de respuesta es compartido, por lo que debes configurar correctamente el consumer group y la correlación para evitar que varias instancias de `ms-rutas` consuman respuestas destinadas a otra instancia.

El timeout de esta comunicación debe ser compatible con el timeout total de 5 segundos del BFF.

### 5. Integración con la creación de Travel

Modifica el flujo de creación de Travel para ejecutar esta validación antes de persistir.

Reglas:

- Si `exists = false`, devolver `BUS_NOT_FOUND`.
- Si `exists = true` y `available = false`, devolver `BUS_NOT_ACTIVE`.
- Si `exists = true` y `available = true`, continuar con la creación.
- Si ms-buses no responde, manejar el timeout como un error controlado.
- Si la respuesta es inválida, no crear el viaje.

El servicio debe evitar guardar un Travel cuando la validación falle.

### 6. Transacciones

Asegúrate de que la operación de creación no deje registros parcialmente persistidos.

Si la validación ocurre antes de guardar, no debe existir un Travel en caso de error.

Considera cómo se integrará posteriormente el patrón Outbox en esta misma operación.

### 7. Resultado esperado

Implementa:
- DTO de solicitud.
- DTO de respuesta.
- Cliente Kafka request-reply.
- Configuración necesaria de Spring Kafka.
- Integración con TravelService.
- Manejo de errores y timeouts.
- Pruebas unitarias utilizando Mockito.

Incluye una prueba de integración que simule la comunicación con Kafka y verifica que un bus inexistente o inactivo impida crear el viaje.

No crees entidades locales para buses ni modifiques la base de datos.