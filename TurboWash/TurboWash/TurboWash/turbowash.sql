
CREATE DATABASE IF NOT EXISTS turbowash CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE turbowash;

CREATE TABLE IF NOT EXISTS cliente (
    rut       VARCHAR(10) PRIMARY KEY,
    nombre    VARCHAR(40) NOT NULL,
    telefono  VARCHAR(9)  NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orden_lavado (
    codigo             VARCHAR(7)  PRIMARY KEY,
    patente            VARCHAR(6)  NOT NULL,
    tipo_vehiculo      VARCHAR(10) NOT NULL CHECK (tipo_vehiculo IN ('Auto', 'SUV', 'Camioneta')),
    estado             VARCHAR(12) NOT NULL DEFAULT 'Pendiente'
                       CHECK (estado IN ('Pendiente', 'En Lavado', 'Entregado')),
    tipo_servicio      VARCHAR(10) NOT NULL CHECK (tipo_servicio IN ('Express', 'Full')),
    tipo_cera          VARCHAR(15) NULL CHECK (tipo_cera IN ('Sin Cera', 'Cera Normal', 'Cera Premium')),
    nivel_suciedad     INT         NULL CHECK (nivel_suciedad BETWEEN 1 AND 5),
    cantidad_asientos  INT         NULL CHECK (cantidad_asientos BETWEEN 2 AND 8),
    sanitizado         VARCHAR(2)  NULL CHECK (sanitizado IN ('Sí', 'No')),
    rut_cliente        VARCHAR(10) NOT NULL,
    FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
) ENGINE=InnoDB;
