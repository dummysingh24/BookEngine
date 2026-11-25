
package com.bookengine;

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

@SpringBootTest
@Testcontainers
class BookengineApplicationTests {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:18.7");

    @Autowired
    private JdbcTemplate jdbcTemplate;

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
}
