package pl.kzinchuk.edziennik;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.web.server.LocalServerPort;
import pl.kzinchuk.edziennik.dto.AccountRequest;
import pl.kzinchuk.edziennik.dto.ClassRequest;
import pl.kzinchuk.edziennik.dto.GradeRequest;
import pl.kzinchuk.edziennik.dto.HomeworkRequest;
import pl.kzinchuk.edziennik.dto.LessonRequest;
import pl.kzinchuk.edziennik.model.GradeValue;
import pl.kzinchuk.edziennik.model.SchoolClass;
import tools.jackson.databind.JsonNode;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Behaviour of the REST API that the table of statuses does not show. */
class ApiIT extends DatabaseTest {

    @LocalServerPort
    int port;

    private Api api;

    @BeforeEach
    void connect() {
        api = new Api(port);
    }

    @Test
    void documentationIsGenerated() {
        Api.Answer docs = api.send(null, "GET", "/v3/api-docs", null);
        assertThat(docs.status()).isEqualTo(200);
        long requests = docs.json().get("paths").valueStream().mapToLong(JsonNode::size).sum();
        assertThat(requests).isEqualTo(41);
    }

    @Test
    void answersCarryNoPasswords() {
        for (String path : List.of("/api/users", "/api/students", "/api/teachers", "/api/grades")) {
            assertThat(api.send("admin", "GET", path, null).body()).doesNotContain("$2a$", "assword");
        }
    }

    @Test
    void wrongPasswordIsRefused() {
        assertThat(api.send("admin", "wrong", "GET", "/api/users", null).status()).isEqualTo(401);
    }

    /** Together with the next test this is why the API can do without CSRF tokens. */
    @ParameterizedTest
    @ValueSource(strings = {"text/plain", "application/x-www-form-urlencoded", "multipart/form-data; boundary=x"})
    void formOnAForeignPageIsRefused(String contentType) {
        String user = "{\"firstName\": \"Obca\", \"lastName\": \"Osoba\", \"email\": \"x@example.com\", "
                + "\"password\": \"long-enough\", \"role\": \"ADMIN\"}";
        for (String path : List.of("/api/users", "/api/students", "/api/teachers", "/api/parents", "/api/classes",
                "/api/subjects", "/api/grades", "/api/homework", "/api/notes", "/api/lessons")) {
            assertThat(api.sendForm("admin", path, contentType, user).status()).as(path).isEqualTo(415);
        }
        assertThat(count("app_user")).isEqualTo(9);
    }

    @ParameterizedTest
    @ValueSource(strings = {"POST", "PUT", "DELETE"})
    void foreignPageGetsNoPermissionToSendJson(String method) {
        assertThat(api.askForPermission("/api/subjects/1", method).map().keySet())
                .noneMatch(header -> header.toLowerCase().startsWith("access-control-allow"));
    }

    @Test
    void temporaryPasswordGivesNoRights() {
        sql.update("update app_user set password_change_required = true where email = 'admin@example.com'");
        assertThat(api.send("admin", "GET", "/api/users", null).status()).isEqualTo(403);
        assertThat(api.send("admin", "GET", "/api/grades/student/" + school.a.pupil().getId(), null).status())
                .isEqualTo(403);
    }

    @Test
    void teacherSeesOnlyPupilsOfOwnClasses() {
        assertThat(emails(api.send("teacher.a", "GET", "/api/students", null))).containsExactly("pupil.a@example.com");
        assertThat(emails(api.send("supervisor", "GET", "/api/students", null))).containsExactly("pupil.a@example.com");
        assertThat(api.send("free", "GET", "/api/students", null).json()).isEmpty();
    }

    /** The author is the logged-in teacher, whatever the request says. In 1.0.0 it was taken from the request. */
    @Test
    void gradeIsSignedByTheLoggedInTeacher() {
        Api.Answer answer = api.send("teacher.a", "POST", "/api/grades", Map.of(
                "studentId", school.a.pupil().getId(), "subjectId", school.a.subject().getId(),
                "teacherId", school.b.teacher().getId(), "value", "FIVE", "weight", 1));
        assertThat(answer.status()).isEqualTo(201);
        assertThat(answer.json().get("teacherName").asString()).isEqualTo("Osoba teacher.a");
    }

    @Test
    void teacherCannotGradeInASubjectOfAnotherTeacher() {
        assertThat(api.send("teacher.a", "POST", "/api/grades", new GradeRequest(school.a.pupil().getId(),
                school.b.subject().getId(), GradeValue.ONE, 1, null)).status()).isEqualTo(403);
    }

    @Test
    void homeworkCannotBeMovedToAnotherClass() {
        assertThat(api.send("teacher.a", "PUT", "/api/homework/" + school.a.homework().getId(), new HomeworkRequest(
                school.b.schoolClass().getId(), school.b.subject().getId(), "Zadanie", LocalDate.of(2030, 1, 1)))
                .status()).isEqualTo(403);
    }

    /** The class teacher reads all subjects, a subject teacher only the own one, and neither writes in the other's. */
    @Test
    void supervisorReadsTheWholeClassButDoesNotGrade() {
        String grades = "/api/grades/student/" + school.a.pupil().getId();
        sql.update("insert into grade (grade_value, weight, created_at, student_id, subject_id, teacher_id) "
                + "values ('SIX', 1, now(), ?, ?, ?)", school.a.pupil().getId(), school.b.subject().getId(),
                school.b.teacher().getId());
        assertThat(api.send("supervisor", "GET", grades, null).json()).hasSize(2);
        assertThat(api.send("teacher.a", "GET", grades, null).json()).hasSize(1);
        assertThat(api.send("supervisor", "DELETE", "/api/grades/" + school.a.grade().getId(), null).status())
                .isEqualTo(403);
    }

    @ParameterizedTest
    @CsvSource({",1", "SIX,0", "SIX,11", "SIX,"})
    void gradeNeedsAValueAndAWeightFromOneToTen(GradeValue value, Integer weight) {
        int before = count("grade");
        assertThat(api.send("teacher.a", "POST", "/api/grades", new GradeRequest(school.a.pupil().getId(),
                school.a.subject().getId(), value, weight, null)).status()).isEqualTo(400);
        assertThat(count("grade")).isEqualTo(before);
    }

    /** Lesson A is on Monday from 8:00 to 8:45. Teacher A is free on Tuesday, when class 1B has a lesson at 8:00. */
    @ParameterizedTest
    @CsvSource({
        "MONDAY, 08:30, 09:15, a, 409",
        "MONDAY, 07:00, 12:00, a, 409",
        "MONDAY, 08:10, 08:20, a, 409",
        "MONDAY, 08:45, 09:30, a, 201",
        "MONDAY, 07:15, 08:00, a, 201",
        "TUESDAY, 08:00, 08:45, a, 201",
        "TUESDAY, 08:00, 08:45, b, 409",
        "MONDAY, 10:00, 09:00, a, 400",
        "MONDAY, 10:00, 10:00, a, 400"})
    void timetableRefusesOverlaps(DayOfWeek day, LocalTime start, LocalTime end, String side, int expected) {
        SchoolClass schoolClass = side.equals("a") ? school.a.schoolClass() : school.b.schoolClass();
        assertThat(api.send("admin", "POST", "/api/lessons", new LessonRequest(day, start, end, "1",
                schoolClass.getId(), null, school.a.teacher().getId())).status()).isEqualTo(expected);
    }

    @Test
    void lessonDoesNotCollideWithItself() {
        assertThat(api.send("admin", "PUT", "/api/lessons/" + school.a.lesson().getId(), new LessonRequest(
                DayOfWeek.MONDAY, LocalTime.of(8, 10), LocalTime.of(8, 55), "1", school.a.schoolClass().getId(),
                null, school.a.teacher().getId())).status()).isEqualTo(200);
    }

    @Test
    void timetableStartsOnMonday() {
        for (DayOfWeek day : List.of(DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY, DayOfWeek.TUESDAY)) {
            api.send("admin", "POST", "/api/lessons", new LessonRequest(day, LocalTime.of(10, 0), LocalTime.of(10, 45),
                    "1", school.a.schoolClass().getId(), null, school.a.teacher().getId()));
        }
        Api.Answer answer = api.send("pupil.a", "GET", "/api/lessons/class/" + school.a.schoolClass().getId(), null);
        assertThat(answer.json().valueStream().map(l -> l.get("dayOfWeek").asString()))
                .containsExactly("MONDAY", "TUESDAY", "WEDNESDAY", "FRIDAY");
    }

    @Test
    void deletingAPupilRemovesTheirRecordsAndNothingElse() {
        assertThat(api.send("admin", "DELETE", "/api/students/" + school.a.pupil().getId(), null).status())
                .isEqualTo(204);
        for (String table : List.of("student", "grade", "note", "attendance", "parent_students")) {
            assertThat(count(table)).as(table).isEqualTo(1);
        }
        assertThat(count("parent")).isEqualTo(2);
        assertThat(count("app_user")).isEqualTo(8);
    }

    @Test
    void recordsInUseCannotBeDeleted() {
        assertThat(api.send("admin", "DELETE", "/api/teachers/" + school.a.teacher().getId(), null).status())
                .isEqualTo(409);
        assertThat(api.send("admin", "DELETE", "/api/teachers/" + school.supervisor.getId(), null).status())
                .isEqualTo(409);
        assertThat(api.send("admin", "DELETE", "/api/subjects/" + school.a.subject().getId(), null).status())
                .isEqualTo(409);
        assertThat(api.send("admin", "DELETE", "/api/users/" + school.admin.getId(), null).status()).isEqualTo(409);
    }

    @Test
    void supervisorCanBeRemovedFromAClass() {
        Api.Answer answer = api.send("admin", "PUT", "/api/classes/" + school.a.schoolClass().getId(),
                new ClassRequest("1A", null));
        assertThat(answer.json().get("supervisorId").isNull()).isTrue();
    }

    @Test
    void mistakesHaveTheirOwnStatuses() {
        assertThat(api.sendForm("admin", "/api/classes", "application/x-www-form-urlencoded", "a\nb=1").status())
                .isEqualTo(400);
        assertThat(api.send("admin", "DELETE", "/api/classes/999", null).status()).isEqualTo(404);
        assertThat(api.send("admin", "POST", "/api/classes", new ClassRequest("1A", null)).status()).isEqualTo(409);
        assertThat(api.send("admin", "POST", "/api/classes", new ClassRequest(" ", null)).status()).isEqualTo(400);
        assertThat(api.send("admin", "POST", "/api/students", new AccountRequest("Jan", "Nowy", "PUPIL.A@example.com",
                "long-enough", null, null, null, null, null)).status()).isEqualTo(409);
    }

    private static List<String> emails(Api.Answer answer) {
        return answer.json().valueStream().map(p -> p.get("email").asString()).toList();
    }
}
