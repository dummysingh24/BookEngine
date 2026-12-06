package com.bookengine;

import com.bookengine.tenant.Tenant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.containers.PostgreSQLContainer;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;

import java.math.BigDecimal;
import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
class BusinessServiceControllerTests {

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
    void shouldCreateService() throws Exception {
        UUID tenantId = insertTestTenant();

        mockMvc.perform(post("/api/tenants/{tenantId}/services", tenantId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Personal Training",
                        "durationMinutes": 60,
                        "price": 45.00
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.tenantId").value(tenantId.toString()))
            .andExpect(jsonPath("$.name").value("Personal Training"))
            .andExpect(jsonPath("$.durationMinutes").value(60))
            .andExpect(jsonPath("$.price").value(45.00));
    }

    @Test
    void shouldRejectServiceWithInvalidData() throws Exception {
        UUID tenantId = insertTestTenant();

        mockMvc.perform(post("/api/tenants/{tenantId}/services", tenantId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "",
                        "durationMinutes": -10,
                        "price": -20.00
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.errors.name").exists())
            .andExpect(jsonPath("$.errors.durationMinutes").exists())
            .andExpect(jsonPath("$.errors.price").exists());
    }

    @Test
    void shouldReturn404WhenCreatingServiceForMissingTenant()
            throws Exception {

        UUID tenantId = UUID.randomUUID();

        mockMvc.perform(post("/api/tenants/{tenantId}/services", tenantId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Personal Training",
                        "durationMinutes": 60,
                        "price": 45.00
                    }
                    """))
            .andExpect(status().isNotFound());
    }

    // --------------------------------------------------
    // READ ALL
    // --------------------------------------------------

    @Test
    void shouldGetAllServicesForTenant() throws Exception {
        UUID tenantId = insertTestTenant();
        UUID serviceId = insertTestService(tenantId);

        mockMvc.perform(get("/api/tenants/{tenantId}/services", tenantId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].id", hasItem(serviceId.toString())));
    }

    @Test
    void shouldReturn404WhenListingServicesForMissingTenant()
            throws Exception {

        UUID tenantId = UUID.randomUUID();

        mockMvc.perform(get("/api/tenants/{tenantId}/services", tenantId))
            .andExpect(status().isNotFound());
    }

    // --------------------------------------------------
    // READ ONE
    // --------------------------------------------------

    @Test
    void shouldGetServiceById() throws Exception {
        UUID tenantId = insertTestTenant();
        UUID serviceId = insertTestService(tenantId);

        mockMvc.perform(
                get("/api/tenants/{tenantId}/services/{serviceId}",
                    tenantId, serviceId)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(serviceId.toString()))
            .andExpect(jsonPath("$.tenantId").value(tenantId.toString()))
            .andExpect(jsonPath("$.name").value("Test Service"))
            .andExpect(jsonPath("$.durationMinutes").value(60))
            .andExpect(jsonPath("$.price").value(30.00));
    }

    @Test
    void shouldReturn404WhenServiceDoesNotExist() throws Exception {
        UUID tenantId = insertTestTenant();
        UUID serviceId = UUID.randomUUID();

        mockMvc.perform(
                get("/api/tenants/{tenantId}/services/{serviceId}",
                    tenantId, serviceId)
            )
            .andExpect(status().isNotFound());
    }

    // --------------------------------------------------
    // UPDATE
    // --------------------------------------------------

    @Test
    void shouldUpdateService() throws Exception {
        UUID tenantId = insertTestTenant();
        UUID serviceId = insertTestService(tenantId);

        mockMvc.perform(
                put("/api/tenants/{tenantId}/services/{serviceId}",
                    tenantId, serviceId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                            "name": "Updated Service",
                            "durationMinutes": 90,
                            "price": 55.50
                        }
                        """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(serviceId.toString()))
            .andExpect(jsonPath("$.name").value("Updated Service"))
            .andExpect(jsonPath("$.durationMinutes").value(90))
            .andExpect(jsonPath("$.price").value(55.50));
    }

    @Test
    void shouldRejectServiceUpdateWithInvalidData() throws Exception {
        UUID tenantId = insertTestTenant();
        UUID serviceId = insertTestService(tenantId);

        mockMvc.perform(
                put("/api/tenants/{tenantId}/services/{serviceId}",
                    tenantId, serviceId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                            "name": "",
                            "durationMinutes": 0,
                            "price": -10.00
                        }
                        """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.errors.name").exists())
            .andExpect(jsonPath("$.errors.durationMinutes").exists())
            .andExpect(jsonPath("$.errors.price").exists());
    }

    // --------------------------------------------------
    // DELETE
    // --------------------------------------------------

    @Test
    void shouldDeleteService() throws Exception {
        UUID tenantId = insertTestTenant();
        UUID serviceId = insertTestService(tenantId);

        mockMvc.perform(
                delete("/api/tenants/{tenantId}/services/{serviceId}",
                    tenantId, serviceId)
            )
            .andExpect(status().isNoContent());

        // Verifichiamo che il servizio non esista più nel database.
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM services WHERE id = ?",
            Integer.class,
            serviceId
        );

        org.junit.jupiter.api.Assertions.assertEquals(0, count);
    }

    @Test
    void shouldReturn404WhenDeletingMissingService() throws Exception {
        UUID tenantId = insertTestTenant();
        UUID serviceId = UUID.randomUUID();

        mockMvc.perform(
                delete("/api/tenants/{tenantId}/services/{serviceId}",
                    tenantId, serviceId)
            )
            .andExpect(status().isNotFound());
    }

    // --------------------------------------------------
    // MULTI-TENANT ISOLATION
    // --------------------------------------------------

    @Test
    void shouldPreventAccessToAnotherTenantsService() throws Exception {
        UUID tenantA = insertTestTenant();
        UUID tenantB = insertTestTenant();

        // Il servizio appartiene esclusivamente al tenant A.
        UUID serviceId = insertTestService(tenantA);

        // Tenant B non può leggere il servizio.
        mockMvc.perform(
                get("/api/tenants/{tenantId}/services/{serviceId}",
                    tenantB, serviceId)
            )
            .andExpect(status().isNotFound());

        // Tenant B non può modificarlo.
        mockMvc.perform(
                put("/api/tenants/{tenantId}/services/{serviceId}",
                    tenantB, serviceId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                            "name": "Unauthorized Update",
                            "durationMinutes": 120,
                            "price": 100.00
                        }
                        """))
            .andExpect(status().isNotFound());

        // Tenant B non può cancellarlo.
        mockMvc.perform(
                delete("/api/tenants/{tenantId}/services/{serviceId}",
                    tenantB, serviceId)
            )
            .andExpect(status().isNotFound());

        // Il tenant A mantiene l'accesso e i dati originali.
        mockMvc.perform(
                get("/api/tenants/{tenantId}/services/{serviceId}",
                    tenantA, serviceId)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Test Service"));
    }

    // --------------------------------------------------
    // TEST DATA HELPERS
    // --------------------------------------------------

    private UUID insertTestTenant() {
        UUID tenantId = UUID.randomUUID();
        String slug = "tenant-" + tenantId;

        jdbcTemplate.update(
            """
            INSERT INTO tenants (id, name, slug)
            VALUES (?, ?, ?)
            """,
            tenantId,
            "Test Tenant",
            slug
        );

        return tenantId;
    }

    private UUID insertTestService(UUID tenantId) {
        UUID serviceId = UUID.randomUUID();

        jdbcTemplate.update(
            """
            INSERT INTO services (
                id,
                tenant_id,
                name,
                duration_minutes,
                price
            )
            VALUES (?, ?, ?, ?, ?)
            """,
            serviceId,
            tenantId,
            "Test Service",
            60,
            new BigDecimal("30.00")
        );

        return serviceId;
    }
}