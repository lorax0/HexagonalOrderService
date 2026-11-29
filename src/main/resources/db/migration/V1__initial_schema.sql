CREATE TABLE products (
    id         UUID           PRIMARY KEY,
    name       VARCHAR(200)   NOT NULL,
    unit_price NUMERIC(14, 2) NOT NULL CHECK (unit_price > 0),
    stock      INTEGER        NOT NULL CHECK (stock >= 0)
);

CREATE INDEX products_name_idx ON products (name, id);

CREATE TABLE orders (
    id              UUID                     PRIMARY KEY,
    customer_name   VARCHAR(200)             NOT NULL,
    delivery_method VARCHAR(20)              NOT NULL
        CHECK (delivery_method IN ('COURIER', 'PARCEL_LOCKER')),
    delivery_cost   NUMERIC(14, 2)           NOT NULL CHECK (delivery_cost >= 0),
    status          VARCHAR(20)              NOT NULL
        CHECK (status IN ('PLACED', 'PAID', 'SHIPPED', 'CANCELLED')),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX orders_created_at_idx ON orders (created_at DESC, id DESC);

CREATE TABLE order_items (
    order_id     UUID           NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    item_index   INTEGER        NOT NULL,
    product_id   UUID           NOT NULL REFERENCES products (id),
    product_name VARCHAR(200)   NOT NULL,
    quantity     INTEGER        NOT NULL CHECK (quantity > 0),
    unit_price   NUMERIC(14, 2) NOT NULL CHECK (unit_price > 0),
    PRIMARY KEY (order_id, item_index)
);

CREATE INDEX order_items_product_id_idx ON order_items (product_id);
