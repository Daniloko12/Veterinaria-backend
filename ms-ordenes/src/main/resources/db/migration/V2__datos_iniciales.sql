-- =====================================================================
--  ms-ordenes · V2: 3 compras de ejemplo (2 del Cliente Demo y 1 de un invitado)
--  usuario_id 3 = Cliente Demo en ms-usuarios. Las fechas están en UTC.
-- =====================================================================

INSERT INTO ordenes (id, numero, fecha, cliente_nombre, cliente_apellidos, cliente_correo,
                     calle, departamento, region, comuna, indicaciones,
                     total, estado, motivo_rechazo, usuario_id,
                     pago_marca, pago_ultimos4, pago_titular, pago_codigo_autorizacion) VALUES
    (1, 'ORD-00001', '2026-09-15 14:30:00', 'Cliente', 'Demo', 'cliente@correo.cl',
        'Calle Los Aromos 456', '', 'O''Higgins', 'Rancagua', '',
        23980, 'ENTREGADA', '', 3, 'Visa', '4242', 'CLIENTE DEMO', '583201'),
    (2, 'ORD-00002', '2026-09-28 18:10:00', 'Ana', 'Rojas', 'ana.rojas@correo.cl',
        'Los Crisantemos 89', 'Depto 603', 'Metropolitana de Santiago', 'Providencia', 'Dejar con el conserje.',
        11075, 'PAGADA', '', NULL, 'Mastercard', '4444', 'ANA ROJAS', '104772'),
    (3, 'ORD-00003', '2026-10-05 12:00:00', 'Cliente', 'Demo', 'cliente@correo.cl',
        'Calle Los Aromos 456', '', 'O''Higgins', 'Rancagua', '',
        9990, 'RECHAZADA', 'La tarjeta fue rechazada por el banco emisor', 3, 'Visa', '0002', 'CLIENTE DEMO', '');

INSERT INTO detalles_orden (id, orden_id, producto_id, nombre, precio, cantidad, imagen) VALUES
    (1, 1, 1, 'Alimento para perros',   15990, 1, '/api/imagenes/ali-001-alimento-perro.webp'),
    (2, 1, 3, 'Correa para perros',     7990,  1, '/api/imagenes/acc-001-correa-perro.webp'),
    (3, 2, 2, 'Juguete para gatos',     2392,  2, '/api/imagenes/jug-001-juguete-gato.webp'),
    (4, 2, 7, 'Shampoo hipoalergénico', 6291,  1, '/api/imagenes/hig-001-shampoo.webp'),
    (5, 3, 9, 'Pipeta antiparasitaria', 9990,  1, '/api/imagenes/sal-001-pipeta.webp');
