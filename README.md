# SIGEC

SIGEC es una API REST para administrar socios, puestos, conceptos de cobro,
emisión de cargos, pagos y reportes de una asociación de comerciantes.

## Inicio rápido

Requisitos: JDK 21 y Docker Desktop.

```bash
docker compose up -d
mvnw.cmd spring-boot:run
```

La API queda disponible en `http://localhost:8080`. En el primer inicio,
Flyway crea el esquema y carga los datos de desarrollo. Para ejecutar las
pruebas:

```bash
mvnw.cmd test
```

## Documentación

- [Documentación general](DOCUMENTACION_PROYECTO.md): configuración, arquitectura,
  seguridad, API, reportes y migraciones.
- [Reglas de negocio](REGLAS_NEGOCIO.md): reglas funcionales y restricciones
  aplicadas por el sistema.

## Tecnologías

Java 21, Spring Boot, Spring Data JPA, Spring Security, JWT, MySQL 8,
Flyway, Maven y JasperReports.

## Componentes principales

```text
src/main/java/com/cibertec/proyectofinal1/
├── controller/   API REST
├── service/      lógica de aplicación y negocio
├── repository/   acceso a datos
├── entity/       entidades JPA
├── dto/          contratos de solicitud y respuesta
├── security/     autenticación JWT
└── configuration/
```
