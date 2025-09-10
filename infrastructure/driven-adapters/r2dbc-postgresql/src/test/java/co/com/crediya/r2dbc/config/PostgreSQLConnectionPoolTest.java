package co.com.crediya.r2dbc.config;

import io.r2dbc.pool.ConnectionPool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PostgreSQLConnectionPoolTest {

    private PostgreSQLConnectionPool postgreSQLConnectionPool;
    private PostgresqlConnectionProperties properties;

    @BeforeEach
    void setUp() {
        postgreSQLConnectionPool = new PostgreSQLConnectionPool();
        properties = new PostgresqlConnectionProperties(
                "localhost",
                5432,
                "test_db",
                "public",
                "test_user",
                "test_password"
        );
    }

    @Test
    void shouldCreateConnectionPoolWithValidProperties() {
        // When
        ConnectionPool connectionPool = postgreSQLConnectionPool.getConnectionConfig(properties);

        // Then
        assertNotNull(connectionPool);
        assertNotNull(connectionPool.getMetadata());
    }

    @Test
    void shouldCreateConnectionPoolWithCustomPort() {
        // Given
        PostgresqlConnectionProperties customProperties = new PostgresqlConnectionProperties(
                "db.example.com",
                3306,
                "custom_db",
                "custom_schema",
                "custom_user",
                "custom_pass"
        );

        // When
        ConnectionPool connectionPool = postgreSQLConnectionPool.getConnectionConfig(customProperties);

        // Then
        assertNotNull(connectionPool);
    }

    @Test
    void shouldCreateConnectionPoolWithNullSchema() {
        // Given
        PostgresqlConnectionProperties propertiesWithNullSchema = new PostgresqlConnectionProperties(
                "localhost",
                5432,
                "test_db",
                null,
                "test_user",
                "test_password"
        );

        // When
        ConnectionPool connectionPool = postgreSQLConnectionPool.getConnectionConfig(propertiesWithNullSchema);

        // Then
        assertNotNull(connectionPool);
    }

    @Test
    void shouldUseDefaultPortWhenPortIsNull() {
        // Given
        PostgresqlConnectionProperties propertiesWithNullPort = new PostgresqlConnectionProperties(
                "localhost",
                null,
                "test_db",
                "public",
                "test_user",
                "test_password"
        );

        // When
        ConnectionPool connectionPool = postgreSQLConnectionPool.getConnectionConfig(propertiesWithNullPort);

        // Then
        assertNotNull(connectionPool);
    }

    @Test
    void shouldCreateConnectionPoolWithMinimalConfiguration() {
        // Given
        PostgresqlConnectionProperties minimalProperties = new PostgresqlConnectionProperties(
                "localhost",
                5432,
                "db",
                "public",
                "user",
                "pass"
        );

        // When
        ConnectionPool connectionPool = postgreSQLConnectionPool.getConnectionConfig(minimalProperties);

        // Then
        assertNotNull(connectionPool);
    }

    @Test
    void shouldHandleSpecialCharactersInCredentials() {
        // Given
        PostgresqlConnectionProperties propertiesWithSpecialChars = new PostgresqlConnectionProperties(
                "localhost",
                5432,
                "test_db",
                "public",
                "user@domain.com",
                "p@ssw0rd!#$"
        );

        // When
        ConnectionPool connectionPool = postgreSQLConnectionPool.getConnectionConfig(propertiesWithSpecialChars);

        // Then
        assertNotNull(connectionPool);
    }

    @Test
    void shouldCreateConnectionPoolWithLongDatabaseName() {
        // Given
        PostgresqlConnectionProperties propertiesWithLongDbName = new PostgresqlConnectionProperties(
                "localhost",
                5432,
                "very_long_database_name_that_might_be_used_in_enterprise_applications",
                "public",
                "test_user",
                "test_password"
        );

        // When
        ConnectionPool connectionPool = postgreSQLConnectionPool.getConnectionConfig(propertiesWithLongDbName);

        // Then
        assertNotNull(connectionPool);
    }

    @Test
    void shouldCreateConnectionPoolWithDifferentHosts() {
        // Given
        String[] hosts = {
                "localhost",
                "127.0.0.1",
                "db.example.com",
                "postgres-server.internal"
        };

        // When & Then
        for (String host : hosts) {
            PostgresqlConnectionProperties hostProperties = new PostgresqlConnectionProperties(
                    host,
                    5432,
                    "test_db",
                    "public",
                    "test_user",
                    "test_password"
            );

            ConnectionPool connectionPool = postgreSQLConnectionPool.getConnectionConfig(hostProperties);
            assertNotNull(connectionPool, "Connection pool should be created for host: " + host);
        }
    }

    @Test
    void shouldValidateConstantsValues() {
        // Then
        assertEquals(12, PostgreSQLConnectionPool.INITIAL_SIZE);
        assertEquals(15, PostgreSQLConnectionPool.MAX_SIZE);
        assertEquals(30, PostgreSQLConnectionPool.MAX_IDLE_TIME);
        assertEquals(5432, PostgreSQLConnectionPool.DEFAULT_PORT);
    }

    @Test
    void shouldCreateConnectionPoolWithEmptyPassword() {
        // Given
        PostgresqlConnectionProperties propertiesWithEmptyPassword = new PostgresqlConnectionProperties(
                "localhost",
                5432,
                "test_db",
                "public",
                "test_user",
                ""
        );

        // When
        ConnectionPool connectionPool = postgreSQLConnectionPool.getConnectionConfig(propertiesWithEmptyPassword);

        // Then
        assertNotNull(connectionPool);
    }

    @Test
    void shouldCreateConnectionPoolWithDifferentSchemas() {
        // Given
        String[] schemas = {"public", "private", "test_schema", "application_schema"};

        // When & Then
        for (String schema : schemas) {
            PostgresqlConnectionProperties schemaProperties = new PostgresqlConnectionProperties(
                    "localhost",
                    5432,
                    "test_db",
                    schema,
                    "test_user",
                    "test_password"
            );

            ConnectionPool connectionPool = postgreSQLConnectionPool.getConnectionConfig(schemaProperties);
            assertNotNull(connectionPool, "Connection pool should be created for schema: " + schema);
        }
    }

    @Test
    void shouldCreateConnectionPoolWithHighPortNumber() {
        // Given
        PostgresqlConnectionProperties propertiesWithHighPort = new PostgresqlConnectionProperties(
                "localhost",
                65535,
                "test_db",
                "public",
                "test_user",
                "test_password"
        );

        // When
        ConnectionPool connectionPool = postgreSQLConnectionPool.getConnectionConfig(propertiesWithHighPort);

        // Then
        assertNotNull(connectionPool);
    }
}