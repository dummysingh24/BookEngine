// BookableResource.java
package com.bookengine.resource;

import com.bookengine.tenant.Tenant;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "resources")
public class BookableResource {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @Column(nullable = false, length = 150)
    private String name;

    protected BookableResource() {}

    public BookableResource(Tenant tenant, String name) {
        this.id = UUID.randomUUID();   // allinea a come fa BusinessService
        this.tenant = tenant;
        this.name = name;
    }

    public UUID getId() { return id; }
    public Tenant getTenant() { return tenant; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}