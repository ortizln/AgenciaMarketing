-- Script para insertar datos de prueba en la agencia de marketing

-- Insertar usuario administrador (si no existe)
INSERT INTO usuarios (nombre, email, password, rol, tipo_pago, salario_fijo, estado, fecha_creacion)
VALUES (
    'Administrador',
    'admin@agencia.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdum7CC2S',
    'ADMIN',
    'FIJO',
    5000.00,
    'ACTIVO',
    NOW()
) ON CONFLICT (email) DO NOTHING;

-- Insertar usuarios de prueba
INSERT INTO usuarios (nombre, email, password, rol, tipo_pago, salario_fijo, estado, fecha_creacion)
VALUES 
    ('Juan Pérez', 'juan@agencia.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdum7CC2S', 'MANAGER', 'FIJO', 3000.00, 'ACTIVO', NOW()),
    ('María García', 'maria@agencia.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdum7CC2S', 'EMPLEADO', 'POR_TAREA', NULL, 'ACTIVO', NOW()),
    ('Carlos López', 'carlos@agencia.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdum7CC2S', 'EMPLEADO', 'POR_TAREA', NULL, 'ACTIVO', NOW())
ON CONFLICT (email) DO NOTHING;

-- Insertar clientes de prueba
INSERT INTO clientes (nombre_empresa, contacto_nombre, contacto_email, contacto_telefono, direccion, estado, fecha_creacion)
VALUES 
    ('Empresa ABC S.A.', 'Roberto Díaz', 'roberto@empresaabc.com', '555-0101', 'Av. Principal 123, Ciudad', 'ACTIVO', NOW()),
    ('Tech Solutions Inc.', 'Ana Martínez', 'ana@techsolutions.com', '555-0202', 'Calle Innovación 456, Tech Park', 'ACTIVO', NOW()),
    ('Global Marketing Co.', 'Luis Fernández', 'luis@globalmarketing.com', '555-0303', 'Plaza Central 789, Business District', 'ACTIVO', NOW())
ON CONFLICT DO NOTHING;

-- Insertar proyectos de prueba
INSERT INTO proyectos (nombre, descripcion, fecha_inicio, fecha_fin, estado, porcentaje_avance, cliente_id, manager_id, fecha_creacion)
VALUES 
    ('Campaña Redes Sociales', 'Gestión completa de redes sociales para Empresa ABC', '2026-05-01', '2026-08-31', 'EN_PROGRESO', 45, 1, 2, NOW()),
    ('Desarrollo Web Tech', 'Creación de sitio web corporativo y tienda online', '2026-04-15', '2026-07-15', 'EN_PROGRESO', 60, 2, 2, NOW()),
    ('Branding Global', 'Rediseño de identidad corporativa completa', '2026-06-01', '2026-09-30', 'PENDIENTE', 0, 3, 2, NOW())
ON CONFLICT DO NOTHING;

-- Insertar tareas de prueba
INSERT INTO tareas (nombre, descripcion, fecha_limite, estado, valor_economico, proyecto_id, asignado_a, fecha_creacion)
VALUES 
    ('Crear contenido Instagram', 'Diseñar 15 posts para Instagram', '2026-05-15', 'APROBADO', 500.00, 1, 3, NOW()),
    ('Gestionar Facebook Ads', 'Configurar y monitorear campañas', '2026-05-20', 'ENTREGADO', 600.00, 1, 3, NOW()),
    ('Desarrollo frontend web', 'Implementar diseño responsive', '2026-05-30', 'EN_PROCESO', 1200.00, 2, 4, NOW()),
    ('SEO y analítica', 'Configurar Google Analytics y SEO', '2026-06-10', 'PENDIENTE', 800.00, 2, 4, NOW()),
    ('Diseño logo nuevo', 'Crear 3 propuestas de logo', '2026-06-15', 'PENDIENTE', 400.00, 3, 3, NOW())
ON CONFLICT DO NOTHING;

-- Insertar pagos de prueba
INSERT INTO pagos (usuario_id, monto, fecha_pago, estado, notas, fecha_creacion)
VALUES 
    (3, 500.00, '2026-05-16', 'PAGADO', 'Pago por tarea aprobada', NOW())
ON CONFLICT DO NOTHING;

-- Verificar datos insertados
SELECT 'Usuarios:' AS tabla; SELECT * FROM usuarios;
SELECT 'Clientes:' AS tabla; SELECT * FROM clientes;
SELECT 'Proyectos:' AS tabla; SELECT * FROM proyectos;
SELECT 'Tareas:' AS tabla; SELECT * FROM tareas;
SELECT 'Pagos:' AS tabla; SELECT * FROM pagos;
