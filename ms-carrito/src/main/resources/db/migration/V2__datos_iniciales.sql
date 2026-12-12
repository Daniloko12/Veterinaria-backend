-- =====================================================================
--  ms-carrito · V2: el Cliente Demo (usuario 3) ya tiene un producto guardado en su carrito.
--  Sirve para mostrar que el carrito se recupera al iniciar sesión en cualquier computador.
-- =====================================================================

INSERT INTO items_carrito (id, usuario_id, producto_id, cantidad, nombre, precio, imagen, agregado_en, actualizado_en) VALUES
    (1, 3, 10, 2, 'Snack dental para perros', 3443, '/api/imagenes/ali-003-snack-dental.webp',
        '2026-12-01 15:00:00', '2026-12-01 15:00:00');
