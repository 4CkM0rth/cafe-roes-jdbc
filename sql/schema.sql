-- =============================================================
-- Café Roes - Script de base de datos del módulo de inventario
-- Evidencia: GA7-220501096-AA2-EV01
-- Motor: MySQL 8
-- Convención: tablas y columnas en snake_case, tablas en plural
-- =============================================================

-- Se fija UTF-8 en la conexión para que las tildes se guarden bien
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS cafe_roes
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE cafe_roes;

-- Tabla de productos (presentaciones de café que vende la marca)
CREATE TABLE IF NOT EXISTS products (
    id                 BIGINT        NOT NULL AUTO_INCREMENT,
    name               VARCHAR(100)  NOT NULL,
    variety            VARCHAR(50)   NOT NULL,
    presentation_grams INT           NOT NULL,
    grind_type         VARCHAR(20)   NOT NULL,
    unit_price         DECIMAL(10,2) NOT NULL,
    stock_quantity     INT           NOT NULL DEFAULT 0,
    is_active          BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at         TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_products PRIMARY KEY (id),
    CONSTRAINT uk_products_name UNIQUE (name),
    CONSTRAINT ck_products_presentation CHECK (presentation_grams IN (250, 500)),
    CONSTRAINT ck_products_grind CHECK (grind_type IN ('WHOLE_BEAN', 'GROUND')),
    CONSTRAINT ck_products_price CHECK (unit_price > 0),
    CONSTRAINT ck_products_stock CHECK (stock_quantity >= 0)
);

-- Datos iniciales de prueba
INSERT INTO products (name, variety, presentation_grams, grind_type, unit_price, stock_quantity)
VALUES
    ('Café Roes Castillo 250 g grano',        'Castillo',       250, 'WHOLE_BEAN', 28000, 40),
    ('Café Roes Castillo 500 g molido',       'Castillo',       500, 'GROUND',     52000, 25),
    ('Café Roes Catimor 250 g molido',        'Catimor',        250, 'GROUND',     27000, 30),
    ('Café Roes Bourbon Rosado 250 g grano',  'Bourbon Rosado', 250, 'WHOLE_BEAN', 38000, 12),
    ('Café Roes Bourbon Rosado 500 g grano',  'Bourbon Rosado', 500, 'WHOLE_BEAN', 72000, 4);
