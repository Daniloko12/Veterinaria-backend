-- =====================================================================
--  ms-usuarios · V2: cuentas de prueba (una por rol)
--  Las contraseñas ya van cifradas con BCrypt, igual que las que guarda el backend.
-- =====================================================================

INSERT INTO usuarios (id, run, nombre, apellidos, correo, clave, fecha_nacimiento, rol, region, comuna, direccion, activo, creado_en) VALUES
    (1, '123456785', 'Administrador', 'Demo', 'admin@veterinaria.cl', '$2a$10$LazhkA16woPAD5uTC8.lm.b4T4JB.QnQlaAajAo9swwYMRtSxlRiO', NULL, 'ADMINISTRADOR', 'O''Higgins', 'Rancagua', 'Av. Brasil 123', TRUE, UTC_TIMESTAMP(6)),  -- clave: admin123
    (2, '222222222', 'Recepción', 'Demo', 'recepcion@veterinaria.cl', '$2a$10$UEPERMRYU5o3c88rhG7T4OgCR67xkT03iHnGS5MBsC16AnXDeIjTC', NULL, 'RECEPCIONISTA', 'O''Higgins', 'Rancagua', 'Av. Brasil 123', TRUE, UTC_TIMESTAMP(6)),  -- clave: recep123
    (3, '111111111', 'Cliente', 'Demo', 'cliente@correo.cl', '$2a$10$ElaVvirtCp08msZokmJFcOGIzRZDZDkCLe4.WYrbzOkCy26PWO6I2', NULL, 'CLIENTE', 'O''Higgins', 'Rancagua', 'Calle Los Aromos 456', TRUE, UTC_TIMESTAMP(6));  -- clave: 1234
