
package com.bookengine.resource.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateResourceRequest(
    @NotBlank @Size(max = 150) String name
) {}