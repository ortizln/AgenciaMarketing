-- Sprint 6: Finanzas - gastos de la agencia

CREATE TABLE gastos (
    id             BIGSERIAL PRIMARY KEY,
    categoria      VARCHAR(50) NOT NULL
                   CHECK (categoria IN ('PROVEEDOR','SERVICIO','PUBLICIDAD','HERRAMIENTAS','OFICINA','SUELDO','COMISION','OTRO')),
    descripcion    VARCHAR(300) NOT NULL,
    monto          DOUBLE PRECISION NOT NULL CHECK (monto >= 0),
    fecha          DATE NOT NULL,
    proveedor      VARCHAR(150),
    comprobante    VARCHAR(100),
    forma_pago     VARCHAR(20)
                   CHECK (forma_pago IN ('EFECTIVO','TRANSFERENCIA','TARJETA','PAYPAL','OTRO')),
    proyecto_id    BIGINT REFERENCES proyectos(id) ON DELETE SET NULL,
    agencia_id     BIGINT REFERENCES usuarios(id) ON DELETE SET NULL,
    usuario_id     BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE RESTRICT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_gastos_proyecto  ON gastos (proyecto_id);
CREATE INDEX idx_gastos_usuario   ON gastos (usuario_id);
CREATE INDEX idx_gastos_fecha     ON gastos (fecha);
CREATE INDEX idx_gastos_categoria ON gastos (categoria);