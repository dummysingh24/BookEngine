CREATE TABLE resources (
    id UUID PRIMARY KEY,

    tenant_id UUID NOT NULL,

    name VARCHAR(150) NOT NULL,

    CONSTRAINT fk_resources_tenant
        FOREIGN KEY (tenant_id)
        REFERENCES tenants(id)
        ON DELETE RESTRICT,

    CONSTRAINT uq_resources_tenant_name
        UNIQUE (tenant_id, name)
);

CREATE INDEX idx_resources_tenant_id
    ON resources(tenant_id);