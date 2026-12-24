package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.kzinchuk.edziennik.dto.AccountInfo;
import pl.kzinchuk.edziennik.dto.AccountRequest;
import pl.kzinchuk.edziennik.dto.ClassRequest;
import pl.kzinchuk.edziennik.dto.ImportResult;
import pl.kzinchuk.edziennik.dto.ImportResult.NewPassword;
import pl.kzinchuk.edziennik.dto.LessonRequest;
import pl.kzinchuk.edziennik.dto.SchoolFile;
import pl.kzinchuk.edziennik.dto.SchoolFile.ClassRow;
import pl.kzinchuk.edziennik.dto.SchoolFile.LessonRow;
import pl.kzinchuk.edziennik.dto.SchoolFile.Metadata;
import pl.kzinchuk.edziennik.dto.SchoolFile.ParentRow;
import pl.kzinchuk.edziennik.dto.SchoolFile.StudentRow;
import pl.kzinchuk.edziennik.dto.SchoolFile.SubjectRow;
import pl.kzinchuk.edziennik.dto.SchoolFile.TeacherRow;
import pl.kzinchuk.edziennik.dto.SchoolFile.UserRow;
import pl.kzinchuk.edziennik.dto.SubjectRequest;
import pl.kzinchuk.edziennik.model.Role;
import pl.kzinchuk.edziennik.model.SchoolClass;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.model.Subject;
import pl.kzinchuk.edziennik.model.Teacher;
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.repository.LessonRepository;
import pl.kzinchuk.edziennik.repository.ParentRepository;
import pl.kzinchuk.edziennik.repository.SchoolClassRepository;
import pl.kzinchuk.edziennik.repository.StudentRepository;
import pl.kzinchuk.edziennik.repository.SubjectRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;
import pl.kzinchuk.edziennik.repository.UserRepository;
import pl.kzinchuk.edziennik.security.Passwords;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Export and import of the school structure: accounts, classes, subjects and the timetable, without journal entries. */
@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class SchoolFileService {

    /** Version 1.0.0 wrote this text instead of a password, and it worked as a password after an import. */
    private static final String OLD_PLACEHOLDER = "EXPORTED_HASH";

    private final UserRepository users;
    private final SubjectRepository subjects;
    private final TeacherRepository teachers;
    private final StudentRepository students;
    private final ParentRepository parents;
    private final SchoolClassRepository classes;
    private final LessonRepository lessons;
    private final AccountService accountService;
    private final ClassService classService;
    private final SubjectService subjectService;
    private final LessonService lessonService;
    private final JsonMapper mapper;

    @Transactional(readOnly = true)
    public byte[] exportJson() {
        SchoolFile file = new SchoolFile(
                new Metadata("1.1", LocalDate.now().toString(), "School structure without passwords"),
                subjects.findAllByOrderByName().stream().map(s -> new SubjectRow(s.getId(), s.getName())).toList(),
                users.findAccounts().stream().map(u -> new UserRow(
                        u.userId(), u.firstName(), u.lastName(), u.email(), u.role(), null)).toList(),
                teachers.findAll().stream().map(t -> new TeacherRow(
                        t.getUser().getId(), t.getSubjects().stream().map(Subject::getId).sorted().toList())).toList(),
                classes.findAllByOrderByName().stream().map(c -> new ClassRow(
                        c.getName(), c.getSupervisor() == null ? null : c.getSupervisor().getUser().getId())).toList(),
                students.findAll().stream().map(s -> new StudentRow(
                        s.getUser().getId(), s.getSchoolClass() == null ? null : s.getSchoolClass().getName())).toList(),
                parents.findAll().stream().map(p -> new ParentRow(
                        p.getUser().getId(),
                        p.getChildren().stream().map(c -> c.getUser().getId()).sorted().toList())).toList(),
                lessons.findAll().stream().map(l -> new LessonRow(
                        l.getSchoolClass().getName(), l.getDayOfWeek(), l.getStartTime(), l.getEndTime(),
                        l.getSubject() == null ? null : l.getSubject().getId(),
                        l.getTeacher().getUser().getId(), l.getClassroom())).toList());
        return mapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(file);
    }

    /**
     * Adds what is missing. Subjects and classes are recognised by name, accounts by email, lessons by class, day and
     * hour, so the same file can be read twice. One wrong record cancels the whole import.
     */
    @Transactional
    public ImportResult importJson(byte[] json) {
        SchoolFile file;
        try {
            file = mapper.readValue(json, SchoolFile.class);
        } catch (JacksonException e) {
            throw Problem.invalid("To nie jest poprawny plik szkoły: " + e.getOriginalMessage());
        }
        if (file == null) {
            throw Problem.invalid("Plik szkoły jest pusty");
        }
        return new Import(file).run();
    }

    /** State of one import: which record of the file is which record of the database. */
    @RequiredArgsConstructor
    private class Import {

        private final SchoolFile file;
        private final Map<Long, Long> subjectIds = new HashMap<>();
        private final Map<Long, Long> userIds = new HashMap<>();
        private final Map<String, Long> classIds = new HashMap<>();
        private final List<NewPassword> passwords = new ArrayList<>();
        private int newSubjects;
        private int newClasses;
        private int newAccounts;
        private int newLessons;

        ImportResult run() {
            checkFields();
            file.subjects().forEach(this::subject);
            file.users().stream().filter(u -> u.role() == Role.ADMIN || u.role() == Role.TEACHER).forEach(this::account);
            file.classes().forEach(this::schoolClass);
            file.users().stream().filter(u -> u.role() == Role.STUDENT).forEach(this::account);
            file.users().stream().filter(u -> u.role() == Role.PARENT).forEach(this::account);
            file.lessons().forEach(this::lesson);
            return new ImportResult(newSubjects, newClasses, newAccounts, newLessons, List.copyOf(passwords));
        }

        /** A record that is not complete would be skipped or fail halfway, so all are checked before the first change. */
        private void checkFields() {
            check("subjects", file.subjects(), row -> fields("tempId", row.tempId(), "name", row.name()));
            check("users", file.users(), row -> fields("tempId", row.tempId(), "email", row.email(), "role", row.role(),
                    "firstName", row.firstName(), "lastName", row.lastName()));
            check("teachers", file.teachers(),
                    row -> fields("userTempId", row.userTempId(), "subjectTempIds", row.subjectTempIds()));
            check("classes", file.classes(), row -> fields("name", row.name()));
            check("students", file.students(), row -> fields("userTempId", row.userTempId()));
            check("parents", file.parents(),
                    row -> fields("userTempId", row.userTempId(), "childrenUserTempIds", row.childrenUserTempIds()));
            check("lessons", file.lessons(), row -> fields("className", row.className(), "dayOfWeek", row.dayOfWeek(),
                    "startTime", row.startTime(), "endTime", row.endTime(), "teacherUserTempId",
                    row.teacherUserTempId()));
            checkRoles("teachers", file.teachers().stream().map(TeacherRow::userTempId), Role.TEACHER);
            checkRoles("students", file.students().stream().map(StudentRow::userTempId), Role.STUDENT);
            checkRoles("parents", file.parents().stream().map(ParentRow::userTempId), Role.PARENT);
        }

        /** Records are counted from 1, as a person looking at the file would do it. */
        private static <T> void check(String list, List<T> rows, Function<T, Map<String, Object>> fields) {
            for (int i = 0; i < rows.size(); i++) {
                String record = list + ", rekord " + (i + 1);
                if (rows.get(i) == null) {
                    throw Problem.invalid("Pusty rekord w pliku: " + record);
                }
                fields.apply(rows.get(i)).forEach((name, value) -> {
                    if (value == null || value.toString().isBlank()
                            || value instanceof List<?> ids && ids.stream().anyMatch(Objects::isNull)) {
                        throw Problem.invalid("Brak pola " + name + " w pliku: " + record);
                    }
                });
            }
        }

        private static Map<String, Object> fields(Object... namesAndValues) {
            Map<String, Object> fields = new LinkedHashMap<>();
            for (int i = 0; i < namesAndValues.length; i += 2) {
                fields.put((String) namesAndValues[i], namesAndValues[i + 1]);
            }
            return fields;
        }

        private void checkRoles(String list, Stream<Long> userTempIds, Role role) {
            userTempIds.forEach(id -> {
                if (file.users().stream().noneMatch(u -> u.tempId().equals(id) && u.role() == role)) {
                    throw Problem.invalid("Lista " + list + " odwołuje się do nieznanego konta: " + id);
                }
            });
        }

        private void subject(SubjectRow row) {
            Long id = subjects.findByName(row.name()).map(Subject::getId).orElseGet(() -> {
                newSubjects++;
                return subjectService.add(new SubjectRequest(row.name())).id();
            });
            subjectIds.put(row.tempId(), id);
        }

        private void schoolClass(ClassRow row) {
            Long id = classes.findByName(row.name()).map(SchoolClass::getId).orElseGet(() -> {
                newClasses++;
                Long supervisor = row.supervisorUserTempId() == null ? null : teacherId(row.supervisorUserTempId());
                return classService.add(new ClassRequest(row.name(), supervisor)).id();
            });
            classIds.put(row.name(), id);
        }

        private void account(UserRow row) {
            Optional<User> known = users.findByEmail(User.normalizeEmail(row.email()));
            if (known.isPresent()) {
                if (known.get().getRole() != row.role()) {
                    throw Problem.conflict("Konto " + row.email() + " istnieje już z inną rolą");
                }
                userIds.put(row.tempId(), known.get().getId());
                return;
            }
            String password = row.password();
            if (password == null || password.equals(OLD_PLACEHOLDER)) {
                password = Passwords.random();
                passwords.add(new NewPassword(row.email(), password));
            }
            AccountInfo created = accountService.create(new AccountRequest(
                    row.firstName(), row.lastName(), row.email(), password, row.role(),
                    classOf(row.tempId()), subjectsOf(row.tempId()), null, childrenOf(row.tempId())));
            newAccounts++;
            userIds.put(row.tempId(), created.userId());
        }

        private void lesson(LessonRow row) {
            Long classId = find(classIds, row.className(), "klasa");
            if (lessons.existsBySchoolClassIdAndDayOfWeekAndStartTime(classId, row.dayOfWeek(), row.startTime())) {
                return;
            }
            lessonService.add(new LessonRequest(row.dayOfWeek(), row.startTime(), row.endTime(), row.classroom(),
                    classId, row.subjectTempId() == null ? null : find(subjectIds, row.subjectTempId(), "przedmiot"),
                    teacherId(row.teacherUserTempId())));
            newLessons++;
        }

        private Long classOf(Long userTempId) {
            return file.students().stream().filter(s -> s.userTempId().equals(userTempId) && s.className() != null)
                    .findFirst().map(s -> find(classIds, s.className(), "klasa")).orElse(null);
        }

        private Set<Long> subjectsOf(Long userTempId) {
            return file.teachers().stream().filter(t -> t.userTempId().equals(userTempId))
                    .flatMap(t -> t.subjectTempIds().stream()).map(id -> find(subjectIds, id, "przedmiot"))
                    .collect(Collectors.toSet());
        }

        private Set<Long> childrenOf(Long userTempId) {
            return file.parents().stream().filter(p -> p.userTempId().equals(userTempId))
                    .flatMap(p -> p.childrenUserTempIds().stream())
                    .map(id -> students.findByUserId(find(userIds, id, "uczeń")).map(Student::getId)
                            .orElseThrow(() -> Problem.notFound("uczeń " + id)))
                    .collect(Collectors.toSet());
        }

        private Long teacherId(Long userTempId) {
            return teachers.findByUserId(find(userIds, userTempId, "nauczyciel")).map(Teacher::getId)
                    .orElseThrow(() -> Problem.notFound("nauczyciel " + userTempId));
        }

        private static <K> Long find(Map<K, Long> ids, K key, String what) {
            return Optional.ofNullable(ids.get(key))
                    .orElseThrow(() -> Problem.invalid("Plik odwołuje się do nieznanego rekordu: " + what + " " + key));
        }
    }
}
