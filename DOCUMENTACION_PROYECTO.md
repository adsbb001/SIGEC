# SIGEC - Documentacion completa del proyecto

## 1. Descripcion

SIGEC es un sistema para gestionar socios, puestos y cobranzas de una asociacion de comerciantes de mercado.

Permite:

- Registrar y administrar socios.
- Registrar puestos y asignarlos a socios o a la asociacion.
- Definir conceptos de cobro.
- Emitir cargos individuales o masivos por periodo.
- Registrar pagos asociados a cargos.
- Anular cargos, lotes de emision y pagos.
- Consultar datos con filtros y paginacion.

## 2. Tecnologias

| Componente | Tecnologia |
|---|---|
| Backend | Java 21, Spring Boot 4.2.0 |
| Acceso a datos | Spring Data JPA, Hibernate |
| Base de datos | MySQL 8.0 |
| Migraciones | Flyway |
| Validacion | Jakarta Bean Validation |
| Construccion | Apache Maven |
| Utilidades | Lombok |
| Contenedores | Docker Compose |
| Pruebas | Spring Boot Test, JUnit 5 |
| Puerto HTTP | 8080 |

## 3. Requisitos

- JDK 21.
- Docker Desktop.
- Maven no es necesario si se usa el wrapper incluido.
- En Windows, ejecutar los comandos con `mvnw.cmd`; en Linux o macOS, usar `./mvnw`.

## 4. Instalacion y ejecucion

### 4.1 Levantar MySQL

Desde la raiz del proyecto:

```bash
 docker compose up -d
```

El servicio crea:

- Contenedor: `sigec-mysql`.
- Base de datos: `sigec`.
- Usuario de aplicacion: `sigec`.
- Puerto local: `3306`.
- Volumen persistente: `sigec_data`.

### 4.2 Ejecutar la aplicacion

Windows:

```bat
mvnw.cmd spring-boot:run
```

Linux o macOS:

```bash
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

### 4.3 Reiniciar la base de datos

```bash
docker compose down -v
docker compose up -d
```

Este comando elimina el volumen y vuelve a ejecutar las migraciones desde cero.

## 5. Conexion a la base de datos

Configuracion predeterminada:

| Campo | Valor |
|---|---|
| Host | `localhost` |
| Puerto | `3306` |
| Base | `sigec` |
| Usuario | `sigec` |
| Contraseña | `sigecpass` |
| Usuario root | `root` |
| Contraseña root | `rootpass` |

Se pueden reemplazar con las variables `MYSQL_HOST`, `MYSQL_PORT`, `MYSQL_DB`, `MYSQL_USER` y `MYSQL_PASSWORD`.

Hibernate usa `ddl-auto=validate`: no crea ni modifica tablas. Las migraciones Flyway son las responsables del esquema.

## 6. Arquitectura

```text
Cliente / consumidor REST
          |
      Controller
          |
        Service
          |
      Repository
          |
       JPA / MySQL
```

Las entidades representan las tablas y los DTO separan los datos recibidos y entregados por la API.

### Estructura principal

```text
src/main/java/com/cibertec/proyectofinal1/
├── configuration/       Configuracion CORS y recursos web
├── controller/          Controladores REST
├── dto/request/         Datos recibidos por la API
├── dto/response/        Datos devueltos por la API
├── entity/              Entidades JPA
├── enums/               Estados y tipos del dominio
├── exception/           Errores y manejador global
├── mapper/              Conversion de entidades a DTO y viceversa
├── repository/          Interfaces JpaRepository
├── security/            Espacio reservado para seguridad
├── service/            Interfaces e implementaciones de negocio
└── util/                Utilidades

src/main/resources/
├── application.properties
└── db/migration/         Migraciones SQL Flyway
```

## 7. Modelo de datos

El esquema contiene 10 tablas de dominio y una tabla de control de Flyway.

### Usuario

Representa a una persona que opera el sistema.

- Roles permitidos: `ADMIN`, `TESORERO`.
- `username` es unico.
- Contiene contraseña cifrada mediante `password_hash`.

### Socio

Representa al propietario registrado.

- Documento unico.
- Incluye nombres, telefono y estado activo.
- Puede tener puestos asociados.

### Puesto

Representa un espacio o local dentro del mercado.

- Codigo unico.
- Tiene seccion y tipo de dueño.
- Tipo `SOCIO`: debe tener un socio asociado.
- Tipo `ASOCIACION`: no tiene socio asociado.

### Concepto de cobro

Representa una deuda configurable, por ejemplo arbitrios o cuotas.

- Nombre unico.
- Puede tener monto sugerido.
- Puede activarse o desactivarse.

### Lote de emision

Agrupa una emision masiva de cargos.

- Define concepto, periodo y monto.
- Alcance disponible: `TODOS`, `SECCION`, `SOCIO`.
- Estados: `ACTIVO`, `ANULADO`.
- Guarda cantidad de cargos creados y omitidos.

### Cargo

Representa una deuda individual.

- Se vincula con puesto, concepto y periodo.
- Estados: `PENDIENTE`, `PAGADO`, `ANULADO`.
- No puede existir mas de un cargo vivo para la misma combinacion puesto, concepto y periodo.
- Puede ser generado por un lote de emision.

### Pago

Representa un recibo de cobro.

- Metodos: `EFECTIVO`, `YAPE`, `PLIN`, `TRANSFERENCIA`.
- Estados: `EMITIDO`, `ANULADO`.
- El numero de recibo se genera a partir de la secuencia `RECIBO`.

### Pago detalle

Relaciona un pago con uno o varios cargos.

- Cada detalle contiene el cargo y el monto aplicado.
- Un cargo solo puede tener un detalle vigente.

### Auditoria

Guarda acciones realizadas sobre entidades del sistema.

### Secuencia

Mantiene contadores utilizados para generar numeros consecutivos.

## 8. Migraciones

| Archivo | Contenido |
|---|---|
| `V1__esquema_inicial.sql` | Crea las tablas principales y sus restricciones |
| `V2__indices.sql` | Agrega indices para consultas y filtros |
| `V3__datos_semilla.sql` | Inserta conceptos de cobro iniciales |
| `V4__datos_demo.sql` | Inserta datos demostrativos |

Las migraciones no deben modificarse despues de haber sido aplicadas. Los cambios posteriores deben agregarse como una nueva migracion `Vn__descripcion.sql`.

## 9. API REST

Todas las respuestas y solicitudes usan JSON.

### Socios

| Metodo | Ruta | Descripcion |
|---|---|---|
| `GET` | `/api/socios` | Listar todos los socios |
| `GET` | `/api/socios/{id}` | Buscar un socio |
| `GET` | `/api/socios/paginado?busqueda=&page=&size=&sort=` | Listar con paginacion |
| `POST` | `/api/socios` | Crear socio |
| `PUT` | `/api/socios/{id}` | Actualizar socio |
| `PUT` | `/api/socios/{id}/activar` | Reactivar socio |
| `DELETE` | `/api/socios/{id}` | Desactivar socio |

### Puestos

| Metodo | Ruta | Descripcion |
|---|---|---|
| `GET` | `/api/puestos` | Listar todos los puestos |
| `GET` | `/api/puestos/{id}` | Buscar un puesto |
| `GET` | `/api/puestos/paginado?busqueda=&page=&size=&sort=` | Listar con paginacion |
| `POST` | `/api/puestos` | Crear puesto |
| `PUT` | `/api/puestos/{id}` | Actualizar puesto |
| `DELETE` | `/api/puestos/{id}` | Desactivar puesto |

### Conceptos de cobro

| Metodo | Ruta | Descripcion |
|---|---|---|
| `GET` | `/api/conceptos-cobro` | Listar todos |
| `GET` | `/api/conceptos-cobro/activos` | Listar solo activos |
| `GET` | `/api/conceptos-cobro/{id}` | Buscar por identificador |
| `POST` | `/api/conceptos-cobro` | Crear concepto |
| `PUT` | `/api/conceptos-cobro/{id}` | Actualizar concepto |
| `PATCH` | `/api/conceptos-cobro/{id}/activar` | Activar concepto |
| `DELETE` | `/api/conceptos-cobro/{id}` | Desactivar concepto |

### Cargos

| Metodo | Ruta | Descripcion |
|---|---|---|
| `GET` | `/api/cargos` | Listar cargos con filtros opcionales |
| `GET` | `/api/cargos/{id}` | Buscar cargo |
| `POST` | `/api/cargos` | Crear cargo individual |
| `PATCH` | `/api/cargos/{id}/anular` | Anular cargo |

Filtros disponibles en `GET /api/cargos`:

- `estado`
- `periodo`, con formato `YYYY-MM`
- `puestoId`
- `socioId`
- `conceptoId`

Estados validos:

- `PENDIENTE`
- `PAGADO`
- `ANULADO`

### Lotes de emision

| Metodo | Ruta | Descripcion |
|---|---|---|
| `GET` | `/api/lotes-emision` | Listar lotes |
| `GET` | `/api/lotes-emision/{id}` | Buscar lote |
| `POST` | `/api/lotes-emision/previsualizar` | Previsualizar una emision masiva |
| `POST` | `/api/lotes-emision` | Emitir cargos masivamente |
| `PATCH` | `/api/lotes-emision/{id}/anular` | Anular lote |

### Pagos

| Metodo | Ruta | Descripcion |
|---|---|---|
| `GET` | `/api/pagos` | Listar pagos |
| `GET` | `/api/pagos?fecha=YYYY-MM-DD` | Filtrar pagos por fecha |
| `GET` | `/api/pagos/{id}` | Buscar pago |
| `POST` | `/api/pagos` | Registrar pago |
| `POST` | `/api/pagos/{id}/anular` | Anular pago |

## 10. Ejemplos de solicitudes

### Crear socio

```http
POST /api/socios
Content-Type: application/json
```

```json
{
  "documento": "45872134",
  "nombres": "Maria Quispe",
  "telefono": "987654321"
}
```

### Crear concepto de cobro

```http
POST /api/conceptos-cobro
Content-Type: application/json
```

```json
{
  "nombre": "Arbitrio mensual",
  "descripcion": "Uso de puesto comercial",
  "montoSugerido": 80.00
}
```

### Previsualizar emision masiva

```http
POST /api/lotes-emision/previsualizar
Content-Type: application/json
```

El cuerpo utiliza `EmisionMasivaRequest`; los alcances disponibles son `TODOS`, `SECCION` y `SOCIO`.

### Registrar pago

```http
POST /api/pagos
Content-Type: application/json
```

El cuerpo utiliza `PagoRequest`, que relaciona los cargos pagados mediante detalles.

## 11. Manejo de errores

El proyecto incluye un manejador global en `GlobalExceptionHandler` y una estructura `ApiError` para devolver errores consistentes.

Las respuestas pueden contener errores de:

- Validacion de Bean Validation.
- Recursos inexistentes.
- Restricciones de base de datos.
- Reglas de negocio.

## 12. Pruebas

Existe una prueba de carga de contexto:

```text
src/test/java/com/cibertec/proyectofinal1/
└── Proyectofinal1ApplicationTests.java
```

Ejecutar todas las pruebas:

```bash
mvnw.cmd test
```

## 13. Configuracion CORS

El proyecto incluye clases de configuracion CORS y recursos web. La configuracion exacta debe revisarse en:

- `src/main/java/com/cibertec/proyectofinal1/configuration/CorsConfig.java`
- `src/main/java/com/cibertec/proyectofinal1/configuration/WebConfig.java`

## 14. Seguridad

La carpeta `security/` existe y contiene un `.gitkeep`. La autenticacion y autorizacion no estan implementadas como seguridad activa en el proyecto actual.

Las entidades y usuarios mantienen un modelo preparado para seguridad, pero las rutas REST no incluyen una configuracion de Spring Security verificada en el codigo.

## 15. Frontend

La carpeta `frontend/` existe, pero actualmente esta vacia. No hay una aplicacion o script de frontend implementado en el estado actual del repositorio.

## 16. Comandos utiles

```bash
# Levantar infraestructura
docker compose up -d

# Detener contenedores
docker compose down

# Ejecutar la API
mvnw.cmd spring-boot:run

# Ejecutar pruebas
mvnw.cmd test

# Empaquetar
mvnw.cmd package

# Consultar tablas MySQL
docker exec -it sigec-mysql mysql -u sigec -psigecpass sigec -e "SHOW TABLES;"
```

## 17. Convenciones de desarrollo

- Mantener el flujo `Controller -> Service -> Repository -> BD`.
- No exponer entidades JPA directamente desde los controladores.
- Usar DTO de request y response.
- Validar entradas con `@Valid` y anotar los DTO con Bean Validation.
- Mantener `ddl-auto=validate`.
- Agregar cambios de esquema mediante nuevas migraciones Flyway.
- Registrar cambios de entidades cuando cambie el esquema.
- Mantener los nombres de migraciones con formato `Vn__descripcion.sql`.
