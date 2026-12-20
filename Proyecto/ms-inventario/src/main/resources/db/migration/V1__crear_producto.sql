CREATE TABLE productos (
                          id               BIGSERIAL PRIMARY KEY,
                          sku              VARCHAR(50)    NOT NULL UNIQUE,
                          nombre           VARCHAR(200)   NOT NULL,
                          precio           NUMERIC(12, 2) NOT NULL CHECK (precio >= 0),
                          stock_disponible INTEGER        NOT NULL CHECK (stock_disponible >= 0),
                          version          BIGINT         NOT NULL DEFAULT 0
);

-- Datos sintéticos para las pruebas de carga (el plan exige datos sintéticos)
INSERT INTO productos (sku, nombre, precio, stock_disponible) VALUES
                                                                 ('SKU-001', 'Audífonos inalámbricos', 25.50, 100),
                                                                 ('SKU-002', 'Teclado mecánico',       45.00,  50),
                                                                 ('SKU-003', 'Mouse ergonómico',       18.75,   1);