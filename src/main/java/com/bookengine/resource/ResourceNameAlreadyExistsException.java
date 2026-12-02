// ResourceNameAlreadyExistsException.java
package com.bookengine.resource;

public class ResourceNameAlreadyExistsException extends RuntimeException {
    public ResourceNameAlreadyExistsException(String name) {
        super("A resource named '" + name + "' already exists for this tenant");
    }
}