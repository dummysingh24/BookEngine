
package com.bookengine.service;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

public interface BusinessServiceRepository
        extends JpaRepository<BusinessService, UUID> {

    List<BusinessService> findAllByTenantId(UUID tenantId);

    Optional<BusinessService> findByIdAndTenantId(
    UUID id,
    UUID tenantId
    );
}
