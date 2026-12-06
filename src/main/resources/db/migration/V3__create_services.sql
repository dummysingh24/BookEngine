
CREATE TABLE services (
    id UUID PRIMARY KEY,

    tenant_id UUID NOT NULL,

    name VARCHAR(150) NOT NULL,

    duration_minutes INTEGER NOT NULL,

    price NUMERIC(10, 2) NOT NULL,

    CONSTRAINT fk_services_tenant
        FOREIGN KEY (tenant_id)
        REFERENCES tenants(id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_services_duration
        CHECK (duration_minutes > 0),

    CONSTRAINT chk_services_price
        CHECK (price >= 0)
);

CREATE INDEX idx_services_tenant_id
    ON services(tenant_id);
