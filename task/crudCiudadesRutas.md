Actúa como un desarrollador Backend Senior especializado en Java Spring Boot y Spring Data JPA.

Necesito implementar el CRUD de ciudades y rutas del microservicio `ms-rutas`.

Antes de comenzar, inspecciona las entidades, repositorios y migraciones implementadas en la tarea anterior.
### 1. Contexto

El modelo de datos ya está implementado y no debes modificarlo.

Entidades involucradas:
- City.
- Route.

### 2. Operaciones de ciudades

Implementa las siguientes operaciones:

**Listar ciudades**
- Permite listar todas las ciudades.
- Acepta un parámetro opcional `pais`.
- Si se proporciona, filtra por país.

**Obtener ciudad**
- Recibe un `id` INT.
- Devuelve la ciudad correspondiente.
- Si no existe, genera un error NOT_FOUND.

**Crear ciudad**
- Recibe `nombre`, `pais` y `region`.
- Valida que los campos obligatorios no estén vacíos.
- Evita duplicados según las reglas de unicidad del dominio y del esquema existente.

**Actualizar ciudad**
- Recibe `id`, `nombre`, `pais` y `region`.
- Comprueba que la ciudad exista.
- Valida los datos recibidos.

**Eliminar ciudad**
- Recibe `id`.
- Comprueba que exista.
- Evita eliminar ciudades que estén siendo utilizadas por rutas, respetando las restricciones de integridad referencial.

### 3. Operaciones de rutas

**Listar rutas**
- Acepta `inicioId` y `destinoId` opcionales.
- Permite filtrar por ciudad de origen y destino.
- La respuesta debe incluir los objetos `inicio` y `destino`, no solamente sus identificadores.

**Obtener ruta**
- Recibe un UUID.
- Devuelve la ruta con sus ciudades asociadas.

**Crear ruta**
- Recibe `inicioId` y `destinoId`.
- Comprueba que ambas ciudades existan.
- No permite que la ciudad de origen sea igual a la ciudad de destino.
- Evita rutas duplicadas si corresponde según las reglas del dominio.

**Eliminar ruta**
- Recibe un UUID.
- Comprueba que exista.
- Respeta las restricciones referenciales con Travel.

### 4. Arquitectura

Organiza la implementación utilizando:

- Controllers, si el proyecto los necesita para endpoints internos.
- Services para la lógica de negocio.
- Repositories para el acceso a datos.
- DTOs para solicitudes y respuestas.
- Validaciones mediante Jakarta Validation.
- Excepciones personalizadas.
- Un manejador global de excepciones mediante `@RestControllerAdvice` si corresponde.

Importante: la comunicación externa del microservicio será mediante Kafka, no mediante endpoints REST públicos.

### 5. Reglas

Los nombres de los DTOs deben utilizar camelCase.

Los nombres de las columnas deben conservar el esquema snake_case existente.

No expongas directamente las entidades JPA.

No implementes todavía los consumers Kafka.

### Resultado esperado

Implementa todas las operaciones solicitadas, sus DTOs, validaciones y manejo de errores.

Agrega pruebas unitarias para los servicios y pruebas de persistencia cuando corresponda.

Al finalizar, verifica que las operaciones respeten el modelo de datos y que no existan cambios innecesarios en las migraciones.