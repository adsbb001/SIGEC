/* ============================================================
   SIGEC - Esquema inicial (MySQL 8.0.16+)
   InnoDB + utf8mb4. Montos DECIMAL(12,2).
   created_at en UTC; fecha de caja en columna DATE.
   ============================================================ */

-- ---------- Seguridad ----------
CREATE TABLE usuario (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(40)  NOT NULL,
    password_hash   VARCHAR(100) NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    rol             VARCHAR(10)  NOT NULL,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ux_usuario_username UNIQUE (username),
    CONSTRAINT ck_usuario_rol CHECK (rol IN ('ADMIN','TESORERO'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------- Maestros ----------
CREATE TABLE socio (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    documento  VARCHAR(15)  NOT NULL,
    nombres    VARCHAR(120) NOT NULL,
    telefono   VARCHAR(20)  NULL,
    activo     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME     NULL,
    CONSTRAINT ux_socio_documento UNIQUE (documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE puesto (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    codigo     VARCHAR(10)  NOT NULL,
    seccion    VARCHAR(60)  NOT NULL,
    tipo_dueno VARCHAR(12)  NOT NULL,
    socio_id   INT          NULL,
    activo     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME     NULL,
    CONSTRAINT ux_puesto_codigo UNIQUE (codigo),
    CONSTRAINT ck_puesto_tipo CHECK (tipo_dueno IN ('SOCIO','ASOCIACION')),
    CONSTRAINT ck_puesto_dueno CHECK (
        (tipo_dueno = 'SOCIO'      AND socio_id IS NOT NULL) OR
        (tipo_dueno = 'ASOCIACION' AND socio_id IS NULL)),
    CONSTRAINT fk_puesto_socio FOREIGN KEY (socio_id) REFERENCES socio(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE concepto_cobro (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(60)   NOT NULL,
    descripcion    VARCHAR(200)  NULL,
    monto_sugerido DECIMAL(12,2) NOT NULL DEFAULT 0,
    activo         BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME      NULL,
    CONSTRAINT ux_concepto_nombre UNIQUE (nombre),
    CONSTRAINT ck_concepto_monto CHECK (monto_sugerido >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------- Emision masiva ----------
CREATE TABLE lote_emision (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    concepto_id INT           NOT NULL,
    periodo     CHAR(7)       NOT NULL,
    monto       DECIMAL(12,2) NOT NULL,
    alcance     VARCHAR(10)   NOT NULL,
    seccion     VARCHAR(60)   NULL,
    socio_id    INT           NULL,
    creados     INT           NOT NULL DEFAULT 0,
    omitidos    INT           NOT NULL DEFAULT 0,
    estado      VARCHAR(10)   NOT NULL DEFAULT 'ACTIVO',
    usuario_id  INT           NOT NULL,
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    anulado_at  DATETIME      NULL,
    anulado_por INT           NULL,
    CONSTRAINT ck_lote_periodo CHECK (REGEXP_LIKE(periodo, '^[0-9]{4}-(0[1-9]|1[0-2])$')),
    CONSTRAINT ck_lote_alcance CHECK (alcance IN ('TODOS','SECCION','SOCIO')),
    CONSTRAINT ck_lote_estado  CHECK (estado IN ('ACTIVO','ANULADO')),
    CONSTRAINT ck_lote_monto   CHECK (monto > 0),
    CONSTRAINT ck_lote_destino CHECK (
        (alcance = 'TODOS'   AND seccion IS NULL     AND socio_id IS NULL) OR
        (alcance = 'SECCION' AND seccion IS NOT NULL AND socio_id IS NULL) OR
        (alcance = 'SOCIO'   AND socio_id IS NOT NULL AND seccion IS NULL)),
    CONSTRAINT fk_lote_concepto FOREIGN KEY (concepto_id) REFERENCES concepto_cobro(id),
    CONSTRAINT fk_lote_socio    FOREIGN KEY (socio_id)    REFERENCES socio(id),
    CONSTRAINT fk_lote_usuario  FOREIGN KEY (usuario_id)  REFERENCES usuario(id),
    CONSTRAINT fk_lote_anulador FOREIGN KEY (anulado_por) REFERENCES usuario(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------- Deudas: un item por servicio ----------
CREATE TABLE cargo (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    puesto_id        INT           NOT NULL,
    socio_id         INT           NULL,
    concepto_id      INT           NOT NULL,
    lote_id          INT           NULL,
    periodo          CHAR(7)       NOT NULL,
    monto            DECIMAL(12,2) NOT NULL,
    estado           VARCHAR(10)   NOT NULL DEFAULT 'PENDIENTE',
    fecha_emision    DATE          NOT NULL,
    created_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    anulado_at       DATETIME      NULL,
    anulado_por      INT           NULL,
    motivo_anulacion VARCHAR(200)  NULL,

    -- Impide duplicar un cargo vivo (puesto + concepto + periodo).
    -- Al anularlo pasa a NULL y libera el cupo.
    clave_activa VARCHAR(40) GENERATED ALWAYS AS (
        CASE WHEN estado <> 'ANULADO'
             THEN CONCAT(puesto_id, '|', concepto_id, '|', periodo)
             ELSE NULL END
    ) STORED,

    CONSTRAINT ux_cargo_activo UNIQUE (clave_activa),
    CONSTRAINT ck_cargo_estado CHECK (estado IN ('PENDIENTE','PAGADO','ANULADO')),
    CONSTRAINT ck_cargo_monto  CHECK (monto > 0),
    CONSTRAINT ck_cargo_periodo CHECK (REGEXP_LIKE(periodo, '^[0-9]{4}-(0[1-9]|1[0-2])$')),
    CONSTRAINT ck_cargo_anulacion CHECK (estado <> 'ANULADO' OR anulado_at IS NOT NULL),
    CONSTRAINT fk_cargo_puesto   FOREIGN KEY (puesto_id)   REFERENCES puesto(id),
    CONSTRAINT fk_cargo_socio    FOREIGN KEY (socio_id)    REFERENCES socio(id),
    CONSTRAINT fk_cargo_concepto FOREIGN KEY (concepto_id) REFERENCES concepto_cobro(id),
    CONSTRAINT fk_cargo_lote     FOREIGN KEY (lote_id)     REFERENCES lote_emision(id),
    CONSTRAINT fk_cargo_anulador FOREIGN KEY (anulado_por) REFERENCES usuario(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------- Pagos: recibo con detalle ----------
CREATE TABLE pago (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    numero_sec       BIGINT        NOT NULL,
    numero           VARCHAR(12) GENERATED ALWAYS AS (
                         CONCAT('R-', LPAD(numero_sec, 6, '0'))
                     ) STORED,
    fecha            DATE          NOT NULL,
    metodo           VARCHAR(15)   NOT NULL,
    total            DECIMAL(12,2) NOT NULL,
    estado           VARCHAR(10)   NOT NULL DEFAULT 'EMITIDO',
    usuario_id       INT           NOT NULL,
    created_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    anulado_at       DATETIME      NULL,
    anulado_por      INT           NULL,
    motivo_anulacion VARCHAR(200)  NULL,
    CONSTRAINT ux_pago_numero UNIQUE (numero),
    CONSTRAINT ck_pago_metodo CHECK (metodo IN ('EFECTIVO','YAPE','PLIN','TRANSFERENCIA')),
    CONSTRAINT ck_pago_estado CHECK (estado IN ('EMITIDO','ANULADO')),
    CONSTRAINT ck_pago_total  CHECK (total > 0),
    CONSTRAINT ck_pago_anulacion CHECK (estado <> 'ANULADO' OR anulado_at IS NOT NULL),
    CONSTRAINT fk_pago_usuario  FOREIGN KEY (usuario_id)  REFERENCES usuario(id),
    CONSTRAINT fk_pago_anulador FOREIGN KEY (anulado_por) REFERENCES usuario(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE pago_detalle (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    pago_id  INT           NOT NULL,
    cargo_id INT           NOT NULL,
    monto    DECIMAL(12,2) NOT NULL,
    vigente  BOOLEAN       NOT NULL DEFAULT TRUE,

    -- Un cargo solo puede estar en un recibo vigente
    cargo_vigente INT GENERATED ALWAYS AS (
        CASE WHEN vigente = TRUE THEN cargo_id ELSE NULL END
    ) STORED,

    CONSTRAINT ux_detalle_cargo_vigente UNIQUE (cargo_vigente),
    CONSTRAINT ck_detalle_monto CHECK (monto > 0),
    CONSTRAINT fk_detalle_pago  FOREIGN KEY (pago_id)  REFERENCES pago(id),
    CONSTRAINT fk_detalle_cargo FOREIGN KEY (cargo_id) REFERENCES cargo(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------- Auditoria ----------
CREATE TABLE auditoria (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT          NULL,
    entidad    VARCHAR(40)  NOT NULL,
    entidad_id INT          NULL,
    accion     VARCHAR(20)  NOT NULL,
    detalle    VARCHAR(500) NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_auditoria_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------- Contador de recibos ----------
CREATE TABLE secuencia (
    nombre VARCHAR(30) NOT NULL PRIMARY KEY,
    valor  BIGINT      NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO secuencia (nombre, valor) VALUES ('RECIBO', 0);