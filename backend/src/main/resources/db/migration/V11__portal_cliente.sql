-- Sprint 10 / Fase 14: Portal del Cliente
-- 1) Vincular un usuario de rol CLIENTE con su cliente organizacional
ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS cliente_id BIGINT REFERENCES clientes(id) ON DELETE SET NULL;
CREATE INDEX IF NOT EXISTS idx_usuarios_cliente ON usuarios (cliente_id);

-- 2) Habilitar el rol CLIENTE en el CHECK existente de usuarios.rol
--    (Reemplaza el constraint generado en V1 sin romper otras tablas)
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_constraint WHERE conrelid = 'usuarios'::regclass AND conname = 'usuarios_rol_check') THEN
        ALTER TABLE usuarios DROP CONSTRAINT usuarios_rol_check;
    END IF;
END $$;
ALTER TABLE usuarios ADD CONSTRAINT usuarios_rol_check CHECK (rol IN ('ADMIN', 'MANAGER', 'EMPLEADO', 'CLIENTE'));