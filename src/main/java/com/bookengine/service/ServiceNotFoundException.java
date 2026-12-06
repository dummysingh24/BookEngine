package com.bookengine.service;

import java.util.UUID;

public class ServiceNotFoundException extends RuntimeException {

    public ServiceNotFoundException(UUID id) {
        super("Service with id '" + id + "' not found");
    }
}