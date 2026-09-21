-- Módulo Servicios: catálogo + relación proyecto-servicio para rentabilidad
CREATE TABLE servicios (
    id             BIGSERIAL PRIMARY KEY,
    nombre         VARCHAR(150) NOT NULL,
    descripcion    TEXT,
    precio_base    DOUBLE PRECISION NOT NULL DEFAULT 0,
    costo_estimado DOUBLE PRECISION NOT NULL DEFAULT 0,
    horas_estimadas DOUBLE PRECISION DEFAULT 0,
    activo         BOOLEAN NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_servicios_activo ON servicios (activo);

CREATE TABLE proyecto_servicios (
    id             BIGSERIAL PRIMARY KEY,
    proyecto_id    BIGINT NOT NULL REFERENCES proyectos(id) ON DELETE CASCADE,
    servicio_id    BIGINT NOT NULL REFERENCES servicios(id) ON DELETE RESTRICT,
    precio_acordado  DOUBLE PRECISION NOT NULL,
    costo_estimado  DOUBLE PRECISION,
    horas_estimadas DOUBLE PRECISION,
    observaciones   TEXT,
    UNIQUE (proyecto_id, servicio_id)
);

CREATE INDEX idx_proyecto_servicios_proyecto ON proyecto_servicios (proyecto_id);
CREATE INDEX idx_proyecto_servicios_servicio ON proyecto_servicios (servicio_id);