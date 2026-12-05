-- =====================================================================
--  ms-productos · V2: catálogo inicial (5 categorías y 10 productos)
--  Las fotos están guardadas en ms-imagenes (otra base) y se piden por el gateway.
-- =====================================================================

INSERT INTO categorias (id, nombre, descripcion, imagen) VALUES
    (1, 'Alimentos',  'Alimento seco, húmedo y snacks para perros y gatos.',   '/api/imagenes/ali-001-alimento-perro.webp'),
    (2, 'Juguetes',   'Juguetes para entretener y estimular a tu mascota.',    '/api/imagenes/jug-002-pelota-goma.webp'),
    (3, 'Accesorios', 'Correas, collares y accesorios para el paseo diario.',  '/api/imagenes/acc-001-correa-perro.webp'),
    (4, 'Higiene',    'Shampoo, arena sanitaria y productos de aseo.',          '/api/imagenes/hig-002-arena-gato.webp'),
    (5, 'Salud',      'Antiparasitarios y productos de cuidado preventivo.',    '/api/imagenes/sal-001-pipeta.webp');

INSERT INTO productos (id, codigo, nombre, descripcion, precio, descuento, stock, stock_critico, categoria_id, imagen) VALUES
    (1,  'ALI-001', 'Alimento para perros',        'Alimento completo para perros adultos de todas las razas. Bolsa de 15 kg.', 15990, 0,  20, 5, 1, '/api/imagenes/ali-001-alimento-perro.webp'),
    (2,  'JUG-001', 'Juguete para gatos',          'Set de ratones de peluche de colores para estimular el instinto de caza.',    2990,  20, 15, 5, 2, '/api/imagenes/jug-001-juguete-gato.webp'),
    (3,  'ACC-001', 'Correa para perros',          'Correa de nylon liviana para paseos diarios, en varios colores.',              7990,  0,  8,  3, 3, '/api/imagenes/acc-001-correa-perro.webp'),
    (4,  'ALI-002', 'Alimento para gatos',         'Alimento balanceado para gatos adultos. Bolsa de 7 kg.',                   12990, 0,  4,  5, 1, '/api/imagenes/ali-002-alimento-gato.webp'),
    (5,  'JUG-002', 'Pelota de goma para perros',  'Pelota de goma resistente a mordidas, ideal para jugar a buscar.',         3490,  15, 25, 5, 2, '/api/imagenes/jug-002-pelota-goma.webp'),
    (6,  'ACC-002', 'Collar ajustable para gatos', 'Collar ajustable con cascabel y cierre de seguridad.',                     4990,  0,  3,  5, 3, '/api/imagenes/acc-002-collar-gato.webp'),
    (7,  'HIG-001', 'Shampoo hipoalergénico',      'Shampoo con pH balanceado para perros de piel sensible. 390 ml.',           6990,  10, 12, 4, 4, '/api/imagenes/hig-001-shampoo.webp'),
    (8,  'HIG-002', 'Arena sanitaria para gatos',  'Arena de sílica gel con control de olores, fácil de limpiar. Bolsa de 1,8 kg.',                  8990,  0,  10, 4, 4, '/api/imagenes/hig-002-arena-gato.webp'),
    (9,  'SAL-001', 'Pipeta antiparasitaria',      'Pipeta contra pulgas y garrapatas para perros de hasta 10 kg.',                9990,  0,  12, 4, 5, '/api/imagenes/sal-001-pipeta.webp'),
    (10, 'ALI-003', 'Snack dental para perros',    'Snack que ayuda a reducir el sarro y refrescar el aliento. Bolsa de 7 unidades.',                 4590,  25, 18, 5, 1, '/api/imagenes/ali-003-snack-dental.webp');
