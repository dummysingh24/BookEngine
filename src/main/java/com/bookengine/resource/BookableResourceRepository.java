package com.bookengine.resource;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

public interface BookableResourceRepository extends JpaRepository<BookableResource, UUID> {
    List<BookableResource> findByTenantId(UUID tenantId);
    Optional<BookableResource> findByIdAndTenantId(UUID id, UUID tenantId);
    boolean existsByTenantIdAndNameIgnoreCase(UUID tenantId, String name);
}