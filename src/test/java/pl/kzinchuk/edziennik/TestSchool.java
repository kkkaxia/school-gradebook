package pl.kzinchuk.edziennik;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import pl.kzinchuk.edziennik.model.Attendance;
import pl.kzinchuk.edziennik.model.AttendanceStatus;
import pl.kzinchuk.edziennik.model.Grade;
import pl.kzinchuk.edziennik.model.GradeValue;
import pl.kzinchuk.edziennik.model.Homework;
import pl.kzinchuk.edziennik.model.Lesson;
import pl.kzinchuk.edziennik.model.Note;
import pl.kzinchuk.edziennik.model.NoteType;
import pl.kzinchuk.edziennik.model.Parent;
import pl.kzinchuk.edziennik.model.Role;
import pl.kzinchuk.edziennik.model.SchoolClass;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.model.Subject;
import pl.kzinchuk.edziennik.model.Teacher;
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.repository.AttendanceRepository;
import pl.kzinchuk.edziennik.repository.GradeRepository;
import pl.kzinchuk.edziennik.repository.HomeworkRepository;
import pl.kzinchuk.edziennik.repository.LessonRepository;
import pl.kzinchuk.edziennik.repository.NoteRepository;
import pl.kzinchuk.edziennik.repository.ParentRepository;
import pl.kzinchuk.edziennik.repository.SchoolClassRepository;
import pl.kzinchuk.edziennik.repository.StudentRepository;
import pl.kzinchuk.edziennik.repository.SubjectRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;
import pl.kzinchuk.edziennik.repository.UserRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Two of everything. Side A: class 1A, mathematics, its teacher, pupil and parent. Side B: the same for class 1B and
 * physics. People from side A are logged in, so records of side B are always somebody else's.
 */
@Component
class TestSchool {

    static final String PASSWORD = "test-password";
    /** The lowest cost, because the tests log in several hundred times. */
    private static final String HASH = new BCryptPasswordEncoder(4).encode(PASSWORD);

    /** Records of one side. */
    record Side(SchoolClass schoolClass, Subject subject, Teacher teacher, Student pupil, Parent parent,
                Lesson lesson, Grade grade, Homework homework, Note note) {
    }

    @Autowired private JdbcTemplate sql;
    @Autowired private UserRepository users;
    @Autowired private SubjectRepository subjects;
    @Autowired private TeacherRepository teachers;
    @Autowired private StudentRepository students;
    @Autowired private ParentRepository parents;
    @Autowired private SchoolClassRepository classes;
    @Autowired private LessonRepository lessons;
    @Autowired private GradeRepository grades;
    @Autowired private HomeworkRepository homework;
    @Autowired private NoteRepository notes;
    @Autowired private AttendanceRepository attendance;

    Side a;
    Side b;
    /** Supervises class 1A and has no lessons. */
    Teacher supervisor;
    /** Not used anywhere, so it can be deleted. */
    Subject freeSubject;
    Teacher freeTeacher;
    User admin;

    void reset() {
        sql.execute("truncate app_user, subject, school_class, lesson, grade, homework, note, attendance "
                + "restart identity cascade");
        admin = user("admin", Role.ADMIN);
        a = side("a", "1A", "Matematyka", DayOfWeek.MONDAY, GradeValue.FOUR_PLUS);
        b = side("b", "1B", "Fizyka", DayOfWeek.TUESDAY, GradeValue.TWO);
        supervisor = teachers.save(Teacher.builder().user(user("supervisor", Role.TEACHER)).build());
        a.schoolClass().setSupervisor(supervisor);
        classes.save(a.schoolClass());
        freeSubject = subjects.save(Subject.builder().name("Muzyka").build());
        freeTeacher = teachers.save(Teacher.builder().user(user("free", Role.TEACHER)).build());
    }

    User user(String login, Role role) {
        return users.save(User.builder().firstName("Osoba").lastName(login).email(login + "@example.com")
                .password(HASH).role(role).build());
    }

    Grade grade(Side side, GradeValue value, int weight) {
        return grades.save(Grade.builder().value(value).weight(weight).createdAt(LocalDateTime.of(2025, 12, 1, 10, 0))
                .student(side.pupil()).subject(side.subject()).teacher(side.teacher()).build());
    }

    private Side side(String letter, String className, String subjectName, DayOfWeek day, GradeValue value) {
        SchoolClass schoolClass = classes.save(SchoolClass.builder().name(className).build());
        Subject subject = subjects.save(Subject.builder().name(subjectName).build());
        Teacher teacher = teachers.save(Teacher.builder().user(user("teacher." + letter, Role.TEACHER))
                .subjects(new HashSet<>(Set.of(subject))).build());
        Student pupil = students.save(Student.builder().user(user("pupil." + letter, Role.STUDENT))
                .schoolClass(schoolClass).build());
        Parent parent = parents.save(Parent.builder().user(user("parent." + letter, Role.PARENT))
                .children(new HashSet<>(Set.of(pupil))).build());
        Lesson lesson = lessons.save(Lesson.builder().dayOfWeek(day).startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(8, 45)).classroom("12").schoolClass(schoolClass).subject(subject)
                .teacher(teacher).build());
        LocalDateTime created = LocalDateTime.of(2025, 12, 1, 10, 0);
        Grade grade = grades.save(Grade.builder().value(value).weight(2).createdAt(created).comment("Sprawdzian")
                .student(pupil).subject(subject).teacher(teacher).build());
        Homework task = homework.save(Homework.builder().description("Zadanie").deadline(LocalDate.of(2030, 1, 10))
                .createdAt(created).schoolClass(schoolClass).subject(subject).teacher(teacher).build());
        Note note = notes.save(Note.builder().content("Uwaga").type(NoteType.NEUTRAL).createdAt(created)
                .student(pupil).teacher(teacher).lesson(lesson).build());
        attendance.save(Attendance.builder().date(LocalDate.of(2025, 12, 1)).status(AttendanceStatus.LATE)
                .student(pupil).subject(subject).teacher(teacher).build());
        return new Side(schoolClass, subject, teacher, pupil, parent, lesson, grade, task, note);
    }
}
