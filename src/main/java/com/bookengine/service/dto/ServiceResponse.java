
package com.bookengine.service.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ServiceResponse(
    UUID id,
    UUID tenantId,
    String name,
    Integer durationMinutes,
    BigDecimal price
) {}
