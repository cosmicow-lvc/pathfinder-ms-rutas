Actúa como un QA Engineer y desarrollador Backend Senior especializado en Java, Spring Boot, JUnit 5, Mockito y pruebas de integración.

Necesito implementar una suite de pruebas automatizadas para el microservicio `ms-rutas`.

El objetivo es alcanzar una cobertura mínima del 60% utilizando JaCoCo.

### 1. Tecnologías

Utiliza:
- JUnit 5.
- Mockito.
- Spring Boot Test.
- Spring Kafka Test.
- Testcontainers, si el proyecto ya lo utiliza o resulta apropiado.
- JaCoCo.

Respeta las versiones y dependencias actuales del proyecto.

### 2. Pruebas unitarias

Implementa pruebas para:

**CityService**
- Listar ciudades.
- Filtrar por país.
- Obtener ciudad existente.
- Obtener ciudad inexistente.
- Crear ciudad.
- Validar campos obligatorios.
- Evitar duplicados.
- Actualizar ciudad.
- Eliminar ciudad.

**RouteService**
- Listar rutas.
- Filtrar por inicio y destino.
- Crear ruta válida.
- Impedir origen igual a destino.
- Validar ciudades inexistentes.
- Evitar rutas duplicadas según las reglas del dominio.
- Eliminar ruta.
- Manejar rutas inexistentes.

**TravelService**
- Listar viajes.
- Aplicar filtros.
- Obtener viaje.
- Crear viaje válido.
- Rechazar ruta inexistente.
- Rechazar bus inexistente.
- Rechazar bus inactivo.
- Actualizar campos opcionales.
- Validar días de operación.
- Validar costo y duración.

### 3. Pruebas Kafka

Implementa pruebas para:

**Consumers del BFF**
- Recepción de solicitudes.
- Procesamiento correcto.
- Publicación de respuestas.
- Propagación de correlationId.
- Respuestas exitosas.
- Respuestas de error.
- JSON inválido.

**Validación de buses**
- Respuesta positiva.
- Bus inexistente.
- Bus inactivo.
- Timeout.
- Respuesta inválida.

**Evento bus.status.changed**
- Desactivación de viajes.
- Evento duplicado.
- Evento inválido.
- Bus que vuelve a ACTIVO sin reactivar viajes.

### 4. Pruebas Outbox

Verifica:
- Registro del evento dentro de la misma transacción que crea Travel.
- Rollback cuando falla el registro del evento.
- Publicación de eventos pendientes.
- Marcado como publicado después de la confirmación de Kafka.
- Manejo de errores de publicación.
- Reintento de eventos pendientes.
- Comportamiento ante posibles publicaciones duplicadas.

### 5. Cobertura

Configura JaCoCo para generar reportes de cobertura.

Establece un umbral mínimo de 60%.

La compilación o verificación del proyecto debe fallar si la cobertura no alcanza el porcentaje exigido.

Excluye únicamente clases que razonablemente no deban medirse, como configuraciones, DTOs simples o clases generadas, justificando las exclusiones.

No excluyas servicios, repositorios ni lógica de negocio para inflar artificialmente la cobertura.

### 6. Resultado esperado

Entrega:
- Suite de pruebas organizada por módulos.
- Pruebas unitarias.
- Pruebas de integración.
- Configuración de JaCoCo.
- Reporte de cobertura.
- Instrucciones para ejecutar las pruebas.

Ejecuta todas las pruebas y corrige los errores encontrados.

Al finalizar, informa:
- Total de pruebas ejecutadas.
- Pruebas exitosas.
- Pruebas fallidas.
- Porcentaje de cobertura.
- Clases o métodos con cobertura insuficiente.

No marques la tarea como completada si existen pruebas fallidas o si la cobertura es inferior al 60%.