-- Auditoría básica de operaciones
CREATE TABLE auditoria (
    id          BIGSERIAL PRIMARY KEY,
    usuario_id  BIGINT REFERENCES usuarios(id) ON DELETE SET NULL,
    usuario     VARCHAR(100),
    rol         VARCHAR(20),
    accion      VARCHAR(50) NOT NULL,
    entidad     VARCHAR(50) NOT NULL,
    entidad_id  BIGINT,
    detalle     TEXT,
    ip          VARCHAR(45),
    fecha       TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_auditoria_fecha ON auditoria (fecha);
CREATE INDEX idx_auditoria_entidad ON auditoria (entidad, entidad_id);