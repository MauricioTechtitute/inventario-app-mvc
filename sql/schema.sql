-- Script de creacion de la base de datos 'inventario' para MySQL (XAMPP).
-- Importar desde phpMyAdmin o ejecutar con: mysql -u root -p < schema.sql

CREATE DATABASE IF NOT EXISTS inventario CHARACTER SET utf8mb4;
USE inventario;

CREATE TABLE IF NOT EXISTS almacenes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS productos (
    codigo_producto VARCHAR(20) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    stock DECIMAL(15,2) NOT NULL DEFAULT 0,
    id_almacen INT NOT NULL,
    FOREIGN KEY (id_almacen) REFERENCES almacenes(id)
);

CREATE TABLE IF NOT EXISTS movimientos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo_producto VARCHAR(20) NOT NULL,
    tipo ENUM('ENTRADA', 'SALIDA') NOT NULL,
    cantidad DECIMAL(15,2) NOT NULL,
    costo DECIMAL(15,2) NOT NULL DEFAULT 0,
    fecha DATETIME NOT NULL,
    FOREIGN KEY (codigo_producto) REFERENCES productos(codigo_producto)
);

CREATE TABLE IF NOT EXISTS items_catalogo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    codigo_producto VARCHAR(20) NOT NULL,
    tipo ENUM('Perecedero', 'Lote', 'Promocion') NOT NULL,
    valor_principal DECIMAL(15,2),
    tasa DECIMAL(10,4),
    dias_plazo INT,
    FOREIGN KEY (codigo_producto) REFERENCES productos(codigo_producto)
);

CREATE TABLE IF NOT EXISTS costos_movimiento (
    tipo ENUM('ENTRADA', 'SALIDA') PRIMARY KEY,
    valor DECIMAL(15,2) NOT NULL
);

INSERT INTO costos_movimiento (tipo, valor) VALUES
    ('ENTRADA', 0.00),
    ('SALIDA', 2000.00)
ON DUPLICATE KEY UPDATE valor = VALUES(valor);
