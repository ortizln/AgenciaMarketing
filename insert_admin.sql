-- Insertar usuario administrador para el sistema
-- Contraseña: admin123 (hash generado con BCrypt)
INSERT INTO usuarios (nombre, email, password, rol, tipo_pago, salario_fijo, estado, fecha_creacion)
VALUES (
    'Administrador',
    'admin@agencia.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdum7CC2S', -- Hash para 'admin123'
    'ADMIN',
    'FIJO',
    5000.00,
    'ACTIVO',
    NOW()
);

-- Verificar que se creó correctamente
SELECT * FROM usuarios;
