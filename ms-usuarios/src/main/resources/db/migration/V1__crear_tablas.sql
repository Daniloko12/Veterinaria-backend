-- =====================================================================
--  ms-usuarios · V1: crea las tablas de la base usuarios_db
--  Flyway ejecuta este script una sola vez y lo anota en flyway_schema_history.
-- =====================================================================

CREATE TABLE usuarios (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    run               VARCHAR(9)   NOT NULL COMMENT 'RUN sin puntos ni guion, con dígito verificador',
    nombre            VARCHAR(50)  NOT NULL,
    apellidos         VARCHAR(100) NOT NULL,
    correo            VARCHAR(100) NOT NULL,
    clave             VARCHAR(100) NOT NULL COMMENT 'Contraseña cifrada con BCrypt',
    fecha_nacimiento  DATE         NULL,
    rol               VARCHAR(20)  NOT NULL COMMENT 'ADMINISTRADOR, RECEPCIONISTA o CLIENTE',
    region            VARCHAR(60)  NOT NULL,
    comuna            VARCHAR(60)  NOT NULL,
    direccion         VARCHAR(300) NOT NULL,
    activo            BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en         DATETIME(6)  NOT NULL,
    CONSTRAINT pk_usuarios PRIMARY KEY (id),
    CONSTRAINT uk_usuarios_run UNIQUE (run),
    CONSTRAINT uk_usuarios_correo UNIQUE (correo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Tokens de renovación (refresh tokens): se rotan en cada uso y se anulan al cerrar sesión
CREATE TABLE tokens_renovacion (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    token       VARCHAR(64) NOT NULL,
    usuario_id  BIGINT      NOT NULL,
    expira_en   DATETIME(6) NOT NULL,
    revocado    BOOLEAN     NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_tokens_renovacion PRIMARY KEY (id),
    CONSTRAINT uk_tokens_renovacion_token UNIQUE (token),
    CONSTRAINT fk_tokens_renovacion_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
