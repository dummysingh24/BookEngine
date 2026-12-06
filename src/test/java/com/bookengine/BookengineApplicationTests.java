
package com.bookengine;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;



@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
class BookengineApplicationTests {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:18.7");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
        private MockMvc mockMvc;

    @Test
    void shouldCreateAndReadTenant() {

        // 1. Verifichiamo che Flyway abbia creato la tabella
        Boolean tableExists = jdbcTemplate.queryForObject(
                "SELECT to_regclass('public.tenants') IS NOT NULL",
                Boolean.class
        );

        assertTrue(tableExists);

        // 2. Prepariamo un tenant di prova
        UUID id = UUID.randomUUID();
        String name = "Test Studio";
        String slug = "test-" + id;

        // 3. Inseriamo il tenant nel database
        jdbcTemplate.update(
                "INSERT INTO tenants (id, name, slug) VALUES (?, ?, ?)",
                id, name, slug
        );

        // 4. Leggiamo nuovamente i dati
        String savedName = jdbcTemplate.queryForObject(
                "SELECT name FROM tenants WHERE id = ?",
                String.class,
                id
        );

        String savedSlug = jdbcTemplate.queryForObject(
                "SELECT slug FROM tenants WHERE id = ?",
                String.class,
                id
        );

        // 5. Verifichiamo che i dati siano corretti
        assertEquals(name, savedName);
        assertEquals(slug, savedSlug);
    }

    @Test
        void shouldCreateTenantThroughApi() throws Exception {

        mockMvc.perform(post("/api/tenants")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "name": "Studio Test",
                        "slug": "studio-test"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Studio Test"))
                .andExpect(jsonPath("$.slug").value("studio-test"))
                .andExpect(jsonPath("$.id").exists());
        }

        @Test
        void shouldRejectTenantWithInvalidData() throws Exception {

        mockMvc.perform(post("/api/tenants")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "name": "",
                        "slug": ""
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.slug").exists());
        }

        @Test
        void shouldGetAllTenants() throws Exception {
        UUID id = insertTestTenant();

        String slug = jdbcTemplate.queryForObject(
                "SELECT slug FROM tenants WHERE id = ?",
                String.class,
                id
        );

        mockMvc.perform(get("/api/tenants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].slug", hasItem(slug)));
        }

        @Test
        void shouldGetTenantById() throws Exception {
        UUID id = insertTestTenant();

        mockMvc.perform(get("/api/tenants/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Test Studio"));
        }

        @Test
        void shouldReturn404WhenTenantDoesNotExist() throws Exception {
        UUID unknownId = UUID.randomUUID();

        mockMvc.perform(get("/api/tenants/{id}", unknownId))
                .andExpect(status().isNotFound());
        }

        @Test
        void shouldUpdateTenant() throws Exception {
        UUID id = insertTestTenant();

        mockMvc.perform(put("/api/tenants/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "name": "Studio Aggiornato",
                        "slug": "studio-aggiornato"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Studio Aggiornato"))
                .andExpect(jsonPath("$.slug").value("studio-aggiornato"));
        }

        @Test
        void shouldRejectTenantUpdateWithInvalidData() throws Exception {
        UUID id = insertTestTenant();

        mockMvc.perform(put("/api/tenants/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "name": "",
                        "slug": ""
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.slug").exists());
        }

        @Test
        void shouldDeleteTenant() throws Exception {
        UUID id = insertTestTenant();

        mockMvc.perform(delete("/api/tenants/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/tenants/{id}", id))
                .andExpect(status().isNotFound());
        }

        private UUID insertTestTenant() {
        UUID id = UUID.randomUUID();

        jdbcTemplate.update(
                "INSERT INTO tenants (id, name, slug) VALUES (?, ?, ?)",
                id,
                "Test Studio",
                "test-" + id
        );

        return id;
        }

        @Test
        void shouldRejectDeletingTenantWithExistingServices() throws Exception {
        UUID tenantId = UUID.randomUUID();
        UUID serviceId = UUID.randomUUID();

        jdbcTemplate.update(
                """
                INSERT INTO tenants (id, name, slug)
                VALUES (?, ?, ?)
                """,
                tenantId,
                "Tenant with services",
                "tenant-" + tenantId
        );

        jdbcTemplate.update(
                """
                INSERT INTO services (
                id, tenant_id, name, duration_minutes, price
                )
                VALUES (?, ?, ?, ?, ?)
                """,
                serviceId,
                tenantId,
                "Consultation",
                60,
                new BigDecimal("50.00")
        );

        mockMvc.perform(delete("/api/tenants/{id}", tenantId))
                .andExpect(status().isConflict());

        // Il tenant deve essere ancora presente.
        mockMvc.perform(get("/api/tenants/{id}", tenantId))
                .andExpect(status().isOk());
        }
}
