package pl.kzinchuk.edziennik;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import pl.kzinchuk.edziennik.dto.GradeInfo;
import pl.kzinchuk.edziennik.dto.GradeRequest;
import pl.kzinchuk.edziennik.model.GradeValue;
import pl.kzinchuk.edziennik.service.WeightedAverage;
import tools.jackson.databind.json.JsonMapper;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

/** The invented school from the profile "demo". */
@ActiveProfiles("demo")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "gradebook.demo-password=" + TestSchool.PASSWORD)
@Import(DatabaseTest.Database.class)
class DemoDataIT {

    @Autowired
    JdbcTemplate sql;

    @LocalServerPort
    int port;

    @ParameterizedTest
    @CsvSource({"app_user, 30", "school_class, 3", "student, 24", "teacher, 4", "subject, 4", "lesson, 66"})
    void schoolHasTheSizeFromTheReadme(String table, int rows) {
        assertThat(sql.queryForObject("select count(*) from " + table, Integer.class)).isEqualTo(rows);
    }

    @ParameterizedTest
    @CsvSource({"admin, /api/users", "teacher, /api/lessons/teacher/1", "student, /api/grades/student/1",
        "parent, /api/grades/student/9"})
    void accountsFromTheReadmeWork(String login, String path) {
        assertThat(new Api(port).send(login, "GET", path, null).status()).isEqualTo(200);
    }

    /** The same steps as on the animation in the README. */
    @Test
    void newSixRaisesTheAverage() {
        assertThat(averageInMathematics()).isEqualTo("4.73");
        new Api(port).send("teacher", "POST", "/api/grades", new GradeRequest(1L, 1L, GradeValue.SIX, 5, "Konkurs"));
        assertThat(averageInMathematics()).isEqualTo("5.13");
    }

    private String averageInMathematics() {
        String answer = new Api(port).send("student", "GET", "/api/grades/student/1", null).body();
        return WeightedAverage.of(Arrays.stream(new JsonMapper().readValue(answer, GradeInfo[].class))
                .filter(grade -> grade.subjectName().equals("Matematyka")).toList()).orElseThrow().toString();
    }

    /** The demo is saved past the services, so the rules of the timetable are checked here. */
    @Test
    void nobodyHasTwoLessonsAtOnce() {
        assertThat(sql.queryForObject("""
                select count(*) from lesson a join lesson b on a.id < b.id and a.day_of_week = b.day_of_week
                    and a.start_time < b.end_time and b.start_time < a.end_time
                    and (a.teacher_id = b.teacher_id or a.class_id = b.class_id or a.classroom = b.classroom)
                """, Integer.class)).isZero();
    }
}
