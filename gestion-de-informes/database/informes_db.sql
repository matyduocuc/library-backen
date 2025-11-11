-- ============================================
-- Script SQL para crear la base de datos
-- Gestión de Informes - LibreAI
-- Compatible con XAMPP MySQL
-- ============================================

-- Crear la base de datos si no existe
CREATE DATABASE IF NOT EXISTS informes_db 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

-- Usar la base de datos
USE informes_db;

-- Crear la tabla de informes
CREATE TABLE IF NOT EXISTS informes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    descripcion VARCHAR(1000),
    usuario_id BIGINT NOT NULL,
    prestamo_id BIGINT NOT NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_informe_usuario (usuario_id),
    INDEX idx_informe_prestamo (prestamo_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insertar datos de ejemplo (opcional)
INSERT INTO informes (titulo, descripcion, usuario_id, prestamo_id, fecha_creacion) VALUES
('Informe de Préstamo Mensual', 'Resumen de préstamos del mes de enero', 1, 1, NOW()),
('Informe de Usuarios Activos', 'Listado de usuarios con préstamos activos', 2, 2, NOW())
ON DUPLICATE KEY UPDATE titulo=titulo;

-- Verificar la creación
SELECT 'Base de datos informes_db creada exitosamente' AS mensaje;
SELECT COUNT(*) AS total_informes FROM informes;

