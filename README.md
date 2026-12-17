# Nexo Financiero

## Descripción

Solución orientada a la gestión de clientes, cuentas bancarias y
movimientos financieros, implementada mediante una arquitectura
de microservicios con comunicación asíncrona.

El proyecto contempla operaciones CRUD, registro de depósitos y
retiros, validación de saldo disponible, manejo de excepciones
y generación de reportes financieros.

## Tecnologías y versiones

- Java 21 (LTS)
- Spring Boot 3.4.5
- Maven 3.9.16
- PostgreSQL 16
- RabbitMQ 3.13
- Springdoc OpenAPI 2.8.6
- Docker y Docker Compose

## Librerías principales

- Spring Web: servicios REST.
- Spring Data JPA / Hibernate: persistencia de datos.
- Spring Validation: validación de datos.
- Spring AMQP: comunicación asíncrona.
- Spring Boot Actuator: monitoreo de servicios.
- Spring Security Crypto: protección de contraseñas.
- Lombok: reducción de código repetitivo.
- OpenAPI / Swagger: documentación de APIs.
- Spring Boot Test y H2: pruebas automatizadas.

## Microservicios

- **ms-clientes (8081):** gestión de clientes y personas.
- **ms-cuentas (8082):** gestión de cuentas, movimientos y reportes.

## Ejecución

Desde la raíz del proyecto:

```bash
docker compose up -d --build
```

Verificar el estado de los servicios:

```bash
docker compose ps
```

Detener los servicios:

```bash
docker compose stop
```

## Pruebas

La solución contempla pruebas unitarias, pruebas de integración
y una colección Postman para la validación de los servicios REST.