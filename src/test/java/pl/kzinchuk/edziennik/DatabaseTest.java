package pl.kzinchuk.edziennik;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Starts the whole application with PostgreSQL in a container and a small school with known records. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "gradebook.admin-password=first-password")
abstract class DatabaseTest {

    @TestConfiguration
    static class Database {

        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:17-alpine");
        }
    }

    @Autowired
    TestSchool school;

    @Autowired
    JdbcTemplate sql;

    @BeforeEach
    void freshSchool() {
        school.reset();
    }

    int count(String table) {
        return sql.queryForObject("select count(*) from " + table, Integer.class);
    }
}
