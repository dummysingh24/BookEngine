
package com.bookengine.tenant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bookengine.tenant.dto.CreateTenantRequest;
import com.bookengine.tenant.dto.TenantResponse;
import com.bookengine.tenant.dto.UpdateTenantRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tenants")
@Tag(
    name = "Tenants",
    description = "Operations for managing business tenants"
)
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    @PostMapping
    @Operation(
        summary = "Create a tenant",
        description = "Creates a new tenant with a unique slug."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Tenant created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "409", description = "A tenant with this slug already exists")
    })
    public ResponseEntity<TenantResponse> createTenant(
            @Valid @RequestBody CreateTenantRequest request
    ) {

        Tenant tenant = tenantService.createTenant(
            request.name(),
            request.slug()
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(toResponse(tenant));
    }

    @GetMapping
    @Operation(
        summary = "Get all tenants",
        description = "Returns all registered tenants."
    )
    @ApiResponse(responseCode = "200", description = "Tenants retrieved successfully")
    public ResponseEntity<List<TenantResponse>> getAllTenants() {

        List<TenantResponse> response = tenantService.getAllTenants()
            .stream()
            .map(this::toResponse)
            .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get a tenant",
        description = "Retrieves a tenant using its UUID."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Tenant found"),
        @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<TenantResponse> getTenantById(
            @Parameter(description = "UUID of the tenant")
            @PathVariable UUID id
    ) {
        Tenant tenant = tenantService.getTenantById(id);

        return ResponseEntity.ok(toResponse(tenant));
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Update a tenant",
        description = "Updates the name and slug of an existing tenant."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Tenant updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "404", description = "Tenant not found"),
        @ApiResponse(responseCode = "409", description = "The requested slug is already in use")
    })
    public ResponseEntity<TenantResponse> updateTenant(
            @Parameter(description = "UUID of the tenant to update")
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTenantRequest request
    ) {
        Tenant tenant = tenantService.updateTenant(
            id,
            request.name(),
            request.slug()
        );

        return ResponseEntity.ok(toResponse(tenant));
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete a tenant",
        description = "Deletes a tenant if it has no associated services."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Tenant deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Tenant not found"),
        @ApiResponse(responseCode = "409", description = "Tenant cannot be deleted because it has associated services")
    })
    public ResponseEntity<Void> deleteTenant(
            @Parameter(description = "UUID of the tenant to delete")
            @PathVariable UUID id
    ) {
        tenantService.deleteTenant(id);

        return ResponseEntity.noContent().build();
    }

    private TenantResponse toResponse(Tenant tenant) {
        return new TenantResponse(
            tenant.getId(),
            tenant.getName(),
            tenant.getSlug(),
            tenant.getCreatedAt(),
            tenant.getUpdatedAt()
        );
    }
}
