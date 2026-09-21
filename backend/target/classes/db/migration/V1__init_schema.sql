-- Esquema inicial del Sistema de Gestión de Agencia de Marketing
-- Generado para coincidir con las entidades JPA (Hibernate validate).

CREATE TABLE clientes (
    id                BIGSERIAL PRIMARY KEY,
    nombre_empresa    VARCHAR(150) NOT NULL,
    contacto_nombre   VARCHAR(100),
    contacto_email    VARCHAR(100),
    contacto_telefono VARCHAR(20),
    direccion         TEXT,
    estado            VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'
                      CHECK (estado IN ('ACTIVO', 'INACTIVO')),
    fecha_creacion    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE usuarios (
    id            BIGSERIAL PRIMARY KEY,
    nombre        VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    password      VARCHAR(255) NOT NULL,
    rol           VARCHAR(20) NOT NULL
                  CHECK (rol IN ('ADMIN', 'MANAGER', 'EMPLEADO')),
    tipo_pago     VARCHAR(20) NOT NULL
                  CHECK (tipo_pago IN ('FIJO', 'POR_TAREA')),
    salario_fijo  DOUBLE PRECISION,
    estado        VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'
                  CHECK (estado IN ('ACTIVO', 'INACTIVO')),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE proyectos (
    id                BIGSERIAL PRIMARY KEY,
    nombre            VARCHAR(150) NOT NULL,
    descripcion       TEXT,
    fecha_inicio      DATE NOT NULL,
    fecha_fin         DATE,
    estado            VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE'
                      CHECK (estado IN ('PENDIENTE', 'EN_PROGRESO', 'FINALIZADO')),
    porcentaje_avance INTEGER DEFAULT 0
                      CHECK (porcentaje_avance >= 0 AND porcentaje_avance <= 100),
    cliente_id        BIGINT NOT NULL REFERENCES clientes(id) ON DELETE RESTRICT,
    manager_id        BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE RESTRICT,
    fecha_creacion    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    valor_proyecto    DOUBLE PRECISION NOT NULL
);

CREATE INDEX idx_proyectos_cliente ON proyectos (cliente_id);
CREATE INDEX idx_proyectos_manager ON proyectos (manager_id);

CREATE TABLE tareas (
    id                BIGSERIAL PRIMARY KEY,
    nombre            VARCHAR(150) NOT NULL,
    descripcion       TEXT,
    fecha_limite      DATE NOT NULL,
    estado            VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE'
                      CHECK (estado IN ('PENDIENTE', 'EN_PROCESO', 'ENTREGADO', 'APROBADO')),
    valor_economico   DOUBLE PRECISION NOT NULL DEFAULT 0.00,
    proyecto_id       BIGINT NOT NULL REFERENCES proyectos(id) ON DELETE CASCADE,
    asignado_a        BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE RESTRICT,
    cumplida          BOOLEAN,
    fecha_creacion    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_cumplimiento DATE
);

CREATE INDEX idx_tareas_proyecto ON tareas (proyecto_id);
CREATE INDEX idx_tareas_asignado ON tareas (asignado_a);

CREATE TABLE entregables (
    id            BIGSERIAL PRIMARY KEY,
    tarea_id      BIGINT NOT NULL REFERENCES tareas(id) ON DELETE CASCADE,
    archivo_url   VARCHAR(255) NOT NULL,
    nombre_archivo VARCHAR(150) NOT NULL,
    version       INTEGER DEFAULT 1,
    fecha_entrega TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_entregables_tarea ON entregables (tarea_id);

CREATE TABLE pagos (
    id                 BIGSERIAL PRIMARY KEY,
    tipo_movimiento    VARCHAR(255) NOT NULL
                       CHECK (tipo_movimiento IN ('COBRO_CLIENTE', 'PAGO_EMPLEADO', 'ANTICIPO_EMPLEADO')),
    cliente_id         BIGINT REFERENCES clientes(id),
    usuario_id         BIGINT REFERENCES usuarios(id) ON DELETE RESTRICT,
    proyecto_id        BIGINT REFERENCES proyectos(id),
    monto_total        DOUBLE PRECISION NOT NULL,
    monto_pagado       DOUBLE PRECISION NOT NULL DEFAULT 0,
    saldo_pendiente    DOUBLE PRECISION NOT NULL,
    estado             VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE'
                       CHECK (estado IN ('PENDIENTE', 'PARCIAL', 'PAGADO', 'CANCELADO')),
    tipo_pago_empleado VARCHAR(255)
                       CHECK (tipo_pago_empleado IN ('HOURLY', 'MONTHLY', 'BIWEEKLY', 'PER_PROJECT')),
    descripcion        VARCHAR(255),
    fecha_creacion     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_ultimo_abono DATE
);

CREATE INDEX idx_pagos_usuario ON pagos (usuario_id);

CREATE TABLE abonos (
    id          BIGSERIAL PRIMARY KEY,
    pago_id     BIGINT NOT NULL REFERENCES pagos(id),
    monto       DOUBLE PRECISION NOT NULL,
    fecha       DATE NOT NULL,
    notas       VARCHAR(255),
    metodo_pago VARCHAR(255)
                CHECK (metodo_pago IN ('EFECTIVO', 'TRANSFERENCIA', 'TARJETA_CREDITO', 'TARJETA_DEBITO', 'CHEQUE'))
);

CREATE TABLE comunicaciones (
    id          BIGSERIAL PRIMARY KEY,
    tipo        VARCHAR(20) NOT NULL
                CHECK (tipo IN ('CORREO', 'COMENTARIO')),
    contenido   TEXT NOT NULL,
    tarea_id    BIGINT REFERENCES tareas(id) ON DELETE SET NULL,
    proyecto_id BIGINT REFERENCES proyectos(id) ON DELETE SET NULL,
    usuario_id  BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE RESTRICT,
    fecha       TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_comunicaciones_tarea ON comunicaciones (tarea_id);
CREATE INDEX idx_comunicaciones_proyecto ON comunicaciones (proyecto_id);
CREATE INDEX idx_usuarios_email ON usuarios (email);