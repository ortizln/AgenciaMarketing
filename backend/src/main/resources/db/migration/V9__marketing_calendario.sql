-- Sprint 8: Marketing - calendario editorial de publicaciones y piezas de contenido

CREATE TABLE calendario_publicaciones (
    id                     BIGSERIAL PRIMARY KEY,
    proyecto_id            BIGINT NOT NULL REFERENCES proyectos(id) ON DELETE CASCADE,
    canal                  VARCHAR(40) NOT NULL
                           CHECK (canal IN ('INSTAGRAM','FACEBOOK','TIKTOK','LINKEDIN','X','YOUTUBE','GOOGLE_ADS','NEWSLETTER','BLOG','OTRO')),
    tipo_contenido         VARCHAR(30) NOT NULL
                           CHECK (tipo_contenido IN ('REEL','HISTORIA','POST','CARRUSEL','VIDEO','ARTICULO','NEWSLETTER','ANUNCIO','OTRO')),
    titulo                 VARCHAR(150) NOT NULL,
    descripcion            TEXT,
    fecha_publicacion      DATE NOT NULL,
    hora_publicacion       TIME NOT NULL,
    estado                 VARCHAR(20) NOT NULL DEFAULT 'PLANEADA'
                           CHECK (estado IN ('PLANEADA','EN_PREPARACION','EN_REVISION','APROBADA','PUBLICADA','CANCELADA')),
    asignado_a             BIGINT REFERENCES usuarios(id) ON DELETE SET NULL,
    valor_economico        DOUBLE PRECISION DEFAULT 0,
    fecha_creacion         TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_publicacion_real TIMESTAMP
);

CREATE INDEX idx_calendario_proyecto ON calendario_publicaciones (proyecto_id);
CREATE INDEX idx_calendario_fecha   ON calendario_publicaciones (fecha_publicacion);
CREATE INDEX idx_calendario_estado  ON calendario_publicaciones (estado);
CREATE INDEX idx_calendario_asignado ON calendario_publicaciones (asignado_a);

CREATE TABLE piezas_contenido (
    id            BIGSERIAL PRIMARY KEY,
    publicacion_id BIGINT NOT NULL REFERENCES calendario_publicaciones(id) ON DELETE CASCADE,
    archivo       VARCHAR(255),
    descripcion   TEXT,
    version       INTEGER DEFAULT 1,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    creador_id    BIGINT REFERENCES usuarios(id) ON DELETE SET NULL
);

CREATE INDEX idx_piezas_publicacion ON piezas_contenido (publicacion_id);

CREATE TABLE revisiones_contenido (
    id          BIGSERIAL PRIMARY KEY,
    pieza_id    BIGINT NOT NULL REFERENCES piezas_contenido(id) ON DELETE CASCADE,
    revisor_id  BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE RESTRICT,
    comentario  TEXT,
    estado      VARCHAR(20) NOT NULL
                CHECK (estado IN ('APROBADO','CAMBIOS_SOLICITADOS')),
    fecha       TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_revisiones_pieza ON revisiones_contenido (pieza_id);