-- =====================================================================
--  ms-carrito · V1: crea la tabla de la base carrito_db
--  Flyway ejecuta este script una sola vez y lo anota en flyway_schema_history.
-- =====================================================================

-- Un producto dentro del carrito de un usuario. Nombre, precio e imagen son una copia
-- de la última consulta a ms-productos (sirve si ese servicio no responde).
CREATE TABLE items_carrito (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    usuario_id      BIGINT       NOT NULL COMMENT 'Id del usuario en ms-usuarios',
    producto_id     BIGINT       NOT NULL COMMENT 'Id del producto en ms-productos',
    cantidad        INT          NOT NULL,
    nombre          VARCHAR(100) NOT NULL,
    precio          INT          NOT NULL COMMENT 'Precio unitario final de la última consulta',
    imagen          VARCHAR(500) NULL,
    agregado_en     DATETIME(6)  NOT NULL,
    actualizado_en  DATETIME(6)  NOT NULL,
    CONSTRAINT pk_items_carrito PRIMARY KEY (id),
    CONSTRAINT uk_items_carrito_usuario_producto UNIQUE (usuario_id, producto_id),
    CONSTRAINT ck_items_carrito_cantidad CHECK (cantidad >= 1)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
