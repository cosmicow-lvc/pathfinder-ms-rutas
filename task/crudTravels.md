Actúa como un desarrollador Backend Senior especializado en Java Spring Boot, JPA y arquitecturas de microservicios.

Necesito implementar la lógica de negocio para la gestión de Travel en `ms-rutas`.

Inspecciona previamente las entidades, servicios y repositorios existentes.
### 1. Modelo

Utiliza la entidad Travel existente, respetando exactamente sus tipos y columnas:

- id: UUID.
- rute_id: UUID.
- bus_id: UUID.
- costo: INT.
- divisa: VARCHAR.
- duracion_minutos: INT.
- hora_salida: TIME.
- dias_operacion: INT[].
- activo: BOOLEAN.
- updated_at: TIMESTAMP.
- created_at: TIMESTAMP.

La relación con Route debe utilizar la entidad local existente.

El bus es una referencia externa y nunca debe convertirse en una entidad JPA.

### 2. Operaciones

**Listar viajes**

Implementa `listTravels` con los siguientes filtros opcionales:

- `inicioId`.
- `destinoId`.
- `diaOperacion`.
- `soloActivos`.

Debe devolver los viajes con su información de ruta y el campo `busId`, pero sin incluir un objeto Bus.

**Obtener viaje**

- Recibe un UUID.
- Devuelve el viaje correspondiente.
- Si no existe, genera NOT_FOUND.

**Crear viaje**

Recibe:

- `rutaId`.
- `busId`.
- `costo`.
- `divisa`.
- `duracionMinutos`.
- `horaSalida`.
- `diasOperacion`.

Valida:
- Que la ruta exista.
- Que el costo sea válido.
- Que la duración sea positiva.
- Que la hora de salida tenga formato correcto.
- Que los días de operación sean válidos y no estén duplicados.
- Que los campos obligatorios estén presentes.

El viaje debe quedar activo inicialmente, salvo que el contrato o las reglas existentes indiquen otra cosa.

**Actualizar viaje**

Recibe:
- `id`.
- `costo` opcional.
- `divisa` opcional.
- `duracionMinutos` opcional.
- `horaSalida` opcional.
- `diasOperacion` opcional.
- `activo` opcional.

Permite actualizar únicamente los campos enviados.

No debe modificar `rutaId` ni `busId`, porque no forman parte del contrato de actualización.

### 3. Reglas de arquitectura

- Implementa Service y Repository.
- Utiliza DTOs de entrada y salida.
- Implementa validaciones.
- Maneja excepciones de manera centralizada.
- Mantén compatibilidad con el contrato GraphQL y Kafka.
- No expongas entidades JPA directamente.

### 4. Consideraciones

La validación de existencia y estado del bus se implementará posteriormente mediante Kafka con el topic `bus.validate`.

Por ahora, deja la lógica preparada para integrar esa validación sin duplicar responsabilidades.

### Resultado esperado

Implementa las operaciones completas de Travel, sus DTOs, validaciones y pruebas unitarias.

No modifiques el esquema de PostgreSQL ni las entidades existentes sin justificación.