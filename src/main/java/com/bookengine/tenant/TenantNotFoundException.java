package com.bookengine.tenant;

import java.util.UUID;

public class TenantNotFoundException extends RuntimeException {

    public TenantNotFoundException(UUID id) {
        super("Tenant with id '" + id + "' not found");
    }
}