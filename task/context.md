Actúa como un desarrollador Backend Senior especializado en Java, Spring Boot y arquitecturas de microservicios.

Necesito que inspecciones el proyecto actual de `ms-rutas` y verifiques que su configuración base esté preparada para implementar el contrato Kafka definido para el sistema, definido en Contracts.md

### Tecnologías requeridas
- Java.
- Spring Boot.
- Spring Kafka.
- Spring Data JPA.
- PostgreSQL.
- Flyway.
- Spring Boot Actuator.
- Maven o Gradle, respetando el gestor que ya utiliza el proyecto.

### Tareas

1. Inspecciona la estructura actual del proyecto.
2. Revisa el archivo de dependencias (`pom.xml` o `build.gradle`).
3. Comprueba que estén instaladas las dependencias necesarias.
4. Revisa la configuración de conexión a PostgreSQL.
5. Comprueba la configuración de Kafka y su `bootstrap-servers`.
6. Verifica la configuración de JPA e Hibernate.
7. Configura Flyway si todavía no está correctamente integrado.
8. Verifica los endpoints de Actuator.
9. Revisa las variables de entorno y el archivo `application.yml` o `application.properties`.
10. Comprueba que el proyecto pueda iniciarse correctamente.

### Restricciones

- No reemplaces configuraciones que ya funcionan.
- No actualices versiones arbitrariamente.
- No dupliques dependencias.
- No modifiques el modelo de datos.
- No implementes todavía lógica de negocio ni consumers.

### Resultado esperado

Entrega un diagnóstico de la configuración actual, identifica los problemas y realiza únicamente los cambios necesarios.

Al finalizar, ejecuta la compilación del proyecto y comprueba que Spring Boot pueda iniciar correctamente.