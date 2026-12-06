
package com.bookengine.service;

import com.bookengine.tenant.Tenant;
import com.bookengine.tenant.TenantNotFoundException;
import com.bookengine.tenant.TenantRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class BusinessServiceManager {

    private final BusinessServiceRepository serviceRepository;
    private final TenantRepository tenantRepository;

    public BusinessServiceManager(
            BusinessServiceRepository serviceRepository,
            TenantRepository tenantRepository
    ) {
        this.serviceRepository = serviceRepository;
        this.tenantRepository = tenantRepository;
    }

    // CREATE
    @Transactional
    public BusinessService createService(
            UUID tenantId,
            String name,
            Integer durationMinutes,
            BigDecimal price
    ) {
        Tenant tenant = tenantRepository.findById(tenantId)
            .orElseThrow(() -> new TenantNotFoundException(tenantId));

        BusinessService service = new BusinessService(
            tenant,
            name,
            durationMinutes,
            price
        );

        return serviceRepository.save(service);
    }

    // READ ALL
    @Transactional(readOnly = true)
    public List<BusinessService> getAllServices(UUID tenantId) {
        if (!tenantRepository.existsById(tenantId)) {
            throw new TenantNotFoundException(tenantId);
        }

        return serviceRepository.findAllByTenantId(tenantId);
    }

    // READ ONE
    @Transactional(readOnly = true)
    public BusinessService getServiceById(
            UUID tenantId,
            UUID serviceId
    ) {
        return serviceRepository
            .findByIdAndTenantId(serviceId, tenantId)
            .orElseThrow(() -> new ServiceNotFoundException(serviceId));
    }

    // UPDATE
    @Transactional
    public BusinessService updateService(
            UUID tenantId,
            UUID serviceId,
            String name,
            Integer durationMinutes,
            BigDecimal price
    ) {
        BusinessService service = serviceRepository
            .findByIdAndTenantId(serviceId, tenantId)
            .orElseThrow(() -> new ServiceNotFoundException(serviceId));

        service.updateDetails(name, durationMinutes, price);

        return service;
    }

    // DELETE
    @Transactional
    public void deleteService(UUID tenantId, UUID serviceId) {
        BusinessService service = serviceRepository
            .findByIdAndTenantId(serviceId, tenantId)
            .orElseThrow(() -> new ServiceNotFoundException(serviceId));

        serviceRepository.delete(service);
    }
}
