# SIGEC — Sistema de Gestión de Socios, Puestos y Cobranzas

Trabajo final del curso. Sistema para una asociación de comerciantes de mercado:
registro de socios y puestos, generación de cargos (deudas), pagos y reportes.

## Stack

| | |
|---|---|
| Backend | Spring Boot 4.2.0 · Java 21 · Maven |
| Base de datos | MySQL 8 (en Docker) |
| Migraciones | Flyway |
| Otros | Lombok, Bean Validation |
| Pruebas de API | Bruno o Postman |

## Requisitos previos

- **Docker Desktop** instalado y abierto
- **JDK 21**
- **IntelliJ IDEA** con *annotation processing* activado (ver abajo)

No necesitas instalar MySQL ni Maven.

## Cómo ejecutar

```bash
# 1. Encender la base de datos
docker compose up -d

# 2. Esperar ~30 segundos la primera vez

# 3. Ejecutar la aplicación desde IntelliJ (Run)
#    o desde terminal:
mvnw spring-boot:run
```

**La base de datos se crea sola.** Flyway ejecuta los scripts de
`src/main/resources/db/migration` al arrancar y genera las 11 tablas.
No hay que correr ningún script a mano.

### Activar Lombok en IntelliJ (obligatorio)

`Settings → Build, Execution, Deployment → Compiler → Annotation Processors`
→ marcar **Enable annotation processing**.

Si no lo activas, verás errores del tipo `cannot find symbol: getNombres()`.

## Datos de conexión (solo desarrollo local)

| Dato | Valor |
|---|---|
| Host | `localhost:3306` |
| Base | `sigec` |
| Usuario | `sigec` |
| Contraseña | `sigecpass` |
| Root | `rootpass` |

## Verificar que todo funcionó

```bash
docker exec -it sigec-mysql mysql -u sigec -psigecpass sigec -e "SHOW TABLES;"
```

Deben aparecer 11 tablas: `auditoria`, `cargo`, `concepto_cobro`,
`flyway_schema_history`, `lote_emision`, `pago`, `pago_detalle`, `puesto`,
`secuencia`, `socio`, `usuario`.

En el log de la aplicación debe verse:
```
Successfully applied 3 migrations
Started Proyectofinal1Application
```

## Estructura del proyecto

```
src/main/java/com/cibertec/proyectofinal1/
├── config/          configuración
├── controller/      endpoints REST (recibe y devuelve DTOs)
├── service/         lógica de negocio
├── repository/      acceso a datos (JpaRepository)
├── entity/          entidades JPA (una por tabla)
├── enums/           enumeraciones del dominio
├── dto/
│   ├── request/     datos que entran
│   └── response/    datos que salen
├── mapper/          conversión entity ⇄ dto
├── exception/       excepciones y manejo global de errores
├── security/        autenticación (pendiente)
└── util/            utilidades

src/main/resources/
├── application.properties
└── db/migration/    V1, V2, V3 (scripts SQL)
```

**Flujo de una petición:** `Controller → Service → Repository → BD`.
Las entidades nunca salen del Service; hacia el cliente van DTOs.

## Reglas de base de datos

1. **Flyway es el dueño del esquema.** `ddl-auto=validate` solo verifica, no crea tablas.
2. **No editar `V1`, `V2`, `V3`** una vez aplicadas. Todo cambio va en un archivo nuevo: `V4__descripcion.sql`.
3. Quien cambia el esquema **actualiza la entidad en el mismo commit**. Si no, a los demás les falla el arranque.
4. Los nombres de los scripts llevan **doble guion bajo**: `V4__agregar_email.sql`.
5. Para reiniciar tu base desde cero:
   ```bash
   docker compose down -v && docker compose up -d
   ```

Cada integrante tiene su propia base local en Docker. Nadie toca la base de otro.

## Reglas de trabajo en equipo

- Trabajar en ramas: `feat/puestos`, `feat/pagos`, `feat/reportes`.
- Abrir Pull Request para juntar a `main`. No hacer commits directos a `main`.
- **Las entidades, enums y migraciones están congeladas.** Si necesitas un campo nuevo, avisa y se agrega por PR.
- El módulo de **Socios** está completo y sirve de plantilla para los demás.

## Endpoints disponibles

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/socios` | Listar socios |
| GET | `/api/socios/{id}` | Buscar socio |
| POST | `/api/socios` | Crear socio |
| PUT | `/api/socios/{id}` | Actualizar socio |
| DELETE | `/api/socios/{id}` | Desactivar socio (baja lógica) |

Ejemplo de body para POST:
```json
{
  "documento": "45872134",
  "nombres": "Maria Quispe",
  "telefono": "987654321"
}
```

## Problemas comunes

| Error | Causa | Solución |
|---|---|---|
| `Port 3306 already in use` | Ya tienes MySQL instalado | Cambiar a `"3307:3306"` en el compose y ajustar la URL |
| `Unknown database 'sigec'` | El contenedor se reinició sin volumen | `docker compose down -v && docker compose up -d` |
| `Communications link failure` | MySQL aún arrancando | Esperar 20 s y reintentar |
| `Access denied for user` | Credenciales no coinciden | Revisar compose vs application.properties |
| No aparece Flyway en el log | Falta la dependencia | Verificar `spring-boot-flyway` en el pom |
| `did not follow the filename convention` | Un solo guion bajo en el nombre | Renombrar a `V1__descripcion.sql` |
| `cannot find symbol: getXxx()` | Lombok inactivo | Activar annotation processing |
| `Schema-validation: missing column` | Entidad no coincide con la tabla | Revisar el mapeo o crear la migración faltante |

## Documentación

- `docs/decisiones.md` — supuestos y decisiones de diseño del caso.
