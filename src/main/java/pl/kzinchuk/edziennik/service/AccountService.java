package pl.kzinchuk.edziennik.service;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import pl.kzinchuk.edziennik.dto.AccountInfo;
import pl.kzinchuk.edziennik.dto.AccountRequest;
import pl.kzinchuk.edziennik.dto.TeacherInfo;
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
import pl.kzinchuk.edziennik.security.LoggedUser;
import pl.kzinchuk.edziennik.security.Passwords;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Validated
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Transactional(readOnly = true)
public class AccountService {

    private final UserRepository users;
    private final StudentRepository students;
    private final TeacherRepository teachers;
    private final ParentRepository parents;
    private final SchoolClassRepository classes;
    private final SubjectRepository subjects;
    private final LessonRepository lessons;
    private final GradeRepository grades;
    private final HomeworkRepository homework;
    private final NoteRepository notes;
    private final AttendanceRepository attendance;
    private final PasswordEncoder encoder;

    public List<AccountInfo> all() {
        return users.findAccounts().stream().sorted(AccountInfo.BY_NAME).toList();
    }

    public List<TeacherInfo> teachers() {
        return teachers.findAll().stream().map(TeacherInfo::of)
                .sorted(TeacherInfo.BY_NAME).toList();
    }

    /** The account as a form to edit, without the password. */
    public AccountRequest form(Long userId) {
        User user = find(userId);
        Long classId = null;
        Long supervisedClassId = null;
        Set<Long> subjectIds = Set.of();
        Set<Long> studentIds = Set.of();
        switch (user.getRole()) {
            case STUDENT -> classId = Optional.ofNullable(student(user).getSchoolClass())
                    .map(SchoolClass::getId).orElse(null);
            case TEACHER -> {
                Teacher teacher = teacher(user);
                subjectIds = teacher.getSubjects().stream().map(Subject::getId).collect(Collectors.toSet());
                supervisedClassId = classes.findBySupervisorId(teacher.getId()).map(SchoolClass::getId).orElse(null);
            }
            case PARENT -> studentIds = parent(user).getChildren().stream()
                    .map(Student::getId).collect(Collectors.toSet());
            case ADMIN -> { }
        }
        return new AccountRequest(user.getFirstName(), user.getLastName(), user.getEmail(), null, user.getRole(),
                classId, subjectIds, supervisedClassId, studentIds);
    }

    @Transactional
    public AccountInfo create(@Valid AccountRequest request) {
        if (request.role() == null) {
            throw Problem.invalid("Wybierz rolę");
        }
        User user = User.builder().role(request.role()).build();
        fill(user, request);
        user.setPassword(encoder.encode(Passwords.check(request.password())));
        user.setPasswordChangeRequired(true);
        users.save(user);
        switch (user.getRole()) {
            case STUDENT -> students.save(Student.builder().user(user).build());
            case TEACHER -> teachers.save(Teacher.builder().user(user).build());
            case PARENT -> parents.save(Parent.builder().user(user).build());
            case ADMIN -> { }
        }
        link(user, request);
        return users.findAccount(user.getId());
    }

    /** The role never changes. A password in the request resets the old one. */
    @Transactional
    public AccountInfo update(Long userId, @Valid AccountRequest request) {
        User user = find(userId);
        if (request.role() != null && request.role() != user.getRole()) {
            throw Problem.conflict("Roli konta nie można zmienić");
        }
        fill(user, request);
        if (request.password() != null && !request.password().isEmpty()) {
            user.setPassword(encoder.encode(Passwords.check(request.password())));
            user.setPasswordChangeRequired(true);
        }
        link(user, request);
        return users.findAccount(userId);
    }

    /** Grades, notes and attendance of a pupil are deleted too. A teacher with any entry has to stay. */
    @Transactional
    public void delete(Long userId) {
        User user = find(userId);
        if (userId.equals(LoggedUser.require().id())) {
            throw Problem.conflict("Nie można usunąć własnego konta");
        }
        if (user.getRole() == Role.TEACHER) {
            Teacher teacher = teacher(user);
            checkUnused(teacher.getId());
            teachers.delete(teacher);
        }
        users.delete(user);
    }

    /** Translates the id of a pupil, teacher or parent into the id of the account. */
    public Long userId(Role role, Long profileId) {
        Optional<User> user = switch (role) {
            case STUDENT -> students.findById(profileId).map(Student::getUser);
            case TEACHER -> teachers.findById(profileId).map(Teacher::getUser);
            case PARENT -> parents.findById(profileId).map(Parent::getUser);
            case ADMIN -> Optional.empty();
        };
        return user.map(User::getId).orElseThrow(() -> Problem.notFound(role.getLabel().toLowerCase()));
    }

    private void fill(User user, AccountRequest request) {
        String email = User.normalizeEmail(request.email());
        if (!email.equals(user.getEmail()) && users.existsByEmail(email)) {
            throw Problem.conflict("Konto z tym adresem email już istnieje");
        }
        user.setFirstName(request.firstName().strip());
        user.setLastName(request.lastName().strip());
        user.setEmail(email);
    }

    private void link(User user, AccountRequest request) {
        switch (user.getRole()) {
            case STUDENT -> student(user).setSchoolClass(
                    request.classId() == null ? null : schoolClass(request.classId()));
            case TEACHER -> {
                Teacher teacher = teacher(user);
                teacher.setSubjects(all(subjects, request.subjectIds(), "przedmiot"));
                supervise(teacher, request.supervisedClassId());
            }
            case PARENT -> parent(user).setChildren(all(students, request.studentIds(), "uczeń"));
            case ADMIN -> { }
        }
    }

    private void supervise(Teacher teacher, Long classId) {
        Optional<SchoolClass> current = classes.findBySupervisorId(teacher.getId());
        if (current.map(SchoolClass::getId).equals(Optional.ofNullable(classId))) {
            return;
        }
        // Written at once: the database allows a teacher to supervise only one class at a time.
        current.ifPresent(schoolClass -> {
            schoolClass.setSupervisor(null);
            classes.saveAndFlush(schoolClass);
        });
        if (classId != null) {
            schoolClass(classId).setSupervisor(teacher);
        }
    }

    private void checkUnused(Long teacherId) {
        if (classes.findBySupervisorId(teacherId).isPresent()) {
            throw Problem.conflict("Ten nauczyciel jest wychowawcą klasy. Najpierw wybierz innego wychowawcę");
        }
        if (lessons.existsByTeacherId(teacherId)) {
            throw Problem.conflict("Ten nauczyciel ma lekcje w planie zajęć");
        }
        if (grades.existsByTeacherId(teacherId) || homework.existsByTeacherId(teacherId)
                || notes.existsByTeacherId(teacherId) || attendance.existsByTeacherId(teacherId)) {
            throw Problem.conflict("Ten nauczyciel ma wpisy w dzienniku, więc konto musi zostać");
        }
    }

    private static <T> Set<T> all(JpaRepository<T, Long> repository, Set<Long> ids, String what) {
        Set<T> found = new HashSet<>(repository.findAllById(ids));
        if (found.size() != ids.size()) {
            throw Problem.notFound(what);
        }
        return found;
    }

    private User find(Long userId) {
        return users.findById(userId).orElseThrow(() -> Problem.notFound("konto"));
    }

    private SchoolClass schoolClass(Long classId) {
        return classes.findById(classId).orElseThrow(() -> Problem.notFound("klasa"));
    }

    private Student student(User user) {
        return students.findByUserId(user.getId()).orElseThrow();
    }

    private Teacher teacher(User user) {
        return teachers.findByUserId(user.getId()).orElseThrow();
    }

    private Parent parent(User user) {
        return parents.findByUserId(user.getId()).orElseThrow();
    }
}
