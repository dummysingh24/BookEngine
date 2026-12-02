
package com.bookengine.service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateServiceRequest(

    @NotBlank(message = "Service name is required")
    @Size(max = 150, message = "Service name cannot exceed 150 characters")
    String name,

    @NotNull(message = "Duration is required")
    @Positive(message = "Duration must be greater than zero")
    Integer durationMinutes,

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.00", message = "Price cannot be negative")
    BigDecimal price

) {}
