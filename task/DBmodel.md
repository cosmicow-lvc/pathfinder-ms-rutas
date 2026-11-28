# Modelo de datos oficial de ms-rutas

El modelo de datos de este microservicio ya está definido mediante un diagrama entidad-relación. No debes diseñar un modelo alternativo ni cambiar los tipos de identificadores.

## Tablas y columnas

### cities

- id: INT, PK.
- nombre: VARCHAR.
- pais: VARCHAR.
- region: VARCHAR.

### routes

- id: UUID, PK.
- inicio: INT, FK hacia cities.id.
- destino: INT, FK hacia cities.id.
- updated_at: TIMESTAMP.
- created_at: TIMESTAMP.

### travels

- id: UUID, PK.
- rute_id: UUID, FK hacia routes.id (confirmar el nombre exacto de la columna en el esquema SQL existente).
- bus_id: UUID, referencia externa a ms-buses.
- costo: INT.
- divisa: VARCHAR.
- duracion_minutos: INT.
- hora_salida: TIME.
- dias_operacion: INT[].
- activo: BOOLEAN.
- updated_at: TIMESTAMP.
- created_at: TIMESTAMP.

### outbox

- id: INT, PK.
- evento: VARCHAR.
- payload: OBJECT/JSON.
- publicado: BOOLEAN.
- created_at: TIMESTAMP.

## Relaciones

- Una ruta tiene una ciudad de inicio y una ciudad de destino.
- Ambas referencias apuntan a cities.id.
- Una ciudad puede participar en múltiples rutas.
- Un viaje pertenece a una ruta.
- Un viaje referencia un bus mediante bus_id.
- El bus pertenece a otro microservicio y no debe convertirse en una entidad JPA local.
- Outbox almacena eventos para su publicación posterior en Kafka.

## Reglas obligatorias

1. Respetar los tipos de datos existentes.
2. Mantener los nombres de tablas y columnas del esquema.
3. No convertir identificadores INT en UUID.
4. No cambiar costo de INT a DECIMAL sin autorización.
5. Mantener dias_operacion como arreglo de enteros.
6. Mantener hora_salida como tipo TIME.
7. No crear tablas para buses o drivers en ms-rutas.
8. No crear entidades para users, sessions o roles, porque pertenecen a otros componentes del sistema.
9. No modificar el esquema existente sin justificar y documentar la migración necesaria.
10. Antes de implementar Flyway, inspeccionar el estado real de la base de datos y las migraciones existentes para evitar recrear tablas o perder información.

El contrato Kafka y schema.graphql siguen siendo la referencia para los mensajes intercambiados entre microservicios. Los nombres de columnas de la base de datos pueden utilizar snake_case, mientras que los DTOs Kafka deben utilizar camelCase.