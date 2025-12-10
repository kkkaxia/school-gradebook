package pl.kzinchuk.edziennik.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import pl.kzinchuk.edziennik.repository.UserRepository;
import pl.kzinchuk.edziennik.service.DataImportExportService;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class ImportExportIntegrationTest {

    @Autowired DataImportExportService importService;
    @Autowired UserRepository userRepository;

    // TEST 15: Import JSON
    @Test
    void shouldImportUsersFromJson() throws Exception {
        // Given - Minimalny JSON
        String json = """
            {
              "users": [
                { "tempId": 100, "firstName": "Test", "lastName": "User", "email": "json@test.pl", "role": "ADMIN", "password": "pass" }
              ]
            }
        """;

        ByteArrayInputStream inputStream = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // When
        importService.importData(inputStream);

        // Then
        assertThat(userRepository.findByEmail("json@test.pl")).isPresent();
    }
}