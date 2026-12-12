-- =====================================================================
--  ms-blog · V2: artículos iniciales del blog (fechas en UTC)
-- =====================================================================

INSERT INTO articulos (id, titulo, resumen, contenido, imagen, autor, publicado, fecha_publicacion, actualizado_en) VALUES
    (1, 'Importancia de las vacunas',
        'Mantener las vacunas al día ayuda a prevenir enfermedades.',
        'Un calendario de vacunación ordenado ayuda a mantener un mejor control preventivo de la mascota y facilita el seguimiento de sus próximas vacunas.\n\nConsulta con tu veterinario cuáles son las vacunas obligatorias según la edad y especie de tu mascota, y guarda siempre su carnet de vacunación.',
        '/api/imagenes/importancia-vacunas.jpg', 'Equipo Veterinaria San Marcos', TRUE,
        '2026-09-02 12:00:00', '2026-09-02 12:00:00'),
    (2, 'Cuidados en días calurosos',
        'Agua fresca, sombra y paseos en horarios adecuados.',
        'En días calurosos es recomendable ofrecer agua fresca, evitar las horas de mayor temperatura y mantener a la mascota en un lugar con sombra y ventilación.\n\nNunca dejes a tu mascota dentro de un auto estacionado y presta atención a signos de golpe de calor como jadeo excesivo o decaimiento.',
        '/api/imagenes/cuidados-animales.jpg', 'Equipo Veterinaria San Marcos', TRUE,
        '2026-09-20 12:00:00', '2026-09-20 12:00:00'),
    (3, 'Salud dental: el sarro también afecta a tu perro',
        'Snacks dentales, juguetes y revisiones para cuidar sus dientes.',
        'El sarro se acumula poco a poco y puede causar mal aliento, encías inflamadas e incluso pérdida de dientes. Por eso conviene cuidar la boca de tu perro desde que es cachorro.\n\nLos snacks dentales y los juguetes para morder ayudan a limpiar los dientes mientras juega, pero no reemplazan una revisión: pide a tu veterinario que revise su boca al menos una vez al año.',
        '/api/imagenes/ali-003-snack-dental.webp', 'Equipo Veterinaria San Marcos', TRUE,
        '2026-11-10 12:00:00', '2026-11-10 12:00:00');
