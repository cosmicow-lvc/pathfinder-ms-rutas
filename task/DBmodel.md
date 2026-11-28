Actúa como un desarrollador Backend Senior especializado en Spring Boot, Hibernate, PostgreSQL y Flyway.

Necesito implementar el modelo de persistencia del microservicio `ms-rutas`.

### 1. Inspección previa obligatoria

Antes de modificar cualquier archivo:

- Inspecciona la estructura actual del proyecto.
- Revisa las migraciones Flyway existentes.
- Inspecciona el esquema real de PostgreSQL.
- Comprueba qué tablas y columnas ya existen.
- Verifica los tipos de datos, claves primarias, claves foráneas e índices.
- Identifica si hay información existente que deba preservarse.

No debes recrear tablas existentes ni ejecutar migraciones destructivas.

Si no tienes acceso a la base de datos, indícalo y solicita el esquema SQL o un respaldo antes de generar migraciones que puedan alterar estructuras existentes.

### 2. Modelo oficial

Implementa las siguientes entidades JPA respetando estrictamente el modelo:

**cities**
- id: INT, PK.
- nombre: VARCHAR.
- pais: VARCHAR.
- region: VARCHAR.

**routes**
- id: UUID, PK.
- inicio: INT, FK hacia cities.id.
- destino: INT, FK hacia cities.id.
- updated_at: TIMESTAMP.
- created_at: TIMESTAMP.

**travels**
- id: UUID, PK.
- rute_id: UUID, FK hacia routes.id.
- bus_id: UUID, referencia externa.
- costo: INT.
- divisa: VARCHAR.
- duracion_minutos: INT.
- hora_salida: TIME.
- dias_operacion: INT[].
- activo: BOOLEAN.
- updated_at: TIMESTAMP.
- created_at: TIMESTAMP.

**outbox**
- id: INT, PK.
- evento: VARCHAR.
- payload: JSON.
- publicado: BOOLEAN.
- created_at: TIMESTAMP.

Importante: confirma el nombre exacto de la columna `rute_id` en el esquema existente. No lo cambies arbitrariamente a `route_id`.

### 3. Relaciones JPA

Implementa las relaciones correspondientes:

- Route tiene una ciudad de inicio y una ciudad de destino.
- Ambas relaciones apuntan a City.
- Travel pertenece a Route.
- Travel contiene un `busId` UUID, sin relación JPA con una entidad Bus.
- Outbox almacena eventos pendientes de publicación.

No crees entidades para buses, conductores, usuarios, sesiones ni roles.

### 4. Consideraciones técnicas

- Utiliza Spring Data JPA.
- Respeta los tipos PostgreSQL.
- Conserva `dias_operacion` como arreglo de enteros.
- Conserva `hora_salida` como TIME.
- Utiliza UUID para las claves correspondientes.
- Implementa correctamente los campos de auditoría.
- Evita relaciones bidireccionales innecesarias.
- Configura Hibernate para no modificar automáticamente el esquema de producción.
- Utiliza Flyway para gestionar las migraciones.

### 5. Migraciones

Genera las migraciones necesarias únicamente después de conocer el estado real de la base de datos.

Las migraciones deben ser incrementales, versionadas y compatibles con los datos existentes.

### Resultado esperado

- Entidades JPA.
- Repositorios Spring Data JPA.
- Migraciones Flyway.
- Configuración de persistencia.
- Documentación breve de las decisiones tomadas.

Finalmente, ejecuta las migraciones en un entorno de desarrollo y verifica que las entidades correspondan con las tablas reales.