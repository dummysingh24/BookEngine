package com.bookengine.resource;

import com.bookengine.tenant.Tenant;
import com.bookengine.tenant.TenantNotFoundException;
import com.bookengine.tenant.TenantRepository;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class BookableResourceManager {

    private final BookableResourceRepository resourceRepository;
    private final TenantRepository tenantRepository;

    public BookableResourceManager(BookableResourceRepository resourceRepository,
                                   TenantRepository tenantRepository) {
        this.resourceRepository = resourceRepository;
        this.tenantRepository = tenantRepository;
    }

    @Transactional
    public BookableResource createResource(UUID tenantId, String name) {
        Tenant tenant = tenantRepository.findById(tenantId)
            .orElseThrow(() -> new TenantNotFoundException(tenantId)); // adatta al costruttore reale

        if (resourceRepository.existsByTenantIdAndNameIgnoreCase(tenantId, name)) {
            throw new ResourceNameAlreadyExistsException(name);
        }
        return resourceRepository.save(new BookableResource(tenant, name));
    }

    @Transactional(readOnly = true)
    public List<BookableResource> getAllResources(UUID tenantId) {
        if (!tenantRepository.existsById(tenantId)) {
            throw new TenantNotFoundException(tenantId);
        }
        return resourceRepository.findByTenantId(tenantId);
    }

    @Transactional(readOnly = true)
    public BookableResource getResourceById(UUID tenantId, UUID resourceId) {
        return findOrThrow(tenantId, resourceId);
    }

    @Transactional
    public BookableResource updateResource(UUID tenantId, UUID resourceId, String name) {
        BookableResource resource = findOrThrow(tenantId, resourceId);
        if (!resource.getName().equalsIgnoreCase(name)
                && resourceRepository.existsByTenantIdAndNameIgnoreCase(tenantId, name)) {
            throw new ResourceNameAlreadyExistsException(name);
        }
        resource.setName(name);
        return resource;
    }

    @Transactional
    public void deleteResource(UUID tenantId, UUID resourceId) {
        resourceRepository.delete(findOrThrow(tenantId, resourceId));
    }

    private BookableResource findOrThrow(UUID tenantId, UUID resourceId) {
        return resourceRepository.findByIdAndTenantId(resourceId, tenantId)
            .orElseThrow(() -> new ResourceNotFoundException(resourceId));
    }
}