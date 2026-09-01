package com.realestate.platform.integration;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/**
 * Base class for tests that hit the real realestate_test Postgres database
 * (never a mock, never H2/an in-memory substitute). Business tables are
 * truncated before each test so tests are independent; the RBAC seed data
 * from V2__seed_rbac.sql (roles/permissions/default users) is left intact.
 */
@SpringBootTest
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @BeforeEach
    void truncateBusinessTables() {
        jdbcTemplate.execute("TRUNCATE TABLE payments, installments, contracts, reservations, "
                + "maintenance_requests, documents, units, buildings, phases, real_estate_projects, "
                + "customers, brokers, audit_logs RESTART IDENTITY CASCADE");
    }
}
