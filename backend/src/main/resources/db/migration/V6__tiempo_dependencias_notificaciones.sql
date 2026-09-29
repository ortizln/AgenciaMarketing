-- Sprint 5: Control de tiempo, dependencias de tareas y notificaciones

CREATE TABLE registros_tiempo (
    id          BIGSERIAL PRIMARY KEY,
    tarea_id    BIGINT NOT NULL REFERENCES tareas(id) ON DELETE CASCADE,
    usuario_id  BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE RESTRICT,
    inicio      TIMESTAMP NOT NULL,
    fin         TIMESTAMP,
    minutos     INTEGER,
    descripcion VARCHAR(500),
    estado      VARCHAR(20) NOT NULL DEFAULT 'EN_PROGRESO'
                CHECK (estado IN ('EN_PROGRESO', 'FINALIZADO', 'CANCELADO')),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_registros_tiempo_usuario ON registros_tiempo (usuario_id);
CREATE INDEX idx_registros_tiempo_tarea ON registros_tiempo (tarea_id);

CREATE TABLE tarea_dependencias (
    id                   BIGSERIAL PRIMARY KEY,
    tarea_id             BIGINT NOT NULL REFERENCES tareas(id) ON DELETE CASCADE,
    tarea_dependiente_id BIGINT NOT NULL REFERENCES tareas(id) ON DELETE CASCADE,
    UNIQUE (tarea_id, tarea_dependiente_id)
);

CREATE INDEX idx_tarea_dependencias_tarea ON tarea_dependencias (tarea_id);
CREATE INDEX idx_tarea_dependencias_dep ON tarea_dependencias (tarea_dependiente_id);

CREATE TABLE notificaciones (
    id          BIGSERIAL PRIMARY KEY,
    usuario_id  BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    tipo        VARCHAR(30) NOT NULL,
    titulo      VARCHAR(150) NOT NULL,
    mensaje     TEXT,
    referencia  VARCHAR(100),
    leida       BOOLEAN DEFAULT FALSE,
    fecha       TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_notificaciones_usuario ON notificaciones (usuario_id);
CREATE INDEX idx_notificaciones_usuario_leida ON notificaciones (usuario_id, leida);