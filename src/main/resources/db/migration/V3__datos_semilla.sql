/* Datos de arranque para desarrollo.
   Son filas editables por el usuario: el requisito de
   "motivos de cobro a demanda" se cumple igual. */

INSERT INTO concepto_cobro (nombre, descripcion, monto_sugerido) VALUES
    ('Luz',           'Consumo electrico del puesto',  25.00),
    ('Seguridad',     'Vigilancia del mercado',        15.00),
    ('Mantenimiento', 'Reparaciones de areas comunes', 10.00),
    ('Limpieza',      'Limpieza de pasillos',           8.00);