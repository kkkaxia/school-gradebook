package pl.kzinchuk.edziennik;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import pl.kzinchuk.edziennik.dto.StudentInfo;
import pl.kzinchuk.edziennik.model.AttendanceStatus;
import pl.kzinchuk.edziennik.service.AccountService;
import pl.kzinchuk.edziennik.service.AttendanceService;
import pl.kzinchuk.edziennik.service.GradeService;
import pl.kzinchuk.edziennik.service.ProfileService;
import pl.kzinchuk.edziennik.service.SchoolFileService;
import pl.kzinchuk.edziennik.service.StudentService;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Access rules of the service methods that only the screens call, so AccessTableIT cannot reach them. Every method aims
 * at side A of the school and is called by everybody: people of side A, of side B and somebody without an account.
 */
class ServiceAccessIT extends DatabaseTest {

    private static final String NOBODY = "nobody";
    private static final List<String> EVERYBODY = List.of("admin", "teacher.a", "teacher.b", "supervisor", "pupil.a",
            "pupil.b", "parent.a", "parent.b", NOBODY);
    private static final LocalDate DAY = LocalDate.of(2025, 12, 2);

    /** A call and the people who may make it. */
    private record Rule(String name, Consumer<ServiceAccessIT> call, String... allowed) {

        @Override
        public String toString() {
            return name;
        }
    }

    private static final List<Rule> RULES = List.of(
            new Rule("attendance of a pupil", t -> t.attendance.ofStudent(t.school.a.pupil().getId()),
                    "admin", "supervisor", "pupil.a", "parent.a"),
            new Rule("attendance of a class", t -> t.attendance.ofClass(t.classA(), t.subjectA(), DAY), "teacher.a"),
            new Rule("attendance of a class in a subject of another teacher",
                    t -> t.attendance.ofClass(t.classA(), t.subjectB(), DAY)),
            new Rule("marking attendance", t -> t.attendance.mark(t.school.a.pupil().getId(), t.subjectA(), DAY,
                    AttendanceStatus.PRESENT), "teacher.a"),
            new Rule("marking attendance in a subject of another teacher",
                    t -> t.attendance.mark(t.school.a.pupil().getId(), t.subjectB(), DAY, AttendanceStatus.PRESENT)),
            new Rule("grades of a class", t -> t.grades.ofClass(t.classA(), t.subjectA()), "teacher.a"),
            new Rule("grades of a class in a subject of another teacher",
                    t -> t.grades.ofClass(t.classA(), t.subjectB())),
            new Rule("pupils of a class", t -> t.students.ofClass(t.classA()), "admin", "teacher.a", "supervisor"),
            new Rule("own data of a pupil", t -> t.profile.student(), "pupil.a", "pupil.b"),
            new Rule("own children", t -> t.profile.children(), "parent.a", "parent.b"),
            new Rule("own data of a teacher", t -> t.profile.teacher(), "teacher.a", "teacher.b", "supervisor"),
            new Rule("own classes and subjects", t -> t.profile.teachings(), "teacher.a", "teacher.b", "supervisor"),
            new Rule("supervised class", t -> t.profile.supervisedClass(), "teacher.a", "teacher.b", "supervisor"),
            new Rule("account form", t -> t.accounts.form(t.school.a.pupil().getUser().getId()), "admin"),
            new Rule("export", t -> t.files.exportJson(), "admin"),
            new Rule("import", t -> t.files.importJson("{}".getBytes(StandardCharsets.UTF_8)), "admin"));

    private static final Rule CHANGE_PASSWORD = new Rule("own password",
            t -> t.profile.changePassword(TestSchool.PASSWORD, "another-password"),
            EVERYBODY.stream().filter(login -> !login.equals(NOBODY)).toArray(String[]::new));

    @Autowired
    UserDetailsService users;
    @Autowired
    AttendanceService attendance;
    @Autowired
    GradeService grades;
    @Autowired
    StudentService students;
    @Autowired
    ProfileService profile;
    @Autowired
    AccountService accounts;
    @Autowired
    SchoolFileService files;

    @AfterEach
    void logOut() {
        SecurityContextHolder.clearContext();
    }

    static Stream<Arguments> everybodyCallsEverything() {
        return Stream.concat(RULES.stream(), Stream.of(CHANGE_PASSWORD))
                .flatMap(rule -> EVERYBODY.stream().map(login -> Arguments.of(rule, login)));
    }

    @ParameterizedTest(name = "{0}, {1}")
    @MethodSource("everybodyCallsEverything")
    void onlyThePeopleFromTheListMayCall(Rule rule, String login) {
        logIn(login);
        if (Arrays.asList(rule.allowed()).contains(login)) {
            assertThatCode(() -> rule.call().accept(this)).doesNotThrowAnyException();
        } else {
            assertThatThrownBy(() -> rule.call().accept(this)).isInstanceOf(AccessDeniedException.class);
        }
    }

    static Stream<Arguments> allowedCalls() {
        return RULES.stream().flatMap(rule -> Arrays.stream(rule.allowed()).map(login -> Arguments.of(rule, login)));
    }

    @ParameterizedTest(name = "{0}, {1}")
    @MethodSource("allowedCalls")
    void temporaryPasswordClosesTheSameCalls(Rule rule, String login) {
        sql.update("update app_user set password_change_required = true");
        logIn(login);
        assertThatThrownBy(() -> rule.call().accept(this)).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void profileShowsTheLoggedInPerson() {
        logIn("pupil.a");
        assertThat(profile.student().id()).isEqualTo(school.a.pupil().getId());
        logIn("parent.a");
        assertThat(profile.children()).extracting(StudentInfo::id).containsExactly(school.a.pupil().getId());
        logIn("teacher.a");
        assertThat(profile.teacher().id()).isEqualTo(school.a.teacher().getId());
    }

    private Long classA() {
        return school.a.schoolClass().getId();
    }

    private Long subjectA() {
        return school.a.subject().getId();
    }

    private Long subjectB() {
        return school.b.subject().getId();
    }

    private void logIn(String login) {
        Authentication authentication;
        if (login.equals(NOBODY)) {
            authentication = new AnonymousAuthenticationToken("key", login,
                    AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS"));
        } else {
            UserDetails user = users.loadUserByUsername(login + "@example.com");
            authentication = UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities());
        }
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
