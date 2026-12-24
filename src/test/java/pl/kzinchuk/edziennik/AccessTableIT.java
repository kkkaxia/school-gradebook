package pl.kzinchuk.edziennik;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import pl.kzinchuk.edziennik.dto.AccountRequest;
import pl.kzinchuk.edziennik.dto.ClassRequest;
import pl.kzinchuk.edziennik.dto.GradeRequest;
import pl.kzinchuk.edziennik.dto.HomeworkRequest;
import pl.kzinchuk.edziennik.dto.LessonRequest;
import pl.kzinchuk.edziennik.dto.NoteRequest;
import pl.kzinchuk.edziennik.dto.SubjectRequest;
import pl.kzinchuk.edziennik.model.GradeValue;
import pl.kzinchuk.edziennik.model.NoteType;
import pl.kzinchuk.edziennik.model.Role;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Sends every REST request as every role and compares the status with access-table.csv, which was written by hand.
 *
 * <p>"Own" columns aim at records of the person who asks, "other" columns at records of another class.
 *
 * <p>The column v1_pupil is a record, and nothing here can check it. Version 1.0.0 was started with PostgreSQL 17, a
 * pupil logged in and sent the same 41 requests about other people, and the statuses were written down.
 */
class AccessTableIT extends DatabaseTest {

    private static final String TABLE = "/access-table.csv";
    private static final Map<String, String> LOGINS = Map.of("admin", "admin", "teacher", "teacher.a",
            "pupil", "pupil.a", "parent", "parent.a");

    @LocalServerPort
    int port;

    static Stream<Arguments> cells() {
        return rows().flatMap(row -> row.entrySet().stream()
                .filter(cell -> !Set.of("method", "path", "v1_pupil").contains(cell.getKey()))
                .map(cell -> Arguments.of(row.get("method"), row.get("path"), cell.getKey(),
                        Integer.parseInt(cell.getValue()))));
    }

    @ParameterizedTest(name = "{0} {1} as {2}: {3}")
    @MethodSource("cells")
    void answersAsInTheTable(String method, String path, String column, int expected) {
        String role = column.split("_")[0];
        boolean own = column.endsWith("_own");
        String target = path.replace("{id}", String.valueOf(target(method, path, role, own)));

        Api.Answer answer = new Api(port).send(LOGINS.get(role), method, target, body(method, path, own));

        assertThat(answer.status()).isEqualTo(expected);
    }

    @Test
    void countsQuotedInTheReadme() {
        assertThat(rows()).hasSize(41);
        assertThat(cells()).hasSize(328);
        assertThat(allowed("admin")).isEqualTo(32);
        assertThat(allowed("teacher_own")).isEqualTo(17);
        assertThat(allowed("teacher_other")).isEqualTo(3);
        assertThat(allowed("pupil_own")).isEqualTo(4);
        assertThat(allowed("pupil_other")).isZero();
        assertThat(allowed("parent_own")).isEqualTo(5);
        assertThat(allowed("parent_other")).isZero();
        assertThat(allowed("anonymous")).isZero();
    }

    /** Only the picture in the README is guarded here. The statuses come from the file, not from version 1.0.0. */
    @Test
    void recordOfTheOldVersionIsComplete() {
        assertThat(allowed("v1_pupil")).isEqualTo(41);
    }

    /** A new endpoint has to be added to the table. */
    @Test
    void tableListsEveryEndpoint(@Autowired @Qualifier("requestMappingHandlerMapping")
                                 RequestMappingHandlerMapping mapping) {
        List<String> endpoints = mapping.getHandlerMethods().keySet().stream()
                .flatMap(info -> info.getPatternValues().stream()
                        .filter(pattern -> pattern.startsWith("/api/"))
                        .flatMap(pattern -> info.getMethodsCondition().getMethods().stream()
                                .map(method -> method + " " + pattern.replaceAll("\\{\\w+}", "{id}"))))
                .toList();
        assertThat(rows().map(row -> row.get("method") + " " + row.get("path")).toList())
                .containsExactlyInAnyOrderElementsOf(endpoints);
    }

    private Long target(String method, String path, String role, boolean own) {
        TestSchool.Side side = own ? school.a : school.b;
        boolean delete = method.equals("DELETE");
        return switch (path) {
            case "/api/users/{id}" -> switch (role) {
                case "teacher" -> own ? side.teacher().getUser().getId() : side.pupil().getUser().getId();
                case "parent" -> own ? side.parent().getUser().getId() : side.pupil().getUser().getId();
                default -> side.pupil().getUser().getId();
            };
            case "/api/students/{id}", "/api/grades/student/{id}", "/api/notes/student/{id}" -> side.pupil().getId();
            case "/api/teachers/{id}" -> delete && !own ? school.freeTeacher.getId() : side.teacher().getId();
            case "/api/lessons/teacher/{id}" -> side.teacher().getId();
            case "/api/parents/{id}", "/api/parents/{id}/children" -> side.parent().getId();
            case "/api/classes/{id}", "/api/homework/class/{id}", "/api/lessons/class/{id}" ->
                    side.schoolClass().getId();
            case "/api/subjects/{id}" -> delete ? school.freeSubject.getId() : side.subject().getId();
            case "/api/grades/{id}" -> side.grade().getId();
            case "/api/homework/{id}" -> side.homework().getId();
            case "/api/notes/{id}" -> side.note().getId();
            case "/api/lessons/{id}" -> side.lesson().getId();
            default -> null;
        };
    }

    private Object body(String method, String path, boolean own) {
        if (!method.equals("POST") && !method.equals("PUT")) {
            return null;
        }
        TestSchool.Side side = own ? school.a : school.b;
        Long pupil = side.pupil().getId();
        Long subject = side.subject().getId();
        Long schoolClass = side.schoolClass().getId();
        return switch (path.split("/")[2]) {
            case "users" -> account(Role.ADMIN, null);
            case "students" -> account(null, schoolClass);
            case "teachers", "parents" -> account(null, null);
            case "classes" -> new ClassRequest("3D", null);
            case "subjects" -> new SubjectRequest("Chemia");
            case "grades" -> new GradeRequest(pupil, subject, GradeValue.SIX, 1, null);
            case "homework" -> new HomeworkRequest(schoolClass, subject, "Nowe zadanie", LocalDate.of(2030, 2, 1));
            case "notes" -> new NoteRequest(pupil, "Nowa uwaga", NoteType.POSITIVE, null);
            case "lessons" -> new LessonRequest(DayOfWeek.FRIDAY, LocalTime.of(15, 0), LocalTime.of(15, 45), "7",
                    schoolClass, subject, side.teacher().getId());
            default -> throw new IllegalArgumentException(path);
        };
    }

    private static AccountRequest account(Role role, Long classId) {
        return new AccountRequest("Nowa", "Osoba", "new@example.com", "long-enough", role, classId, null, null, null);
    }

    private static long allowed(String column) {
        return rows().filter(row -> row.get(column).startsWith("2")).count();
    }

    private static Stream<Map<String, String>> rows() {
        try (InputStream file = AccessTableIT.class.getResourceAsStream(TABLE)) {
            List<String> lines = new String(file.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
            String[] header = lines.getFirst().split(",");
            return lines.stream().skip(1).map(line -> {
                String[] cells = line.split(",");
                Map<String, String> row = new LinkedHashMap<>();
                IntStream.range(0, header.length).forEach(i -> row.put(header[i], cells[i]));
                return row;
            });
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
