package com.bookengine.tenant;

public class TenantSlugAlreadyExistsException extends RuntimeException {

    public TenantSlugAlreadyExistsException(String slug) {
        super("A tenant with slug '" + slug + "' already exists");
    }
}