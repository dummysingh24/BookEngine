// dto/ResourceResponse.java
package com.bookengine.resource.dto;

import java.util.UUID;

public record ResourceResponse(UUID id, UUID tenantId, String name) {}