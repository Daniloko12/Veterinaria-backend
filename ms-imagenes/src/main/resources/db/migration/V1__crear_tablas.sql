-- =====================================================================
--  ms-imagenes · V1: crea la tabla de la base imagenes_db
--  Flyway ejecuta este script una sola vez y lo anota en flyway_schema_history.
-- =====================================================================

-- Las fotos se guardan dentro de la base (LONGBLOB). Los demás microservicios
-- solo guardan la URL /api/imagenes/{nombre}.
CREATE TABLE imagenes (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    nombre           VARCHAR(100) NOT NULL COMMENT 'Nombre público y único, ej: 3f9c2a7e1b.jpg',
    nombre_original  VARCHAR(255) NULL COMMENT 'Nombre del archivo que se subió',
    tipo             VARCHAR(50)  NOT NULL COMMENT 'image/jpeg, image/png, image/webp, image/avif o image/gif',
    tamano           BIGINT       NOT NULL COMMENT 'Tamaño en bytes',
    datos            LONGBLOB     NOT NULL,
    creada_en        DATETIME(6)  NOT NULL,
    CONSTRAINT pk_imagenes PRIMARY KEY (id),
    CONSTRAINT uk_imagenes_nombre UNIQUE (nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
