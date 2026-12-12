-- =====================================================================
--  ms-contacto · V1: crea las tablas de la base contacto_db
--  Flyway ejecuta este script una sola vez y lo anota en flyway_schema_history.
-- =====================================================================

-- Un caso de contacto entre un cliente y el personal de la tienda
CREATE TABLE conversaciones (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    asunto              VARCHAR(120) NOT NULL,
    usuario_id          BIGINT       NULL COMMENT 'Id del cliente en ms-usuarios (null = escribió como invitado)',
    cliente_nombre      VARCHAR(100) NOT NULL,
    cliente_correo      VARCHAR(100) NOT NULL,
    estado              VARCHAR(20)  NOT NULL COMMENT 'PENDIENTE, RESPONDIDA o CERRADA',
    no_leidos_cliente   INT          NOT NULL DEFAULT 0 COMMENT 'Respuestas que el cliente no ha leído',
    no_leidos_personal  INT          NOT NULL DEFAULT 0 COMMENT 'Mensajes que el personal no ha leído',
    creada_en           DATETIME(6)  NOT NULL,
    actualizada_en      DATETIME(6)  NOT NULL,
    CONSTRAINT pk_conversaciones PRIMARY KEY (id),
    INDEX idx_conversaciones_usuario (usuario_id),
    INDEX idx_conversaciones_correo (cliente_correo),
    INDEX idx_conversaciones_estado (estado)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Cada mensaje de una conversación (del cliente o del personal)
CREATE TABLE mensajes (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    conversacion_id  BIGINT       NOT NULL,
    autor            VARCHAR(20)  NOT NULL COMMENT 'CLIENTE o PERSONAL',
    autor_nombre     VARCHAR(100) NOT NULL,
    autor_id         BIGINT       NULL COMMENT 'Id en ms-usuarios (null = invitado)',
    contenido        TEXT         NOT NULL,
    enviado_en       DATETIME(6)  NOT NULL,
    CONSTRAINT pk_mensajes PRIMARY KEY (id),
    CONSTRAINT fk_mensajes_conversacion FOREIGN KEY (conversacion_id) REFERENCES conversaciones (id) ON DELETE CASCADE,
    INDEX idx_mensajes_conversacion (conversacion_id, enviado_en)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
