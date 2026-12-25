CREATE TABLE invoice_sequence (
    tenant_id BIGINT NOT NULL,
    issued_count BIGINT NOT NULL,
    PRIMARY KEY (tenant_id),
    CONSTRAINT fk_invoice_sequence_tenant FOREIGN KEY (tenant_id) REFERENCES tenant (id)
);

INSERT INTO invoice_sequence (tenant_id, issued_count)
SELECT id, 0 FROM tenant;

CREATE TABLE invoice (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    sale_id BIGINT NOT NULL,
    invoice_number VARCHAR(32) NOT NULL,
    total_minor BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_invoice_tenant_number UNIQUE (tenant_id, invoice_number),
    CONSTRAINT uk_invoice_sale UNIQUE (sale_id),
    CONSTRAINT fk_invoice_tenant FOREIGN KEY (tenant_id) REFERENCES tenant (id),
    CONSTRAINT fk_invoice_sale FOREIGN KEY (sale_id) REFERENCES sale (id)
);
