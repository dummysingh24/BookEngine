
package com.bookengine.tenant;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantService {

    private final TenantRepository tenantRepository;
    private final EntityManager entityManager;

    public TenantService(
            TenantRepository tenantRepository,
            EntityManager entityManager
    ) {
        this.tenantRepository = tenantRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public Tenant createTenant(String name, String slug) {

        if (tenantRepository.existsBySlug(slug)) {
            throw new TenantSlugAlreadyExistsException(slug);
        }

        Tenant tenant = new Tenant(name, slug);

        Tenant savedTenant = tenantRepository.saveAndFlush(tenant);

        entityManager.refresh(savedTenant);

        return savedTenant;
    }

    @Transactional(readOnly = true)
    public List<Tenant> getAllTenants() {
        return tenantRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Tenant getTenantById(UUID id) {
        return tenantRepository.findById(id)
            .orElseThrow(() -> new TenantNotFoundException(id));
    }

    @Transactional
    public Tenant updateTenant(UUID id, String name, String slug) {

        Tenant tenant = tenantRepository.findById(id)
            .orElseThrow(() -> new TenantNotFoundException(id));

        if (tenantRepository.existsBySlugAndIdNot(slug, id)) {
            throw new TenantSlugAlreadyExistsException(slug);
        }

        tenant.updateDetails(name, slug);

        tenantRepository.flush();

        entityManager.refresh(tenant);

        return tenant;
    }

    @Transactional
    public void deleteTenant(UUID id) {

        Tenant tenant = tenantRepository.findById(id)
            .orElseThrow(() -> new TenantNotFoundException(id));

        tenantRepository.delete(tenant);
    }
}
