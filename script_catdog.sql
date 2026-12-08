CREATE DATABASE IF NOT EXISTS catdog_db;
USE catdog_db;

CREATE TABLE propietario (
    rut VARCHAR(12) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL
);

CREATE TABLE mascota (
    codigo_ficha VARCHAR(6) PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    edad INT NOT NULL,
    peso DOUBLE NOT NULL,
    especie VARCHAR(10) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    nivel_energia VARCHAR(10),
    raza VARCHAR(50),
    nivel_independencia VARCHAR(20),
    tipo_pelo VARCHAR(10),
    rut_propietario VARCHAR(12) NOT NULL,
    FOREIGN KEY (rut_propietario) REFERENCES propietario(rut)
);