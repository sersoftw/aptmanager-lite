# AptManager Lite

Aplicacion web para la gestion de apartamentos turisticos desarrollada con Java, Spring Boot, JPA, H2/MySQL y frontend responsive.

## Objetivo del proyecto

Este proyecto es una herramienta interna para una pequeña empresa de apartamentos turisticos, permitiendo gestionar apartamentos, reservas, huespedes, limpiezas e incidencias desde un panel web.

## Tecnologias

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- Bean Validation
- H2 Database para pruebas rapidas
- MySQL opcional
- Swagger/OpenAPI
- HTML, CSS, JavaScript y Bootstrap

## Funcionalidades principales

- CRUD de apartamentos.
- CRUD de reservas.
- Gestion de huespedes.
- Gestion de tareas de limpieza.
- Gestion de incidencias de mantenimiento.
- Dashboard con indicadores principales.
- API REST documentada con Swagger.

## Extras implementados

1. **Calculo automatico del precio total** de cada reserva segun noches y precio por noche.
2. **Validacion de fechas**, evitando que la fecha de salida sea anterior o igual a la entrada.
3. **Control de reservas solapadas**, impidiendo dos reservas pendientes o confirmadas para el mismo apartamento en las mismas fechas.
4. **Generacion automatica de limpieza**, creando una tarea pendiente cuando una reserva se marca como finalizada.
5. **Exportacion de huespedes a CSV** desde `/api/huespedes/export/csv`.

## Como ejecutar

### Requisitos

- Java 21 instalado.
- Maven instalado.

### Pasos

```bash
cd aptmanager-lite
mvn spring-boot:run
```

Abrir en el navegador:

```text
http://localhost:8080
```

Swagger:

```text
http://localhost:8080/swagger-ui.html
```

Consola H2:

```text
http://localhost:8080/h2-console
```

Datos H2:

```text
JDBC URL: jdbc:h2:mem:aptmanagerdb
User: sa
Password: dejar vacio
```

## Usar MySQL opcionalmente

Crear base de datos:

```sql
CREATE DATABASE aptmanager_lite;
```

Editar `src/main/resources/application-mysql.properties` y cambiar `TU_PASSWORD` por la contrasena de MySQL.

Ejecutar:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

## Endpoints principales

### Apartamentos

- `GET /api/apartamentos`
- `POST /api/apartamentos`
- `PUT /api/apartamentos/{id}`
- `DELETE /api/apartamentos/{id}`

### Reservas

- `GET /api/reservas`
- `POST /api/reservas`
- `PUT /api/reservas/{id}`
- `PATCH /api/reservas/{id}/estado?status=FINALIZADA`
- `DELETE /api/reservas/{id}`

### Huespedes

- `GET /api/huespedes`
- `POST /api/huespedes`
- `GET /api/huespedes/export/csv`
- `DELETE /api/huespedes/{id}`

### Limpiezas

- `GET /api/limpiezas`
- `POST /api/limpiezas`
- `PATCH /api/limpiezas/{id}/estado?status=COMPLETADA`
- `DELETE /api/limpiezas/{id}`

### Incidencias

- `GET /api/incidencias`
- `POST /api/incidencias`
- `PATCH /api/incidencias/{id}/estado?status=RESUELTA`
- `DELETE /api/incidencias/{id}`

## Estructura del proyecto

```text
src/main/java/com/sergio/aptmanager
├── config
├── controller
├── dto
├── exception
├── model
├── repository
└── service
```

## Pruebas e integración continua

El proyecto incluye cuatro casos de prueba para comprobar
la reactivación de reservas a PENDIENTE y CONFIRMADA:

- Rechaza la reactivación cuando las fechas están ocupadas,
  sin modificar ni guardar la reserva.
- Permite la reactivación cuando las fechas están libres.

Son pruebas unitarias con repositorios simulados. No verifican
la consulta contra una base de datos real ni la concurrencia.

Para ejecutarlas:

```bash
mvn test
```

GitHub Actions compila el proyecto, ejecuta las pruebas y genera
el JAR con Java 21 mediante `mvn clean verify`.
