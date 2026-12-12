-- =====================================================================
--  ms-blog · V1: crea la tabla de la base blog_db
--  Flyway ejecuta este script una sola vez y lo anota en flyway_schema_history.
-- =====================================================================

CREATE TABLE articulos (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    titulo             VARCHAR(150) NOT NULL,
    resumen            VARCHAR(300) NOT NULL,
    contenido          TEXT         NOT NULL COMMENT 'Párrafos separados por una línea en blanco',
    imagen             VARCHAR(500) NOT NULL COMMENT 'URL de la imagen en ms-imagenes (/api/imagenes/...)',
    autor              VARCHAR(100) NOT NULL,
    publicado          BOOLEAN      NOT NULL DEFAULT TRUE COMMENT 'FALSE = borrador, solo lo ve el administrador',
    fecha_publicacion  DATETIME(6)  NOT NULL,
    actualizado_en     DATETIME(6)  NOT NULL,
    CONSTRAINT pk_articulos PRIMARY KEY (id),
    INDEX idx_articulos_publicado_fecha (publicado, fecha_publicacion)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
