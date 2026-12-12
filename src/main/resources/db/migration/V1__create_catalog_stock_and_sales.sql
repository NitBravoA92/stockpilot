CREATE TABLE tenant (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_code VARCHAR(32) NOT NULL,
    display_name VARCHAR(120) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_tenant_code UNIQUE (tenant_code)
);

INSERT INTO tenant (tenant_code, display_name) VALUES ('NORTH', 'North');
INSERT INTO tenant (tenant_code, display_name) VALUES ('SOUTH', 'South');

CREATE TABLE product (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    sku VARCHAR(64) NOT NULL,
    product_name VARCHAR(160) NOT NULL,
    unit_price_minor BIGINT NOT NULL,
    is_active BIT(1) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_product_tenant_sku UNIQUE (tenant_id, sku),
    CONSTRAINT fk_product_tenant FOREIGN KEY (tenant_id) REFERENCES tenant (id)
);

CREATE TABLE stock_item (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity_on_hand INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_stock_tenant_product UNIQUE (tenant_id, product_id),
    CONSTRAINT fk_stock_tenant FOREIGN KEY (tenant_id) REFERENCES tenant (id),
    CONSTRAINT fk_stock_product FOREIGN KEY (product_id) REFERENCES product (id),
    CONSTRAINT ck_stock_quantity_non_negative CHECK (quantity_on_hand >= 0)
);

CREATE TABLE sale (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    sale_status VARCHAR(16) NOT NULL,
    payment_method VARCHAR(16) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_sale_tenant FOREIGN KEY (tenant_id) REFERENCES tenant (id)
);

CREATE TABLE sale_line (
    id BIGINT NOT NULL AUTO_INCREMENT,
    sale_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price_minor BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_sale_line_sale FOREIGN KEY (sale_id) REFERENCES sale (id),
    CONSTRAINT fk_sale_line_product FOREIGN KEY (product_id) REFERENCES product (id),
    CONSTRAINT ck_sale_line_quantity_positive CHECK (quantity > 0)
);
