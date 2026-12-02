// dto/UpdateResourceRequest.java
package com.bookengine.resource.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateResourceRequest(
    @NotBlank @Size(max = 150) String name
) {}