
package com.bookengine.service;

import com.bookengine.tenant.Tenant;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "services")
public class BusinessService {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "tenant_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_services_tenant")
    )
    private Tenant tenant;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    protected BusinessService() {
        // Required by JPA
    }

    public BusinessService(
            Tenant tenant,
            String name,
            Integer durationMinutes,
            BigDecimal price
    ) {
        this.id = UUID.randomUUID();
        this.tenant = tenant;
        this.name = name;
        this.durationMinutes = durationMinutes;
        this.price = price;
    }

    public UUID getId() {
        return id;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public String getName() {
        return name;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void updateDetails(
            String name,
            Integer durationMinutes,
            BigDecimal price
    ) {
        this.name = name;
        this.durationMinutes = durationMinutes;
        this.price = price;
    }
}
