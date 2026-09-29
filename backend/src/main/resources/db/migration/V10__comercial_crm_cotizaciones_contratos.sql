-- V10__comercial_crm_cotizaciones_contratos.sql
-- Migración para módulo Comercial (CRM, Cotizaciones, Contratos)

CREATE TABLE prospectos (
  id BIGSERIAL PRIMARY KEY,
  nombre VARCHAR(150) NOT NULL,
  empresa VARCHAR(150),
  email VARCHAR(150),
  telefono VARCHAR(50),
  sector VARCHAR(80),
  fuente VARCHAR(30) NOT NULL CHECK (fuente IN ('SITIO_WEB','REFERIDO','LLAMADA','REDES_SOCIALES','EVENTO','COLD_CALL','OTRO')),
  estado VARCHAR(20) NOT NULL CHECK (estado IN ('NUEVO','CONTACTADO','EN_NEGOCIACION','GANADO','PERDIDO','INACTIVO')),
  valor_estimado DOUBLE PRECISION DEFAULT 0,
  probabilidad INTEGER DEFAULT 0 CHECK (probabilidad >= 0 AND probabilidad <= 100),
  notas TEXT,
  asignado_a BIGINT REFERENCES usuarios(id) ON DELETE SET NULL,
  fecha_proximo_contacto DATE,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_prospectos_estado ON prospectos(estado);
CREATE INDEX idx_prospectos_asignado ON prospectos(asignado_a);
CREATE INDEX idx_prospectos_fecha ON prospectos(fecha_creacion);

CREATE TABLE cotizaciones (
  id BIGSERIAL PRIMARY KEY,
  proyecto_id BIGINT NOT NULL REFERENCES proyectos(id) ON DELETE CASCADE,
  cliente_id BIGINT NOT NULL REFERENCES clientes(id) ON DELETE RESTRICT,
  prospecto_id BIGINT REFERENCES prospectos(id) ON DELETE SET NULL,
  numero VARCHAR(30) NOT NULL UNIQUE,
  total DOUBLE PRECISION NOT NULL,
  validez_dias INTEGER DEFAULT 30,
  estado VARCHAR(20) NOT NULL CHECK (estado IN ('BORRADOR','ENVIADA','ACEPTADA','RECHAZADA','VENCIDA','CANCELADA')),
  notas TEXT,
  creado_por BIGINT REFERENCES usuarios(id) ON DELETE SET NULL,
  fecha_emision DATE NOT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_cotizaciones_proyecto ON cotizaciones(proyecto_id);
CREATE INDEX idx_cotizaciones_cliente ON cotizaciones(cliente_id);
CREATE INDEX idx_cotizaciones_prospecto ON cotizaciones(prospecto_id);
CREATE INDEX idx_cotizaciones_estado ON cotizaciones(estado);
CREATE INDEX idx_cotizaciones_fecha ON cotizaciones(fecha_emision);

CREATE TABLE detalle_cotizacion (
  id BIGSERIAL PRIMARY KEY,
  cotizacion_id BIGINT NOT NULL REFERENCES cotizaciones(id) ON DELETE CASCADE,
  servicio_id BIGINT REFERENCES servicios(id) ON DELETE SET NULL,
  descripcion VARCHAR(250) NOT NULL,
  cantidad INTEGER DEFAULT 1,
  precio_unitario DOUBLE PRECISION NOT NULL,
  total DOUBLE PRECISION NOT NULL
);

CREATE INDEX idx_detalle_cotizacion ON detalle_cotizacion(cotizacion_id);

CREATE TABLE contratos (
  id BIGSERIAL PRIMARY KEY,
  proyecto_id BIGINT NOT NULL REFERENCES proyectos(id) ON DELETE CASCADE,
  cliente_id BIGINT NOT NULL REFERENCES clientes(id) ON DELETE RESTRICT,
  cotizacion_id BIGINT REFERENCES cotizaciones(id) ON DELETE SET NULL,
  numero VARCHAR(30) NOT NULL UNIQUE,
  monto DOUBLE PRECISION NOT NULL,
  fecha_inicio DATE NOT NULL,
  fecha_fin DATE NOT NULL,
  estado VARCHAR(20) NOT NULL CHECK (estado IN ('BORRADOR','ACTIVO','COMPLETADO','CANCELADO')),
  condiciones TEXT,
  firmado_por BIGINT REFERENCES usuarios(id) ON DELETE SET NULL,
  fecha_firma DATE,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CHECK (fecha_fin >= fecha_inicio)
);

CREATE INDEX idx_contratos_proyecto ON contratos(proyecto_id);
CREATE INDEX idx_contratos_cliente ON contratos(cliente_id);
CREATE INDEX idx_contratos_cotizacion ON contratos(cotizacion_id);
CREATE INDEX idx_contratos_estado ON contratos(estado);
CREATE INDEX idx_contratos_fecha ON contratos(fecha_creacion);