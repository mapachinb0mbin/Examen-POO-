-- ============================================================================
-- Base de Datos: Cafetería y Pastelería Zeppeli
-- Asignatura: Programación Orientada a Objetos (DSY1102 - Duoc UC)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS zeppeli_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE zeppeli_db;

-- ----------------------------------------------------------------------------
-- Tabla: cliente (Entidad relacionada 1:N con servicio_evento)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS cliente (
    rut VARCHAR(12) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Tabla: servicio_evento (Herencia en tabla única: CoffeeBreak / CajaCatering)
-- Nota: No incluye precio_base porque los valores base son fijos por regla de
-- negocio ($25.000 para CoffeeBreak y $14.000 para CajaCatering).
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS servicio_evento (
    codigo VARCHAR(8) NOT NULL,
    rut_cliente VARCHAR(12) NOT NULL,
    tipo_servicio ENUM('COFFEE_BREAK', 'CAJA_CATERING') NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    cantidad INT NOT NULL,
    estado ENUM('SOLICITADO', 'EN_PREPARACION', 'EN_MONTAJE_O_DESPACHO', 'FINALIZADO') NOT NULL DEFAULT 'SOLICITADO',
    -- Atributos propios de CoffeeBreak (NULL cuando es CAJA_CATERING)
    asistentes INT NULL,
    tipo_cafe VARCHAR(30) NULL,
    modalidad_montaje VARCHAR(30) NULL,
    -- Atributos propios de CajaCatering (NULL cuando es COFFEE_BREAK)
    variedad_surtido VARCHAR(30) NULL,
    tipo_empaque VARCHAR(30) NULL,
    CONSTRAINT pk_servicio_evento PRIMARY KEY (codigo),
    CONSTRAINT fk_servicio_cliente FOREIGN KEY (rut_cliente)
        REFERENCES cliente (rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Datos ficticios de prueba
-- ----------------------------------------------------------------------------
INSERT INTO cliente (rut, nombre_completo, telefono, correo) VALUES
    ('7654321-5', 'Camila Rojas Valenzuela', '987654321', 'camila.rojas@ejemplo.cl'),
    ('18456789-K', 'Diego Fuentes Navarro', '912345678', 'diego.fuentes@ejemplo.cl');

INSERT INTO servicio_evento (
    codigo,
    rut_cliente,
    tipo_servicio,
    nombre,
    cantidad,
    estado,
    asistentes,
    tipo_cafe,
    modalidad_montaje,
    variedad_surtido,
    tipo_empaque
) VALUES
    (
        'ZEP-0104',
        '7654321-5',
        'COFFEE_BREAK',
        'Coffee Break Seminario Innovación',
        2,
        'SOLICITADO',
        40,
        'Espresso Gourmet',
        'Con Barista',
        NULL,
        NULL
    ),
    (
        'ZEP-2089',
        '18456789-K',
        'CAJA_CATERING',
        'Cajas Catering Directorio Mensual',
        6,
        'EN_PREPARACION',
        NULL,
        NULL,
        NULL,
        'Mixto',
        'Corporativo Premium'
    );
