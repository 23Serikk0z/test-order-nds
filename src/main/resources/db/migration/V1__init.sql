CREATE TABLE products
(
    id             BIGSERIAL PRIMARY KEY,
    sku            TEXT NOT NULL,
    name           TEXT NOT NULL,
    stock_total    INT  NOT NULL,
    stock_reserved INT  NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX ux_product_sku ON products (sku);

CREATE TABLE orders
(
    id         BIGSERIAL PRIMARY KEY,
    status     TEXT      NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_orders_created_at ON orders (created_at);

CREATE TABLE order_item
(
    order_id   BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    qty        INT    NOT NULL,
    PRIMARY KEY (order_id, product_id),
    CONSTRAINT fk_order FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT fk_product FOREIGN KEY (product_id) REFERENCES products (id)
);

CREATE INDEX idx_order_item_order_id ON order_item (order_id);
CREATE INDEX idx_order_item_product_id ON order_item (product_id);