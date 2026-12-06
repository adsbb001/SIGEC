/* ============================================================
   Datos de demostracion para desarrollo.
   Permite que los 4 modulos se prueben en paralelo sin depender
   de que otro modulo este terminado.
   ============================================================ */

-- ---------- Socios ----------
INSERT IGNORE INTO socio (documento, nombres, telefono) VALUES
    ('45872134', 'Maria Quispe',  '987654321'),
    ('41236598', 'Juan Perez',    '912345678'),
    ('40567812', 'Rosa Huaman',   '998877665');

-- ---------- Puestos ----------
INSERT IGNORE INTO puesto (codigo, seccion, tipo_dueno, socio_id) VALUES
    ('P-001', 'Abarrotes', 'SOCIO',      (SELECT id FROM socio WHERE documento = '45872134')),
    ('P-002', 'Abarrotes', 'SOCIO',      (SELECT id FROM socio WHERE documento = '45872134')),
    ('P-003', 'Verduras',  'SOCIO',      (SELECT id FROM socio WHERE documento = '45872134')),
    ('P-004', 'Carnes',    'SOCIO',      (SELECT id FROM socio WHERE documento = '41236598')),
    ('P-005', 'Carnes',    'SOCIO',      (SELECT id FROM socio WHERE documento = '41236598')),
    ('P-006', 'Pescados',  'SOCIO',      (SELECT id FROM socio WHERE documento = '40567812')),
    ('P-007', 'Comidas',   'ASOCIACION', NULL);

-- ---------- Cargos pendientes de noviembre ----------
-- Un cargo por puesto y por concepto. Asi se ve la regla
-- "un item por servicio" y sirve para probar la carga masiva.

INSERT INTO cargo (puesto_id, socio_id, concepto_id, periodo, monto, estado, fecha_emision)
SELECT p.id, p.socio_id, c.id, '2026-11', 25.00, 'PENDIENTE', '2026-11-01'
FROM puesto p CROSS JOIN concepto_cobro c
WHERE c.nombre = 'Luz';

INSERT INTO cargo (puesto_id, socio_id, concepto_id, periodo, monto, estado, fecha_emision)
SELECT p.id, p.socio_id, c.id, '2026-11', 15.00, 'PENDIENTE', '2026-11-01'
FROM puesto p CROSS JOIN concepto_cobro c
WHERE c.nombre = 'Seguridad';

INSERT INTO cargo (puesto_id, socio_id, concepto_id, periodo, monto, estado, fecha_emision)
SELECT p.id, p.socio_id, c.id, '2026-11', 8.00, 'PENDIENTE', '2026-11-01'
FROM puesto p CROSS JOIN concepto_cobro c
WHERE c.nombre = 'Limpieza';

-- ---------- Usuarios del sistema ----------
-- OJO: el password_hash es un marcador. Quien haga security debe
-- reemplazarlo por un hash BCrypt real (CommandLineRunner o V5).
INSERT IGNORE INTO usuario (username, password_hash, nombre_completo, rol) VALUES
    ('admin',    'PENDIENTE_HASH', 'Administrador', 'ADMIN'),
    ('tesorero', 'PENDIENTE_HASH', 'Tesorero',      'TESORERO');

-- ---------- Un pago de ejemplo ----------
-- Necesario para que el reporte de caja diario tenga datos hoy.
INSERT INTO pago (numero_sec, fecha, metodo, total, estado, usuario_id)
VALUES (1, CURDATE(), 'EFECTIVO', 40.00, 'EMITIDO',
        (SELECT id FROM usuario WHERE username = 'tesorero'));

INSERT INTO pago_detalle (pago_id, cargo_id, monto)
SELECT pg.id, c.id, c.monto
FROM pago pg
         JOIN puesto p        ON p.codigo = 'P-001'
         JOIN cargo c         ON c.puesto_id = p.id AND c.periodo = '2026-11'
         JOIN concepto_cobro cc ON cc.id = c.concepto_id
WHERE pg.numero_sec = 1 AND cc.nombre IN ('Luz', 'Seguridad');

UPDATE cargo c
    JOIN pago_detalle pd ON pd.cargo_id = c.id
    SET c.estado = 'PAGADO'
WHERE pd.vigente = 1;

UPDATE secuencia SET valor = 1 WHERE nombre = 'RECIBO';