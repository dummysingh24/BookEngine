package com.bookengine.resource;

import com.bookengine.resource.dto.CreateResourceRequest;
import com.bookengine.resource.dto.UpdateResourceRequest;
import com.bookengine.resource.dto.ResourceResponse;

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
@RequestMapping("/api/tenants/{tenantId}/resources")
@Tag(name = "Resources", description = "Operations for managing resources belonging to a tenant")
public class BookableResourceController {

    private final BookableResourceManager resourceManager;

    public BookableResourceController(BookableResourceManager resourceManager) {
        this.resourceManager = resourceManager;
    }

    @PostMapping
    @Operation(summary = "Create a resource",
               description = "Creates a new resource associated with the specified tenant.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Resource created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "404", description = "Tenant not found"),
        @ApiResponse(responseCode = "409", description = "Resource name already exists")
    })
    public ResponseEntity<ResourceResponse> createResource(
            @Parameter(description = "UUID of the tenant that owns the resource")
            @PathVariable UUID tenantId,
            @Valid @RequestBody CreateResourceRequest request
    ) {
        BookableResource resource = resourceManager.createResource(tenantId, request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(resource));
    }

    @GetMapping
    @Operation(summary = "Get all resources",
               description = "Returns all resources belonging to the specified tenant.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Resources retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<List<ResourceResponse>> getAllResources(
            @Parameter(description = "UUID of the tenant") @PathVariable UUID tenantId
    ) {
        return ResponseEntity.ok(
            resourceManager.getAllResources(tenantId).stream().map(this::toResponse).toList());
    }

    @GetMapping("/{resourceId}")
    @Operation(summary = "Get a resource",
               description = "Retrieves a resource belonging to the specified tenant.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Resource found"),
        @ApiResponse(responseCode = "404", description = "Tenant or resource not found")
    })
    public ResponseEntity<ResourceResponse> getResourceById(
            @Parameter(description = "UUID of the tenant") @PathVariable UUID tenantId,
            @Parameter(description = "UUID of the resource") @PathVariable UUID resourceId
    ) {
        return ResponseEntity.ok(toResponse(resourceManager.getResourceById(tenantId, resourceId)));
    }

    @PutMapping("/{resourceId}")
    @Operation(summary = "Update a resource",
               description = "Updates a resource belonging to the specified tenant.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Resource updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "404", description = "Tenant or resource not found"),
        @ApiResponse(responseCode = "409", description = "Resource name already exists")
    })
    public ResponseEntity<ResourceResponse> updateResource(
            @Parameter(description = "UUID of the tenant") @PathVariable UUID tenantId,
            @Parameter(description = "UUID of the resource to update") @PathVariable UUID resourceId,
            @Valid @RequestBody UpdateResourceRequest request
    ) {
        return ResponseEntity.ok(
            toResponse(resourceManager.updateResource(tenantId, resourceId, request.name())));
    }

    @DeleteMapping("/{resourceId}")
    @Operation(summary = "Delete a resource",
               description = "Deletes a resource belonging to the specified tenant.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Resource deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Tenant or resource not found")
    })
    public ResponseEntity<Void> deleteResource(
            @Parameter(description = "UUID of the tenant") @PathVariable UUID tenantId,
            @Parameter(description = "UUID of the resource to delete") @PathVariable UUID resourceId
    ) {
        resourceManager.deleteResource(tenantId, resourceId);
        return ResponseEntity.noContent().build();
    }

    private ResourceResponse toResponse(BookableResource resource) {
        return new ResourceResponse(resource.getId(), resource.getTenant().getId(), resource.getName());
    }
}