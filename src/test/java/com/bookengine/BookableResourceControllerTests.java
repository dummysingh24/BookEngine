package com.bookengine;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.containers.PostgreSQLContainer;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;

import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
class BookableResourceControllerTests {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
        new PostgreSQLContainer<>("postgres:18.7");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // --------------------------------------------------
    // CREATE
    // --------------------------------------------------

    @Test
    void shouldCreateResource() throws Exception {
        UUID tenantId = insertTestTenant();

        mockMvc.perform(post("/api/tenants/{tenantId}/resources", tenantId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "name": "Sala 1" }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.tenantId").value(tenantId.toString()))
            .andExpect(jsonPath("$.name").value("Sala 1"));
    }

    @Test
    void shouldReturn400WhenNameIsBlank() throws Exception {
        UUID tenantId = insertTestTenant();

        expectProblem(
            mockMvc.perform(post("/api/tenants/{tenantId}/resources", tenantId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "name": "" }
                    """)),
            400)
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void shouldReturn400WhenJsonIsMalformed() throws Exception {
        UUID tenantId = insertTestTenant();

        expectProblem(
            mockMvc.perform(post("/api/tenants/{tenantId}/resources", tenantId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ not json")),
            400);
    }

    @Test
    void shouldReturn404WhenCreatingResourceForMissingTenant() throws Exception {
        expectProblem(
            mockMvc.perform(post("/api/tenants/{tenantId}/resources", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "name": "Sala 1" }
                    """)),
            404)
            .andExpect(jsonPath("$.title").value("Not Found"));
    }

    @Test
    void shouldReturn409WhenResourceNameAlreadyExists() throws Exception {
        UUID tenantId = insertTestTenant();
        insertTestResource(tenantId, "Sala 1");

        expectProblem(
            mockMvc.perform(post("/api/tenants/{tenantId}/resources", tenantId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "name": "Sala 1" }
                    """)),
            409)
            .andExpect(jsonPath("$.title").value("Conflict"));
    }

    @Test
    void shouldAllowSameResourceNameInDifferentTenants() throws Exception {
        UUID tenantA = insertTestTenant();
        UUID tenantB = insertTestTenant();
        insertTestResource(tenantA, "Sala 1");

        mockMvc.perform(post("/api/tenants/{tenantId}/resources", tenantB)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "name": "Sala 1" }
                    """))
            .andExpect(status().isCreated());
    }

    // --------------------------------------------------
    // READ ALL
    // --------------------------------------------------

    @Test
    void shouldGetAllResourcesForTenant() throws Exception {
        UUID tenantId = insertTestTenant();
        UUID resourceId = insertTestResource(tenantId, "Sala 1");

        mockMvc.perform(get("/api/tenants/{tenantId}/resources", tenantId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].id", hasItem(resourceId.toString())));
    }

    @Test
    void shouldReturn404WhenListingResourcesForMissingTenant() throws Exception {
        expectProblem(
            mockMvc.perform(get("/api/tenants/{tenantId}/resources", UUID.randomUUID())),
            404);
    }

    // --------------------------------------------------
    // READ ONE
    // --------------------------------------------------

    @Test
    void shouldGetResourceById() throws Exception {
        UUID tenantId = insertTestTenant();
        UUID resourceId = insertTestResource(tenantId, "Sala 1");

        mockMvc.perform(get("/api/tenants/{tenantId}/resources/{resourceId}",
                    tenantId, resourceId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(resourceId.toString()))
            .andExpect(jsonPath("$.tenantId").value(tenantId.toString()))
            .andExpect(jsonPath("$.name").value("Sala 1"));
    }

    @Test
    void shouldReturn404WhenResourceDoesNotExist() throws Exception {
        UUID tenantId = insertTestTenant();

        expectProblem(
            mockMvc.perform(get("/api/tenants/{tenantId}/resources/{resourceId}",
                    tenantId, UUID.randomUUID())),
            404)
            .andExpect(jsonPath("$.title").value("Not Found"))
            .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.startsWith("Resource not found")));
    }

    @Test
    void shouldReturn400WhenResourceIdIsNotAUuid() throws Exception {
        UUID tenantId = insertTestTenant();

        expectProblem(
            mockMvc.perform(get("/api/tenants/{tenantId}/resources/not-a-uuid", tenantId)),
            400);
    }

    // --------------------------------------------------
    // UPDATE
    // --------------------------------------------------

    @Test
    void shouldUpdateResource() throws Exception {
        UUID tenantId = insertTestTenant();
        UUID resourceId = insertTestResource(tenantId, "Sala 1");

        mockMvc.perform(put("/api/tenants/{tenantId}/resources/{resourceId}",
                    tenantId, resourceId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    { "name": "Sala Grande" }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(resourceId.toString()))
            .andExpect(jsonPath("$.name").value("Sala Grande"));
    }

    @Test
    void shouldReturn400WhenUpdatingWithInvalidData() throws Exception {
        UUID tenantId = insertTestTenant();
        UUID resourceId = insertTestResource(tenantId, "Sala 1");

        expectProblem(
            mockMvc.perform(put("/api/tenants/{tenantId}/resources/{resourceId}",
                        tenantId, resourceId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        { "name": "" }
                        """)),
            400)
            .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void shouldReturn409WhenUpdatingToExistingName() throws Exception {
        UUID tenantId = insertTestTenant();
        insertTestResource(tenantId, "Sala 1");
        UUID otherId = insertTestResource(tenantId, "Sala 2");

        expectProblem(
            mockMvc.perform(put("/api/tenants/{tenantId}/resources/{resourceId}",
                        tenantId, otherId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        { "name": "Sala 1" }
                        """)),
            409);
    }

    // --------------------------------------------------
    // DELETE
    // --------------------------------------------------

    @Test
    void shouldDeleteResource() throws Exception {
        UUID tenantId = insertTestTenant();
        UUID resourceId = insertTestResource(tenantId, "Sala 1");

        mockMvc.perform(delete("/api/tenants/{tenantId}/resources/{resourceId}",
                    tenantId, resourceId))
            .andExpect(status().isNoContent());

        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM resources WHERE id = ?",
            Integer.class,
            resourceId
        );

        assertEquals(0, count);
    }

    @Test
    void shouldReturn404WhenDeletingMissingResource() throws Exception {
        UUID tenantId = insertTestTenant();

        expectProblem(
            mockMvc.perform(delete("/api/tenants/{tenantId}/resources/{resourceId}",
                    tenantId, UUID.randomUUID())),
            404);
    }

    // --------------------------------------------------
    // MULTI-TENANT ISOLATION
    // --------------------------------------------------

    @Test
    void shouldPreventAccessToAnotherTenantsResource() throws Exception {
        UUID tenantA = insertTestTenant();
        UUID tenantB = insertTestTenant();
        UUID resourceId = insertTestResource(tenantA, "Sala 1");

        expectProblem(
            mockMvc.perform(get("/api/tenants/{tenantId}/resources/{resourceId}",
                    tenantB, resourceId)),
            404);

        expectProblem(
            mockMvc.perform(put("/api/tenants/{tenantId}/resources/{resourceId}",
                        tenantB, resourceId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        { "name": "Unauthorized Update" }
                        """)),
            404);

        expectProblem(
            mockMvc.perform(delete("/api/tenants/{tenantId}/resources/{resourceId}",
                    tenantB, resourceId)),
            404);

        mockMvc.perform(get("/api/tenants/{tenantId}/resources/{resourceId}",
                    tenantA, resourceId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Sala 1"));
    }

    // --------------------------------------------------
    // HELPERS
    // --------------------------------------------------

    /** Verifica la forma comune a tutti gli errori (RFC 9457 ProblemDetail). */
    private ResultActions expectProblem(ResultActions result, int status) throws Exception {
        return result
            .andExpect(status().is(status))
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.title").exists())
            .andExpect(jsonPath("$.status").value(status))
            .andExpect(jsonPath("$.detail").exists());
    }

    private UUID insertTestTenant() {
        UUID tenantId = UUID.randomUUID();

        jdbcTemplate.update(
            """
            INSERT INTO tenants (id, name, slug)
            VALUES (?, ?, ?)
            """,
            tenantId,
            "Test Tenant",
            "tenant-" + tenantId
        );

        return tenantId;
    }

    private UUID insertTestResource(UUID tenantId, String name) {
        UUID resourceId = UUID.randomUUID();

        jdbcTemplate.update(
            """
            INSERT INTO resources (id, tenant_id, name)
            VALUES (?, ?, ?)
            """,
            resourceId,
            tenantId,
            name
        );

        return resourceId;
    }
}