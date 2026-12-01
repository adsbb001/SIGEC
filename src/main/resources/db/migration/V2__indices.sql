/* Indices de rendimiento.
   MySQL no tiene INCLUDE: las columnas de cobertura van al final
   de la clave. Las FK ya tienen indice automatico. */

-- Reporte de deudas por puesto
CREATE INDEX ix_cargo_puesto_estado ON cargo (puesto_id, estado, monto);

-- Reporte de deudas por socio
CREATE INDEX ix_cargo_socio_estado ON cargo (socio_id, estado, monto);

-- Filtro por periodo
CREATE INDEX ix_cargo_periodo ON cargo (periodo);

-- Reporte de caja diario
CREATE INDEX ix_pago_fecha_estado ON pago (fecha, estado, total, metodo);
CREATE INDEX ix_detalle_pago ON pago_detalle (pago_id, cargo_id, monto);

-- Auditoria y lotes
CREATE INDEX ix_auditoria_entidad ON auditoria (entidad, entidad_id);
CREATE INDEX ix_auditoria_created ON auditoria (created_at);
CREATE INDEX ix_lote_periodo ON lote_emision (periodo);