package pl.kzinchuk.edziennik;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.assertj.core.api.Assertions.assertThat;

class FirstAdminIT extends DatabaseTest {

    @Autowired
    @Qualifier("firstAdmin")
    ApplicationRunner firstAdmin;

    @LocalServerPort
    int port;

    @Test
    void emptyDatabaseGetsOneAdministratorWithATemporaryPassword() throws Exception {
        sql.execute("truncate app_user cascade");
        firstAdmin.run(null);
        firstAdmin.run(null);

        assertThat(count("app_user")).isEqualTo(1);
        assertThat(sql.queryForObject("select password_change_required from app_user", Boolean.class)).isTrue();
        assertThat(new Api(port).send("admin", "first-password", "GET", "/api/users", null).status()).isEqualTo(403);
    }
}
