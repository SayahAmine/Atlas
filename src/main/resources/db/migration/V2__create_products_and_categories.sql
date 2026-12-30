CREATE TABLE categories (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(500),
    parent_id UUID REFERENCES categories (id)
);

CREATE TABLE products (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    sku VARCHAR(50) NOT NULL UNIQUE,
    bare_code VARCHAR(100) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(2000),
    category_id UUID REFERENCES categories (id),
    supplier_id UUID,
    unit VARCHAR(255),
    cost_price DOUBLE PRECISION NOT NULL,
    selling_price DOUBLE PRECISION NOT NULL,
    quantity_in_stock INTEGER NOT NULL,
    minimum_stock INTEGER NOT NULL,
    maximum_stock INTEGER NOT NULL,
    active BOOLEAN
);
