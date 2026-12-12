-- =====================================================================
--  ms-contacto · V2: dos conversaciones de ejemplo (fechas en UTC)
--  1) Cliente Demo (usuario 3) con una respuesta del personal que todavía no lee.
--  2) Una invitada que espera respuesta: aparece como pendiente en el panel.
-- =====================================================================

INSERT INTO conversaciones (id, asunto, usuario_id, cliente_nombre, cliente_correo, estado,
                            no_leidos_cliente, no_leidos_personal, creada_en, actualizada_en) VALUES
    (1, '¿Qué alimento me recomiendan para un cachorro?', 3, 'Cliente Demo', 'cliente@correo.cl', 'RESPONDIDA',
        1, 0, '2026-11-28 13:05:00', '2026-11-28 14:20:00'),
    (2, '¿Hacen despacho a Machalí?', NULL, 'Ana Rojas', 'ana.rojas@correo.cl', 'PENDIENTE',
        0, 1, '2026-12-01 21:40:00', '2026-12-01 21:40:00');

INSERT INTO mensajes (id, conversacion_id, autor, autor_nombre, autor_id, contenido, enviado_en) VALUES
    (1, 1, 'CLIENTE', 'Cliente Demo', 3,
        'Hola, tengo un cachorro labrador de 3 meses. ¿Qué alimento me recomiendan y cuántas veces al día debería comer?',
        '2026-11-28 13:05:00'),
    (2, 1, 'PERSONAL', 'Recepción', 2,
        '¡Hola! Para un cachorro de raza grande te recomendamos un alimento para cachorros (puppy) de razas grandes. A los 3 meses lo ideal es repartir la ración diaria en 3 o 4 comidas. Si quieres, pásate por la tienda y te ayudamos a elegir.',
        '2026-11-28 14:20:00'),
    (3, 2, 'CLIENTE', 'Ana Rojas', NULL,
        'Hola, quería saber si hacen despacho a Machalí y cuánto se demora. ¡Gracias!',
        '2026-12-01 21:40:00');
