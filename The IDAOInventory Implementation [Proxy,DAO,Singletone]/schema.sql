CREATE TABLE suppliers (
    id           INTEGER PRIMARY KEY,
    name         VARCHAR(200) NOT NULL,
    contact_info VARCHAR(500)
);

CREATE TABLE products (
    id          INTEGER PRIMARY KEY,
    name        VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    price       DECIMAL(12, 2) NOT NULL CHECK (price >= 0),
    quantity    INTEGER NOT NULL CHECK (quantity >= 0),
    supplier_id INTEGER NOT NULL,
    CONSTRAINT fk_product_supplier
        FOREIGN KEY (supplier_id) REFERENCES suppliers(id)
);
