# SIGEC - Documentación del proyecto

## 1. Propósito y alcance

SIGEC es una API REST para administrar socios y puestos de una asociación de
comerciantes, definir conceptos de cobro, emitir cargos individuales o masivos,
registrar pagos y consultar reportes de cobranza.

El comportamiento funcional y las restricciones del dominio se detallan en
[REGLAS_NEGOCIO.md](REGLAS_NEGOCIO.md).

## 2. Tecnologías y requisitos

| Componente | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot 4.2.0 |
| API | Spring MVC, JSON |
| Persistencia | Spring Data JPA / Hibernate |
| Base de datos | MySQL 8 |
| Migraciones | Flyway |
| Seguridad | Spring Security, JWT, BCrypt |
| Reportes PDF | JasperReports |
| Construcción y pruebas | Maven Wrapper, JUnit 5 |
| Puerto HTTP | 8080 |

Se requiere JDK 21 y Docker Desktop. No es necesario instalar Maven ni MySQL
por separado.

## 3. Instalación y ejecución

Desde la raíz del repositorio:

```bash
docker compose up -d
mvnw.cmd spring-boot:run
```

En Linux o macOS, ejecutar `./mvnw spring-boot:run`. La aplicación estará en
`http://localhost:8080`. MySQL se ejecuta en el contenedor `sigec-mysql`, con
la base `sigec` expuesta en el puerto local 3306. Flyway aplica las migraciones
al iniciar la aplicación; no se deben ejecutar manualmente.

Para detener el contenedor, sin borrar los datos:

```bash
docker compose down
```

Para borrar también el volumen local y recrear la base desde cero:

```bash
docker compose down -v
docker compose up -d
```

La segunda operación elimina permanentemente los datos de desarrollo guardados
en ese volumen.

## 4. Configuración

La configuración está en `src/main/resources/application.properties` y puede
sobrescribirse con variables de entorno:

| Variable | Valor predeterminado | Uso |
|---|---|---|
| `MYSQL_HOST` | `localhost` | Host de MySQL |
| `MYSQL_PORT` | `3306` | Puerto de MySQL |
| `MYSQL_DB` | `sigec` | Base de datos |
| `MYSQL_USER` | `sigec` | Usuario de aplicación |
| `MYSQL_PASSWORD` | definido para desarrollo en Compose | Contraseña de aplicación |
| `JWT_SECRET` | clave local de desarrollo | Clave de firma JWT |
| `JWT_EXPIRATION_MS` | `28800000` | Vigencia del token en milisegundos |

Los valores predeterminados son para desarrollo local; configurar credenciales
y una clave JWT apropiadas antes de desplegar en otro entorno.

Hibernate está configurado con `ddl-auto=validate`: valida el esquema, pero no
lo crea ni modifica. Flyway es el mecanismo de evolución de la base de datos.

## 5. Arquitectura y estructura

El flujo habitual es:

```text
Cliente -> Controller -> Service -> Repository -> JPA / MySQL
```

Los controladores reciben y devuelven DTO; las entidades JPA no son el contrato
de la API.

```text
src/main/java/com/cibertec/proyectofinal1/
├── configuration/  configuración web y de seguridad
├── controller/     controladores REST
├── dto/            modelos de solicitud y respuesta
├── entity/         entidades persistentes
├── enums/          estados, roles y tipos del dominio
├── exception/      errores de API y manejo global
├── mapper/         conversión de datos
├── repository/     repositorios Spring Data
├── security/       autenticación y JWT
└── service/        lógica de negocio

src/main/resources/
├── application.properties
├── db/migration/   scripts Flyway
└── reportes/       plantillas JasperReports
```

## 6. Autenticación y autorización

`POST /api/auth/login` valida las credenciales de un usuario activo y devuelve
un token JWT. Las contraseñas se almacenan con BCrypt. Las solicitudes
protegidas deben enviar el token en el encabezado `Authorization: Bearer
<token>`. La API es stateless y no usa sesión HTTP.

Los roles son `ADMIN` y `TESORERO`. Ambos pueden leer los recursos operativos y
realizar las operaciones habituales de socios, puestos, conceptos, cargos,
lotes y pagos. Las anulaciones y la administración de usuarios están reservadas
a `ADMIN`; también la activación de conceptos de cobro. La matriz de permisos
detallada está en
[REGLAS_NEGOCIO.md](REGLAS_NEGOCIO.md).

La configuración CORS acepta el origen local `http://localhost:4200` para rutas
`/api/**`.

## 7. API REST

Todas las rutas de recursos están bajo `/api`; las respuestas y solicitudes
usan JSON, salvo la descarga PDF de recibos.

### Autenticación y usuarios

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/auth/login` | Iniciar sesión y obtener JWT |
| `GET` | `/api/usuarios` | Listar usuarios (ADMIN) |
| `GET` | `/api/usuarios/{id}` | Consultar usuario (ADMIN) |
| `POST` | `/api/usuarios` | Crear usuario (ADMIN) |
| `PUT` | `/api/usuarios/{id}` | Actualizar usuario (ADMIN) |
| `DELETE` | `/api/usuarios/{id}` | Desactivar usuario (ADMIN) |
| `PUT` | `/api/usuarios/{id}/activar` | Reactivar usuario (ADMIN) |

### Maestros

| Recurso | Rutas principales |
|---|---|
| Socios | `GET/POST /api/socios`, `GET/PUT/DELETE /api/socios/{id}`, `PUT /api/socios/{id}/activar`, `GET /api/socios/paginado` |
| Puestos | `GET/POST /api/puestos`, `GET/PUT/DELETE /api/puestos/{id}`, `GET /api/puestos/paginado` |
| Conceptos de cobro | `GET/POST /api/conceptos-cobro`, `GET/PUT/DELETE /api/conceptos-cobro/{id}`, `GET /api/conceptos-cobro/activos`, `PATCH /api/conceptos-cobro/{id}/activar`, `GET /api/conceptos-cobro/paginado` |

`DELETE` de socios, puestos y conceptos realiza una desactivación lógica.
Las operaciones de lectura y mantenimiento ordinario requieren autenticación;
consulte la matriz de permisos antes indicada para las excepciones de rol.

### Cargos y emisión masiva

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/cargos` | Listar cargos; filtros opcionales: `estado`, `periodo`, `puestoId`, `socioId`, `conceptoId` |
| `GET` | `/api/cargos/paginado` | Listar cargos paginados con los mismos filtros |
| `GET` | `/api/cargos/{id}` | Consultar cargo |
| `POST` | `/api/cargos` | Crear cargo individual |
| `PATCH` | `/api/cargos/{id}/anular` | Anular cargo (ADMIN) |
| `GET` | `/api/lotes-emision` | Listar lotes |
| `GET` | `/api/lotes-emision/{id}` | Consultar lote |
| `POST` | `/api/lotes-emision/previsualizar` | Calcular el resultado de una emisión sin crear cargos |
| `POST` | `/api/lotes-emision` | Emitir cargos para el alcance solicitado |
| `PATCH` | `/api/lotes-emision/{id}/anular` | Anular lote (ADMIN) |

El periodo de cargo tiene formato `AAAA-MM`. Los alcances de emisión son
`TODOS`, `SECCION` y `SOCIO`.

### Pagos y reportes

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/pagos` | Listar pagos; acepta `fecha=AAAA-MM-DD` |
| `GET` | `/api/pagos/{id}` | Consultar pago |
| `POST` | `/api/pagos` | Registrar recibo |
| `POST` | `/api/pagos/{id}/anular` | Anular recibo (ADMIN) |
| `GET` | `/api/reportes/estado-cuenta/{socioId}` | Estado de cuenta del socio |
| `GET` | `/api/reportes/recibos` | Buscar recibos por rango de fechas, método, estado o texto |
| `GET` | `/api/reportes/recibos/{id}` | Obtener detalle del recibo |
| `GET` | `/api/reportes/recibos/{id}/pdf` | Obtener recibo en PDF |
| `GET` | `/api/reportes/recaudacion/periodo` | Resumen de recaudación por mes |
| `GET` | `/api/reportes/recaudacion/metodo` | Resumen de recaudación por método de pago |
| `GET` | `/api/reportes/recaudacion/concepto` | Resumen de recaudación por concepto |
| `GET` | `/api/reportes/morosidad` | Resumen de deuda vencida y vigente |

Los reportes de recaudación aceptan `desde` y `hasta` en formato ISO
`AAAA-MM-DD`; el rango es inclusivo y `desde` no puede ser posterior a `hasta`.
Los reportes de recibos también aceptan `metodo`, `estado` y `busqueda`.

## 8. Persistencia y migraciones

El esquema contiene diez tablas de dominio: `usuario`, `socio`, `puesto`,
`concepto_cobro`, `lote_emision`, `cargo`, `pago`, `pago_detalle`, `auditoria`
y `secuencia`, además de `flyway_schema_history`.

| Migración | Contenido |
|---|---|
| `V1__esquema_inicial.sql` | Tablas, claves, restricciones y secuencia inicial |
| `V2__indices.sql` | Índices para consultas de cargos, pagos y reportes |
| `V3__datos_semilla.sql` | Conceptos de cobro iniciales |
| `V4__datos_demo.sql` | Datos demostrativos de socios, puestos, cargos y usuarios |
| `V5__password_bcrypt.sql` | Actualización de contraseñas de desarrollo a hashes BCrypt |

Una migración ya aplicada no se edita: cualquier cambio del esquema se agrega
en un nuevo archivo `Vn__descripcion.sql`, junto con la actualización de las
entidades afectadas.

## 9. Validación y pruebas

Los DTO usan Jakarta Bean Validation y los servicios verifican reglas que
requieren consultar el estado de la base. Los errores se devuelven mediante el
manejo de excepciones de la API. La aplicación puede probarse con:

```bash
mvnw.cmd test
```

Para compilar y empaquetar:

```bash
mvnw.cmd package
```

## 10. Alcance actual

El repositorio implementa el backend REST, autenticación JWT, persistencia,
reportes y plantilla PDF de recibos. La carpeta `frontend/` no contiene una
aplicación frontend implementada.
