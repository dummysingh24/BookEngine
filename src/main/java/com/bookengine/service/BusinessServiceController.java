
package com.bookengine.service;

import com.bookengine.service.dto.CreateServiceRequest;
import com.bookengine.service.dto.UpdateServiceRequest;
import com.bookengine.service.dto.ServiceResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tenants/{tenantId}/services")
@Tag(
    name = "Services",
    description = "Operations for managing services belonging to a tenant"
)
public class BusinessServiceController {

    private final BusinessServiceManager serviceManager;

    public BusinessServiceController(
            BusinessServiceManager serviceManager
    ) {
        this.serviceManager = serviceManager;
    }

    @PostMapping
    @Operation(
        summary = "Create a service",
        description = "Creates a new service associated with the specified tenant."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Service created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<ServiceResponse> createService(
            @Parameter(description = "UUID of the tenant that owns the service")
            @PathVariable UUID tenantId,
            @Valid @RequestBody CreateServiceRequest request
    ) {
        BusinessService service = serviceManager.createService(
            tenantId,
            request.name(),
            request.durationMinutes(),
            request.price()
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(toResponse(service));
    }

    @GetMapping
    @Operation(
        summary = "Get all services",
        description = "Returns all services belonging to the specified tenant."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Services retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<List<ServiceResponse>> getAllServices(
            @Parameter(description = "UUID of the tenant")
            @PathVariable UUID tenantId
    ) {
        List<ServiceResponse> response = serviceManager
            .getAllServices(tenantId)
            .stream()
            .map(this::toResponse)
            .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{serviceId}")
    @Operation(
        summary = "Get a service",
        description = "Retrieves a service belonging to the specified tenant."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Service found"),
        @ApiResponse(responseCode = "404", description = "Tenant or service not found")
    })
    public ResponseEntity<ServiceResponse> getServiceById(
            @Parameter(description = "UUID of the tenant")
            @PathVariable UUID tenantId,
            @Parameter(description = "UUID of the service")
            @PathVariable UUID serviceId
    ) {
        BusinessService service = serviceManager.getServiceById(
            tenantId,
            serviceId
        );

        return ResponseEntity.ok(toResponse(service));
    }

    @PutMapping("/{serviceId}")
    @Operation(
        summary = "Update a service",
        description = "Updates a service belonging to the specified tenant."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Service updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "404", description = "Tenant or service not found")
    })
    public ResponseEntity<ServiceResponse> updateService(
            @Parameter(description = "UUID of the tenant")
            @PathVariable UUID tenantId,
            @Parameter(description = "UUID of the service to update")
            @PathVariable UUID serviceId,
            @Valid @RequestBody UpdateServiceRequest request
    ) {
        BusinessService service = serviceManager.updateService(
            tenantId,
            serviceId,
            request.name(),
            request.durationMinutes(),
            request.price()
        );

        return ResponseEntity.ok(toResponse(service));
    }

    @DeleteMapping("/{serviceId}")
    @Operation(
        summary = "Delete a service",
        description = "Deletes a service belonging to the specified tenant."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Service deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Tenant or service not found")
    })
    public ResponseEntity<Void> deleteService(
            @Parameter(description = "UUID of the tenant")
            @PathVariable UUID tenantId,
            @Parameter(description = "UUID of the service to delete")
            @PathVariable UUID serviceId
    ) {
        serviceManager.deleteService(tenantId, serviceId);

        return ResponseEntity.noContent().build();
    }

    private ServiceResponse toResponse(BusinessService service) {
        return new ServiceResponse(
            service.getId(),
            service.getTenant().getId(),
            service.getName(),
            service.getDurationMinutes(),
            service.getPrice()
        );
    }
}
