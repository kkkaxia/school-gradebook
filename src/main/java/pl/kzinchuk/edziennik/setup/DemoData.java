package pl.kzinchuk.edziennik.setup;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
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
import pl.kzinchuk.edziennik.security.Passwords;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

/** An invented school for the demo profile: three classes, four teachers and a journal of the last weeks. */
@Slf4j
@Component
@Profile("demo")
@Order(1)
@RequiredArgsConstructor
class DemoData implements ApplicationRunner {

    private static final LocalTime[] STARTS = {
        LocalTime.of(8, 0), LocalTime.of(8, 55), LocalTime.of(9, 50), LocalTime.of(10, 45), LocalTime.of(11, 45)};
    private static final int LESSON_MINUTES = 45;
    private static final int PUPILS_IN_CLASS = 8;

    private static final String[] CLASSES = {"1A", "1B", "2A"};
    private static final String[] SUBJECTS = {"Matematyka", "Język polski", "Biologia", "Historia"};
    private static final String[][] TEACHERS = {
        {"Anna", "Lipska"}, {"Marek", "Zawada"}, {"Ewa", "Borowik"}, {"Piotr", "Sadowy"}};
    private static final String[] FIRST_NAMES = {
        "Zofia", "Jakub", "Hanna", "Antoni", "Maja", "Franciszek", "Oliwia", "Leon",
        "Alicja", "Mikołaj", "Lena", "Szymon", "Pola", "Ignacy", "Iga", "Tymon",
        "Nina", "Adam", "Laura", "Filip", "Kaja", "Wiktor", "Ada", "Borys"};
    private static final String[] LAST_NAMES = {
        "Brzoza", "Cichoń", "Dąbek", "Gajda", "Jeżyk", "Kalina", "Leszczyna", "Malinowy",
        "Bielak", "Czapla", "Drozd", "Głóg", "Jarząb", "Kruk", "Lis", "Modrzew",
        "Bocian", "Cis", "Dzięcioł", "Grab", "Jesion", "Klon", "Łoza", "Mirt"};

    /** Subject of every lesson of class 1A from Monday to Friday. The other classes have it shifted by one subject. */
    private static final int[][] PLAN = {{0, 1, 2, 3}, {1, 0, 3, 2, 1}, {2, 3, 0, 1}, {3, 2, 1, 0, 0}, {0, 1, 2, 3}};

    private static final String[] TESTS = {"Kartkówka", "Sprawdzian", "Odpowiedź", "Praca domowa", "Projekt"};
    private static final int[] WEIGHTS = {2, 5, 3, 1, 4};

    private final UserRepository users;
    private final SubjectRepository subjects;
    private final TeacherRepository teachers;
    private final StudentRepository students;
    private final ParentRepository parents;
    private final SchoolClassRepository classes;
    private final LessonRepository lessons;
    private final GradeRepository grades;
    private final HomeworkRepository homework;
    private final NoteRepository notes;
    private final AttendanceRepository attendance;
    private final PasswordEncoder encoder;

    @Value("${gradebook.demo-password}")
    private String password;

    /** The same seed gives the same school at every start. */
    private final Random random = new Random(2025);
    private String hash;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.count() > 0) {
            return;
        }
        hash = encoder.encode(Passwords.check(password));
        user("Barbara", "Sosna", "admin", Role.ADMIN);

        List<Subject> taught = Arrays.stream(SUBJECTS).map(name -> subjects.save(Subject.builder().name(name).build()))
                .toList();
        List<Teacher> staff = IntStream.range(0, TEACHERS.length).mapToObj(i -> teachers.save(Teacher.builder()
                .user(user(TEACHERS[i][0], TEACHERS[i][1], i == 0 ? "teacher" : "teacher" + (i + 1), Role.TEACHER))
                .subjects(new HashSet<>(List.of(taught.get(i)))).build())).toList();
        List<Student> pupils = new ArrayList<>();
        for (int c = 0; c < CLASSES.length; c++) {
            SchoolClass schoolClass = classes.save(
                    SchoolClass.builder().name(CLASSES[c]).supervisor(staff.get(c)).build());
            List<Student> group = pupils(schoolClass, c * PUPILS_IN_CLASS);
            pupils.addAll(group);
            timetable(schoolClass, c, taught, staff);
            for (int s = 0; s < SUBJECTS.length; s++) {
                journal(group, taught.get(s), staff.get(s));
            }
            homework(schoolClass, taught, staff);
        }
        Student first = pupils.getFirst();
        note(first, staff.get(1), NoteType.POSITIVE, "Pomoc w przygotowaniu szkolnego konkursu recytatorskiego.", 9);
        note(first, staff.get(0), NoteType.NEUTRAL, "Proszę uzupełnić zeszyt po nieobecności.", 3);
        parents.save(Parent.builder().user(user("Joanna", "Brzoza", "parent", Role.PARENT))
                .children(new HashSet<>(List.of(first, pupils.get(PUPILS_IN_CLASS)))).build());
        log.info("Demo data loaded: accounts admin, teacher, student and parent @example.com");
    }

    private User user(String firstName, String lastName, String login, Role role) {
        return users.save(User.builder().firstName(firstName).lastName(lastName).email(login + "@example.com")
                .password(hash).role(role).passwordChangeRequired(false).build());
    }

    private List<Student> pupils(SchoolClass schoolClass, int offset) {
        return IntStream.range(offset, offset + PUPILS_IN_CLASS).mapToObj(i -> students.save(Student.builder()
                .user(user(FIRST_NAMES[i], LAST_NAMES[i], i == 0 ? "student" : "student" + (i + 1), Role.STUDENT))
                .schoolClass(schoolClass).build())).toList();
    }

    private void timetable(SchoolClass schoolClass, int shift, List<Subject> taught, List<Teacher> staff) {
        for (int day = 0; day < PLAN.length; day++) {
            for (int hour = 0; hour < PLAN[day].length; hour++) {
                int subject = (PLAN[day][hour] + shift) % SUBJECTS.length;
                lessons.save(Lesson.builder().dayOfWeek(DayOfWeek.of(day + 1))
                        .startTime(STARTS[hour]).endTime(STARTS[hour].plusMinutes(LESSON_MINUTES))
                        .classroom(String.valueOf(11 + subject)).schoolClass(schoolClass)
                        .subject(taught.get(subject)).teacher(staff.get(subject)).build());
            }
        }
    }

    private void journal(List<Student> group, Subject subject, Teacher teacher) {
        GradeValue[] scale = GradeValue.values();
        LocalDate today = LocalDate.now();
        for (Student student : group) {
            double level = 5.5 + random.nextGaussian() * 1.5;
            for (int i = 0; i < 4; i++) {
                int value = (int) Math.round(level + random.nextGaussian() * 1.5);
                int kind = (i + subject.getName().length()) % TESTS.length;
                grades.save(Grade.builder().value(scale[Math.clamp(value, 0, scale.length - 1)])
                        .weight(WEIGHTS[kind]).comment(TESTS[kind])
                        .createdAt(today.minusDays(40 - 10L * i).atTime(10, 0))
                        .student(student).subject(subject).teacher(teacher).build());
            }
            for (int back = 1; back <= 14; back++) {
                LocalDate date = today.minusDays(back);
                if (date.getDayOfWeek().getValue() <= DayOfWeek.FRIDAY.getValue()) {
                    attendance.save(Attendance.builder().date(date).status(status())
                            .student(student).subject(subject).teacher(teacher).build());
                }
            }
        }
    }

    private AttendanceStatus status() {
        int draw = random.nextInt(100);
        if (draw < 88) {
            return AttendanceStatus.PRESENT;
        }
        return draw < 92 ? AttendanceStatus.LATE : draw < 97 ? AttendanceStatus.EXCUSED : AttendanceStatus.ABSENT;
    }

    private void homework(SchoolClass schoolClass, List<Subject> taught, List<Teacher> staff) {
        String[] tasks = {"Zadania 4-9 ze strony 52.", "Opis ulubionego miejsca, jedna strona.",
            "Zielnik: pięć liści z podpisami.", "Notatka o Unii Lubelskiej."};
        for (int i = 0; i < tasks.length; i++) {
            homework.save(Homework.builder().description(tasks[i]).deadline(LocalDate.now().plusDays(3 + 2L * i))
                    .createdAt(LocalDateTime.now()).schoolClass(schoolClass)
                    .subject(taught.get(i)).teacher(staff.get(i)).build());
        }
    }

    private void note(Student student, Teacher teacher, NoteType type, String content, int daysAgo) {
        notes.save(Note.builder().student(student).teacher(teacher).type(type).content(content)
                .createdAt(LocalDate.now().minusDays(daysAgo).atTime(12, 0)).build());
    }
}
