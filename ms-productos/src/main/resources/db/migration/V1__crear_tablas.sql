-- =====================================================================
--  ms-productos · V1: crea las tablas de la base productos_db
--  Flyway ejecuta este script una sola vez y lo anota en flyway_schema_history.
-- =====================================================================

CREATE TABLE categorias (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(50)  NOT NULL,
    descripcion  VARCHAR(200) NOT NULL,
    imagen       VARCHAR(500) NOT NULL COMMENT 'URL de la imagen en ms-imagenes (/api/imagenes/...)',
    CONSTRAINT pk_categorias PRIMARY KEY (id),
    CONSTRAINT uk_categorias_nombre UNIQUE (nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE productos (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    codigo         VARCHAR(20)  NOT NULL COMMENT 'Código interno, por ejemplo ALI-001',
    nombre         VARCHAR(100) NOT NULL,
    descripcion    VARCHAR(300) NULL,
    precio         INT          NOT NULL COMMENT 'Pesos chilenos con IVA',
    descuento      INT          NOT NULL DEFAULT 0 COMMENT 'Porcentaje: 0 = sin oferta, máximo 90',
    stock          INT          NOT NULL,
    stock_critico  INT          NOT NULL,
    categoria_id   BIGINT       NOT NULL,
    imagen         VARCHAR(500) NOT NULL COMMENT 'URL de la imagen en ms-imagenes (/api/imagenes/...)',
    CONSTRAINT pk_productos PRIMARY KEY (id),
    CONSTRAINT uk_productos_codigo UNIQUE (codigo),
    CONSTRAINT fk_productos_categoria FOREIGN KEY (categoria_id) REFERENCES categorias (id),
    CONSTRAINT ck_productos_precio CHECK (precio >= 1),
    CONSTRAINT ck_productos_descuento CHECK (descuento BETWEEN 0 AND 90),
    CONSTRAINT ck_productos_stock CHECK (stock >= 0 AND stock_critico >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
