-- =====================================================================
--  ms-ordenes · V1: crea las tablas de la base ordenes_db
--  Flyway ejecuta este script una sola vez y lo anota en flyway_schema_history.
-- =====================================================================

-- Cada compra (pagada o rechazada). Los datos del cliente, la dirección y el pago
-- se guardan como columnas de la orden. Nunca se guarda el número completo de la tarjeta.
CREATE TABLE ordenes (
    id                        BIGINT       NOT NULL AUTO_INCREMENT,
    numero                    VARCHAR(12)  NULL COMMENT 'Número visible en la boleta, ej: ORD-00004',
    fecha                     DATETIME(6)  NOT NULL,
    cliente_nombre            VARCHAR(50)  NOT NULL,
    cliente_apellidos         VARCHAR(100) NOT NULL,
    cliente_correo            VARCHAR(100) NOT NULL,
    calle                     VARCHAR(150) NOT NULL,
    departamento              VARCHAR(50)  NULL,
    region                    VARCHAR(60)  NOT NULL,
    comuna                    VARCHAR(60)  NOT NULL,
    indicaciones              VARCHAR(300) NULL,
    total                     INT          NOT NULL COMMENT 'Pesos chilenos con IVA',
    estado                    VARCHAR(20)  NOT NULL COMMENT 'PAGADA, RECHAZADA, ENVIADA o ENTREGADA',
    motivo_rechazo            VARCHAR(200) NULL,
    usuario_id                BIGINT       NULL COMMENT 'Id en ms-usuarios (null = compra como invitado)',
    pago_marca                VARCHAR(30)  NULL,
    pago_ultimos4             VARCHAR(4)   NULL,
    pago_titular              VARCHAR(60)  NULL,
    pago_codigo_autorizacion  VARCHAR(6)   NULL,
    CONSTRAINT pk_ordenes PRIMARY KEY (id),
    CONSTRAINT uk_ordenes_numero UNIQUE (numero),
    INDEX idx_ordenes_usuario (usuario_id),
    INDEX idx_ordenes_correo (cliente_correo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Líneas de la boleta: guardan el nombre y el precio del momento de la compra
CREATE TABLE detalles_orden (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    orden_id     BIGINT       NOT NULL,
    producto_id  BIGINT       NOT NULL COMMENT 'Id del producto en ms-productos (otra base de datos)',
    nombre       VARCHAR(100) NOT NULL,
    precio       INT          NOT NULL COMMENT 'Precio unitario final, con descuento',
    cantidad     INT          NOT NULL,
    imagen       VARCHAR(500) NULL,
    CONSTRAINT pk_detalles_orden PRIMARY KEY (id),
    CONSTRAINT fk_detalles_orden_orden FOREIGN KEY (orden_id) REFERENCES ordenes (id) ON DELETE CASCADE,
    CONSTRAINT ck_detalles_orden_cantidad CHECK (cantidad >= 1)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
