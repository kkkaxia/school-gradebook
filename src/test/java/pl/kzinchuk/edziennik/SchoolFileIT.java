package pl.kzinchuk.edziennik;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import pl.kzinchuk.edziennik.dto.ImportResult;
import pl.kzinchuk.edziennik.service.Problem;
import pl.kzinchuk.edziennik.service.SchoolFileService;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@WithUserDetails(value = "admin@example.com", setupBefore = TestExecutionEvent.TEST_EXECUTION)
class SchoolFileIT extends DatabaseTest {

    @Autowired
    SchoolFileService files;

    @Autowired
    PasswordEncoder encoder;

    @Test
    void readingTheSameFileTwiceAddsNothing() {
        ImportResult result = files.importJson(files.exportJson());
        assertThat(result).isEqualTo(new ImportResult(0, 0, 0, 0, List.of()));
    }

    @Test
    void exportMovesTheSchoolToAnEmptyDatabase() {
        byte[] exported = files.exportJson();
        assertThat(new String(exported, StandardCharsets.UTF_8)).doesNotContain("$2a$", "password\"");
        sql.execute("truncate subject, school_class, lesson restart identity cascade");
        sql.update("delete from app_user where role <> 'ADMIN'");

        ImportResult result = files.importJson(exported);

        assertThat(result).extracting(ImportResult::subjects, ImportResult::classes, ImportResult::accounts,
                ImportResult::lessons).containsExactly(3, 2, 8, 2);
        assertThat(result.passwords()).hasSize(8);
        assertThat(count("parent_students")).isEqualTo(2);
        assertThat(sql.queryForObject("select u.email from school_class c join teacher t on t.id = c.supervisor_id "
                + "join app_user u on u.id = t.user_id where c.name = '1A'", String.class))
                .isEqualTo("supervisor@example.com");
    }

    /** Exports of 1.0.0 have the same text instead of every password. It must not become a password. */
    @Test
    void placeholderFromTheOldExportIsNotAPassword() {
        ImportResult result = files.importJson("""
                {"users": [{"tempId": 1, "firstName": "Jan", "lastName": "Stary", "email": "old@example.com",
                            "role": "STUDENT", "password": "EXPORTED_HASH"}],
                 "students": [{"userTempId": 1}]}
                """.getBytes(StandardCharsets.UTF_8));
        String hash = sql.queryForObject("select password from app_user where email = 'old@example.com'", String.class);
        assertThat(encoder.matches("EXPORTED_HASH", hash)).isFalse();
        assertThat(encoder.matches(result.passwords().getFirst().password(), hash)).isTrue();
    }

    @Test
    void oneWrongLessonCancelsTheWholeImport() {
        assertThatThrownBy(() -> files.importJson("""
                {"subjects": [{"tempId": 1, "name": "Chemia"}],
                 "classes": [{"name": "3C"}],
                 "lessons": [{"className": "3C", "dayOfWeek": "MONDAY", "startTime": "08:00", "endTime": "08:45",
                              "subjectTempId": 1, "teacherUserTempId": 77}]}
                """.getBytes(StandardCharsets.UTF_8))).isInstanceOf(Problem.class).hasMessageContaining("77");
        assertThat(count("subject")).isEqualTo(3);
        assertThat(count("school_class")).isEqualTo(2);
    }

    @ParameterizedTest
    @ValueSource(strings = {"hello", "null", "[]", "{\"users\": 5}"})
    void otherFilesAreRefused(String text) {
        assertThatThrownBy(() -> files.importJson(text.getBytes(StandardCharsets.UTF_8))).isInstanceOf(Problem.class);
    }

    /** The subject @S in every file is correct, and it must not stay after the refusal. */
    @ParameterizedTest(name = "{1}")
    @CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
            "subjects": [@S, {"tempId": 2}]                                         | name w pliku: subjects, rekord 2
            "subjects": [@S, {"name": "Etyka"}]                                     | tempId w pliku: subjects, rekord 2
            "users": [{"tempId": 1, @N, "email": "a@example.com"}]                  | role w pliku: users, rekord 1
            "users": [{"tempId": 1, @N, "role": "STUDENT"}]                         | email w pliku: users, rekord 1
            "users": [{"tempId": 1, @N, "email": " ", "role": "STUDENT"}]           | email w pliku: users, rekord 1
            "users": [{@N, "email": "a@example.com", "role": "STUDENT"}]            | tempId w pliku: users, rekord 1
            "users": [{"tempId": 1, "email": "a@example.com", "role": "STUDENT"}]  | firstName w pliku: users, rekord 1
            "users": [null]                                                        | Pusty rekord w pliku: users, rekord 1
            "users": [@T], "teachers": [{"userTempId": 1}]                          | subjectTempIds w pliku: teachers, rekord 1
            "users": [@T], "teachers": [{"userTempId": 1, "subjectTempIds": [null]}] | subjectTempIds w pliku: teachers, rekord 1
            "users": [@T], "teachers": [{"subjectTempIds": []}]                     | userTempId w pliku: teachers, rekord 1
            "teachers": [{"userTempId": 7, "subjectTempIds": []}]                  | teachers odwołuje się do nieznanego konta: 7
            "users": [@T], "students": [{"userTempId": 1}]                          | students odwołuje się do nieznanego konta: 1
            "students": [{"className": "1A"}]                                      | userTempId w pliku: students, rekord 1
            "parents": [{"userTempId": 1}]                                         | childrenUserTempIds w pliku: parents, rekord 1
            "classes": [{}]                                                        | name w pliku: classes, rekord 1
            "lessons": [{"className": "1A"}]                                       | dayOfWeek w pliku: lessons, rekord 1
            """)
    void incompleteRecordCancelsTheWholeImport(String lists, String message) {
        String subjects = lists.startsWith("\"subjects\"") ? "" : "\"subjects\": [@S], ";
        String json = ("{" + subjects + lists + "}")
                .replace("@S", "{'tempId': 1, 'name': 'Chemia'}")
                .replace("@T", "{'tempId': 1, @N, 'email': 'a@example.com', 'role': 'TEACHER'}")
                .replace("@N", "'firstName': 'Jan', 'lastName': 'Nowy'").replace('\'', '"');

        assertThatThrownBy(() -> files.importJson(json.getBytes(StandardCharsets.UTF_8)))
                .isInstanceOf(Problem.class).hasMessageContaining(message);

        assertThat(count("subject")).isEqualTo(3);
        assertThat(count("app_user")).isEqualTo(9);
    }
}
