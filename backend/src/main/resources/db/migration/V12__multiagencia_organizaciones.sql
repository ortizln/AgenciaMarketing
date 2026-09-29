-- Sprint 11 / Fase 15: Multiagencia - Organizaciones
-- 1) Tabla base de organizaciones
CREATE TABLE organizaciones (
    id               BIGSERIAL PRIMARY KEY,
    nombre           VARCHAR(150) NOT NULL,
    nombre_comercial VARCHAR(200),
    ruc              VARCHAR(20),
    direccion        VARCHAR(250),
    telefono         VARCHAR(50),
    email            VARCHAR(150),
    logo             VARCHAR(255),
    plan             VARCHAR(20) DEFAULT 'STARTER'
                     CHECK (plan IN ('STARTER', 'PROFESSIONAL', 'AGENCY', 'ENTERPRISE')),
    activo           BOOLEAN DEFAULT TRUE,
    fecha_creacion   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2) Vincular usuarios a una organización
ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS organizacion_id BIGINT REFERENCES organizaciones(id) ON DELETE SET NULL;
CREATE INDEX IF NOT EXISTS idx_usuarios_organizacion ON usuarios (organizacion_id);

-- 3) Vincular clientes a una organización
ALTER TABLE clientes ADD COLUMN IF NOT EXISTS organizacion_id BIGINT REFERENCES organizaciones(id) ON DELETE SET NULL;
CREATE INDEX IF NOT EXISTS idx_clientes_organizacion ON clientes (organizacion_id);

-- 4) Vincular proyectos a una organización
ALTER TABLE proyectos ADD COLUMN IF NOT EXISTS organizacion_id BIGINT REFERENCES organizaciones(id) ON DELETE SET NULL;
CREATE INDEX IF NOT EXISTS idx_proyectos_organizacion ON proyectos (organizacion_id);