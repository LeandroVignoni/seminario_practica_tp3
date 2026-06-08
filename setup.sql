CREATE DATABASE IF NOT EXISTS capitalend;
USE capitalend;

DROP TABLE IF EXISTS creditos;
DROP TABLE IF EXISTS solicitudes;
DROP TABLE IF EXISTS solicitantes;
DROP TABLE IF EXISTS asesores;
DROP TABLE IF EXISTS sucursales;

CREATE TABLE sucursales (
    sucursal_id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255),
    ubicacion VARCHAR(255)
);

CREATE TABLE asesores (
    asesor_id INT AUTO_INCREMENT PRIMARY KEY,
    sucursal_id INT,
    nombre VARCHAR(255),
    legajo VARCHAR(50),
    FOREIGN KEY (sucursal_id) REFERENCES sucursales(sucursal_id)
);

CREATE TABLE solicitantes (
    solicitante_id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255),
    numero_identificacion VARCHAR(50),
    edad INT,
    genero VARCHAR(20),
    situacion_laboral VARCHAR(100),
    situacion_familiar VARCHAR(100)
);

CREATE TABLE solicitudes (
    solicitud_id INT AUTO_INCREMENT PRIMARY KEY,
    asesor_id INT,
    solicitante_id INT,
    fecha DATE,
    estado VARCHAR(50),
    monto DECIMAL(10,2),
    observaciones VARCHAR(500),
    FOREIGN KEY (asesor_id) REFERENCES asesores(asesor_id),
    FOREIGN KEY (solicitante_id) REFERENCES solicitantes(solicitante_id)
);

CREATE TABLE creditos (
    credito_id INT AUTO_INCREMENT PRIMARY KEY,
    solicitud_id INT,
    monto DECIMAL(10,2),
    fecha_otorgamiento DATE,
    estado VARCHAR(50),
    FOREIGN KEY (solicitud_id) REFERENCES solicitudes(solicitud_id)
);

INSERT INTO sucursales (nombre, ubicacion) VALUES ('Sucursal Central', 'Buenos Aires');
INSERT INTO asesores (sucursal_id, nombre, legajo) VALUES (1, 'Asesor Demo', 'LEG001');
