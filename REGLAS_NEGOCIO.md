# SIGEC - Reglas de negocio

Este documento describe las reglas funcionales aplicadas por la implementación
actual. Las validaciones de los DTO se complementan con controles en los
servicios y restricciones en MySQL.

## 1. Usuarios, acceso y permisos

1. Los roles del sistema son `ADMIN` y `TESORERO`.
2. Solo un usuario activo con contraseña válida puede iniciar sesión. La
   contraseña se compara contra su hash BCrypt.
3. Las solicitudes protegidas requieren un JWT vigente en
   `Authorization: Bearer <token>`.
4. Ambos roles pueden leer socios, puestos, conceptos de cobro, cargos, lotes,
   pagos y reportes.
5. Ambos roles pueden crear y actualizar socios, puestos y conceptos mediante
   las operaciones ordinarias, y pueden crear cargos, emitir lotes y registrar
   pagos.
6. La anulación de cargos, lotes y recibos, así como todas las rutas de
   `/api/usuarios/**`, requieren el rol `ADMIN`.
7. La activación de conceptos de cobro también requiere `ADMIN`: su endpoint
   usa `PATCH` y cae en la regla de acceso predeterminada para `/api/**`.
8. El endpoint de inicio de sesión es público. Las rutas `/api/**` no
   autorizadas expresamente requieren `ADMIN`; las demás rutas no están
   habilitadas por la configuración actual.
9. El sistema debe conservar al menos un `ADMIN` activo. No se puede cambiar el
   rol del último administrador activo ni desactivarlo.
10. Un administrador no puede desactivar su propio usuario.
11. Al crear un usuario se exige contraseña de al menos seis caracteres. Al
    actualizarlo, una contraseña vacía u omitida conserva la actual; si se
    envía una nueva, también debe tener al menos seis caracteres.
12. Los nombres de usuario son únicos. La activación o desactivación no elimina
    el registro.

**Nota de implementación:** algunos cuerpos de operación reciben `usuarioId`
explícito (por ejemplo, pagos y anulaciones). El servicio valida que ese usuario
exista; la autorización de la solicitud se determina por el JWT y el rol, no
por el identificador enviado en el cuerpo.

## 2. Socios

1. Cada socio tiene documento único de entre 8 y 15 caracteres, nombres
   obligatorios de hasta 120 caracteres y teléfono opcional de hasta 20.
2. Crear un socio lo deja activo.
3. La ruta `DELETE /api/socios/{id}` lo desactiva; no borra el registro ni su
   historial. `PUT /api/socios/{id}/activar` permite reactivarlo.
4. La respuesta del socio informa la cantidad de puestos relacionados y la
   suma de cargos que estén en estado `PENDIENTE`.

## 3. Puestos

1. Cada puesto tiene código único, de hasta 10 caracteres. Se permiten letras,
   números y guiones simples entre segmentos; no se permiten espacios ni
   guiones consecutivos. El código se guarda en mayúsculas.
2. La sección es obligatoria y admite hasta 60 caracteres.
3. Un puesto de tipo `SOCIO` debe referenciar un socio existente. Un puesto de
   tipo `ASOCIACION` no puede tener socio asociado.
4. Crear un puesto lo deja activo. El endpoint `DELETE` lo desactiva sin borrar
   sus cargos ni su historial.
5. La respuesta informa la deuda pendiente del puesto: suma de los cargos en
   estado `PENDIENTE`.

## 4. Conceptos de cobro

1. El nombre es obligatorio, se recorta en los extremos y admite hasta 60
   caracteres; no se permiten nombres duplicados.
2. La descripción es opcional y admite hasta 200 caracteres.
3. El monto sugerido puede ser cero o positivo, con hasta dos decimales. Si se
   omite al crear o actualizar, se guarda como cero.
4. Un concepto nuevo se crea activo. La desactivación es lógica y puede
   revertirse mediante la operación de activación.
5. Solo un concepto activo puede usarse para emitir nuevos cargos o lotes.

## 5. Cargos

1. Un cargo pertenece a un puesto, un concepto y un periodo `AAAA-MM`; el
   periodo debe representar un mes válido.
2. El monto debe ser mayor que cero y admite hasta dos decimales.
3. Para crear un cargo individual, el puesto y el concepto deben existir y
   estar activos.
4. Solo puede existir un cargo no anulado por combinación de puesto, concepto
   y periodo. Un cargo anulado libera esa combinación para una nueva emisión.
   La regla también está protegida por una restricción única de base de datos.
5. El cargo se crea en estado `PENDIENTE`; el sistema establece la fecha de
   emisión al día de creación.
6. Los estados permitidos son `PENDIENTE`, `PAGADO` y `ANULADO`.
7. Solo se puede anular un cargo que no esté ya anulado ni pagado. Para anular
   un cargo pagado, primero debe anularse el recibo que lo contiene.
8. La anulación registra usuario, fecha y motivo. El motivo es obligatorio y
   admite hasta 200 caracteres.

## 6. Emisión masiva y lotes

1. La solicitud requiere concepto activo, periodo válido, monto positivo de
   hasta dos decimales y usuario existente.
2. Los alcances son:
   - `TODOS`: todos los puestos activos.
   - `SECCION`: puestos activos de la sección indicada; la sección es
     obligatoria.
   - `SOCIO`: puestos activos asociados al socio indicado; `socioId` es
     obligatorio.
3. Si no existen puestos activos para el alcance, la operación no se realiza.
4. La previsualización calcula puestos objetivo, cargos nuevos, puestos
   omitidos y monto total sin crear el lote ni los cargos.
5. Se omite cada puesto que ya tenga un cargo no anulado del mismo concepto y
   periodo. El conteo de omitidos se guarda en el lote.
6. Si todos los puestos del alcance ya tienen cargo vigente, no se crea un lote.
7. La emisión crea un lote activo y un cargo `PENDIENTE` por cada puesto nuevo.
   El monto total del lote corresponde al monto unitario multiplicado por los
   cargos creados.
8. Solo se puede anular un lote una vez. No se anula si alguno de sus cargos
   está pagado; primero se deben anular los recibos correspondientes.
9. Al anular un lote, sus cargos que aún estén `PENDIENTE` pasan a `ANULADO`;
   se registran fecha, usuario y motivo de anulación.

## 7. Pagos y recibos

1. Un pago requiere al menos un cargo, un método válido y un usuario existente.
   Los métodos permitidos son `EFECTIVO`, `YAPE`, `PLIN` y `TRANSFERENCIA`.
2. No se acepta un mismo cargo más de una vez en la solicitud.
3. Todos los cargos deben existir y estar en estado `PENDIENTE`; no se permiten
   pagos parciales ni cargos ya pagados o anulados.
4. El total del recibo es la suma exacta de los montos de sus cargos. Cada
   detalle conserva el monto completo del cargo.
5. El registro del pago, sus detalles y el cambio de los cargos a `PAGADO` se
   realizan dentro de una transacción.
6. El número de recibo sigue el formato `R-` seguido de al menos seis dígitos
   (por ejemplo, `R-000001`), generado a partir de la secuencia correlativa
   `RECIBO`.
7. La fecha del recibo se calcula con la zona horaria `America/Lima`.
8. Un recibo emitido puede anularse una sola vez. La anulación requiere motivo
   de hasta 200 caracteres y un usuario existente.
9. Al anular el recibo, sus detalles dejan de estar vigentes y los cargos
   relacionados vuelven a `PENDIENTE`; el número y el registro histórico del
   recibo se conservan.
10. Un cargo no puede estar asociado a más de un detalle vigente, incluso si
    dos solicitudes intentan pagarlo concurrentemente.

## 8. Reportes

1. El estado de cuenta se genera para un socio e incluye sus cargos, recibos,
   totales generados, pagados, pendientes y anulados. Los totales de cargos se
   calculan por estado.
2. La búsqueda de recibos permite aplicar fechas inclusivas, método, estado y
   texto (número de recibo, nombre o documento de socio).
3. Los reportes de recaudación validan que `desde` no sea posterior a `hasta`.
   Suman los recibos `EMITIDO`; los anulados se cuentan por separado.
4. La morosidad se calcula usando la fecha actual de `America/Lima`. Considera
   los cargos pendientes de socios cuyo periodo sea anterior al mes actual
   como vencidos, y los del mes actual o periodos futuros como deuda vigente.
   Los cargos anulados y los cargos que pertenecen a la asociación no forman
   parte de ese cálculo.
5. Los recibos pueden consultarse como detalle JSON y descargarse en PDF.

## 9. Restricciones técnicas que respaldan las reglas

- Las restricciones de MySQL protegen unicidad de documentos, códigos,
  nombres de usuario y recibos; estados válidos; montos positivos; periodos;
  relación entre tipo de dueño y socio; y cargos/detalles vigentes únicos.
- Las migraciones Flyway son la fuente del esquema. No se deben modificar
  migraciones aplicadas; las nuevas modificaciones requieren un archivo
  `Vn__descripcion.sql` y la actualización coordinada de las entidades.
- Esta lista describe el comportamiento existente, no requisitos pendientes ni
  controles que no estén implementados.
