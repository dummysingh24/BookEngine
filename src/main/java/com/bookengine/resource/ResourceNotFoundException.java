// ResourceNotFoundException.java
package com.bookengine.resource;

import java.util.UUID;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(UUID id) {
        super("Resource not found: " + id);
    }
}