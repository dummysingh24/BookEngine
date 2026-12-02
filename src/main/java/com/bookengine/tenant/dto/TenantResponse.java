package com.bookengine.tenant.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TenantResponse(
    UUID id,
    String name,
    String slug,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {}