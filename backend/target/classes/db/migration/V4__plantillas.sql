-- FASE 4: Plantillas de proyectos y tareas para generación automática
CREATE TABLE plantillas_proyecto (
    id          BIGSERIAL PRIMARY KEY,
    nombre      VARCHAR(150) NOT NULL,
    descripcion TEXT,
    activo      BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE plantilla_tareas (
    id          BIGSERIAL PRIMARY KEY,
    plantilla_id BIGINT NOT NULL REFERENCES plantillas_proyecto(id) ON DELETE CASCADE,
    nombre      VARCHAR(150) NOT NULL,
    descripcion TEXT,
    orden       INTEGER NOT NULL DEFAULT 0,
    dias_duracion INTEGER NOT NULL DEFAULT 0,
    valor_economico DOUBLE PRECISION DEFAULT 0
);

CREATE INDEX idx_plantilla_tareas_plantilla ON plantilla_tareas (plantilla_id);
CREATE INDEX idx_plantillas_proyecto_activo ON plantillas_proyecto (activo);