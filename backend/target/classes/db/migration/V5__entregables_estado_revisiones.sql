-- Sprint 4: Entregables con estado, versionado y revisiones

ALTER TABLE entregables
    ADD COLUMN estado VARCHAR(20) NOT NULL DEFAULT 'BORRADOR'
        CHECK (estado IN ('BORRADOR', 'EN_REVISION', 'CAMBIOS_SOLICITADOS', 'APROBADO', 'RECHAZADO')),
    ADD COLUMN subido_por BIGINT REFERENCES usuarios(id),
    ADD COLUMN comentario VARCHAR(500),
    ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

CREATE TABLE entregable_versiones (
    id             BIGSERIAL PRIMARY KEY,
    entregable_id  BIGINT NOT NULL REFERENCES entregables(id) ON DELETE CASCADE,
    version        INTEGER NOT NULL,
    archivo_url    VARCHAR(500) NOT NULL,
    nombre_archivo VARCHAR(255) NOT NULL,
    subido_por     BIGINT REFERENCES usuarios(id),
    comentario     VARCHAR(500),
    fecha          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_entregable_versiones_entregable ON entregable_versiones (entregable_id);

CREATE TABLE revisiones_entregable (
    id            BIGSERIAL PRIMARY KEY,
    entregable_id BIGINT NOT NULL REFERENCES entregables(id) ON DELETE CASCADE,
    version       INTEGER NOT NULL,
    accion        VARCHAR(30) NOT NULL
        CHECK (accion IN ('ENVIAR_REVISION', 'SOLICITAR_CAMBIOS', 'APROBAR', 'RECHAZAR')),
    comentario    VARCHAR(500),
    usuario_id    BIGINT REFERENCES usuarios(id),
    fecha         TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_revisiones_entregable_entregable ON revisiones_entregable (entregable_id);