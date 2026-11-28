Actúa como un DevOps Engineer y Backend Developer Senior especializado en Docker, Docker Compose, Java Spring Boot y arquitecturas de microservicios.

Necesito dockerizar el microservicio `ms-rutas`, desarrollado en Java Spring Boot, para permitir su ejecución dentro de la arquitectura general del sistema.

### 1. Inspección inicial

Antes de realizar cambios:

- Inspecciona la estructura del proyecto.
- Identifica la versión de Java y Spring Boot.
- Identifica si se utiliza Maven o Gradle.
- Revisa las dependencias y el proceso de compilación.
- Inspecciona los archivos Docker y Docker Compose existentes en el repositorio.
- Identifica cómo se configuran actualmente PostgreSQL y Kafka en la infraestructura general.

No dupliques servicios de infraestructura que ya estén definidos en el proyecto principal.

### 2. Dockerfile

Crea un Dockerfile para `ms-rutas`.

Requisitos:

- Utilizar una imagen compatible con la versión de Java del proyecto.
- Utilizar compilación multi-stage para separar build y ejecución.
- Generar el JAR de Spring Boot.
- Ejecutar la aplicación utilizando el JAR generado.
- Utilizar un usuario no privilegiado dentro del contenedor.
- Exponer el puerto configurado para Spring Boot.
- Mantener una imagen de ejecución liviana.
- No copiar archivos `.env` ni credenciales dentro de la imagen.

### 3. Docker Compose

Implementa la configuración necesaria para ejecutar `ms-rutas` mediante Docker Compose.

El contenedor debe poder comunicarse con:

- PostgreSQL.
- Kafka.

IMPORTANTE: antes de definir servicios adicionales, inspecciona si PostgreSQL y Kafka ya están definidos en el Docker Compose principal.

Si ya existen, utiliza sus nombres de servicio y redes Docker.

No levantes instancias duplicadas de PostgreSQL ni Kafka.

Si resulta necesario, crea un Docker Compose independiente para desarrollo local, utilizando servicios externos o perfiles según corresponda.

### 4. Variables de entorno

Configura las variables necesarias para la aplicación:

- `SPRING_PROFILES_ACTIVE`.
- `SPRING_DATASOURCE_URL`.
- `SPRING_DATASOURCE_USERNAME`.
- `SPRING_DATASOURCE_PASSWORD`.
- `SPRING_KAFKA_BOOTSTRAP_SERVERS`.
- `SERVER_PORT`.

Utiliza variables de entorno para las credenciales.

No hardcodees contraseñas ni información sensible.

Ten en cuenta que dentro de Docker los servicios deben comunicarse utilizando los nombres DNS de los contenedores y los puertos internos, no necesariamente `localhost`.

### 5. Configuración de Spring Boot

Verifica que `application.yml` utilice las variables de entorno.

Mantén:

- Hibernate con `ddl-auto: validate`.
- La configuración de Kafka.
- La conexión a PostgreSQL.
- Los perfiles de desarrollo y producción cuando corresponda.

No agregues Flyway como responsable de ejecutar migraciones, ya que la gestión del esquema se realiza externamente.

### 6. Healthchecks

Configura un mecanismo para verificar el estado del microservicio.

Utiliza Spring Boot Actuator para exponer los endpoints de salud necesarios.

Considera:
- Estado de la aplicación.
- Conectividad con PostgreSQL.
- Conectividad con Kafka, si está habilitada la comprobación correspondiente.

Configura un healthcheck en Docker que permita detectar cuándo la aplicación está disponible.

### 7. Redes y dependencias

Asegúrate de que `ms-rutas` esté conectado a la red correcta de Docker.

Configura las dependencias de inicio cuando corresponda, sin asumir que `depends_on` garantiza que Kafka o PostgreSQL ya estén completamente disponibles.

La aplicación debe poder recuperarse de indisponibilidades temporales de sus dependencias.

### 8. Persistencia y volúmenes

No almacenes datos de PostgreSQL dentro del contenedor de `ms-rutas`.

Los datos persistentes deben seguir siendo responsabilidad del servicio de base de datos.

No crees volúmenes innecesarios para el código fuente ni para el JAR en producción.

### 9. Resultado esperado

Implementa:

- Dockerfile multi-stage.
- `.dockerignore`.
- Configuración Docker Compose necesaria.
- Variables de entorno documentadas en `.env.example`.
- Configuración de healthcheck.
- Documentación de ejecución.

Documenta los siguientes comandos:

- Construir la imagen.
- Levantar el contenedor.
- Ver los logs.
- Detener el servicio.
- Reconstruir la imagen.
- Ejecutar la aplicación junto con las dependencias.

### 10. Validación final

Comprueba que:

1. La imagen se construya correctamente.
2. El contenedor inicie Spring Boot.
3. `ms-rutas` pueda conectarse a PostgreSQL.
4. `ms-rutas` pueda conectarse a Kafka.
5. Los consumers Kafka puedan inicializarse.
6. Actuator responda correctamente.
7. No existan conflictos de puertos.
8. No se hayan duplicado servicios de infraestructura.

No modifiques la configuración de los demás microservicios sin justificación.

Al finalizar, entrega un resumen de los archivos creados y modificados, los comandos de ejecución y los problemas encontrados.